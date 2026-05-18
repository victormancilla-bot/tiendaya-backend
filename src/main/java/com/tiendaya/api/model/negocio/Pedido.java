package com.tiendaya.api.model.negocio;

import com.tiendaya.api.model.config.CanalPedido;
import com.tiendaya.api.model.config.EstadoPedido;
import com.tiendaya.api.model.seguridad.Usuario;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
    name = "pedidos",
    schema = "negocio",
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_pedidos_uuid",               columnNames = "uuid"),
        @UniqueConstraint(name = "uq_pedidos_numero_seguimiento",  columnNames = "numero_seguimiento")
    }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@ToString(onlyExplicitlyIncluded = true)
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    @Column(name = "uuid", nullable = false, updatable = false)
    @Builder.Default
    private UUID uuid = UUID.randomUUID();

    // Generado por trigger fn_numero_seguimiento(). NO asignar desde Java.
    @Column(name = "numero_seguimiento", length = 25)
    @ToString.Include
    private String numeroSeguimiento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cajero_id")
    private Usuario cajero;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repartidor_id")
    private Usuario repartidor;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "canal_codigo", referencedColumnName = "codigo", nullable = false)
    private CanalPedido canal;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "estado_codigo", referencedColumnName = "codigo", nullable = false)
    private EstadoPedido estado;

    @Column(name = "direccion_entrega", columnDefinition = "text", nullable = false)
    @NotBlank(message = "La dirección de entrega es obligatoria")
    private String direccionEntrega;

    @Column(name = "referencia_entrega", columnDefinition = "text")
    private String referenciaEntrega;

    @Column(name = "subtotal", precision = 10, scale = 2, nullable = false)
    @Builder.Default
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = "descuento", precision = 10, scale = 2, nullable = false)
    @Builder.Default
    private BigDecimal descuento = BigDecimal.ZERO;

    @Column(name = "costo_delivery", precision = 10, scale = 2, nullable = false)
    @Builder.Default
    private BigDecimal costoDelivery = BigDecimal.ZERO;

    // Recalculado por trigger fn_recalcular_total_pedido()
    @Column(name = "total", precision = 10, scale = 2, nullable = false)
    @Builder.Default
    private BigDecimal total = BigDecimal.ZERO;

    @Column(name = "notas_cliente", columnDefinition = "text")
    private String notasCliente;

    @Column(name = "intentos_entrega", nullable = false)
    @Builder.Default
    private Short intentosEntrega = 0;

    @Column(name = "motivo_cancelacion", columnDefinition = "text")
    private String motivoCancelacion;

    @Column(name = "fecha_pedido", nullable = false, updatable = false)
    @Builder.Default
    private OffsetDateTime fechaPedido = OffsetDateTime.now();

    @Column(name = "fecha_confirmacion")
    private OffsetDateTime fechaConfirmacion;

    @Column(name = "fecha_despacho")
    private OffsetDateTime fechaDespacho;

    @Column(name = "fecha_entrega_real")
    private OffsetDateTime fechaEntregaReal;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL,
               fetch = FetchType.LAZY, orphanRemoval = true)
    @Builder.Default
    private List<DetallePedido> detalles = new ArrayList<>();

    public void agregarDetalle(DetallePedido detalle) {
        detalle.setPedido(this);
        this.detalles.add(detalle);
    }

    public boolean estaActivo() {
        return !estado.isEsTerminal();
    }
}