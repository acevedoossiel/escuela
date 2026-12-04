package com.ossiel.escuela.entities;

import com.ossiel.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CursoTest {

    @Test
    void crear_datosValidos_retornaCurso() {
        // Arrange
        String nombre = "  Programación Orientada a Objetos  ";
        String descripcion = "Fundamentos de POO en Java";
        Integer creditos = 8;

        // Act
        Curso curso = Curso.crear(nombre, descripcion, creditos);

        // Assert
        assertEquals("Programación Orientada a Objetos", curso.getNombre());
        assertEquals("Fundamentos de POO en Java", curso.getDescripcion());
        assertEquals(8, curso.getCreditos());
    }

    @Test
    void crear_creditosNoPositivos_lanzaDatoInvalidoException() {
        // Arrange & Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> Curso.crear("Bases de Datos", "SQL y modelado", 0));
    }

    @Test
    void actualizar_datosValidos_actualizaCampos() {
        // Arrange
        Curso curso = Curso.crear("Bases de Datos", "SQL básico", 6);

        // Act
        curso.actualizar("  Bases de Datos Avanzadas  ", "Optimización y PL/SQL", 8);

        // Assert
        assertEquals("Bases de Datos Avanzadas", curso.getNombre());
        assertEquals("Optimización y PL/SQL", curso.getDescripcion());
        assertEquals(8, curso.getCreditos());
    }

    @Test
    void actualizar_nombreVacio_lanzaDatoInvalidoException() {
        // Arrange
        Curso curso = Curso.crear("Bases de Datos", "SQL básico", 6);

        // Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> curso.actualizar("   ", "Descripción", 6));
    }
}