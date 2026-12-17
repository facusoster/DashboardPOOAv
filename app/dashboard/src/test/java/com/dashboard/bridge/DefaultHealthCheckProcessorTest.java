package com.dashboard.bridge;

import com.dashboard.dto.IisHealthCheckDTO;
import com.dashboard.dto.ResultDTO;
import com.dashboard.model.ExecutionStatus;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DefaultHealthCheckProcessorTest {

    private final DefaultHealthCheckProcessor processor
            = new DefaultHealthCheckProcessor();

    /*
     * Método auxiliar para construir resultados
     * de monitoreo utilizados en las pruebas.
     */
    private ResultDTO createResult(
            String status,
            Integer responseTimeMs) {

        ResultDTO result = new ResultDTO();

        result.setStatus(status);
        result.setResponseTimeMs(responseTimeMs);

        return result;
    }

    /*
     * Método auxiliar para construir ejecuciones
     * con uno o varios resultados.
     */
    private IisHealthCheckDTO createExecution(
            ResultDTO... results) {

        IisHealthCheckDTO dto = new IisHealthCheckDTO();

        dto.setResults(List.of(results));

        return dto;
    }

    // ==========================================
    // PRUEBAS ORIGINALES
    // ==========================================
    @Test
    void debeRetornarOKCuandoElResultadoEsValido() {

        IisHealthCheckDTO dto = createExecution(
                createResult("OK", 500)
        );

        ExecutionStatus status
                = processor.calculateFinalStatus(
                        dto,
                        1000,
                        800.0
                );

        assertEquals(ExecutionStatus.OK, status);
    }

    @Test
    void debeRetornarERRORCuandoExisteUnFAIL() {

        IisHealthCheckDTO dto = createExecution(
                createResult("FAIL", 100)
        );

        ExecutionStatus status
                = processor.calculateFinalStatus(
                        dto,
                        1000,
                        800.0
                );

        assertEquals(ExecutionStatus.ERROR, status);
    }

    @Test
    void debeRetornarWARNINGCuandoSuperaElUmbral() {

        IisHealthCheckDTO dto = createExecution(
                createResult("OK", 1001)
        );

        ExecutionStatus status
                = processor.calculateFinalStatus(
                        dto,
                        1000,
                        800.0
                );

        assertEquals(ExecutionStatus.WARNING, status);
    }

    @Test
    void debeRetornarDEGRADEDCuandoSuperaElBaseline() {

        /*
         * Supera el umbral dinámico,
         * pero no el umbral fijo.
         */
        IisHealthCheckDTO dto = createExecution(
                createResult("OK", 900)
        );

        ExecutionStatus status
                = processor.calculateFinalStatus(
                        dto,
                        1000,
                        800.0
                );

        assertEquals(ExecutionStatus.DEGRADED, status);
    }

    // ==========================================
    // PRUEBAS DE PRIORIDAD
    // ==========================================
    @Test
    void debePriorizarERRORSobreWARNING() {

        /*
         * El primer resultado genera WARNING.
         * El segundo genera ERROR.
         *
         * El estado final debe ser ERROR.
         */
        IisHealthCheckDTO dto = createExecution(
                createResult("OK", 1200),
                createResult("FAIL", 100)
        );

        ExecutionStatus status
                = processor.calculateFinalStatus(
                        dto,
                        1000,
                        800.0
                );

        assertEquals(ExecutionStatus.ERROR, status);
    }

    @Test
    void debePriorizarWARNINGSobreDEGRADED() {

        /*
         * El primer resultado genera DEGRADED.
         * El segundo genera WARNING.
         *
         * El estado final debe ser WARNING.
         */
        IisHealthCheckDTO dto = createExecution(
                createResult("OK", 900),
                createResult("OK", 1200)
        );

        ExecutionStatus status
                = processor.calculateFinalStatus(
                        dto,
                        1000,
                        800.0
                );

        assertEquals(ExecutionStatus.WARNING, status);
    }

    // ==========================================
    // PRUEBAS DE VALORES LIMITE
    // ==========================================
    @Test
    void noDebeGenerarWARNINGConUmbralFijoExacto() {

        /*
         * El tiempo coincide con el umbral fijo
         * y está por debajo del dinámico.
         */
        IisHealthCheckDTO dto = createExecution(
                createResult("OK", 1000)
        );

        ExecutionStatus status
                = processor.calculateFinalStatus(
                        dto,
                        1000,
                        1200.0
                );

        assertEquals(ExecutionStatus.OK, status);
    }

    @Test
    void noDebeGenerarDEGRADEDConUmbralDinamicoExacto() {

        /*
         * El tiempo coincide con el umbral dinámico
         * y está por debajo del umbral fijo.
         */
        IisHealthCheckDTO dto = createExecution(
                createResult("OK", 800)
        );

        ExecutionStatus status
                = processor.calculateFinalStatus(
                        dto,
                        1000,
                        800.0
                );

        assertEquals(ExecutionStatus.OK, status);
    }

    // ==========================================
    // PRUEBAS DE VALIDACION
    // ==========================================
    @Test
    void debeRechazarEjecucionSinResultados() {

        IisHealthCheckDTO dto = createExecution();

        assertThrows(
                IllegalArgumentException.class,
                () -> processor.calculateFinalStatus(
                        dto,
                        1000,
                        800.0
                )
        );
    }

    @Test
    void debeRechazarEjecucionNula() {

        assertThrows(
                IllegalArgumentException.class,
                () -> processor.calculateFinalStatus(
                        null,
                        1000,
                        800.0
                )
        );
    }

    @Test
    void debeRechazarUmbralFijoInvalido() {

        IisHealthCheckDTO dto = createExecution(
                createResult("OK", 500)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> processor.calculateFinalStatus(
                        dto,
                        0,
                        800.0
                )
        );
    }

    @Test
    void debeRechazarUmbralDinamicoInvalido() {

        IisHealthCheckDTO dto = createExecution(
                createResult("OK", 500)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> processor.calculateFinalStatus(
                        dto,
                        1000,
                        0.0
                )
        );
    }

    @Test
    void debeRechazarUmbralDinamicoNaN() {

        IisHealthCheckDTO dto = createExecution(
                createResult("OK", 500)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> processor.calculateFinalStatus(
                        dto,
                        1000,
                        Double.NaN
                )
        );
    }

    @Test
    void debeRechazarTiempoDeRespuestaNegativo() {

        IisHealthCheckDTO dto = createExecution(
                createResult("OK", -100)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> processor.calculateFinalStatus(
                        dto,
                        1000,
                        800.0
                )
        );
    }

    @Test
    void debeRechazarEstadoDesconocido() {

        IisHealthCheckDTO dto = createExecution(
                createResult("UNKNOWN", 500)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> processor.calculateFinalStatus(
                        dto,
                        1000,
                        800.0
                )
        );
    }
}
