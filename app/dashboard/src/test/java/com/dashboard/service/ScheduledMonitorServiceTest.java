package com.dashboard.service;

import com.dashboard.bridge.HealthCheckProcessor;
import com.dashboard.dto.HealthCheckResultDTO;
import com.dashboard.dto.IisHealthCheckDTO;
import com.dashboard.model.Application;
import com.dashboard.model.Execution;
import com.dashboard.model.ExecutionResult;
import com.dashboard.model.ExecutionStatus;
import com.dashboard.repository.ApplicationRepository;
import com.dashboard.repository.ExecutionResultRepository;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.PayloadApplicationEvent;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@RecordApplicationEvents
@Transactional
class ScheduledMonitorServiceTest {

    @Autowired
    private ScheduledMonitorService scheduledMonitorService;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private ExecutionResultRepository executionResultRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private ApplicationEvents applicationEvents;

    @MockitoBean
    private ApplicationService applicationService;

    @MockitoBean
    private HealthCheckEngineService healthCheckEngineService;

    @MockitoBean
    private HealthCheckProcessor processor;

    private Application application;

    @BeforeEach
    void setUp() {

        application = crearAplicacion(
                "Aplicacion Test Scheduler",
                "http://localhost:8091/health",
                true
        );
    }

    @Test
    void debeEjecutarMonitoreoAutomaticoYPersistirResultados() {

        when(applicationService.findActiveApplications())
                .thenReturn(List.of(application));

        when(healthCheckEngineService.execute(
                eq(application.getUrl()),
                eq(5)
        )).thenReturn(
                crearResultadoHttp("OK", 200, 150, null)
        );

        when(processor.calculateFinalStatus(
                any(IisHealthCheckDTO.class),
                eq(1000),
                anyDouble()
        )).thenReturn(ExecutionStatus.OK);

        scheduledMonitorService.monitorApplications();

        entityManager.flush();
        entityManager.clear();

        List<ExecutionResult> results
                = executionResultRepository.findByApplicationId(
                        application.getId()
                );

        assertEquals(1, results.size());

        ExecutionResult savedResult = results.get(0);
        Execution savedExecution = savedResult.getExecution();

        assertNotNull(savedExecution);
        assertNotNull(savedExecution.getId());

        assertEquals(
                application.getTipo(),
                savedExecution.getComponent()
        );

        assertEquals(
                ExecutionStatus.OK,
                savedExecution.getStatus()
        );

        assertEquals(1, savedExecution.getTotal());
        assertEquals(1, savedExecution.getOkCount());
        assertEquals(0, savedExecution.getFailCount());

        assertEquals("OK", savedResult.getStatus());
        assertEquals(200, savedResult.getHttpStatus());
        assertEquals(150, savedResult.getResponseTimeMs());

        assertEquals(
                application.getId(),
                savedResult.getApplication().getId()
        );

        assertEquals(
                savedExecution.getId(),
                savedResult.getExecution().getId()
        );

        assertNotNull(savedExecution.getStartTime());
        assertNotNull(savedExecution.getEndTime());

        assertFalse(
                savedExecution.getEndTime()
                        .isBefore(savedExecution.getStartTime())
        );

        verify(healthCheckEngineService, times(1))
                .execute(application.getUrl(), 5);

        verify(processor, times(1))
                .calculateFinalStatus(
                        any(IisHealthCheckDTO.class),
                        eq(1000),
                        anyDouble()
                );

        assertEquals(1, contarEventosDeCiclo());
    }

    @Test
    void debeContinuarCuandoUnaAplicacionFalla() {

        Application secondApplication = crearAplicacion(
                "Segunda Aplicacion",
                "http://localhost:8092/health",
                true
        );

        when(applicationService.findActiveApplications())
                .thenReturn(
                        List.of(application, secondApplication)
                );

        // Primera aplicación: excepción simulada.
        when(healthCheckEngineService.execute(
                eq(application.getUrl()),
                eq(5)
        )).thenThrow(
                new RuntimeException("Fallo simulado")
        );

        // Segunda aplicación: respuesta correcta.
        when(healthCheckEngineService.execute(
                eq(secondApplication.getUrl()),
                eq(5)
        )).thenReturn(
                crearResultadoHttp("OK", 200, 180, null)
        );

        when(processor.calculateFinalStatus(
                any(IisHealthCheckDTO.class),
                eq(1000),
                anyDouble()
        )).thenReturn(ExecutionStatus.OK);

        assertDoesNotThrow(
                () -> scheduledMonitorService.monitorApplications()
        );

        entityManager.flush();
        entityManager.clear();

        List<ExecutionResult> firstResults
                = executionResultRepository.findByApplicationId(
                        application.getId()
                );

        List<ExecutionResult> secondResults
                = executionResultRepository.findByApplicationId(
                        secondApplication.getId()
                );

        assertEquals(0, firstResults.size());
        assertEquals(1, secondResults.size());

        assertEquals(
                "OK",
                secondResults.get(0).getStatus()
        );

        assertEquals(
                ExecutionStatus.OK,
                secondResults.get(0)
                        .getExecution()
                        .getStatus()
        );

        verify(healthCheckEngineService, times(1))
                .execute(application.getUrl(), 5);

        verify(healthCheckEngineService, times(1))
                .execute(secondApplication.getUrl(), 5);

        assertEquals(1, contarEventosDeCiclo());
    }

    @Test
    void debePublicarUnSoloEventoPorCiclo() {

        when(applicationService.findActiveApplications())
                .thenReturn(List.of());

        scheduledMonitorService.monitorApplications();

        // El ciclo vacío también debe notificar su finalización.
        assertEquals(1, contarEventosDeCiclo());

        verifyNoInteractions(healthCheckEngineService);
        verifyNoInteractions(processor);
    }

    /**
     * Contar eventos reales de finalización publicados durante la prueba.
     */
    private long contarEventosDeCiclo() {

        return applicationEvents
                .stream()
                .filter(event
                        -> event instanceof PayloadApplicationEvent<?> payload
                        && ScheduledMonitorService.CYCLE_COMPLETED_EVENT
                                .equals(payload.getPayload())
                )
                .count();
    }

    private Application crearAplicacion(
            String nombre,
            String url,
            boolean activa) {

        Application newApplication
                = Application.builder()
                        .externalId(UUID.randomUUID().toString())
                        .nombre(nombre)
                        .url(url)
                        .descripcion("Aplicacion de prueba automatica")
                        .tipo("WEB")
                        .criticality("LOW")
                        .umbralRespuestaMs(1000)
                        .activo(activa)
                        .build();

        return applicationRepository.saveAndFlush(
                newApplication
        );
    }

    private HealthCheckResultDTO crearResultadoHttp(
            String status,
            Integer httpStatus,
            Integer responseTimeMs,
            String error) {

        HealthCheckResultDTO result
                = new HealthCheckResultDTO();

        result.setStatus(status);
        result.setHttpStatus(httpStatus);
        result.setResponseTimeMs(responseTimeMs);
        result.setError(error);

        return result;
    }
}
