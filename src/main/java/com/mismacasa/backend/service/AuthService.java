package com.mismacasa.backend.service;

import com.mismacasa.backend.repository.UsuarioRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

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
}