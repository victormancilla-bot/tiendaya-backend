package com.tiendaya.api.repository;

import com.tiendaya.api.model.negocio.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Long> {
    List<Venta> findByCajeroId(Long cajeroId);

    // Ventas del día de hoy 
    @Query("SELECT v FROM Venta v WHERE v.fechaVenta >= :inicio AND v.fechaVenta < :fin")
    List<Venta> findVentasEntreFechas(OffsetDateTime inicio, OffsetDateTime fin);
}
