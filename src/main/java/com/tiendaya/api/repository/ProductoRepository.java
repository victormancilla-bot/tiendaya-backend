package com.tiendaya.api.repository;

import com.tiendaya.api.model.negocio.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    Optional<Producto> findByUuid(UUID uuid);
    Optional<Producto> findByCodigoBarras(String codigoBarras);
    List<Producto> findByActivoTrue();
    List<Producto> findByCategoriaCodigo(String categoriaCodigo);

    // Productos con stock en alerta 
    @Query("SELECT p FROM Producto p WHERE p.activo = true AND p.stockActual <= p.stockMinimo")
    List<Producto> findProductosEnAlertaStock();
}