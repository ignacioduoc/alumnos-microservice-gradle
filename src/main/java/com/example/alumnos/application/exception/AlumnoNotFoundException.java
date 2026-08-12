package com.example.alumnos.application.exception;

public class AlumnoNotFoundException extends RuntimeException {

    public AlumnoNotFoundException(Long id) {
        super("Alumno con id " + id + " no encontrado");
    }
}