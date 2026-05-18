package com.tiendaya.api.service;

import com.tiendaya.api.model.negocio.Pago;
import com.tiendaya.api.model.negocio.Pedido;
import com.tiendaya.api.model.negocio.Venta;
import com.tiendaya.api.model.seguridad.Usuario;
import com.tiendaya.api.repository.PagoRepository;
import com.tiendaya.api.repository.PedidoRepository;
import com.tiendaya.api.repository.VentaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VentaService {

    private final VentaRepository ventaRepository;
    private final PedidoRepository pedidoRepository;
    private final PagoRepository pagoRepository;

    public List<Venta> listarVentasHoy() {
        OffsetDateTime inicio = LocalDate.now().atStartOfDay().atOffset(ZoneOffset.of("-04:00"));
        OffsetDateTime fin = inicio.plusDays(1);
        return ventaRepository.findVentasEntreFechas(inicio, fin);
    }

    /**
     * Registra la venta cuando el pedido llega a estado ENTREGADO.
     * El trigger fn_actualizar_stats_cliente() actualiza automáticamente
     * el total_pedidos y total_gastado del cliente.
     */
    @Transactional
    public Venta registrarVentaDelivery(Long pedidoId, Long pagoId, Usuario cajero) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado"));
        Pago pago = pagoRepository.findById(pagoId)
                .orElseThrow(() -> new IllegalArgumentException("Pago no encontrado"));

        if (!pago.estaConfirmado()) {
            throw new IllegalStateException("No se puede registrar la venta: el pago no está confirmado");
        }

        Venta venta = Venta.builder()
                .pedido(pedido)
                .pago(pago)
                .cajero(cajero)
                .montoTotal(pedido.getTotal())
                .esVentaDirecta(false)
                .build();

        return ventaRepository.save(venta);
    }
}