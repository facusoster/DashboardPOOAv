package com.dashboard.bridge;

import com.dashboard.dto.IisHealthCheckDTO;
import com.dashboard.dto.ResultDTO;
import com.dashboard.model.ExecutionStatus;

import org.springframework.stereotype.Component;

@Component
public class DefaultHealthCheckProcessor
        implements HealthCheckProcessor {

    @Override
    public ExecutionStatus calculateFinalStatus(
            IisHealthCheckDTO dto,
            Integer threshold,
            Double dynamicThreshold) {

        /*
         * Validación de parámetros.
         *
         * No se permite evaluar una ejecución
         * sin resultados o con umbrales inválidos.
         */
        if (dto == null
                || dto.getResults() == null
                || dto.getResults().isEmpty()) {

            throw new IllegalArgumentException(
                    "La ejecución debe contener resultados");
        }

        if (threshold == null || threshold <= 0) {

            throw new IllegalArgumentException(
                    "El umbral fijo debe ser mayor a cero");
        }

        if (dynamicThreshold == null
                || !Double.isFinite(dynamicThreshold)
                || dynamicThreshold <= 0) {

            throw new IllegalArgumentException(
                    "El umbral dinámico debe ser válido y mayor a cero");
        }

        /*
         * Evaluación de resultados.
         *
         * Prioridad:
         * ERROR > WARNING > DEGRADED > OK
         */
        boolean warningDetected = false;
        boolean degradedDetected = false;

        for (ResultDTO result : dto.getResults()) {

            if (result == null
                    || result.getStatus() == null
                    || result.getResponseTimeMs() == null
                    || result.getResponseTimeMs() < 0) {

                throw new IllegalArgumentException(
                        "El resultado del monitoreo contiene datos inválidos");
            }

            String status = result.getStatus();

            /*
             * ERROR tiene prioridad máxima.
             */
            if ("FAIL".equalsIgnoreCase(status)) {

                return ExecutionStatus.ERROR;
            }

            /*
             * Solamente se aceptan estados
             * de monitoreo conocidos.
             */
            if (!"OK".equalsIgnoreCase(status)) {

                throw new IllegalArgumentException(
                        "Estado de monitoreo desconocido: " + status);
            }

            int responseTime = result.getResponseTimeMs();

            /*
             * WARNING:
             * Supera el umbral fijo.
             */
            if (responseTime > threshold) {

                warningDetected = true;
            }

            /*
             * DEGRADED:
             * Supera el umbral dinámico.
             */
            if (responseTime > dynamicThreshold) {

                degradedDetected = true;
            }
        }

        /*
         * Determinar estado final respetando
         * la prioridad de negocio.
         */
        if (warningDetected) {

            return ExecutionStatus.WARNING;
        }

        if (degradedDetected) {

            return ExecutionStatus.DEGRADED;
        }

        return ExecutionStatus.OK;
    }
}
