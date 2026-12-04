package com.mismacasa.backend.model;

import java.util.*;

public class Piso {
    private final String casero;
    private final int plazas;
    private final Set<String> inquilinos = new HashSet<>();
    private final int id;

    public Piso(int id, String casero, int plazas) {
        this.id = id;
        this.casero = casero;
        this.plazas = plazas;
    }

    public int getId() { return id; }
    public String getCasero() { return casero; }
    public int getPlazas() { return plazas; }
    public Set<String> getInquilinos() { return inquilinos; }
    public int getPlazasLibres() { return plazas - inquilinos.size(); }
}

