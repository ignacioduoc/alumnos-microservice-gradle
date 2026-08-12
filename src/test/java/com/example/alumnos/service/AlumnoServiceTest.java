package com.example.alumnos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.alumnos.application.exception.AlumnoDuplicateException;
import com.example.alumnos.application.exception.AlumnoNotFoundException;
import com.example.alumnos.application.service.AlumnoService;
import com.example.alumnos.domain.model.Alumno;
import com.example.alumnos.domain.repository.AlumnoRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AlumnoServiceTest {

    @Mock
    private AlumnoRepository alumnoRepository;

    private AlumnoService alumnoService;

    @BeforeEach
    void setUp() {
        alumnoService = new AlumnoService(alumnoRepository);
    }

    private Alumno alumnoPersistido() {
        return new Alumno(1L, "Juan", "Perez", "juan.perez@duocuc.cl", "jperez");
    }

    @Test
    void crearAlumnoExitosoPersisteYDevuelveConId() {
        Alumno nuevo = new Alumno(null, "Juan", "Perez", "juan.perez@duocuc.cl", "jperez");
        when(alumnoRepository.existsByEmail(nuevo.getEmail())).thenReturn(false);
        when(alumnoRepository.existsByCodigo(nuevo.getCodigo())).thenReturn(false);
        when(alumnoRepository.save(nuevo)).thenReturn(alumnoPersistido());

        Alumno resultado = alumnoService.crear(nuevo);

        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getNombre()).isEqualTo("Juan");
        verify(alumnoRepository).save(nuevo);
    }

    @Test
    void crearConEmailDuplicadoLanzaConflicto() {
        Alumno nuevo = new Alumno(null, "Juan", "Perez", "juan.perez@duocuc.cl", "jperez");
        when(alumnoRepository.existsByEmail(nuevo.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> alumnoService.crear(nuevo))
                .isInstanceOf(AlumnoDuplicateException.class)
                .hasMessageContaining("email");
        verify(alumnoRepository, never()).save(any());
    }

    @Test
    void crearConCodigoDuplicadoLanzaConflicto() {
        Alumno nuevo = new Alumno(null, "Juan", "Perez", "nuevo.juan@duocuc.cl", "jperez");
        when(alumnoRepository.existsByEmail(nuevo.getEmail())).thenReturn(false);
        when(alumnoRepository.existsByCodigo(nuevo.getCodigo())).thenReturn(true);

        assertThatThrownBy(() -> alumnoService.crear(nuevo))
                .isInstanceOf(AlumnoDuplicateException.class)
                .hasMessageContaining("codigo");
        verify(alumnoRepository, never()).save(any());
    }

    @Test
    void listarTodosDevuelveListaDeAlumnos() {
        when(alumnoRepository.findAll()).thenReturn(List.of(alumnoPersistido()));

        List<Alumno> resultado = alumnoService.listarTodos();

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getNombre()).isEqualTo("Juan");
    }

    @Test
    void obtenerPorIdExistenteDevuelveAlumno() {
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumnoPersistido()));

        Alumno resultado = alumnoService.obtenerPorId(1L);

        assertThat(resultado).isEqualTo(alumnoPersistido());
    }

    @Test
    void obtenerPorIdInexistenteLanzaNoEncontrado() {
        when(alumnoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> alumnoService.obtenerPorId(99L))
                .isInstanceOf(AlumnoNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void actualizarAlumnoExistenteReemplazaDatos() {
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumnoPersistido()));
        when(alumnoRepository.save(any(Alumno.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Alumno cambios = new Alumno(null, "Juan Carlos", "Perez",
                "juan.perez@duocuc.cl", "jperez");
        Alumno resultado = alumnoService.actualizar(1L, cambios);

        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getNombre()).isEqualTo("Juan Carlos");
        verify(alumnoRepository).save(any(Alumno.class));
    }

    @Test
    void actualizarConEmailDuplicadoDeOtroAlumnoLanzaConflicto() {
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumnoPersistido()));
        when(alumnoRepository.existsByEmail("otro@duocuc.cl")).thenReturn(true);

        Alumno cambios = new Alumno(null, "Juan", "Perez", "otro@duocuc.cl", "jperez");

        assertThatThrownBy(() -> alumnoService.actualizar(1L, cambios))
                .isInstanceOf(AlumnoDuplicateException.class)
                .hasMessageContaining("email");
        verify(alumnoRepository, never()).save(any());
    }

    @Test
    void actualizarConCodigoDuplicadoDeOtroAlumnoLanzaConflicto() {
        Alumno persistido = new Alumno(1L, "Juan", "Perez", "unico.juan@duocuc.cl", "jperez");
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(persistido));
        when(alumnoRepository.existsByCodigo("otro_codigo")).thenReturn(true);

        Alumno cambios = new Alumno(null, "Juan", "Perez", "unico.juan@duocuc.cl", "otro_codigo");

        assertThatThrownBy(() -> alumnoService.actualizar(1L, cambios))
                .isInstanceOf(AlumnoDuplicateException.class)
                .hasMessageContaining("codigo");
        verify(alumnoRepository, never()).save(any());
    }

    @Test
    void actualizarAlumnoInexistenteLanzaNoEncontrado() {
        when(alumnoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> alumnoService.actualizar(99L, alumnoPersistido()))
                .isInstanceOf(AlumnoNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void eliminarAlumnoExistenteLlamaADelete() {
        when(alumnoRepository.findById(1L)).thenReturn(Optional.of(alumnoPersistido()));

        alumnoService.eliminar(1L);

        verify(alumnoRepository).deleteById(1L);
    }

    @Test
    void eliminarAlumnoInexistenteLanzaNoEncontrado() {
        when(alumnoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> alumnoService.eliminar(99L))
                .isInstanceOf(AlumnoNotFoundException.class);
        verify(alumnoRepository, never()).deleteById(anyLong());
    }
}