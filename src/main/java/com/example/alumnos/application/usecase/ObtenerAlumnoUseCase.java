package com.example.alumnos.application.usecase;

import com.example.alumnos.domain.model.Alumno;

public interface ObtenerAlumnoUseCase {

    Alumno obtenerPorId(Long id);
}