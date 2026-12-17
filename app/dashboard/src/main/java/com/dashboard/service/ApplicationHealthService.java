package com.dashboard.service;

import com.dashboard.dto.ApplicationHealthDTO;
import com.dashboard.model.Application;
import com.dashboard.model.Execution;
import com.dashboard.model.ExecutionResult;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplicationHealthService {

    private final ApplicationService applicationService;
    private final ExecutionResultService executionResultService;

    public ApplicationHealthDTO buildHealth(
            Long applicationId) {

        Application application
                = applicationService.findById(
                        applicationId);

        List<ExecutionResult> results
                = executionResultService
                        .findByApplicationId(
                                applicationId);

        /*
         * Aplicación sin historial.
         */
        if (results.isEmpty()) {

            return ApplicationHealthDTO.builder()
                    .applicationId(
                            application.getId())
                    .externalId(
                            application.getExternalId())
                    .applicationName(
                            application.getNombre())
                    .criticality(
                            application.getCriticality())
                    .currentStatus(
                            "UNKNOWN")
                    .healthScore(
                            0)
                    .totalExecutions(
                            0)
                    .build();
        }

        /*
         * Recuperar el último resultado.
         */
        ExecutionResult lastResult
                = results.get(0);

        /*
         * Obtener el estado de negocio
         * desde la ejecución asociada.
         *
         * Estados posibles:
         * OK, WARNING, DEGRADED, ERROR.
         */
        String currentStatus = "UNKNOWN";

        Execution lastExecution
                = lastResult.getExecution();

        if (lastExecution != null
                && lastExecution.getStatus() != null) {

            currentStatus
                    = lastExecution.getStatus().name();
        }

        /*
         * Calcular métricas históricas.
         */
        double average
                = executionResultService
                        .calculateAverageResponseTime(
                                applicationId);

        double standardDeviation
                = executionResultService
                        .calculateStandardDeviation(
                                applicationId);

        int minimum
                = executionResultService
                        .calculateMinResponseTime(
                                applicationId);

        int maximum
                = executionResultService
                        .calculateMaxResponseTime(
                                applicationId);

        double dynamicThreshold
                = executionResultService
                        .calculateDynamicThreshold(
                                applicationId);

        /*
         * Calcular Health Score.
         *
         * Se conserva el algoritmo existente.
         */
        int healthScore = 100;

        if ("FAIL".equalsIgnoreCase(
                lastResult.getStatus())) {

            healthScore -= 50;
        }

        if (lastResult.getResponseTimeMs()
                > dynamicThreshold) {

            healthScore -= 20;
        }

        if (lastResult.getResponseTimeMs()
                > application.getUmbralRespuestaMs()) {

            healthScore -= 30;
        }

        /*
         * Evitar puntajes negativos.
         */
        if (healthScore < 0) {
            healthScore = 0;
        }

        /*
         * Construir DTO para el dashboard.
         */
        return ApplicationHealthDTO.builder()
                .applicationId(
                        application.getId())
                .externalId(
                        application.getExternalId())
                .applicationName(
                        application.getNombre())
                .criticality(
                        application.getCriticality())
                .currentStatus(
                        currentStatus)
                .lastResponseTime(
                        lastResult.getResponseTimeMs())
                .averageResponseTime(
                        average)
                .standardDeviation(
                        standardDeviation)
                .minResponseTime(
                        minimum)
                .maxResponseTime(
                        maximum)
                .dynamicThreshold(
                        dynamicThreshold)
                .totalExecutions(
                        results.size())
                .healthScore(
                        healthScore)
                .build();
    }
}
