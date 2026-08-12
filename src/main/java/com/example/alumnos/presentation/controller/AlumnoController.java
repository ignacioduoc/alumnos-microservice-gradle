package com.example.alumnos.presentation.controller;

import com.example.alumnos.application.usecase.ActualizarAlumnoUseCase;
import com.example.alumnos.application.usecase.CrearAlumnoUseCase;
import com.example.alumnos.application.usecase.EliminarAlumnoUseCase;
import com.example.alumnos.application.usecase.ListarAlumnosUseCase;
import com.example.alumnos.application.usecase.ObtenerAlumnoUseCase;
import com.example.alumnos.domain.model.Alumno;
import com.example.alumnos.presentation.dto.AlumnoRequest;
import com.example.alumnos.presentation.dto.AlumnoResponse;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/alumnos")
public class AlumnoController {

    private final ListarAlumnosUseCase listarAlumnos;
    private final ObtenerAlumnoUseCase obtenerAlumno;
    private final CrearAlumnoUseCase crearAlumno;
    private final ActualizarAlumnoUseCase actualizarAlumno;
    private final EliminarAlumnoUseCase eliminarAlumno;

    public AlumnoController(ListarAlumnosUseCase listarAlumnos,
                            ObtenerAlumnoUseCase obtenerAlumno,
                            CrearAlumnoUseCase crearAlumno,
                            ActualizarAlumnoUseCase actualizarAlumno,
                            EliminarAlumnoUseCase eliminarAlumno) {
        this.listarAlumnos = listarAlumnos;
        this.obtenerAlumno = obtenerAlumno;
        this.crearAlumno = crearAlumno;
        this.actualizarAlumno = actualizarAlumno;
        this.eliminarAlumno = eliminarAlumno;
    }

    @GetMapping
    public ResponseEntity<List<AlumnoResponse>> listar() {
        List<AlumnoResponse> alumnos = listarAlumnos.listarTodos().stream()
                .map(AlumnoResponse::fromDomain)
                .toList();
        return ResponseEntity.ok(alumnos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlumnoResponse> obtener(@PathVariable Long id) {
        Alumno alumno = obtenerAlumno.obtenerPorId(id);
        return ResponseEntity.ok(AlumnoResponse.fromDomain(alumno));
    }

    @PostMapping
    public ResponseEntity<AlumnoResponse> crear(@Valid @RequestBody AlumnoRequest request) {
        Alumno creado = crearAlumno.crear(new Alumno(null,
                request.nombre(), request.apellido(), request.email(), request.codigo()));
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .location(URI.create("/api/alumnos/" + creado.getId()))
                .body(AlumnoResponse.fromDomain(creado));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AlumnoResponse> actualizar(@PathVariable Long id,
                                                     @Valid @RequestBody AlumnoRequest request) {
        Alumno actualizado = actualizarAlumno.actualizar(id, new Alumno(null,
                request.nombre(), request.apellido(), request.email(), request.codigo()));
        return ResponseEntity.ok(AlumnoResponse.fromDomain(actualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        eliminarAlumno.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}