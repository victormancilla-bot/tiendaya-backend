package com.tiendaya.api.repository;

import com.tiendaya.api.model.negocio.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    Optional<Pedido> findByUuid(UUID uuid);
    Optional<Pedido> findByNumeroSeguimiento(String numeroSeguimiento);
    List<Pedido> findByClienteId(Long clienteId);
    List<Pedido> findByRepartidorId(Long repartidorId);
    List<Pedido> findByEstadoCodigo(String estadoCodigo);
}