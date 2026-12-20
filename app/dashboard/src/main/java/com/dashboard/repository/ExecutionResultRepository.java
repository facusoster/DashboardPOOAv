package com.dashboard.repository;

import com.dashboard.model.ExecutionResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExecutionResultRepository
        extends JpaRepository<ExecutionResult, Long> {

    // Historial cronológico: último finalizado primero.
    List<ExecutionResult>
            findByApplicationIdOrderByExecution_EndTimeDescIdDesc(
                    Long applicationId);

    List<ExecutionResult>
            findByApplicationId(
                    Long applicationId);

    // Historial paginado.
    Page<ExecutionResult>
            findByApplicationIdOrderByExecution_EndTimeDescIdDesc(
                    Long applicationId,
                    Pageable pageable);

    // Historial paginado filtrado por estado.
    Page<ExecutionResult>
            findByApplicationIdAndStatusOrderByExecution_EndTimeDescIdDesc(
                    Long applicationId,
                    String status,
                    Pageable pageable);

    // Último resultado por fecha de finalización.
    ExecutionResult
            findFirstByApplicationIdOrderByExecution_EndTimeDescIdDesc(
                    Long applicationId);

    // Últimos 50 resultados.
    List<ExecutionResult>
            findTop50ByApplicationIdOrderByExecution_EndTimeDescIdDesc(
                    Long applicationId);

    long countByApplicationId(
            Long applicationId);

    // Rendimiento.
    List<ExecutionResult>
            findTop5ByOrderByResponseTimeMsAsc();

    List<ExecutionResult>
            findTop5ByOrderByResponseTimeMsDesc();

    // Confiabilidad.
    List<ExecutionResult>
            findTop5ByStatusOrderByResponseTimeMsAsc(
                    String status);
}
