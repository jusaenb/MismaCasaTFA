package com.mismacasa.backend.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Solicitud {
    private final int id;
    private final String candidato;
    private final Piso piso;
    private Estado estado;
    private final Set<String> aprobaciones = new HashSet<>();
    private final List<Mensaje> chat = new ArrayList<>();

    public Solicitud(int id, String candidato, Piso piso) {
        this.id = id;
        this.candidato = candidato;
        this.piso = piso;
    }

    public int getId() { return id; }
    public String getCandidato() { return candidato; }
    public Piso getPiso() { return piso; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public Set<String> getAprobaciones() { return aprobaciones; }
    public List<Mensaje> getChat() { return chat; }
    public boolean isActiva() {
        return estado == Estado.PENDIENTE_INQUILINOS || estado == Estado.PENDIENTE_CASERO;
    }
}
