package com.dashboard.repository;

import com.dashboard.model.Execution;
import com.dashboard.model.ExecutionStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExecutionRepository
        extends JpaRepository<Execution, Long> {

    long countByStatus(
            ExecutionStatus status);

    /**
     * Historial paginado por estado.
     *
     * Más reciente primero.
     */
    Page<Execution> findByStatusOrderByIdDesc(
            ExecutionStatus status,
            Pageable pageable);

    /**
     * Historial completo.
     *
     * Más reciente primero.
     */
    Page<Execution> findAllByOrderByIdDesc(
            Pageable pageable);
}
