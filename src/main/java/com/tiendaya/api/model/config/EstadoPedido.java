package com.tiendaya.api.model.config;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "estados_pedido", schema = "config")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
public class EstadoPedido {

    @Id
    @Column(name = "codigo", length = 30)
    @ToString.Include
    private String codigo;

    @Column(name = "descripcion", nullable = false)
    private String descripcion;

    @Column(name = "es_terminal", nullable = false)
    private boolean esTerminal;

    @Column(name = "orden", nullable = false)
    private short orden;
}