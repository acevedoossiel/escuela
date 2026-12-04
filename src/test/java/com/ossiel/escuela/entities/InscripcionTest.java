package com.ossiel.escuela.entities;

import com.ossiel.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class InscripcionTest {

    @Test
    void crear_alumnoYGrupoValidos_retornaInscripcionConFechaDeHoy() {
        // Arrange
        Alumno alumno = Alumno.crear("Ossiel", "Acevedo", "Herrera");
        Grupo grupo = new Grupo();

        // Act
        Inscripcion inscripcion = Inscripcion.crear();
        inscripcion.asignarDatosAlumno(alumno);
        inscripcion.asignarDatosGrupo(grupo);

        // Assert
        assertEquals(alumno, inscripcion.getAlumno());
        assertEquals(grupo, inscripcion.getGrupo());
        assertEquals(LocalDate.now(), inscripcion.getFechaInscripcion());
    }

    @Test
    void asignarDatosAlumno_alumnoNulo_lanzaDatoInvalidoException() {
        // Arrange
        Inscripcion inscripcion = Inscripcion.crear();

        // Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> inscripcion.asignarDatosAlumno(null));
    }

    @Test
    void asignarDatosGrupo_grupoNulo_lanzaDatoInvalidoException() {
        // Arrange
        Inscripcion inscripcion = Inscripcion.crear();

        // Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> inscripcion.asignarDatosGrupo(null));
    }

    @Test
    void actualizar_alumnoYGrupoValidos_actualizaRelaciones() {
        // Arrange
        Alumno alumnoInicial = Alumno.crear("Ossiel", "Acevedo", "Herrera");
        Grupo grupoInicial = new Grupo();
        Inscripcion inscripcion = Inscripcion.crear();
        inscripcion.actualizar(alumnoInicial, grupoInicial);

        Alumno alumnoNuevo = Alumno.crear("Alejandro", "López", "Pérez");
        Grupo grupoNuevo = new Grupo();

        // Act
        inscripcion.actualizar(alumnoNuevo, grupoNuevo);

        // Assert
        assertEquals(alumnoNuevo, inscripcion.getAlumno());
        assertEquals(grupoNuevo, inscripcion.getGrupo());
    }

    @Test
    void actualizar_alumnoNulo_lanzaDatoInvalidoException() {
        // Arrange
        Inscripcion inscripcion = Inscripcion.crear();
        Grupo grupo = new Grupo();

        // Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> inscripcion.actualizar(null, grupo));
    }
}