package com.tiendaya.api.repository;

import com.tiendaya.api.model.negocio.Alerta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertaRepository extends JpaRepository<Alerta, Long> {
    List<Alerta> findByLeidaFalseOrderByCreatedAtDesc();
    List<Alerta> findByTipo(String tipo);
}