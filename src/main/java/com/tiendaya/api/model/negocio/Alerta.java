package com.tiendaya.api.model.negocio;

import com.tiendaya.api.model.seguridad.Usuario;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "alertas", schema = "negocio")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@ToString(onlyExplicitlyIncluded = true)
public class Alerta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    // STOCK_MINIMO, VENCIMIENTO_CRITICO, VENCIMIENTO_PROXIMO, SISTEMA
    @Column(name = "tipo", length = 30, nullable = false)
    @ToString.Include
    private String tipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id")
    private Producto producto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lote_id")
    private LoteProducto lote;

    @Column(name = "mensaje", columnDefinition = "text", nullable = false)
    private String mensaje;

    @Column(name = "dias_restantes")
    private Integer diasRestantes;

    @Column(name = "leida", nullable = false)
    @Builder.Default
    private boolean leida = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leida_por_id")
    private Usuario leidaPor;

    @Column(name = "leida_at")
    private OffsetDateTime leidaAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    public void marcarLeida(Usuario usuario) {
        this.leida = true;
        this.leidaPor = usuario;
        this.leidaAt = OffsetDateTime.now();
    }

    public boolean esCritica() {
        return "VENCIMIENTO_CRITICO".equals(tipo) || "STOCK_MINIMO".equals(tipo);
    }
}