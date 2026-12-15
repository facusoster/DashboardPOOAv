package com.dashboard.service;

import com.dashboard.dto.HealthCheckResultDTO;
import com.dashboard.model.Application;
import com.dashboard.model.Execution;
import com.dashboard.model.ExecutionResult;
import com.dashboard.model.ExecutionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ScheduledMonitorService {

    private static final int DEFAULT_TIMEOUT_SECONDS = 5;

    private final ApplicationService applicationService;
    private final HealthCheckEngineService healthCheckEngineService;
    private final ExecutionService executionService;
    private final ExecutionResultService executionResultService;

    @Scheduled(fixedRate = 300000)
    public void monitorApplications() {

        List<Application> applications
                = applicationService.findActiveApplications();

        for (Application application : applications) {

            LocalDateTime startTime
                    = LocalDateTime.now();

            HealthCheckResultDTO result
                    = healthCheckEngineService.execute(
                            application.getUrl(),
                            DEFAULT_TIMEOUT_SECONDS);

            LocalDateTime endTime
                    = LocalDateTime.now();

            ExecutionStatus executionStatus;

            if ("OK".equalsIgnoreCase(
                    result.getStatus())) {

                executionStatus
                        = ExecutionStatus.OK;

            } else {

                executionStatus
                        = ExecutionStatus.ERROR;
            }

            Execution execution
                    = Execution.builder()
                            .executionId(
                                    UUID.randomUUID()
                                            .toString())
                            .component(
                                    application.getTipo())
                            .application(
                                    application)
                            .startTime(
                                    startTime)
                            .endTime(
                                    endTime)
                            .durationMs(
                                    result.getResponseTimeMs())
                            .status(
                                    executionStatus)
                            .total(1)
                            .okCount(
                                    executionStatus
                                    == ExecutionStatus.OK ? 1 : 0)
                            .failCount(
                                    executionStatus
                                    == ExecutionStatus.ERROR ? 1 : 0)
                            .build();

            execution
                    = executionService.save(
                            execution);

            ExecutionResult executionResult
                    = ExecutionResult.builder()
                            .externalId(
                                    application.getExternalId())
                            .applicationName(
                                    application.getNombre())
                            .status(
                                    result.getStatus())
                            .httpStatus(
                                    result.getHttpStatus())
                            .responseTimeMs(
                                    result.getResponseTimeMs())
                            .error(
                                    result.getError())
                            .execution(
                                    execution)
                            .application(
                                    application)
                            .build();

            executionResultService.save(
                    executionResult);
        }
    }
}
