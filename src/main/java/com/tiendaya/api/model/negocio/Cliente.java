package com.tiendaya.api.model.negocio;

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
    name = "clientes",
    schema = "negocio",
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_clientes_uuid",     columnNames = "uuid"),
        @UniqueConstraint(name = "uq_clientes_telefono", columnNames = "telefono")
    }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@ToString(onlyExplicitlyIncluded = true)
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    @Column(name = "uuid", nullable = false, updatable = false)
    @Builder.Default
    private UUID uuid = UUID.randomUUID();

    @Column(name = "nombre", length = 100, nullable = false)
    @ToString.Include
    @NotBlank(message = "El nombre del cliente es obligatorio")
    private String nombre;

    @Column(name = "telefono", length = 20, nullable = false)
    @ToString.Include
    @NotBlank(message = "El teléfono es obligatorio")
    private String telefono;

    @Column(name = "direccion_principal", columnDefinition = "text")
    private String direccionPrincipal;

    @Column(name = "email", length = 150)
    @Email(message = "Formato de email inválido")
    private String email;

    @Column(name = "notas", columnDefinition = "text")
    private String notas;

    // Actualizado por trigger fn_actualizar_stats_cliente(). No modificar desde Java.
    @Column(name = "total_pedidos", nullable = false)
    @Builder.Default
    private Integer totalPedidos = 0;

    @Column(name = "total_gastado", precision = 12, scale = 2, nullable = false)
    @Builder.Default
    private BigDecimal totalGastado = BigDecimal.ZERO;

    @Column(name = "activo", nullable = false)
    @Builder.Default
    private boolean activo = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public String segmento() {
        if (totalPedidos >= 20) return "VIP";
        if (totalPedidos >= 10) return "FRECUENTE";
        if (totalPedidos >= 3)  return "REGULAR";
        return "NUEVO";
    }
}