package com.tiendaya.api.controller;

import com.tiendaya.api.model.negocio.Venta;
import com.tiendaya.api.service.VentaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ventas")
@RequiredArgsConstructor
public class VentaController {

    private final VentaService ventaService;

    @GetMapping("/hoy")
    public ResponseEntity<List<Venta>> ventasHoy() {
        return ResponseEntity.ok(ventaService.listarVentasHoy());
    }
}