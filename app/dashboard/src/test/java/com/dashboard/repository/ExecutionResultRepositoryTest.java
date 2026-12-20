package com.dashboard.repository;

import com.dashboard.model.Application;
import com.dashboard.model.Execution;
import com.dashboard.model.ExecutionResult;
import com.dashboard.model.ExecutionStatus;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ExecutionResultRepositoryTest {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private ExecutionRepository executionRepository;

    @Autowired
    private ExecutionResultRepository resultRepository;

    @Test
    void debeObtenerUltimoResultadoPorFechaYNoPorId() {

        Application application = applicationRepository.save(
                Application.builder()
                        .externalId(UUID.randomUUID().toString())
                        .nombre("Aplicacion Test")
                        .url("http://localhost/test")
                        .tipo("WEB")
                        .criticality("LOW")
                        .umbralRespuestaMs(1000)
                        .activo(true)
                        .build()
        );

        LocalDateTime base
                = LocalDateTime.of(2026, 12, 19, 10, 0);

        // Primera ejecución insertada, pero más reciente.
        Execution executionA = executionRepository.save(
                crearExecution(
                        application,
                        base,
                        base.plusMinutes(10)
                )
        );

        ExecutionResult resultA = resultRepository.save(
                crearResult(
                        application,
                        executionA,
                        150
                )
        );

        // Segunda ejecución insertada, pero más antigua.
        Execution executionB = executionRepository.save(
                crearExecution(
                        application,
                        base.minusMinutes(10),
                        base
                )
        );

        ExecutionResult resultB = resultRepository.save(
                crearResult(
                        application,
                        executionB,
                        300
                )
        );

        resultRepository.flush();

        // Confirmar que el ID más alto es el más antiguo.
        assertTrue(resultB.getId() > resultA.getId());

        // Consultar el último resultado por fecha.
        ExecutionResult lastResult = resultRepository
                .findFirstByApplicationIdOrderByExecution_EndTimeDescIdDesc(
                        application.getId()
                );

        assertNotNull(lastResult);
        assertEquals(resultA.getId(), lastResult.getId());

        // Comprobar también el orden del historial.
        List<ExecutionResult> history = resultRepository
                .findByApplicationIdOrderByExecution_EndTimeDescIdDesc(
                        application.getId()
                );

        assertEquals(2, history.size());
        assertEquals(resultA.getId(), history.get(0).getId());
        assertEquals(resultB.getId(), history.get(1).getId());
    }

    private Execution crearExecution(
            Application application,
            LocalDateTime start,
            LocalDateTime end) {

        return Execution.builder()
                .executionId(UUID.randomUUID().toString())
                .component("WEB")
                .application(application)
                .startTime(start)
                .endTime(end)
                .durationMs(100)
                .status(ExecutionStatus.OK)
                .total(1)
                .okCount(1)
                .failCount(0)
                .build();
    }

    private ExecutionResult crearResult(
            Application application,
            Execution execution,
            int responseTime) {

        return ExecutionResult.builder()
                .externalId(application.getExternalId())
                .applicationName(application.getNombre())
                .status("OK")
                .httpStatus(200)
                .responseTimeMs(responseTime)
                .execution(execution)
                .application(application)
                .build();
    }
}
