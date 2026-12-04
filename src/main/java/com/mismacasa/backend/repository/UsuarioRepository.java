package com.mismacasa.backend.repository;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class UsuarioRepository {

    private final List<Map<String, Object>> usuarios = new ArrayList<>();
    private final AtomicLong secuenciaId = new AtomicLong(1);

    public UsuarioRepository() {
        // Usuarios de prueba precargados en memoria (contraseña: password123)
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hashPrueba = encoder.encode("password123");

        crear("Ana Estudiante", "estudiante@test.com", hashPrueba, LocalDate.of(2003, 5, 12), "ESTUDIANTE");
        crear("Carlos Casero", "casero@test.com", hashPrueba, LocalDate.of(1985, 9, 20), "CASERO");
    }

    public boolean existeEmail(String email) {
        return usuarios.stream()
                .anyMatch(u -> email.equalsIgnoreCase((String) u.get("email")));
    }

    public long crear(String nombre, String email, String hash, LocalDate fechaNac, String rol) {
        long id = secuenciaId.getAndIncrement();
        usuarios.add(Map.of(
                "id", id,
                "nombre", nombre,
                "email", email,
                "contrasena_hash", hash,
                "fecha_nac", fechaNac != null ? fechaNac.toString() : "",
                "rol", rol
        ));
        return id;
    }

    public Map<String, Object> buscarPorEmail(String email) {
        return usuarios.stream()
                .filter(u -> email.equalsIgnoreCase((String) u.get("email")))
                .findFirst()
                .orElse(null);
    }
}