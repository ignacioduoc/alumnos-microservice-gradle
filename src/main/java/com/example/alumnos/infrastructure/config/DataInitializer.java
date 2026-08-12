package com.example.alumnos.infrastructure.config;

import com.example.alumnos.domain.model.Alumno;
import com.example.alumnos.domain.repository.AlumnoRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Carga alumnos iniciales de prueba al arrancar la aplicacion.
 * Usa el puerto del dominio, por lo que el seed no depende de JPA.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final AlumnoRepository alumnoRepository;

    public DataInitializer(AlumnoRepository alumnoRepository) {
        this.alumnoRepository = alumnoRepository;
    }

    @Override
    public void run(String... args) {
        if (alumnoRepository.findAll().isEmpty()) {
            List<Alumno> iniciales = List.of(
                    new Alumno(null, "Juan", "Perez", "juan.perez@duocuc.cl", "jperez"),
                    new Alumno(null, "Maria", "Gonzalez", "maria.gonzalez@duocuc.cl", "mgonzalez"),
                    new Alumno(null, "Carlos", "Rodriguez", "carlos.rodriguez@duocuc.cl", "crodriguez"),
                    new Alumno(null, "Ana", "Fernandez", "ana.fernandez@duocuc.cl", "afernandez"),
                    new Alumno(null, "Luis", "Martinez", "luis.martinez@duocuc.cl", "lmartinez")
            );
            iniciales.forEach(alumnoRepository::save);
        }
    }
}