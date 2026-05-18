package com.tiendaya.api.repository;

import com.tiendaya.api.model.seguridad.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByTelefono(String telefono);
    Optional<Usuario> findByEmail(String email);
    Optional<Usuario> findByUuid(UUID uuid);
    boolean existsByTelefono(String telefono);
}