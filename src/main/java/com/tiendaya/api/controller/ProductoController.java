package com.tiendaya.api.controller;

import com.tiendaya.api.model.negocio.Producto;
import com.tiendaya.api.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    @GetMapping
    public ResponseEntity<List<Producto>> listar() {
        return ResponseEntity.ok(productoService.listarActivos());
    }

    @GetMapping("/categoria/{codigo}")
    public ResponseEntity<List<Producto>> listarPorCategoria(@PathVariable String codigo) {
        return ResponseEntity.ok(productoService.listarPorCategoria(codigo));
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<Producto> buscarPorUuid(@PathVariable UUID uuid) {
        return productoService.buscarPorUuid(uuid)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/barras/{codigo}")
    public ResponseEntity<Producto> buscarPorBarras(@PathVariable String codigo) {
        return productoService.buscarPorCodigoBarras(codigo)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/alertas/stock")
    public ResponseEntity<List<Producto>> enAlertaStock() {
        return ResponseEntity.ok(productoService.productosEnAlertaStock());
    }

    @PostMapping
    public ResponseEntity<Producto> crear(@Valid @RequestBody Producto producto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productoService.guardar(producto));
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<Producto> actualizar(
            @PathVariable UUID uuid,
            @Valid @RequestBody Producto producto) {
        return ResponseEntity.ok(productoService.actualizar(uuid, producto));
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<Void> desactivar(@PathVariable UUID uuid) {
        productoService.desactivar(uuid);
        return ResponseEntity.noContent().build();
    }
}