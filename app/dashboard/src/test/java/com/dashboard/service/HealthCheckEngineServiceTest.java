package com.dashboard.service;

import com.dashboard.dto.HealthCheckResultDTO;
import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class HealthCheckEngineServiceTest {

    private HttpServer server;
    private HealthCheckEngineService service;
    private String baseUrl;

    @BeforeEach
    void setUp() throws IOException {

        service = new HealthCheckEngineService();

        server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 0),
                0
        );

        server.createContext("/ok", exchange -> {

            byte[] body = "OK".getBytes(
                    StandardCharsets.UTF_8
            );

            exchange.sendResponseHeaders(200, body.length);

            try (var output = exchange.getResponseBody()) {
                output.write(body);
            }
        });

        server.createContext("/not-found", exchange -> {

            exchange.sendResponseHeaders(404, -1);
            exchange.close();
        });

        server.createContext("/error", exchange -> {

            exchange.sendResponseHeaders(500, -1);
            exchange.close();
        });

        server.createContext("/timeout", exchange -> {

            try {

                Thread.sleep(1500);

                exchange.sendResponseHeaders(200, -1);

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

            } catch (IOException e) {

                // El cliente puede cerrar la conexión
                // después de superar el timeout.
            } finally {

                exchange.close();
            }
        });

        server.start();

        baseUrl = "http://127.0.0.1:"
                + server.getAddress().getPort();
    }

    @AfterEach
    void tearDown() {

        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void debeRetornarOkCuandoHttpEs200() {

        HealthCheckResultDTO result
                = service.execute(baseUrl + "/ok", 5);

        assertEquals("OK", result.getStatus());
        assertEquals(200, result.getHttpStatus());
        assertNull(result.getError());

        assertNotNull(result.getResponseTimeMs());
        assertTrue(result.getResponseTimeMs() >= 0);
    }

    @Test
    void debeRetornarFailCuandoHttpEs404() {

        HealthCheckResultDTO result
                = service.execute(baseUrl + "/not-found", 5);

        assertEquals("FAIL", result.getStatus());
        assertEquals(404, result.getHttpStatus());

        assertEquals(
                "HTTP status code 404",
                result.getError()
        );
    }

    @Test
    void debeRetornarFailCuandoHttpEs500() {

        HealthCheckResultDTO result
                = service.execute(baseUrl + "/error", 5);

        assertEquals("FAIL", result.getStatus());
        assertEquals(500, result.getHttpStatus());

        assertEquals(
                "HTTP status code 500",
                result.getError()
        );
    }

    @Test
    void debeControlarUrlInvalida() {

        HealthCheckResultDTO result
                = service.execute("url-invalida", 5);

        assertEquals("FAIL", result.getStatus());
        assertNull(result.getHttpStatus());

        assertEquals(
                "Invalid URL",
                result.getError()
        );
    }

    @Test
    void debeControlarTimeoutDeSolicitud() {

        HealthCheckResultDTO result
                = service.execute(baseUrl + "/timeout", 1);

        assertEquals("FAIL", result.getStatus());
        assertNull(result.getHttpStatus());

        assertEquals(
                "Request timeout",
                result.getError()
        );

        assertTrue(result.getResponseTimeMs() >= 0);
    }
}
