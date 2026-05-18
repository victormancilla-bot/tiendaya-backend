package com.tiendaya.api.model.negocio;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Table(
    name = "lotes_producto",
    schema = "negocio",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_lote_producto_numero",
        columnNames = {"producto_id", "numero_lote"}
    )
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@ToString(onlyExplicitlyIncluded = true)
public class LoteProducto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(name = "numero_lote", length = 60)
    @ToString.Include
    private String numeroLote;

    @Column(name = "cantidad_inicial", nullable = false)
    private Integer cantidadInicial;

    @Column(name = "cantidad_actual", nullable = false)
    private Integer cantidadActual;

    @Column(name = "fecha_vencimiento")
    @ToString.Include
    private LocalDate fechaVencimiento;

    @Column(name = "fecha_ingreso", nullable = false)
    @Builder.Default
    private LocalDate fechaIngreso = LocalDate.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proveedor_id")
    private Proveedor proveedor;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    public long diasParaVencer() {
        if (fechaVencimiento == null) return Long.MAX_VALUE;
        return ChronoUnit.DAYS.between(LocalDate.now(), fechaVencimiento);
    }

    public boolean proxAVencer(int diasAlerta) {
        long dias = diasParaVencer();
        return dias >= 0 && dias <= diasAlerta;
    }

    public boolean estaVencido() {
        return fechaVencimiento != null && LocalDate.now().isAfter(fechaVencimiento);
    }
}