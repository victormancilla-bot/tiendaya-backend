package com.tiendaya.api.model.negocio;

import com.tiendaya.api.model.config.CategoriaProducto;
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
    name = "productos",
    schema = "negocio",
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_productos_uuid",          columnNames = "uuid"),
        @UniqueConstraint(name = "uq_productos_codigo_barras", columnNames = "codigo_barras")
    }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@ToString(onlyExplicitlyIncluded = true)
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    @Column(name = "uuid", nullable = false, updatable = false)
    @ToString.Include
    @Builder.Default
    private UUID uuid = UUID.randomUUID();

    @Column(name = "nombre", length = 200, nullable = false)
    @ToString.Include
    @NotBlank(message = "El nombre del producto es obligatorio")
    private String nombre;

    @Column(name = "descripcion", columnDefinition = "text")
    private String descripcion;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "categoria_codigo", referencedColumnName = "codigo", nullable = false)
    private CategoriaProducto categoria;

    @Column(name = "codigo_barras", length = 60)
    private String codigoBarras;

    @Column(name = "precio_unitario", precision = 10, scale = 2, nullable = false)
    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.0", message = "El precio no puede ser negativo")
    private BigDecimal precioUnitario;

    @Column(name = "precio_costo", precision = 10, scale = 2)
    private BigDecimal precioCosto;

    // Actualizado por trigger fn_descontar_stock(). No modificar desde Java.
    @Column(name = "stock_actual", nullable = false)
    @Builder.Default
    private Integer stockActual = 0;

    @Column(name = "stock_minimo", nullable = false)
    @Builder.Default
    private Integer stockMinimo = 5;

    @Column(name = "es_perecedero", nullable = false)
    @Builder.Default
    private boolean esPerecedero = false;

    @Column(name = "unidad_medida", length = 30, nullable = false)
    @Builder.Default
    private String unidadMedida = "unidad";

    @Column(name = "imagen_url", length = 500)
    private String imagenUrl;

    @Column(name = "activo", nullable = false)
    @Builder.Default
    private boolean activo = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proveedor_id")
    private Proveedor proveedor;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public boolean necesitaAlertaStock() {
        return stockActual <= stockMinimo;
    }

    public BigDecimal margenGanancia() {
        if (precioCosto == null || precioCosto.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        return precioUnitario.subtract(precioCosto)
                .divide(precioUnitario, 4, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }
}