package com.tiendaya.api.model.auditoria;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;

@Entity
@Table(name = "log_cambios", schema = "auditoria")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
public class LogCambio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    @Column(name = "schema_nombre", length = 30, nullable = false)
    private String schemaNombre;

    @Column(name = "tabla_nombre", length = 60, nullable = false)
    @ToString.Include
    private String tablaNombre;

    @Column(name = "operacion", length = 10, nullable = false)
    @ToString.Include
    private String operacion;

    @Column(name = "registro_id")
    private Long registroId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "datos_antes", columnDefinition = "jsonb")
    private String datosAntes;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "datos_despues", columnDefinition = "jsonb")
    private String datosDespues;

    @Column(name = "campos_cambiados", columnDefinition = "text[]")
    private String[] camposCambiados;

    @Column(name = "usuario_bd", length = 100, nullable = false)
    private String usuarioBd;

    @Column(name = "usuario_app_id")
    private Long usuarioAppId;

    @Column(name = "ip_origen", columnDefinition = "inet")
    private String ipOrigen;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;
    // Sin updated_at — inmutable por diseño
}
