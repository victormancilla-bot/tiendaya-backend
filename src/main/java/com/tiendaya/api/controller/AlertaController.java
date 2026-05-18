package com.tiendaya.api.controller;

import com.tiendaya.api.model.negocio.Alerta;
import com.tiendaya.api.service.AlertaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/alertas")
@RequiredArgsConstructor
public class AlertaController {

    private final AlertaService alertaService;

    @GetMapping
    public ResponseEntity<List<Alerta>> listarNoLeidas() {
        return ResponseEntity.ok(alertaService.listarNoLeidas());
    }

    @PostMapping("/generar")
    public ResponseEntity<String> generarManual() {
        alertaService.generarAlertas();
        return ResponseEntity.ok("Alertas generadas correctamente");
    }
}
