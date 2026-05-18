package com.tiendaya.api.model.config;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "roles", schema = "config")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
public class Rol {

    @Id
    @Column(name = "codigo", length = 30)
    @ToString.Include
    private String codigo;

    @Column(name = "descripcion", nullable = false)
    private String descripcion;
}