package com.tiendaya.api.model.config;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "metodos_pago", schema = "config")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
public class MetodoPago {

    @Id
    @Column(name = "codigo", length = 30)
    @ToString.Include
    private String codigo;

    @Column(name = "descripcion", nullable = false)
    private String descripcion;

    @Column(name = "requiere_confirmacion", nullable = false)
    private boolean requiereConfirmacion;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;
}