package com.mismacasa.backend.service;

import com.mismacasa.backend.repository.UsuarioRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Map;

@Service
public class AuthService {

    private final UsuarioRepository repo;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(UsuarioRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public long registrar(String nombre, String email, String contrasena,
                          LocalDate fechaNac, String rol) {
        if (nombre == null || nombre.isBlank() || email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Nombre o email no válidos");
        }
        if (contrasena == null || contrasena.length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres");
        }
        if (!"ESTUDIANTE".equals(rol) && !"CASERO".equals(rol)) {
            throw new IllegalArgumentException("Rol no válido");
        }
        if (repo.existeEmail(email)) {
            throw new IllegalStateException("Ya existe un usuario con ese email");
        }
        return repo.crear(nombre, email, encoder.encode(contrasena), fechaNac, rol);
    }
    public Map<String, Object> login(String email, String contrasena) {
        if (email == null || contrasena == null) {
            throw new IllegalArgumentException("Email y contraseña obligatorios");
        }

        Map<String, Object> usuario = repo.buscarPorEmail(email);
        if (usuario == null) {
            throw new IllegalArgumentException("Credenciales incorrectas");
        }

        // Cambia "contrasena_hash" por el nombre exacto de tu columna en schema.sql
        String hashGuardado = (String) usuario.get("contrasena_hash");
        if (!encoder.matches(contrasena, hashGuardado)) {
            throw new IllegalArgumentException("Credenciales incorrectas");
        }

        // Devolvemos los datos limpios sin la contraseña
        return Map.of(
                "id", usuario.get("id"),
                "nombre", usuario.get("nombre"),
                "email", usuario.get("email"),
                "rol", usuario.get("rol")
        );
    }
}