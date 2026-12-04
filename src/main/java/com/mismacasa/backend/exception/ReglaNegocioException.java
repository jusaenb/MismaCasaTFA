package com.mismacasa.backend.exception;

public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String motivo) {
        super(motivo);
    }
}
