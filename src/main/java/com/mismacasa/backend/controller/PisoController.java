package com.mismacasa.backend.controller;

import com.mismacasa.backend.model.Piso;
import com.mismacasa.backend.service.ServicioSolicitudes;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pisos")
@CrossOrigin(origins = "*")
public class PisoController {

    private final ServicioSolicitudes servicio;

    public PisoController(ServicioSolicitudes servicio) {
        this.servicio = servicio;
    }

    // DTO para recibir el JSON al crear piso
    public record CrearPisoRequest(String casero, int plazas, List<String> inquilinos) {}

    @GetMapping
    public List<Piso> listar() {
        return servicio.listarPisos();
    }

    @PostMapping
    public Piso publicar(@RequestBody CrearPisoRequest req) {
        String[] inqs = req.inquilinos() != null ? req.inquilinos().toArray(new String[0]) : new String[0];
        return servicio.publicarPiso(req.casero(), req.plazas(), inqs);
    }
}