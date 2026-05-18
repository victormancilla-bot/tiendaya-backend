package com.tiendaya.api.model.negocio;

import com.tiendaya.api.model.seguridad.Usuario;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(
    name = "cierre_caja",
    schema = "negocio",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_cierre_cajero_fecha",
        columnNames = {"cajero_id", "fecha_cierre"}
    )
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@ToString(onlyExplicitlyIncluded = true)
public class CierreCaja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cajero_id", nullable = false)
    private Usuario cajero;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aprobado_por_id")
    private Usuario aprobadoPor;

    @Column(name = "fecha_cierre", nullable = false)
    @Builder.Default
    private LocalDate fechaCierre = LocalDate.now();

    @Column(name = "hora_apertura")
    private OffsetDateTime horaApertura;

    @Column(name = "hora_cierre", nullable = false)
    @Builder.Default
    private OffsetDateTime horaCierre = OffsetDateTime.now();

    @Column(name = "total_efectivo_sistema", precision = 10, scale = 2, nullable = false)
    @Builder.Default
    private BigDecimal totalEfectivoSistema = BigDecimal.ZERO;

    @Column(name = "total_qr_sistema", precision = 10, scale = 2, nullable = false)
    @Builder.Default
    private BigDecimal totalQrSistema = BigDecimal.ZERO;

    @Column(name = "total_transf_sistema", precision = 10, scale = 2, nullable = false)
    @Builder.Default
    private BigDecimal totalTransfSistema = BigDecimal.ZERO;

    @Column(name = "total_sistema", precision = 10, scale = 2, nullable = false)
    @Builder.Default
    private BigDecimal totalSistema = BigDecimal.ZERO;

    @Column(name = "efectivo_contado", precision = 10, scale = 2)
    private BigDecimal efectivoContado;

    // Columna GENERADA por PostgreSQL. insertable=false, updatable=false.
    @Column(name = "diferencia_efectivo", precision = 10, scale = 2,
            insertable = false, updatable = false)
    private BigDecimal diferenciaEfectivo;

    @Column(name = "num_ventas", nullable = false)
    @Builder.Default
    private Integer numVentas = 0;

    @Column(name = "num_pedidos_delivery", nullable = false)
    @Builder.Default
    private Integer numPedidosDelivery = 0;

    // BORRADOR → CERRADO → APROBADO
    @Column(name = "estado", length = 20, nullable = false)
    @Builder.Default
    private String estado = "BORRADOR";

    @Column(name = "observaciones", columnDefinition = "text")
    private String observaciones;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    public boolean estaAprobado() {
        return "APROBADO".equals(estado);
    }
}