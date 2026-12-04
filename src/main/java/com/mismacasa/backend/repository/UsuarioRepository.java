package com.mismacasa.backend.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Map;

@Repository
public class UsuarioRepository {

    private final JdbcTemplate jdbc;

    public UsuarioRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public boolean existeEmail(String email) {
        Integer n = jdbc.queryForObject(
                "SELECT COUNT(*) FROM usuario WHERE email = ?", Integer.class, email);
        return n != null && n > 0;
    }

    public long crear(String nombre, String email, String hash, LocalDate fechaNac, String rol) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO usuario (nombre, email, contrasena_hash, fecha_nac, rol) VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, nombre);
            ps.setString(2, email);
            ps.setString(3, hash);
            ps.setObject(4, fechaNac);
            ps.setString(5, rol);
            return ps;
        }, keyHolder);

        long id = keyHolder.getKey().longValue();
        String tabla = rol.equals("CASERO") ? "casero" : "estudiante";
        jdbc.update("INSERT INTO " + tabla + " (id) VALUES (?)", id);
        return id;
    }
    public Map<String, Object> buscarPorEmail(String email) {
        var lista = jdbc.queryForList(
                "SELECT id, nombre, email, contrasena_hash, rol FROM usuario WHERE email = ?",
                email
        );
        return lista.isEmpty() ? null : lista.get(0);
    }
}