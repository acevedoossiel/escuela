package com.ossiel.escuela.entities;

import com.ossiel.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GrupoTest {

    @Test
    void crear_datosValidos_retornaGrupo() {
        // Arrange
        String periodo = "2026-01";

        // Act
        Grupo grupo = Grupo.crear(periodo);

        // Assert
        assertEquals("2026-01", grupo.getPeriodo());
    }

    @Test
    void crear_periodoNulo_lanzaDatoInvalidoException() {
        // Arrange & Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> Grupo.crear(null));
    }

    @Test
    void actualizar_datosValidos_actualizaCampos() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");
        Curso curso = Curso.crear("Programación", "Curso base", 8);
        Maestro maestro = Maestro.crear("Héctor", "Ramírez", "Soto", "hector@escuela.edu.mx", "9531234567");
        Aula aula = Aula.crear("Aula A-101", 30);

        // Act
        grupo.actualizar(curso, maestro, aula, "2026-02");

        // Assert
        assertEquals(curso, grupo.getCurso());
        assertEquals(maestro, grupo.getMaestro());
        assertEquals(aula, grupo.getAula());
        assertEquals("2026-02", grupo.getPeriodo());
    }

    @Test
    void actualizar_periodoVacio_lanzaDatoInvalidoException() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");
        Curso curso = Curso.crear("Programación", "Curso base", 8);
        Maestro maestro = Maestro.crear("Héctor", "Ramírez", "Soto", "hector@escuela.edu.mx", "9531234567");
        Aula aula = Aula.crear("Aula A-101", 30);

        // Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> grupo.actualizar(curso, maestro, aula, "   "));
    }

    @Test
    void asignarCurso_cursoNulo_lanzaDatoInvalidoException() {
        // Arrange
        Grupo grupo = Grupo.crear("2026-01");

        // Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> grupo.asignarCurso(null));
    }
}