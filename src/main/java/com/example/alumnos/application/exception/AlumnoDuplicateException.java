package com.example.alumnos.application.exception;

public class AlumnoDuplicateException extends RuntimeException {

    public AlumnoDuplicateException(String campo, String valor) {
        super("Ya existe un alumno con " + campo + " '" + valor + "'");
    }
}