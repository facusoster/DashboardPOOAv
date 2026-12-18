package com.dashboard.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.context.PayloadApplicationEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class DashboardNotificationService {

    private static final Logger logger
            = LoggerFactory.getLogger(DashboardNotificationService.class);

    /*
     * Tiempo máximo de conexión SSE:
     * 30 minutos.
     *
     * El navegador podrá reconectarse
     * automáticamente cuando expire.
     */
    private static final long SSE_TIMEOUT = 1800000L;

    /*
     * Lista de navegadores conectados
     * al sistema de notificaciones.
     *
     * CopyOnWriteArrayList permite trabajar
     * de forma segura con múltiples conexiones.
     */
    private final List<SseEmitter> emitters
            = new CopyOnWriteArrayList<>();

    /*
     * Registrar una nueva conexión SSE.
     */
    public SseEmitter subscribe() {

        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT);

        emitters.add(emitter);

        /*
         * Eliminar conexiones cerradas,
         * expiradas o con errores.
         */
        emitter.onCompletion(() -> {
            emitters.remove(emitter);
        });

        emitter.onTimeout(() -> {
            emitters.remove(emitter);
            emitter.complete();
        });

        emitter.onError(error -> {
            emitters.remove(emitter);
        });

        /*
         * Confirmar que la conexión
         * fue establecida correctamente.
         */
        try {

            emitter.send(
                    SseEmitter.event()
                            .name("connected")
                            .data("Dashboard SSE conectado")
                            .reconnectTime(5000)
            );

        } catch (IOException e) {

            emitters.remove(emitter);
            emitter.completeWithError(e);

            logger.warn(
                    "Error estableciendo conexión SSE: {}",
                    e.getMessage()
            );
        }

        return emitter;
    }

    /*
     * Escuchar eventos publicados por Spring.
     *
     * Solamente procesar el evento generado
     * por ScheduledMonitorService cuando
     * finaliza un ciclo completo.
     */
    @EventListener
    public void onMonitoringCycleCompleted(
            PayloadApplicationEvent<?> event) {

        if (!ScheduledMonitorService.CYCLE_COMPLETED_EVENT
                .equals(event.getPayload())) {

            return;
        }

        logger.info(
                "Evento de ciclo completo recibido. Clientes SSE: {}",
                emitters.size()
        );

        notifyDashboard();
    }

    /*
     * Notificar a todos los navegadores
     * que existe información actualizada.
     */
    private void notifyDashboard() {

        String timestamp = LocalDateTime.now().toString();

        for (SseEmitter emitter : emitters) {

            try {

                emitter.send(
                        SseEmitter.event()
                                .name("monitoring-cycle-completed")
                                .data(timestamp)
                );

            } catch (Exception e) {

                /*
                 * Si un navegador perdió
                 * la conexión, eliminarlo.
                 */
                emitters.remove(emitter);

                logger.warn(
                        "No se pudo notificar a un cliente SSE: {}",
                        e.getMessage()
                );
            }
        }

        logger.info(
                "Notificación del dashboard procesada. Clientes activos: {}",
                emitters.size()
        );
    }
}
