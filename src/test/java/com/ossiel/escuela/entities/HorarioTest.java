package com.ossiel.escuela.entities;

import com.ossiel.escuela.enums.DiaSemana;
import com.ossiel.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HorarioTest {

    @Test
    void crear_horaInicioMenorQueHoraFin_retornaHorario() {
        // Arrange
        DiaSemana dia = DiaSemana.LUNES;
        String horaInicio = "08:00";
        String horaFin = "10:00";

        // Act
        Horario horario = Horario.crear(dia, horaInicio, horaFin);

        // Assert
        assertEquals(DiaSemana.LUNES, horario.getDiaSemana());
        assertEquals("08:00", horario.getHoraInicio());
        assertEquals("10:00", horario.getHoraFin());
    }

    @Test
    void crear_horaInicioMayorOIgualQueHoraFin_lanzaDatoInvalidoException() {
        // Arrange & Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> Horario.crear(DiaSemana.LUNES, "10:00", "08:00"));
        assertThrows(DatoInvalidoException.class,
                () -> Horario.crear(DiaSemana.LUNES, "10:00", "10:00"));
    }

    @Test
    void actualizar_rangoValido_actualizaHorario() {
        // Arrange
        Horario horario = Horario.crear(DiaSemana.LUNES, "08:00", "10:00");
        Grupo grupo = Grupo.crear("2026-01");

        // Act
        horario.actualizar(grupo, DiaSemana.MIERCOLES, "11:00", "13:00");

        // Assert
        assertEquals(grupo, horario.getGrupo());
        assertEquals(DiaSemana.MIERCOLES, horario.getDiaSemana());
        assertEquals("11:00", horario.getHoraInicio());
        assertEquals("13:00", horario.getHoraFin());
    }

    @Test
    void actualizar_horaInicioMayorAHoraFin_lanzaDatoInvalidoException() {
        // Arrange
        Horario horario = Horario.crear(DiaSemana.LUNES, "08:00", "10:00");
        Grupo grupo = Grupo.crear("2026-01");

        // Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> horario.actualizar(grupo, DiaSemana.MARTES, "14:00", "12:00"));
    }

    @Test
    void asignarDatosGrupo_grupoNulo_lanzaDatoInvalidoException() {
        // Arrange
        Horario horario = Horario.crear(DiaSemana.LUNES, "08:00", "10:00");

        // Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> horario.asignarDatosGrupo(null));
    }
}