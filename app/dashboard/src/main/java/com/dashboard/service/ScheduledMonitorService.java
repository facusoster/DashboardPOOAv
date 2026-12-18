package com.dashboard.service;

import com.dashboard.bridge.HealthCheckProcessor;
import com.dashboard.dto.HealthCheckResultDTO;
import com.dashboard.dto.IisHealthCheckDTO;
import com.dashboard.dto.ResultDTO;
import com.dashboard.model.Application;
import com.dashboard.model.Execution;
import com.dashboard.model.ExecutionResult;
import com.dashboard.model.ExecutionStatus;

import lombok.RequiredArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.PayloadApplicationEvent;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ScheduledMonitorService {

    private static final Logger logger
            = LoggerFactory.getLogger(ScheduledMonitorService.class);

    private static final int DEFAULT_TIMEOUT_SECONDS = 5;

    public static final String CYCLE_COMPLETED_EVENT
            = "monitoring-cycle-completed";

    private final ApplicationService applicationService;
    private final HealthCheckEngineService healthCheckEngineService;
    private final ExecutionService executionService;
    private final ExecutionResultService executionResultService;
    private final HealthCheckProcessor processor;
    private final PlatformTransactionManager transactionManager;

    // Publicador de eventos de Spring
    private final ApplicationEventPublisher eventPublisher;

    /*
     * Ejecutar monitoreo cada 5 minutos.
     */
    @Scheduled(fixedRate = 300000)
    public void monitorApplications() {

        logger.info("Iniciando ciclo automático de monitoreo");

        List<Application> applications
                = applicationService.findActiveApplications();

        int successfulExecutions = 0;
        int failedExecutions = 0;

        for (Application application : applications) {

            try {

                monitorApplication(application);

                successfulExecutions++;

            } catch (RuntimeException e) {

                failedExecutions++;

                /*
                 * Un error no debe impedir
                 * monitorear las demás aplicaciones.
                 */
                logger.error(
                        "Error monitoreando aplicación ID {}: {}",
                        application.getId(),
                        e.getMessage(),
                        e
                );
            }
        }

        /*
         * Todas las aplicaciones del ciclo
         * ya fueron procesadas.
         *
         * Las transacciones individuales
         * finalizaron antes de llegar aquí.
         */
        logger.info(
                "Ciclo finalizado. Aplicaciones={}, exitosas={}, fallidas={}",
                applications.size(),
                successfulExecutions,
                failedExecutions
        );

        /*
         * Publicar un evento para informar
         * que hay nuevos datos disponibles.
         *
         * Se emite una única notificación
         * por ciclo completo.
         */
        eventPublisher.publishEvent(
                new PayloadApplicationEvent<>(
                        this,
                        CYCLE_COMPLETED_EVENT
                )
        );

        logger.info(
                "Evento de actualización del dashboard publicado"
        );
    }

    /*
     * Monitorear una aplicación individual.
     */
    private void monitorApplication(Application application) {

        LocalDateTime startTime = LocalDateTime.now();

        /*
         * Ejecutar health check HTTP.
         */
        HealthCheckResultDTO result
                = healthCheckEngineService.execute(
                        application.getUrl(),
                        DEFAULT_TIMEOUT_SECONDS
                );

        LocalDateTime endTime = LocalDateTime.now();

        /*
         * Obtener umbral fijo.
         */
        Integer threshold
                = application.getUmbralRespuestaMs();

        /*
         * Calcular umbral dinámico
         * utilizando mediciones históricas.
         */
        double dynamicThreshold
                = executionResultService.calculateDynamicThreshold(
                        application.getId()
                );

        /*
         * Si no existe baseline válido,
         * utilizar el umbral fijo.
         */
        if (!Double.isFinite(dynamicThreshold)
                || dynamicThreshold <= 0) {

            dynamicThreshold = threshold;
        }

        /*
         * Adaptar resultado HTTP
         * al formato del procesador.
         */
        ResultDTO resultDTO = new ResultDTO();

        resultDTO.setStatus(result.getStatus());
        resultDTO.setResponseTimeMs(result.getResponseTimeMs());

        IisHealthCheckDTO monitoringDTO
                = new IisHealthCheckDTO();

        monitoringDTO.setResults(List.of(resultDTO));

        /*
         * Aplicar regla de negocio centralizada.
         *
         * ERROR > WARNING > DEGRADED > OK
         */
        ExecutionStatus executionStatus
                = processor.calculateFinalStatus(
                        monitoringDTO,
                        threshold,
                        dynamicThreshold
                );

        /*
         * Preparar la ejecución.
         */
        Execution execution
                = Execution.builder()
                        .executionId(UUID.randomUUID().toString())
                        .component(application.getTipo())
                        .application(application)
                        .startTime(startTime)
                        .endTime(endTime)
                        .durationMs(result.getResponseTimeMs())
                        .status(executionStatus)
                        .total(1)
                        .okCount(
                                "OK".equalsIgnoreCase(result.getStatus())
                                ? 1
                                : 0
                        )
                        .failCount(
                                "FAIL".equalsIgnoreCase(result.getStatus())
                                ? 1
                                : 0
                        )
                        .build();

        /*
         * Guardar Execution y ExecutionResult
         * dentro de una transacción individual.
         */
        TransactionTemplate transactionTemplate
                = new TransactionTemplate(transactionManager);

        transactionTemplate.execute(status -> {

            Execution savedExecution
                    = executionService.save(execution);

            /*
             * Conservar resultado técnico original.
             */
            ExecutionResult executionResult
                    = ExecutionResult.builder()
                            .externalId(application.getExternalId())
                            .applicationName(application.getNombre())
                            .status(result.getStatus())
                            .httpStatus(result.getHttpStatus())
                            .responseTimeMs(result.getResponseTimeMs())
                            .error(result.getError())
                            .execution(savedExecution)
                            .application(application)
                            .build();

            executionResultService.save(executionResult);

            return null;
        });

        logger.info(
                "Monitoreo automático: aplicación={}, estado={}, tiempo={} ms",
                application.getNombre(),
                executionStatus,
                result.getResponseTimeMs()
        );
    }
}
