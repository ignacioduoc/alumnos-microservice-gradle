package com.example.alumnos.infrastructure.persistence.adapter;

import com.example.alumnos.domain.model.Alumno;
import com.example.alumnos.domain.repository.AlumnoRepository;
import com.example.alumnos.infrastructure.persistence.entity.AlumnoEntity;
import com.example.alumnos.infrastructure.persistence.repository.AlumnoJpaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Adaptador que implementa el puerto del dominio (AlumnoRepository)
 * usando Spring Data JPA. La capa de dominio y la de aplicacion solo
 * conocen la interfaz, no esta clase.
 */
@Component
public class AlumnoRepositoryAdapter implements AlumnoRepository {

    private final AlumnoJpaRepository jpaRepository;

    public AlumnoRepositoryAdapter(AlumnoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Alumno> findAll() {
        return jpaRepository.findAll().stream()
                .map(AlumnoEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<Alumno> findById(Long id) {
        return jpaRepository.findById(id)
                .map(AlumnoEntity::toDomain);
    }

    @Override
    public Alumno save(Alumno alumno) {
        return jpaRepository.save(AlumnoEntity.fromDomain(alumno)).toDomain();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    @Override
    public boolean existsByCodigo(String codigo) {
        return jpaRepository.existsByCodigo(codigo);
    }
}