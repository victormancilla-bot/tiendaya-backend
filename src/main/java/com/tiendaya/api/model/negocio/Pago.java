package com.tiendaya.api.model.negocio;

import com.tiendaya.api.model.config.EstadoPago;
import com.tiendaya.api.model.config.MetodoPago;
import com.tiendaya.api.model.seguridad.Usuario;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "pagos",
    schema = "negocio",
    uniqueConstraints = @UniqueConstraint(name = "uq_pagos_uuid", columnNames = "uuid")
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@ToString(onlyExplicitlyIncluded = true)
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    @Column(name = "uuid", nullable = false, updatable = false)
    @Builder.Default
    private UUID uuid = UUID.randomUUID();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "metodo_codigo", referencedColumnName = "codigo", nullable = false)
    private MetodoPago metodo;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "estado_codigo", referencedColumnName = "codigo", nullable = false)
    private EstadoPago estado;

    @Column(name = "monto", precision = 10, scale = 2, nullable = false)
    @NotNull
    @DecimalMin(value = "0.01", message = "El monto debe ser mayor a 0")
    private BigDecimal monto;

    @Column(name = "referencia_externa", length = 250)
    private String referenciaExterna;

    @Column(name = "fecha_confirmacion")
    private OffsetDateTime fechaConfirmacion;

    // Para QR: NOW() + 2 min. Si expira sin confirmación → FALLIDO (RF-005)
    @Column(name = "fecha_vencimiento_qr")
    private OffsetDateTime fechaVencimientoQr;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registrado_por_id")
    private Usuario registradoPor;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public boolean estaConfirmado() {
        return "CONFIRMADO".equals(estado.getCodigo());
    }

    public boolean qrExpirado() {
        return fechaVencimientoQr != null && OffsetDateTime.now().isAfter(fechaVencimientoQr);
    }
}