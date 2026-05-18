package com.tiendaya.api.model.config;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "estados_pago", schema = "config")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
public class EstadoPago {

    @Id
    @Column(name = "codigo", length = 30)
    @ToString.Include
    private String codigo;

    @Column(name = "descripcion", nullable = false)
    private String descripcion;
}