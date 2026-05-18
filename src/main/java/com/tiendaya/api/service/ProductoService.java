package com.tiendaya.api.service;

import com.tiendaya.api.model.negocio.Producto;
import com.tiendaya.api.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductoService {

    private final ProductoRepository productoRepository;

    public List<Producto> listarActivos() {
        return productoRepository.findByActivoTrue();
    }

    public List<Producto> listarPorCategoria(String categoriaCodigo) {
        return productoRepository.findByCategoriaCodigo(categoriaCodigo);
    }

    public Optional<Producto> buscarPorUuid(UUID uuid) {
        return productoRepository.findByUuid(uuid);
    }

    public Optional<Producto> buscarPorCodigoBarras(String codigo) {
        return productoRepository.findByCodigoBarras(codigo);
    }

    public List<Producto> productosEnAlertaStock() {
        return productoRepository.findProductosEnAlertaStock();
    }

    @Transactional
    public Producto guardar(Producto producto) {
        return productoRepository.save(producto);
    }

    @Transactional
    public Producto actualizar(UUID uuid, Producto datosNuevos) {
        Producto existente = productoRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
        existente.setNombre(datosNuevos.getNombre());
        existente.setDescripcion(datosNuevos.getDescripcion());
        existente.setPrecioUnitario(datosNuevos.getPrecioUnitario());
        existente.setPrecioCosto(datosNuevos.getPrecioCosto());
        existente.setStockMinimo(datosNuevos.getStockMinimo());
        existente.setImagenUrl(datosNuevos.getImagenUrl());
        return productoRepository.save(existente);
    }

    @Transactional
    public void desactivar(UUID uuid) {
        Producto producto = productoRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
        producto.setActivo(false);
        productoRepository.save(producto);
    }
}