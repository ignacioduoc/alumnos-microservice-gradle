package com.example.alumnos.domain.model;

import java.util.Objects;

/**
 * Modelo de dominio de un alumno.
 * Es un objeto puro de Java: no depende de Spring, JPA ni de ninguna
 * libreria de infraestructura.
 */
public class Alumno {

    private final Long id;
    private final String nombre;
    private final String apellido;
    private final String email;
    private final String codigo;

    public Alumno(Long id, String nombre, String apellido, String email, String codigo) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.codigo = codigo;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getEmail() {
        return email;
    }

    public String getCodigo() {
        return codigo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Alumno alumno = (Alumno) o;
        return Objects.equals(id, alumno.id)
                && Objects.equals(nombre, alumno.nombre)
                && Objects.equals(apellido, alumno.apellido)
                && Objects.equals(email, alumno.email)
                && Objects.equals(codigo, alumno.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nombre, apellido, email, codigo);
    }
}