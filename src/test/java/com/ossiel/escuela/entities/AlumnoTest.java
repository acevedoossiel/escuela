package com.ossiel.escuela.entities;

import com.ossiel.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AlumnoTest {

    @Test
    void crear_datosValidos_retornaAlumnoConDatosSinEspacios() {
        // Arrange
        String nombre = "  Ossiel  ";
        String apellidoPaterno = "  Acevedo  ";
        String apellidoMaterno = "  Herrera  ";

        // Act
        Alumno alumno = Alumno.crear(nombre, apellidoPaterno, apellidoMaterno);

        // Assert
        assertEquals("Ossiel", alumno.getNombre());
        assertEquals("Acevedo", alumno.getApellidoPaterno());
        assertEquals("Herrera", alumno.getApellidoMaterno());
        assertEquals(LocalDate.now(), alumno.getFechaIngreso());
    }

    @Test
    void crear_nombreVacio_lanzaDatoInvalidoException() {
        // Arrange
        String nombre = "   ";
        String apellidoPaterno = "Acevedo";
        String apellidoMaterno = "Herrera";

        // Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> Alumno.crear(nombre, apellidoPaterno, apellidoMaterno));
    }

    @Test
    void cambioEnDatos_nombreDistinto_retornaTrue() {
        // Arrange
        Alumno alumno = Alumno.crear("Ossiel", "Acevedo", "Herrera");

        // Act
        boolean resultado = alumno.cambioEnDatos("Alejandro", "Acevedo", "Herrera");

        // Assert
        assertTrue(resultado);
    }

    @Test
    void cambioEnDatos_mismosDatos_retornaFalse() {
        // Arrange
        Alumno alumno = Alumno.crear("Ossiel", "Acevedo", "Herrera");

        // Act
        boolean resultado = alumno.cambioEnDatos("  Ossiel ", " Acevedo ", " Herrera ");

        // Assert
        assertFalse(resultado);
    }

    @Test
    void cambioEnDatos_apellidoPaternoVacio_lanzaDatoInvalidoException() {
        // Arrange
        Alumno alumno = Alumno.crear("Ossiel", "Acevedo", "Herrera");

        // Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> alumno.cambioEnDatos("Ossiel", "", "Herrera"));
    }

    @Test
    void asignarDatosAcademicos_datosValidos_asignaEmailEnMinusculasYMatriculaSinEspacios() {
        // Arrange
        Alumno alumno = Alumno.crear("Ossiel", "Acevedo", "Herrera");

        // Act
        alumno.asignarDatosAcademicos("  OSSIEL.ACEVEDO@ESCUELA.EDU.MX  ", "2020123456");

        // Assert
        assertEquals("ossiel.acevedo@escuela.edu.mx", alumno.getEmail());
        assertEquals("2020123456", alumno.getMatricula());
    }
    @Test
    void asignarDatosAcademicos_matriculaDeLongitudDistintaA10_lanzaDatoInvalidoException() {
        // Arrange
        Alumno alumno = Alumno.crear("Ossiel", "Acevedo", "Herrera");

        // Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> alumno.asignarDatosAcademicos("ossiel@escuela.edu.mx", "12345"));
    }

    @Test
    void actualizar_datosValidos_actualizaDatosPersonalesYAcademicos() {
        // Arrange
        Alumno alumno = Alumno.crear("Ossiel", "Acevedo", "Herrera");
        alumno.asignarDatosAcademicos("viejo@escuela.edu.mx", "2020000001");

        // Act
        alumno.actualizar("  Alejandro ", " López ", " Pérez ", "  NUEVO@ESCUELA.EDU.MX ", "2020000002");

        // Assert
        assertEquals("Alejandro", alumno.getNombre());
        assertEquals("López", alumno.getApellidoPaterno());
        assertEquals("Pérez", alumno.getApellidoMaterno());
        assertEquals("nuevo@escuela.edu.mx", alumno.getEmail());
        assertEquals("2020000002", alumno.getMatricula());
    }

    @Test
    void actualizar_emailVacio_lanzaDatoInvalidoException() {
        // Arrange
        Alumno alumno = Alumno.crear("Ossiel", "Acevedo", "Herrera");

        // Act & Assert
        assertThrows(DatoInvalidoException.class,
                () -> alumno.actualizar("Ossiel", "Acevedo", "Herrera", "   ", "2020123456"));
    }

    @Test
    void obtenerNombreCompleto_datosValidos_retornaNombreCompletoConcatenado() {
        // Arrange
        Alumno alumno = Alumno.crear("Ossiel", "Acevedo", "Herrera");

        // Act
        String nombreCompleto = alumno.obtenerNombreCompleto();

        // Assert
        assertEquals("Ossiel Acevedo Herrera", nombreCompleto);
    }

    @Test
    void calcularPromedio_conNulosYValores_ignoraNulos() {
        // Arrange
        Alumno alumno = Alumno.crear("Ossiel", "Acevedo", "Herrera");

        Inscripcion insc1 = Inscripcion.crear();
        insc1.asignarDatosCalificacion(Calificacion.crear(new BigDecimal("8.00")));

        Inscripcion insc2 = Inscripcion.crear();

        Inscripcion insc3 = Inscripcion.crear();
        insc3.asignarDatosCalificacion(Calificacion.crear(new BigDecimal("10.00")));

        alumno.getInscripciones().add(insc1);
        alumno.getInscripciones().add(insc2);
        alumno.getInscripciones().add(insc3);

        // Act
        BigDecimal promedio = alumno.calcularPromedio();

        // Assert
        assertEquals(new BigDecimal("9.00"), promedio);
    }

    @Test
    void calcularPromedio_resultadoConDecimales_redondeaADosDecimalesHalfUp() {
        // Arrange
        Alumno alumno = Alumno.crear("Ossiel", "Acevedo", "Herrera");

        Inscripcion insc1 = Inscripcion.crear();
        insc1.asignarDatosCalificacion(Calificacion.crear(new BigDecimal("8.33")));

        Inscripcion insc2 = Inscripcion.crear();
        insc2.asignarDatosCalificacion(Calificacion.crear(new BigDecimal("8.34")));

        alumno.getInscripciones().add(insc1);
        alumno.getInscripciones().add(insc2);

        // Act
        BigDecimal promedio = alumno.calcularPromedio();

        // Assert
        assertEquals(new BigDecimal("8.34"), promedio);
    }

    @Test
    void calcularPromedio_sinCalificaciones_retornaCero() {
        // Arrange
        Alumno alumno = Alumno.crear("Ossiel", "Acevedo", "Herrera");
        Inscripcion inscSinCalificacion = Inscripcion.crear();
        alumno.getInscripciones().add(inscSinCalificacion);

        // Act
        BigDecimal promedio = alumno.calcularPromedio();

        // Assert
        assertEquals(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), promedio);
    }
}