package com.example.alumnos.domain.repository;

import com.example.alumnos.domain.model.Alumno;
import java.util.List;
import java.util.Optional;

/**
 * Puerto del repositorio de alumnos.
 * Pertenece al dominio; la implementacion concreta (adaptador JPA)
 * se encuentra en la capa de infraestructura.
 */
public interface AlumnoRepository {

    List<Alumno> findAll();

    Optional<Alumno> findById(Long id);

    Alumno save(Alumno alumno);

    void deleteById(Long id);

    boolean existsByEmail(String email);

    boolean existsByCodigo(String codigo);
}