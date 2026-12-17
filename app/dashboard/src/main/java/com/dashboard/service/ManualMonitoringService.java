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

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ManualMonitoringService {

    private static final int DEFAULT_TIMEOUT_SECONDS = 10;

    private final ApplicationService applicationService;
    private final HealthCheckEngineService healthCheckEngineService;
    private final ExecutionService executionService;
    private final ExecutionResultService executionResultService;
    private final HealthCheckProcessor processor;

    @Transactional
    public HealthCheckResultDTO execute(Long applicationId) {

        /*
         * Recuperar la aplicación.
         */
        Application application
                = applicationService.findById(applicationId);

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
         * Recuperar el umbral fijo
         * configurado por el administrador.
         */
        Integer threshold
                = application.getUmbralRespuestaMs();

        /*
         * Calcular el umbral dinámico
         * utilizando el histórico de la aplicación.
         */
        double dynamicThreshold
                = executionResultService.calculateDynamicThreshold(
                        applicationId
                );

        /*
         * Si todavía no existe un baseline
         * válido, utilizar el umbral fijo.
         */
        if (!Double.isFinite(dynamicThreshold)
                || dynamicThreshold <= 0) {

            dynamicThreshold = threshold;
        }

        /*
         * Adaptar el resultado HTTP al DTO
         * utilizado por HealthCheckProcessor.
         */
        ResultDTO resultDTO = new ResultDTO();

        resultDTO.setStatus(result.getStatus());
        resultDTO.setResponseTimeMs(result.getResponseTimeMs());

        IisHealthCheckDTO monitoringDTO
                = new IisHealthCheckDTO();

        monitoringDTO.setResults(List.of(resultDTO));

        /*
         * Aplicar la regla de negocio.
         *
         * Prioridad:
         * ERROR > WARNING > DEGRADED > OK
         */
        ExecutionStatus executionStatus
                = processor.calculateFinalStatus(
                        monitoringDTO,
                        threshold,
                        dynamicThreshold
                );

        /*
         * Persistir la ejecución
         * con el estado de negocio calculado.
         */
        Execution execution
                = Execution.builder()
                        .executionId(UUID.randomUUID().toString())
                        .component("MANUAL")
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

        execution = executionService.save(execution);

        /*
         * Persistir el resultado técnico.
         *
         * Execution.status:
         * OK / WARNING / DEGRADED / ERROR
         *
         * ExecutionResult.status:
         * OK / FAIL
         */
        ExecutionResult executionResult
                = ExecutionResult.builder()
                        .externalId(application.getExternalId())
                        .applicationName(application.getNombre())
                        .status(result.getStatus())
                        .httpStatus(result.getHttpStatus())
                        .responseTimeMs(result.getResponseTimeMs())
                        .error(result.getError())
                        .execution(execution)
                        .application(application)
                        .build();
                        
        executionResultService.save(executionResult);

        return result;
    }
}
