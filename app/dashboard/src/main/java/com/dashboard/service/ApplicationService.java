package com.dashboard.service;

import com.dashboard.model.Application;
import com.dashboard.repository.ApplicationRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository repository;

    public List<Application> findAll() {
        return repository.findAll();
    }

    public Page<Application> findAll(
            Pageable pageable) {

        return repository.findAll(pageable);
    }

    public Page<Application> findFiltered(
            String search,
            Boolean activo,
            Pageable pageable) {

        boolean hasSearch
                = search != null
                && !search.isBlank();

        boolean hasActivo
                = activo != null;

        if (hasSearch && hasActivo) {

            return repository
                    .findByNombreContainingIgnoreCaseAndActivo(
                            search,
                            activo,
                            pageable);
        }

        if (hasSearch) {

            return repository
                    .findByNombreContainingIgnoreCase(
                            search,
                            pageable);
        }

        if (hasActivo) {

            return repository
                    .findByActivo(
                            activo,
                            pageable);
        }

        return repository.findAll(pageable);
    }

    public Application save(
            Application application) {

        /*
         * CREAR APLICACION
         *
         * Si la aplicación es nueva y no tiene
         * externalId, generar automáticamente
         * un identificador UUID.
         *
         * Si proviene de una importación JSON,
         * conservar el identificador recibido.
         */
        if (application.getId() == null) {

            if (application.getExternalId() == null
                    || application.getExternalId().isBlank()) {

                application.setExternalId(
                        UUID.randomUUID().toString());
            }

            return repository.save(application);
        }

        /*
         * EDITAR APLICACION
         *
         * Recuperar la entidad existente para
         * conservar su identificador externo
         * y sus relaciones con otras entidades.
         */
        Application existingApplication
                = repository.findById(application.getId())
                        .orElseThrow(()
                                -> new RuntimeException(
                                        "No se encontró la aplicación con ID: "
                                        + application.getId()));

        /*
         * Actualizar únicamente los campos
         * administrables desde el formulario.
         */
        existingApplication.setNombre(
                application.getNombre());

        existingApplication.setUrl(
                application.getUrl());

        existingApplication.setDescripcion(
                application.getDescripcion());

        existingApplication.setTipo(
                application.getTipo());

        existingApplication.setCriticality(
                application.getCriticality());

        existingApplication.setUmbralRespuestaMs(
                application.getUmbralRespuestaMs());

        existingApplication.setActivo(
                application.getActivo());

        /*
         * No modificar externalId.
         *
         * Tampoco modificar las relaciones
         * con Execution y ExecutionResult.
         */
        return repository.save(existingApplication);
    }

    public Application findById(
            Long id) {

        return repository.findById(id)
                .orElseThrow(()
                        -> new RuntimeException(
                                "No se encontró la aplicación con ID: " + id));
    }

    public Application findByExternalId(
            String externalId) {

        return repository.findByExternalId(externalId)
                .orElse(null);
    }

    public void deactivate(
            Long id) {

        Application application = findById(id);

        application.setActivo(false);

        repository.save(application);
    }

    public long count() {
        return repository.count();
    }

    public List<Application> findActiveApplications() {
        return repository.findByActivoTrue();
    }
}
