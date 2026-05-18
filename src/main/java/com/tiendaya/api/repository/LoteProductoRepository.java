package com.tiendaya.api.repository;

import com.tiendaya.api.model.negocio.LoteProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LoteProductoRepository extends JpaRepository<LoteProducto, Long> {
    List<LoteProducto> findByProductoId(Long productoId);

    // Lotes próximos a vencer 
    @Query("SELECT l FROM LoteProducto l WHERE l.fechaVencimiento IS NOT NULL " +
           "AND l.fechaVencimiento <= :fechaLimite AND l.cantidadActual > 0")
    List<LoteProducto> findLotesProximosAVencer(LocalDate fechaLimite);
}
