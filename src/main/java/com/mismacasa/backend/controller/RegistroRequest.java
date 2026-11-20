package com.mismacasa.backend.controller;

import java.time.LocalDate;

public record RegistroRequest(String nombre, String email, String contrasena,
                              LocalDate fechaNac, String rol) {}