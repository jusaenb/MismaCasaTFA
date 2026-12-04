package com.mismacasa.backend.service;

import com.mismacasa.backend.exception.ReglaNegocioException;
import com.mismacasa.backend.model.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Capa de lógica de negocio de las solicitudes. Los datos se guardan en memoria. */
@Service
public class ServicioSolicitudes {
    private final List<Piso> pisos = new ArrayList<>();
    private final List<Solicitud> solicitudes = new ArrayList<>();
    private int nextPisoId = 1;
    private int nextSolicitudId = 1;

    public synchronized List<Piso> listarPisos() {
        return List.copyOf(pisos);
    }

    public synchronized List<Solicitud> listarSolicitudes() {
        return List.copyOf(solicitudes);
    }

    public synchronized Piso buscarPiso(int id) {
        return pisos.stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElseThrow(() -> new ReglaNegocioException("Piso no encontrado"));
    }

    public synchronized Solicitud buscarSolicitud(int id) {
        return solicitudes.stream()
                .filter(s -> s.getId() == id)
                .findFirst()
                .orElseThrow(() -> new ReglaNegocioException("Solicitud no encontrada"));
    }

    public synchronized Piso publicarPiso(String casero, int plazas, String... inquilinos) {
        Set<String> nuevos = Set.of(inquilinos);
        exigir(plazas > 0 && nuevos.size() <= plazas, "Número de plazas no válido");
        for (String i : nuevos) exigir(!tienePiso(i), i + " ya vive en un piso");
        Piso piso = new Piso(nextPisoId++, casero, plazas);
        piso.getInquilinos().addAll(nuevos);
        pisos.add(piso);
        return piso;
    }

    public synchronized Solicitud solicitar(String candidato, int pisoId) {
        Piso piso = buscarPiso(pisoId);
        exigir(!tienePiso(candidato), "Ya vives en un piso");
        exigir(piso.getPlazasLibres() > 0, "El piso está completo");
        exigir(solicitudes.stream().noneMatch(s -> s.isActiva() && s.getPiso().getId() == piso.getId() && s.getCandidato().equals(candidato)),
                "Ya tienes una solicitud activa para este piso");
        Solicitud s = new Solicitud(nextSolicitudId++, candidato, piso);
        solicitudes.add(s);
        cambiarEstado(s, piso.getInquilinos().isEmpty() ? Estado.PENDIENTE_CASERO : Estado.PENDIENTE_INQUILINOS, "Solicitud enviada");
        return s;
    }

    public synchronized void decidirInquilino(int solicitudId, String inquilino, boolean acepta) {
        Solicitud s = buscarSolicitud(solicitudId);
        exigir(s.getPiso().getInquilinos().contains(inquilino), "No eres inquilino de este piso");
        exigir(s.getEstado() == Estado.PENDIENTE_INQUILINOS, "La solicitud no espera a los inquilinos");
        if (!acepta) {
            cambiarEstado(s, Estado.RECHAZADA, "Un inquilino ha denegado la solicitud");
            return;
        }
        s.getAprobaciones().add(inquilino);
        if (s.getAprobaciones().containsAll(s.getPiso().getInquilinos())) {
            cambiarEstado(s, Estado.PENDIENTE_CASERO, "Todos los inquilinos han aceptado");
        }
    }

    public synchronized void decidirCasero(int solicitudId, String casero, boolean acepta) {
        Solicitud s = buscarSolicitud(solicitudId);
        exigir(s.getPiso().getCasero().equals(casero), "No eres el casero de este piso");
        exigir(s.getEstado() == Estado.PENDIENTE_CASERO, "La solicitud no espera al casero");
        if (!acepta) {
            cambiarEstado(s, Estado.RECHAZADA, "El casero ha denegado la solicitud");
            return;
        }
        exigir(s.getPiso().getPlazasLibres() > 0, "El piso está completo");
        exigir(!tienePiso(s.getCandidato()), "El candidato ya vive en un piso");
        s.getPiso().getInquilinos().add(s.getCandidato());
        cambiarEstado(s, Estado.ACEPTADA, "El casero ha aceptado la solicitud");

        for (Solicitud otra : solicitudes) {
            if (!otra.isActiva()) continue;
            if (otra.getCandidato().equals(s.getCandidato())) {
                cambiarEstado(otra, Estado.RECHAZADA, "El candidato ya tiene piso");
            } else if (otra.getPiso().getId() == s.getPiso().getId() && s.getPiso().getPlazasLibres() == 0) {
                cambiarEstado(otra, Estado.RECHAZADA, "El piso se ha completado");
            } else if (otra.getPiso().getId() == s.getPiso().getId() && otra.getEstado() == Estado.PENDIENTE_CASERO) {
                cambiarEstado(otra, Estado.PENDIENTE_INQUILINOS, "Falta la aceptación del nuevo inquilino");
            }
        }
    }

    public synchronized void escribir(int solicitudId, String autor, String texto) {
        Solicitud s = buscarSolicitud(solicitudId);
        comprobarAccesoChat(s, autor);
        s.getChat().add(new Mensaje(autor, texto));
    }

    public synchronized List<Mensaje> leerChat(int solicitudId, String usuario) {
        Solicitud s = buscarSolicitud(solicitudId);
        comprobarAccesoChat(s, usuario);
        return List.copyOf(s.getChat());
    }

    private void cambiarEstado(Solicitud s, Estado nuevo, String aviso) {
        s.setEstado(nuevo);
        s.getChat().add(new Mensaje("Sistema", aviso));
    }

    private static void exigir(boolean condicion, String motivo) {
        if (!condicion) throw new ReglaNegocioException(motivo);
    }

    private boolean tienePiso(String usuario) {
        return pisos.stream().anyMatch(p -> p.getInquilinos().contains(usuario));
    }

    private void comprobarAccesoChat(Solicitud s, String usuario) {
        exigir(s.getCandidato().equals(usuario)
                || s.getPiso().getCasero().equals(usuario)
                || s.getPiso().getInquilinos().contains(usuario), "No tienes acceso a este chat");
    }
}