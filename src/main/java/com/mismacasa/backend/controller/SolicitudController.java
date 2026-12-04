package com.mismacasa.backend.controller;

import com.mismacasa.backend.model.Mensaje;
import com.mismacasa.backend.model.Solicitud;
import com.mismacasa.backend.service.ServicioSolicitudes;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/solicitudes")
@CrossOrigin(origins = "*")
public class SolicitudController {

    private final ServicioSolicitudes servicio;

    public SolicitudController(ServicioSolicitudes servicio) {
        this.servicio = servicio;
    }

    public record NuevaSolicitudRequest(String candidato, int pisoId) {}
    public record DecisionRequest(String usuario, boolean acepta) {}
    public record MensajeRequest(String autor, String texto) {}

    @GetMapping
    public List<Solicitud> listar() {
        return servicio.listarSolicitudes();
    }

    @PostMapping
    public Solicitud crear(@RequestBody NuevaSolicitudRequest req) {
        return servicio.solicitar(req.candidato(), req.pisoId());
    }

    @PostMapping("/{id}/decidir-inquilino")
    public void decidirInquilino(@PathVariable int id, @RequestBody DecisionRequest req) {
        servicio.decidirInquilino(id, req.usuario(), req.acepta());
    }

    @PostMapping("/{id}/decidir-casero")
    public void decidirCasero(@PathVariable int id, @RequestBody DecisionRequest req) {
        servicio.decidirCasero(id, req.usuario(), req.acepta());
    }

    @GetMapping("/{id}/chat")
    public List<Mensaje> leerChat(@PathVariable int id, @RequestParam String usuario) {
        return servicio.leerChat(id, usuario);
    }

    @PostMapping("/{id}/chat")
    public void escribirChat(@PathVariable int id, @RequestBody MensajeRequest req) {
        servicio.escribir(id, req.autor(), req.texto());
    }
}
