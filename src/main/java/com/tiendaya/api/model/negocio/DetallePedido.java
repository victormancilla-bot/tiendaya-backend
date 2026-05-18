package com.tiendaya.api.model.negocio;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(
    name = "detalle_pedido",
    schema = "negocio",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_detalle_pedido_producto",
        columnNames = {"pedido_id", "producto_id"}
    )
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@ToString(onlyExplicitlyIncluded = true)
public class DetallePedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(name = "cantidad", nullable = false)
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    private Integer cantidad;

    // Snapshot del precio al momento de la venta. NUNCA cambia.
    @Column(name = "precio_unitario", precision = 10, scale = 2, nullable = false)
    private BigDecimal precioUnitario;

    @Column(name = "descuento_linea", precision = 10, scale = 2, nullable = false)
    @Builder.Default
    private BigDecimal descuentoLinea = BigDecimal.ZERO;

    @Column(name = "subtotal", precision = 10, scale = 2, nullable = false)
    private BigDecimal subtotal;

    public void calcularSubtotal() {
        this.subtotal = precioUnitario
                .multiply(BigDecimal.valueOf(cantidad))
                .subtract(descuentoLinea);
    }

    public static DetallePedido crear(Pedido pedido, Producto producto, int cantidad) {
        DetallePedido d = new DetallePedido();
        d.setPedido(pedido);
        d.setProducto(producto);
        d.setCantidad(cantidad);
        d.setPrecioUnitario(producto.getPrecioUnitario());
        d.setDescuentoLinea(BigDecimal.ZERO);
        d.calcularSubtotal();
        return d;
    }
}