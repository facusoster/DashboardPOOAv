package com.dashboard.service;

import com.dashboard.dto.HealthCheckResultDTO;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.UnknownHostException;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;

@Service
public class HealthCheckEngineService {

    private final HttpClient httpClient;

    public HealthCheckEngineService() {
        this.httpClient = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public HealthCheckResultDTO execute(
            String url,
            int timeoutSeconds) {

        Instant startTime = Instant.now();

        HealthCheckResultDTO result = new HealthCheckResultDTO();

        try {

            HttpRequest request
                    = HttpRequest.newBuilder()
                            .uri(URI.create(url))
                            .GET()
                            .timeout(
                                    Duration.ofSeconds(
                                            timeoutSeconds))
                            .build();

            HttpResponse<Void> response
                    = httpClient.send(
                            request,
                            HttpResponse.BodyHandlers.discarding());

            long responseTimeMs
                    = Duration.between(
                            startTime,
                            Instant.now())
                            .toMillis();

            int httpStatus
                    = response.statusCode();

            result.setHttpStatus(
                    httpStatus);

            result.setResponseTimeMs(
                    (int) responseTimeMs);

            if (httpStatus == 200) {

                result.setStatus("OK");
                result.setError(null);

            } else {

                result.setStatus("FAIL");
                result.setError(
                        "HTTP status code " + httpStatus);
            }

        } catch (HttpConnectTimeoutException e) {

            buildFailureResult(
                    result,
                    startTime,
                    "Connection timeout");

        } catch (java.net.http.HttpTimeoutException e) {

            buildFailureResult(
                    result,
                    startTime,
                    "Request timeout");

        } catch (ConnectException e) {

            buildFailureResult(
                    result,
                    startTime,
                    "Connection refused");

        } catch (UnknownHostException e) {

            buildFailureResult(
                    result,
                    startTime,
                    "Unknown host");

        } catch (IllegalArgumentException e) {

            buildFailureResult(
                    result,
                    startTime,
                    "Invalid URL");

        } catch (IOException e) {

            buildFailureResult(
                    result,
                    startTime,
                    e.getMessage());

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            buildFailureResult(
                    result,
                    startTime,
                    "Request interrupted");

        } catch (Exception e) {

            buildFailureResult(
                    result,
                    startTime,
                    e.getMessage());
        }

        return result;
    }

    private void buildFailureResult(
            HealthCheckResultDTO result,
            Instant startTime,
            String errorMessage) {

        long responseTimeMs
                = Duration.between(
                        startTime,
                        Instant.now())
                        .toMillis();

        result.setStatus("FAIL");
        result.setHttpStatus(null);
        result.setResponseTimeMs(
                (int) responseTimeMs);
        result.setError(errorMessage);
    }
}
