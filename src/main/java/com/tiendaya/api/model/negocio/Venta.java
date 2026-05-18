package com.tiendaya.api.model.negocio;

import com.tiendaya.api.model.seguridad.Usuario;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "ventas",
    schema = "negocio",
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_ventas_uuid",               columnNames = "uuid"),
        @UniqueConstraint(name = "uq_ventas_pedido_id",          columnNames = "pedido_id"),
        @UniqueConstraint(name = "uq_ventas_numero_comprobante", columnNames = "numero_comprobante")
    }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@ToString(onlyExplicitlyIncluded = true)
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    @Column(name = "uuid", nullable = false, updatable = false)
    @Builder.Default
    private UUID uuid = UUID.randomUUID();

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id")
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pago_id", nullable = false)
    private Pago pago;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cajero_id")
    private Usuario cajero;

    // Generado por trigger fn_numero_comprobante(). NO asignar desde Java.
    @Column(name = "numero_comprobante", length = 35, nullable = false)
    @ToString.Include
    private String numeroComprobante;

    @Column(name = "monto_total", precision = 10, scale = 2, nullable = false)
    private BigDecimal montoTotal;

    @Column(name = "es_venta_directa", nullable = false)
    @Builder.Default
    private boolean esVentaDirecta = false;

    @Column(name = "fecha_venta", nullable = false)
    @Builder.Default
    private OffsetDateTime fechaVenta = OffsetDateTime.now();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;
}
