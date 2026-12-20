package com.dashboard.service;

import com.dashboard.bridge.HealthCheckProcessor;
import com.dashboard.dto.HealthCheckResultDTO;
import com.dashboard.dto.IisHealthCheckDTO;
import com.dashboard.model.Application;
import com.dashboard.model.Execution;
import com.dashboard.model.ExecutionResult;
import com.dashboard.model.ExecutionStatus;
import com.dashboard.repository.ApplicationRepository;
import com.dashboard.repository.ExecutionRepository;
import com.dashboard.repository.ExecutionResultRepository;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ManualMonitoringServiceTest {

    @Autowired
    private ManualMonitoringService manualMonitoringService;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private ExecutionRepository executionRepository;

    @Autowired
    private ExecutionResultRepository executionResultRepository;

    @Autowired
    private EntityManager entityManager;

    @MockitoBean
    private HealthCheckEngineService healthCheckEngineService;

    @MockitoBean
    private HealthCheckProcessor processor;

    private Application application;

    @BeforeEach
    void setUp() {

        application = Application.builder()
                .externalId(UUID.randomUUID().toString())
                .nombre("Aplicacion Test Manual")
                .url("http://localhost:8089/health")
                .descripcion("Aplicacion de prueba")
                .tipo("WEB")
                .criticality("LOW")
                .umbralRespuestaMs(1000)
                .activo(true)
                .build();

        application = applicationRepository.saveAndFlush(
                application
        );
    }

    @Test
    void debeGuardarEjecucionManualExitosa() {

        HealthCheckResultDTO httpResult
                = crearResultadoHttp(
                        "OK",
                        200,
                        150,
                        null
                );

        when(healthCheckEngineService.execute(
                eq(application.getUrl()),
                eq(10)
        )).thenReturn(httpResult);

        when(processor.calculateFinalStatus(
                any(IisHealthCheckDTO.class),
                eq(1000),
                anyDouble()
        )).thenReturn(ExecutionStatus.OK);

        HealthCheckResultDTO returnedResult
                = manualMonitoringService.execute(
                        application.getId()
                );

        entityManager.flush();
        entityManager.clear();

        assertNotNull(returnedResult);
        assertEquals("OK", returnedResult.getStatus());
        assertEquals(200, returnedResult.getHttpStatus());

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
                "MANUAL",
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
                application.getId(),
                savedExecution.getApplication().getId()
        );

        assertNotNull(savedExecution.getStartTime());
        assertNotNull(savedExecution.getEndTime());

        assertFalse(
                savedExecution.getEndTime()
                        .isBefore(savedExecution.getStartTime())
        );

        verify(healthCheckEngineService, times(1))
                .execute(application.getUrl(), 10);

        verify(processor, times(1))
                .calculateFinalStatus(
                        any(IisHealthCheckDTO.class),
                        eq(1000),
                        anyDouble()
                );
    }

    @Test
    void debeGuardarEjecucionManualFallida() {

        HealthCheckResultDTO httpResult
                = crearResultadoHttp(
                        "FAIL",
                        503,
                        250,
                        "HTTP status code 503"
                );

        when(healthCheckEngineService.execute(
                eq(application.getUrl()),
                eq(10)
        )).thenReturn(httpResult);

        when(processor.calculateFinalStatus(
                any(IisHealthCheckDTO.class),
                eq(1000),
                anyDouble()
        )).thenReturn(ExecutionStatus.ERROR);

        manualMonitoringService.execute(
                application.getId()
        );

        entityManager.flush();
        entityManager.clear();

        List<ExecutionResult> results
                = executionResultRepository.findByApplicationId(
                        application.getId()
                );

        assertEquals(1, results.size());

        ExecutionResult savedResult = results.get(0);
        Execution savedExecution = savedResult.getExecution();

        assertEquals(
                ExecutionStatus.ERROR,
                savedExecution.getStatus()
        );

        assertEquals(0, savedExecution.getOkCount());
        assertEquals(1, savedExecution.getFailCount());

        assertEquals("FAIL", savedResult.getStatus());
        assertEquals(503, savedResult.getHttpStatus());

        assertEquals(
                "HTTP status code 503",
                savedResult.getError()
        );

        assertEquals(
                savedExecution.getId(),
                savedResult.getExecution().getId()
        );
    }

    @Test
    void debeUtilizarUmbralFijoSinHistorial() {

        HealthCheckResultDTO httpResult
                = crearResultadoHttp(
                        "OK",
                        200,
                        200,
                        null
                );

        when(healthCheckEngineService.execute(
                eq(application.getUrl()),
                eq(10)
        )).thenReturn(httpResult);

        when(processor.calculateFinalStatus(
                any(IisHealthCheckDTO.class),
                eq(1000),
                eq(1000.0)
        )).thenReturn(ExecutionStatus.OK);

        manualMonitoringService.execute(
                application.getId()
        );

        verify(processor, times(1))
                .calculateFinalStatus(
                        any(IisHealthCheckDTO.class),
                        eq(1000),
                        eq(1000.0)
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
