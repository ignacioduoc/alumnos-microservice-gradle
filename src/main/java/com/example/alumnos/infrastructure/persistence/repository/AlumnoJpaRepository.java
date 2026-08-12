package com.example.alumnos.infrastructure.persistence.repository;

import com.example.alumnos.infrastructure.persistence.entity.AlumnoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlumnoJpaRepository extends JpaRepository<AlumnoEntity, Long> {

    boolean existsByEmail(String email);

    boolean existsByCodigo(String codigo);
}