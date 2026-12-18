package com.dashboard.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "applications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identificador externo generado automáticamente
    // o conservado cuando proviene de una importación JSON.
    @Column(nullable = false, unique = true)
    private String externalId;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(nullable = false)
    private String nombre;

    @NotBlank(message = "La URL es obligatoria")
    @Column(nullable = false)
    private String url;

    private String descripcion;

    @NotBlank(message = "El tipo es obligatorio")
    @Column(nullable = false)
    private String tipo;

    @NotBlank(message = "La criticidad es obligatoria")
    @Column(nullable = false)
    private String criticality;

    @NotNull(message = "El umbral es obligatorio")
    @Min(value = 1, message = "El umbral debe ser mayor a cero")
    @Column(nullable = false)
    private Integer umbralRespuestaMs;

    @NotNull(message = "Debe indicar si la aplicación está activa")
    @Column(nullable = false)
    private Boolean activo;

    @OneToMany(mappedBy = "application")
    @Builder.Default
    private List<Execution> executions = new ArrayList<>();

    @OneToMany(mappedBy = "application")
    @Builder.Default
    private List<ExecutionResult> executionResults = new ArrayList<>();
}
