package com.dashboard.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "scripts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Script {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    private String descripcion;

    private String version;

    @Lob
    private String contenido;

    @OneToMany(mappedBy = "script")
    @Builder.Default
    private List<Execution> executions = new ArrayList<>();
}
