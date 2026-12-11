package com.dashboard.service;

import com.dashboard.dto.HealthCheckResultDTO;
import com.dashboard.model.Application;
import com.dashboard.model.Execution;
import com.dashboard.model.ExecutionResult;
import com.dashboard.model.ExecutionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ManualMonitoringService {

    private final ApplicationService applicationService;
    private final HealthCheckEngineService healthCheckEngineService;
    private final ExecutionService executionService;
    private final ExecutionResultService executionResultService;

    public HealthCheckResultDTO execute(Long applicationId) {

        Application application =
                applicationService.findById(applicationId);

        LocalDateTime startTime = LocalDateTime.now();

        HealthCheckResultDTO result =
                healthCheckEngineService.execute(
                        application.getUrl(),
                        10
                );

        LocalDateTime endTime = LocalDateTime.now();

        ExecutionStatus executionStatus =
                "OK".equalsIgnoreCase(result.getStatus())
                        ? ExecutionStatus.OK
                        : ExecutionStatus.ERROR;

        Execution execution =
                Execution.builder()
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

        ExecutionResult executionResult =
                ExecutionResult.builder()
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