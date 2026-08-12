package com.example.alumnos.application.usecase;

import com.example.alumnos.domain.model.Alumno;

public interface ActualizarAlumnoUseCase {

    Alumno actualizar(Long id, Alumno alumno);
}