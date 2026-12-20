package com.dashboard.service;

import com.dashboard.model.ExecutionResult;
import com.dashboard.repository.ExecutionResultRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExecutionResultService {

    private final ExecutionResultRepository repository;

    public ExecutionResult save(
            ExecutionResult executionResult) {

        return repository.save(executionResult);
    }

    /**
     * Historial de resultados de una aplicación. Ordenado por fecha de
     * finalización descendente y por ID descendente en caso de empate.
     */
    public List<ExecutionResult> findByApplicationId(
            Long applicationId) {

        return repository
                .findByApplicationIdOrderByExecution_EndTimeDescIdDesc(
                        applicationId);
    }

    /**
     * Historial paginado con filtro opcional de estado.
     */
    public Page<ExecutionResult> findByApplicationId(
            Long applicationId,
            String status,
            Pageable pageable) {

        if (status == null || status.isBlank()) {

            return repository
                    .findByApplicationIdOrderByExecution_EndTimeDescIdDesc(
                            applicationId,
                            pageable);
        }

        return repository
                .findByApplicationIdAndStatusOrderByExecution_EndTimeDescIdDesc(
                        applicationId,
                        status,
                        pageable);
    }

    /**
     * Recuperar los tiempos de respuesta históricos.
     */
    public List<Integer> getResponseTimes(
            Long applicationId) {

        return repository
                .findByApplicationId(applicationId)
                .stream()
                .map(ExecutionResult::getResponseTimeMs)
                .toList();
    }

    public double calculateAverageResponseTime(
            Long applicationId) {

        List<Integer> responseTimes
                = getResponseTimes(applicationId);

        if (responseTimes.isEmpty()) {
            return 0;
        }

        return responseTimes
                .stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0);
    }

    /**
     * Desvio estandar poblacional.
     */
    public double calculateStandardDeviation(
            Long applicationId) {

        List<Integer> responseTimes
                = getResponseTimes(applicationId);

        if (responseTimes.size() <= 1) {
            return 0;
        }

        double average
                = calculateAverageResponseTime(
                        applicationId);

        double variance
                = responseTimes
                        .stream()
                        .mapToDouble(value
                                -> Math.pow(
                                        value - average,
                                        2))
                        .average()
                        .orElse(0);

        return Math.sqrt(variance);
    }

    public int calculateMinResponseTime(
            Long applicationId) {

        List<Integer> responseTimes
                = getResponseTimes(applicationId);

        if (responseTimes.isEmpty()) {
            return 0;
        }

        return responseTimes
                .stream()
                .mapToInt(Integer::intValue)
                .min()
                .orElse(0);
    }

    public int calculateMaxResponseTime(
            Long applicationId) {

        List<Integer> responseTimes
                = getResponseTimes(applicationId);

        if (responseTimes.isEmpty()) {
            return 0;
        }

        return responseTimes
                .stream()
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0);
    }

    /**
     * Baseline adaptativo.
     *
     * Umbral dinamico = promedio + 2 * desvio estandar.
     */
    public double calculateDynamicThreshold(
            Long applicationId) {

        double average
                = calculateAverageResponseTime(
                        applicationId);

        double standardDeviation
                = calculateStandardDeviation(
                        applicationId);

        return average
                + (standardDeviation * 2);
    }

    /**
     * Ultimo resultado conocido de una aplicacion. Se utiliza la fecha de
     * finalizacion de Execution.
     *
     * No es necesario recuperar todo el historial.
     */
    public ExecutionResult getLastResult(
            Long applicationId) {

        return repository
                .findFirstByApplicationIdOrderByExecution_EndTimeDescIdDesc(
                        applicationId);
    }

    /**
     * Cantidad de resultados historicos.
     */
    public int countResults(
            Long applicationId) {

        return findByApplicationId(
                applicationId).size();
    }

    /* ======================================
       - Dashboard Analitico -
       ====================================== */
    public List<ExecutionResult>
            getTop5BestPerformance() {

        return repository
                .findTop5ByOrderByResponseTimeMsAsc();
    }

    public List<ExecutionResult>
            getTop5WorstPerformance() {

        return repository
                .findTop5ByOrderByResponseTimeMsDesc();
    }

    public List<ExecutionResult>
            getTop5Ok() {

        return repository
                .findTop5ByStatusOrderByResponseTimeMsAsc(
                        "OK");
    }

    public List<ExecutionResult>
            getTop5Warning() {

        return repository
                .findTop5ByStatusOrderByResponseTimeMsAsc(
                        "WARNING");
    }

    public List<ExecutionResult>
            getTop5Error() {

        return repository
                .findTop5ByStatusOrderByResponseTimeMsAsc(
                        "ERROR");
    }

    public List<ExecutionResult>
            getTop5Degraded() {

        return repository
                .findTop5ByStatusOrderByResponseTimeMsAsc(
                        "DEGRADED");
    }
}
