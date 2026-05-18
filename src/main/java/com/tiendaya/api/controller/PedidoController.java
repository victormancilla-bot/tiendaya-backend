package com.tiendaya.api.controller;

import com.tiendaya.api.model.negocio.Pedido;
import com.tiendaya.api.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;

    @GetMapping
    public ResponseEntity<List<Pedido>> listarActivos() {
        return ResponseEntity.ok(pedidoService.listarActivos());
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<Pedido> buscarPorUuid(@PathVariable UUID uuid) {
        return pedidoService.buscarPorUuid(uuid)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/seguimiento/{numero}")
    public ResponseEntity<Pedido> buscarPorSeguimiento(@PathVariable String numero) {
        return pedidoService.buscarPorSeguimiento(numero)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<Pedido>> listarPorCliente(@PathVariable Long clienteId) {
        return ResponseEntity.ok(pedidoService.listarPorCliente(clienteId));
    }

    @GetMapping("/repartidor/{repartidorId}")
    public ResponseEntity<List<Pedido>> listarPorRepartidor(@PathVariable Long repartidorId) {
        return ResponseEntity.ok(pedidoService.listarPorRepartidor(repartidorId));
    }

    @PostMapping
    public ResponseEntity<Pedido> crear(@RequestBody Map<String, Object> body) {
        Long clienteId = Long.valueOf(body.get("clienteId").toString());
        String direccion = body.get("direccionEntrega").toString();
        String canal = body.getOrDefault("canal", "APP_MOVIL").toString();
        String notas = body.getOrDefault("notas", "").toString();

        @SuppressWarnings("unchecked")
        List<Long> productosIds = (List<Long>) body.get("productosIds");
        @SuppressWarnings("unchecked")
        List<Integer> cantidades = (List<Integer>) body.get("cantidades");

        Pedido pedido = pedidoService.crearPedido(
                clienteId, direccion, canal, notas, productosIds, cantidades);
        return ResponseEntity.status(HttpStatus.CREATED).body(pedido);
    }

    @PatchMapping("/{uuid}/estado")
    public ResponseEntity<Pedido> cambiarEstado(
            @PathVariable UUID uuid,
            @RequestBody Map<String, String> body) {
        String nuevoEstado = body.get("estado");
        return ResponseEntity.ok(pedidoService.cambiarEstado(uuid, nuevoEstado));
    }

    @PatchMapping("/{uuid}/intento-fallido")
    public ResponseEntity<Pedido> registrarIntentoFallido(@PathVariable UUID uuid) {
        return ResponseEntity.ok(pedidoService.registrarIntentoFallido(uuid));
    }
}