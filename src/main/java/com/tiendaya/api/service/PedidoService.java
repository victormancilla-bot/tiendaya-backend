package com.tiendaya.api.service;

import com.tiendaya.api.model.config.CanalPedido;
import com.tiendaya.api.model.config.EstadoPedido;
import com.tiendaya.api.model.negocio.*;
import com.tiendaya.api.model.seguridad.Usuario;
import com.tiendaya.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;

    public List<Pedido> listarActivos() {
        return pedidoRepository.findAll().stream()
                .filter(Pedido::estaActivo)
                .toList();
    }

    public List<Pedido> listarPorCliente(Long clienteId) {
        return pedidoRepository.findByClienteId(clienteId);
    }

    public List<Pedido> listarPorRepartidor(Long repartidorId) {
        return pedidoRepository.findByRepartidorId(repartidorId);
    }

    public Optional<Pedido> buscarPorSeguimiento(String numeroSeguimiento) {
        return pedidoRepository.findByNumeroSeguimiento(numeroSeguimiento);
    }

    public Optional<Pedido> buscarPorUuid(UUID uuid) {
        return pedidoRepository.findByUuid(uuid);
    }

    /**
     * Crea un pedido nuevo en estado PENDIENTE.
     * El número de seguimiento lo genera el trigger de PostgreSQL.
     */
    @Transactional
    public Pedido crearPedido(Long clienteId, String direccionEntrega,
                               String canalCodigo, String notasCliente,
                               List<Long> productosIds, List<Integer> cantidades) {

        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));

        // Construir el pedido base
        Pedido pedido = Pedido.builder()
                .cliente(cliente)
                .canal(new CanalPedido(canalCodigo, ""))
                .estado(new EstadoPedido("PENDIENTE", "", false, (short) 1))
                .direccionEntrega(direccionEntrega)
                .notasCliente(notasCliente)
                .build();

        // Agregar cada producto como línea de detalle
        for (int i = 0; i < productosIds.size(); i++) {
            Producto producto = productoRepository.findById(productosIds.get(i))
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
            DetallePedido detalle = DetallePedido.crear(pedido, producto, cantidades.get(i));
            pedido.agregarDetalle(detalle);
        }

        return pedidoRepository.save(pedido);
    }

    /**
     * Cambia el estado del pedido.
     * Los triggers de PostgreSQL validan stock, descuentan inventario, etc.
     */
    @Transactional
    public Pedido cambiarEstado(UUID uuid, String nuevoEstadoCodigo) {
        Pedido pedido = pedidoRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado"));

        if (pedido.getEstado().isEsTerminal()) {
            throw new IllegalStateException("El pedido ya está en estado terminal: "
                    + pedido.getEstado().getCodigo());
        }

        pedido.setEstado(new EstadoPedido(nuevoEstadoCodigo, "", false, (short) 0));
        return pedidoRepository.save(pedido);
    }

    /**
     * Asigna un repartidor al pedido.
     * El trigger fn_validar_rol_repartidor() verifica que tenga el rol correcto.
     */
    @Transactional
    public Pedido asignarRepartidor(UUID uuid, Usuario repartidor) {
        Pedido pedido = pedidoRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado"));
        pedido.setRepartidor(repartidor);
        return pedidoRepository.save(pedido);
    }

    /**
     * Registra un intento fallido de entrega.
     * Si llega a 3, el trigger fn_max_intentos() cancela el pedido automáticamente.
     */
    @Transactional
    public Pedido registrarIntentoFallido(UUID uuid) {
        Pedido pedido = pedidoRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado"));
        pedido.setIntentosEntrega((short) (pedido.getIntentosEntrega() + 1));
        return pedidoRepository.save(pedido);
    }
}