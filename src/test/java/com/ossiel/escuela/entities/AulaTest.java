package com.ossiel.escuela.entities;

import com.ossiel.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AulaTest {

    @Test
    void crear_datosValidos_retornaAula() {
        // Arrange
        String nombre = "  Aula A-101  ";
        Integer capacidad = 35;

        // Act
        Aula aula = Aula.crear(nombre, capacidad);

        // Assert
        assertEquals("Aula A-101", aula.getNombre());
        assertEquals(35, aula.getCapacidad());
    }

    @Test
    void crear_capacidadNoPositiva_lanzaDatoInvalidoException() {
        // Arrange & Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> Aula.crear("Aula A-101", 0));
    }

    @Test
    void actualizar_datosValidos_actualizaCampos() {
        // Arrange
        Aula aula = Aula.crear("Aula A-101", 35);

        // Act
        aula.actualizar("  Laboratorio B-202  ", 40);

        // Assert
        assertEquals("Laboratorio B-202", aula.getNombre());
        assertEquals(40, aula.getCapacidad());
    }

    @Test
    void actualizar_nombreVacio_lanzaDatoInvalidoException() {
        // Arrange
        Aula aula = Aula.crear("Aula A-101", 35);

        // Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> aula.actualizar("   ", 35));
    }
}