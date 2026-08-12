package com.example.alumnos.application.service;

import com.example.alumnos.application.exception.AlumnoDuplicateException;
import com.example.alumnos.application.exception.AlumnoNotFoundException;
import com.example.alumnos.application.usecase.ActualizarAlumnoUseCase;
import com.example.alumnos.application.usecase.CrearAlumnoUseCase;
import com.example.alumnos.application.usecase.EliminarAlumnoUseCase;
import com.example.alumnos.application.usecase.ListarAlumnosUseCase;
import com.example.alumnos.application.usecase.ObtenerAlumnoUseCase;
import com.example.alumnos.domain.model.Alumno;
import com.example.alumnos.domain.repository.AlumnoRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Servicio de aplicacion que orquesta los casos de uso.
 * Depende exclusivamente del puerto del dominio (AlumnoRepository),
 * nunca de Spring Data JPA ni de infraestructura.
 */
@Service
public class AlumnoService
        implements ListarAlumnosUseCase, ObtenerAlumnoUseCase,
                   CrearAlumnoUseCase, ActualizarAlumnoUseCase, EliminarAlumnoUseCase {

    private final AlumnoRepository alumnoRepository;

    public AlumnoService(AlumnoRepository alumnoRepository) {
        this.alumnoRepository = alumnoRepository;
    }

    @Override
    public List<Alumno> listarTodos() {
        return alumnoRepository.findAll();
    }

    @Override
    public Alumno obtenerPorId(Long id) {
        return alumnoRepository.findById(id)
                .orElseThrow(() -> new AlumnoNotFoundException(id));
    }

    @Override
    public Alumno crear(Alumno alumno) {
        validarUnicidad(alumno);
        return alumnoRepository.save(alumno);
    }

    @Override
    public Alumno actualizar(Long id, Alumno alumno) {
        Alumno existente = obtenerPorId(id);
        validarUnicidadParaActualizacion(existente, alumno);
        return alumnoRepository.save(new Alumno(id, alumno.getNombre(),
                alumno.getApellido(), alumno.getEmail(), alumno.getCodigo()));
    }

    @Override
    public void eliminar(Long id) {
        obtenerPorId(id);
        alumnoRepository.deleteById(id);
    }

    private void validarUnicidad(Alumno alumno) {
        if (alumnoRepository.existsByEmail(alumno.getEmail())) {
            throw new AlumnoDuplicateException("email", alumno.getEmail());
        }
        if (alumnoRepository.existsByCodigo(alumno.getCodigo())) {
            throw new AlumnoDuplicateException("codigo", alumno.getCodigo());
        }
    }

    private void validarUnicidadParaActualizacion(Alumno existente, Alumno alumno) {
        if (!existente.getEmail().equals(alumno.getEmail())
                && alumnoRepository.existsByEmail(alumno.getEmail())) {
            throw new AlumnoDuplicateException("email", alumno.getEmail());
        }
        if (!existente.getCodigo().equals(alumno.getCodigo())
                && alumnoRepository.existsByCodigo(alumno.getCodigo())) {
            throw new AlumnoDuplicateException("codigo", alumno.getCodigo());
        }
    }
}