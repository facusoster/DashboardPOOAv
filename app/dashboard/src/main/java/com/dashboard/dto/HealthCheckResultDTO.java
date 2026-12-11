package com.dashboard.dto;

import lombok.Data;

@Data
public class HealthCheckResultDTO {

    private String status;

    private Integer httpStatus;

    private Integer responseTimeMs;

    private String error;
}
