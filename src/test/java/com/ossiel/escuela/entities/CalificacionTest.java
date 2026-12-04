package com.ossiel.escuela.entities;

import com.ossiel.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CalificacionTest {

    @Test
    void crear_valorValido_retornaCalificacion() {
        // Arrange
        BigDecimal valor = new BigDecimal("9.50");

        // Act
        Calificacion calificacion = Calificacion.crear(valor);

        // Assert
        assertEquals(new BigDecimal("9.50"), calificacion.getCalificacion());
        assertEquals(LocalDate.now(), calificacion.getFechaRegistro());
    }

    @Test
    void crear_valorNulo_lanzaDatoInvalidoException() {
        // Arrange & Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> Calificacion.crear(null));
    }

    @Test
    void crear_valorFueraDeRango_lanzaDatoInvalidoException() {
        // Arrange
        BigDecimal valorMayorADiez = new BigDecimal("10.50");

        // Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> Calificacion.crear(valorMayorADiez));
    }

    @Test
    void actualizar_valorValido_actualizaCalificacion() {
        // Arrange
        Calificacion calificacion = Calificacion.crear(new BigDecimal("8.00"));
        Inscripcion inscripcion = Inscripcion.crear();

        // Act
        calificacion.actualizar(inscripcion, new BigDecimal("9.80"));

        // Assert
        assertEquals(new BigDecimal("9.80"), calificacion.getCalificacion());
        assertEquals(inscripcion, calificacion.getInscripcion());
        assertEquals(LocalDate.now(), calificacion.getFechaRegistro());
    }

    @Test
    void actualizar_valorNulo_lanzaDatoInvalidoException() {
        // Arrange
        Calificacion calificacion = Calificacion.crear(new BigDecimal("8.00"));
        Inscripcion inscripcion = Inscripcion.crear();

        // Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> calificacion.actualizar(inscripcion, null));
    }

    @Test
    void asignarDatosInscripcion_inscripcionNula_lanzaDatoInvalidoException() {
        // Arrange
        Calificacion calificacion = Calificacion.crear(new BigDecimal("8.00"));

        // Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> calificacion.asignarDatosInscripcion(null));
    }
}