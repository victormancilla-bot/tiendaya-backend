package com.tiendaya.api.model.seguridad;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "sesiones",
    schema = "seguridad",
    uniqueConstraints = @UniqueConstraint(name = "uq_sesiones_jti", columnNames = "jti")
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@ToString(onlyExplicitlyIncluded = true)
public class Sesion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "jti", nullable = false, updatable = false)
    @ToString.Include
    @Builder.Default
    private UUID jti = UUID.randomUUID();

    @Column(name = "ip_origen", columnDefinition = "inet")
    private String ipOrigen;

    @Column(name = "user_agent", columnDefinition = "text")
    private String userAgent;

    @Column(name = "activa", nullable = false)
    @Builder.Default
    private boolean activa = true;

    @Column(name = "expira_at", nullable = false)
    private OffsetDateTime expiraAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "revocada_at")
    private OffsetDateTime revocadaAt;
}