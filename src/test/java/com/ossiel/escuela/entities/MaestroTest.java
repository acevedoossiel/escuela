package com.ossiel.escuela.entities;

import com.ossiel.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MaestroTest {

    @Test
    void crear_datosValidos_retornaMaestroConDatosSinEspacios() {
        // Arrange
        String nombre = "  Héctor  ";
        String apellidoPaterno = "  Ramírez  ";
        String apellidoMaterno = "  Soto  ";
        String email = "  HECTOR@ESCUELA.EDU.MX  ";
        String telefono = "9531234567";

        // Act
        Maestro maestro = Maestro.crear(nombre, apellidoPaterno, apellidoMaterno, email, telefono);

        // Assert
        assertEquals("Héctor", maestro.getNombre());
        assertEquals("Ramírez", maestro.getApellidoPaterno());
        assertEquals("Soto", maestro.getApellidoMaterno());
        assertEquals("hector@escuela.edu.mx", maestro.getEmail());
        assertEquals("9531234567", maestro.getTelefono());
    }

    @Test
    void crear_emailVacio_lanzaDatoInvalidoException() {
        // Arrange & Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> Maestro.crear("Héctor", "Ramírez", "Soto", "   ", "9531234567"));
    }

    @Test
    void actualizar_datosValidos_actualizaCampos() {
        // Arrange
        Maestro maestro = Maestro.crear("Héctor", "Ramírez", "Soto", "hector@escuela.edu.mx", "9531234567");

        // Act
        maestro.actualizar("  Moisés ", " García ", " López ", "  MOISES@ESCUELA.EDU.MX ", "9537654321");

        // Assert
        assertEquals("Moisés", maestro.getNombre());
        assertEquals("García", maestro.getApellidoPaterno());
        assertEquals("López", maestro.getApellidoMaterno());
        assertEquals("moises@escuela.edu.mx", maestro.getEmail());
        assertEquals("9537654321", maestro.getTelefono());
    }

    @Test
    void actualizar_telefonoInvalido_lanzaDatoInvalidoException() {
        // Arrange
        Maestro maestro = Maestro.crear("Héctor", "Ramírez", "Soto", "hector@escuela.edu.mx", "9531234567");

        // Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> maestro.actualizar("Héctor", "Ramírez", "Soto", "hector@escuela.edu.mx", "123"));
    }

    @Test
    void obtenerNombreCompleto_datosValidos_retornaNombreCompletoConcatenado() {
        // Arrange
        Maestro maestro = Maestro.crear("Héctor", "Ramírez", "Soto", "hector@escuela.edu.mx", "9531234567");

        // Act
        String nombreCompleto = maestro.obtenerNombreCompleto();

        // Assert
        assertEquals("Héctor Ramírez Soto", nombreCompleto);
    }
}