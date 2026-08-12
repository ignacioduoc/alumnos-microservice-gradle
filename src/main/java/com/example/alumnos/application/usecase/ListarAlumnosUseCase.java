package com.example.alumnos.application.usecase;

import com.example.alumnos.domain.model.Alumno;
import java.util.List;

public interface ListarAlumnosUseCase {

    List<Alumno> listarTodos();
}