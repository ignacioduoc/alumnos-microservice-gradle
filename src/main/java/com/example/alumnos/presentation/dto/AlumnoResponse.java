package com.example.alumnos.presentation.dto;

import com.example.alumnos.domain.model.Alumno;

public record AlumnoResponse(Long id, String nombre, String apellido, String email, String codigo) {

    public static AlumnoResponse fromDomain(Alumno alumno) {
        return new AlumnoResponse(
                alumno.getId(), alumno.getNombre(), alumno.getApellido(),
                alumno.getEmail(), alumno.getCodigo());
    }
}