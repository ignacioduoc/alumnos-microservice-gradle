package com.example.alumnos.infrastructure.persistence.entity;

import com.example.alumnos.domain.model.Alumno;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Entidad JPA. Es un detalle de infraestructura: el dominio nunca
 * conoce esta clase.
 */
@Entity
@Table(name = "alumnos",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_alumno_email", columnNames = "email"),
                @UniqueConstraint(name = "uk_alumno_codigo", columnNames = "codigo")
        })
public class AlumnoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String apellido;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false, unique = true, length = 50)
    private String codigo;

    protected AlumnoEntity() {
    }

    private AlumnoEntity(Long id, String nombre, String apellido, String email, String codigo) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.codigo = codigo;
    }

    public static AlumnoEntity fromDomain(Alumno alumno) {
        return new AlumnoEntity(
                alumno.getId(), alumno.getNombre(), alumno.getApellido(),
                alumno.getEmail(), alumno.getCodigo());
    }

    public Alumno toDomain() {
        return new Alumno(id, nombre, apellido, email, codigo);
    }
}