package com.tiendaya.api.service;

import com.tiendaya.api.model.negocio.Alerta;
import com.tiendaya.api.model.negocio.LoteProducto;
import com.tiendaya.api.model.negocio.Producto;
import com.tiendaya.api.repository.AlertaRepository;
import com.tiendaya.api.repository.LoteProductoRepository;
import com.tiendaya.api.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertaService {

    private final AlertaRepository alertaRepository;
    private final ProductoRepository productoRepository;
    private final LoteProductoRepository loteProductoRepository;

    // Días de alerta configurados en config.parametros (por ahora hardcodeado en 7)
    private static final int DIAS_ALERTA = 7;

    public List<Alerta> listarNoLeidas() {
        return alertaRepository.findByLeidaFalseOrderByCreatedAtDesc();
    }

    /**
     * Se ejecuta todos los días a las 8:00 AM 
     * Revisa stock mínimo y vencimientos, genera alertas automáticamente.
     */
    @Scheduled(cron = "0 0 8 * * *")
    @Transactional
    public void generarAlertas() {
        log.info("Iniciando generación de alertas diarias...");
        verificarStockMinimo();
        verificarVencimientos();
        log.info("Alertas generadas correctamente.");
    }

    @Transactional
    public void verificarStockMinimo() {
        List<Producto> productosEnAlerta = productoRepository.findProductosEnAlertaStock();
        for (Producto p : productosEnAlerta) {
            Alerta alerta = Alerta.builder()
                    .tipo("STOCK_MINIMO")
                    .producto(p)
                    .mensaje("Stock bajo: " + p.getNombre()
                            + " tiene " + p.getStockActual()
                            + " unidades (mínimo: " + p.getStockMinimo() + ")")
                    .build();
            alertaRepository.save(alerta);
            log.warn("ALERTA STOCK: {}", alerta.getMensaje());
        }
    }

    @Transactional
    public void verificarVencimientos() {
        LocalDate fechaLimite = LocalDate.now().plusDays(DIAS_ALERTA);
        List<LoteProducto> lotes = loteProductoRepository.findLotesProximosAVencer(fechaLimite);

        for (LoteProducto lote : lotes) {
            long dias = lote.diasParaVencer();
            String tipo = dias <= 2 ? "VENCIMIENTO_CRITICO" : "VENCIMIENTO_PROXIMO";

            Alerta alerta = Alerta.builder()
                    .tipo(tipo)
                    .producto(lote.getProducto())
                    .lote(lote)
                    .diasRestantes((int) dias)
                    .mensaje("Vencimiento: " + lote.getProducto().getNombre()
                            + " (lote " + lote.getNumeroLote() + ")"
                            + " vence en " + dias + " días")
                    .build();
            alertaRepository.save(alerta);
            log.warn("ALERTA VENCIMIENTO: {}", alerta.getMensaje());
        }
    }
}