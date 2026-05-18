package com.tiendaya.api.model.seguridad;

import com.tiendaya.api.model.config.Rol;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "usuarios",
    schema = "seguridad",
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_usuarios_telefono", columnNames = "telefono"),
        @UniqueConstraint(name = "uq_usuarios_email",    columnNames = "email"),
        @UniqueConstraint(name = "uq_usuarios_uuid",     columnNames = "uuid")
    }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@ToString(onlyExplicitlyIncluded = true)
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    @Column(name = "uuid", nullable = false, updatable = false)
    @ToString.Include
    @Builder.Default
    private UUID uuid = UUID.randomUUID();

    @Column(name = "nombre", length = 100, nullable = false)
    private String nombre;

    @Column(name = "apellido", length = 100, nullable = false)
    private String apellido;

    @Column(name = "telefono", length = 20, nullable = false)
    private String telefono;

    @Column(name = "email", length = 150)
    private String email;

    // BCrypt cost=12. NUNCA se devuelve en respuestas JSON.
    @Column(name = "password_hash", length = 255, nullable = false)
    private String passwordHash;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "rol_codigo", referencedColumnName = "codigo", nullable = false)
    private Rol rol;

    @Column(name = "activo", nullable = false)
    @Builder.Default
    private boolean activo = true;

    @Column(name = "bloqueado", nullable = false)
    @Builder.Default
    private boolean bloqueado = false;

    @Column(name = "intentos_fallidos", nullable = false)
    @Builder.Default
    private short intentosFallidos = 0;

    @Column(name = "ultimo_login")
    private OffsetDateTime ultimoLogin;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;
}