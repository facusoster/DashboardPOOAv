package com.dashboard.controller.api;

import com.dashboard.service.DashboardNotificationService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardSseController {

    private final DashboardNotificationService notificationService;

    /*
     * Endpoint SSE.
     *
     * Permite que los navegadores se suscriban
     * a las notificaciones del dashboard.
     *
     * La conexión permanece abierta para
     * recibir eventos enviados por el servidor.
     */
    @GetMapping(
            value = "/events",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public SseEmitter subscribe() {

        return notificationService.subscribe();
    }
}
