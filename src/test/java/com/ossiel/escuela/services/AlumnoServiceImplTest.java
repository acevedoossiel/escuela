package com.ossiel.escuela.services;

import com.ossiel.escuela.dto.alumnos.AlumnoRequest;
import com.ossiel.escuela.dto.alumnos.AlumnoResponse;
import com.ossiel.escuela.entities.Alumno;
import com.ossiel.escuela.exceptions.EntidadRelacionadaException;
import com.ossiel.escuela.exceptions.RecursoNoEncontradoException;
import com.ossiel.escuela.mappers.AlumnoMapper;
import com.ossiel.escuela.repositories.AlumnoRepository;
import com.ossiel.escuela.repositories.InscripcionRepository;
import com.ossiel.escuela.services.alumnos.AlumnoServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlumnoServiceImplTest {

    @Mock
    private AlumnoRepository alumnoRepository;

    @Mock
    private AlumnoMapper alumnoMapper;

    @Mock
    private InscripcionRepository inscripcionRepository;

    @InjectMocks
    private AlumnoServiceImpl alumnoService;

    @Test
    void registrar_datosValidos_generaEmailYMatriculaYGuardaAlumno() {
        // Arrange
        AlumnoRequest request = new AlumnoRequest("Ossiel", "Acevedo", "Herrera");
        String emailGenerado = "tr.2026.ossiel.acevedo.herrera.acheos2601@escuela.com.mx";
        String matriculaGenerada = "ACHEOS2601";

        Alumno alumnoEntidad = Alumno.crear("Ossiel", "Acevedo", "Herrera");
        alumnoEntidad.asignarDatosAcademicos(emailGenerado, matriculaGenerada);

        AlumnoResponse responseEsperado = new AlumnoResponse(
                1L, "Ossiel Acevedo Herrera", emailGenerado, matriculaGenerada,
                "03/12/2026", List.of(), BigDecimal.ZERO
        );

        when(alumnoRepository.generarEmail("Ossiel", "Acevedo", "Herrera")).thenReturn(emailGenerado);
        when(alumnoRepository.generarMatricula("Ossiel", "Acevedo", "Herrera")).thenReturn(matriculaGenerada);
        when(alumnoMapper.requestAEntidad(request, emailGenerado, matriculaGenerada)).thenReturn(alumnoEntidad);
        when(alumnoRepository.saveAndFlush(alumnoEntidad)).thenReturn(alumnoEntidad);
        when(alumnoMapper.entidadAResponse(alumnoEntidad)).thenReturn(responseEsperado);

        // Act
        AlumnoResponse resultado = alumnoService.registrar(request);

        // Assert
        assertNotNull(resultado);
        assertEquals(emailGenerado, resultado.email());
        assertEquals(matriculaGenerada, resultado.matricula());
        verify(alumnoRepository).generarEmail("Ossiel", "Acevedo", "Herrera");
        verify(alumnoRepository).generarMatricula("Ossiel", "Acevedo", "Herrera");
        verify(alumnoRepository).saveAndFlush(alumnoEntidad);
    }

    @Test
    void registrar_errorEnRepositorio_propagaExcepcion() {
        // Arrange
        AlumnoRequest request = new AlumnoRequest("Ossiel", "Acevedo", "Herrera");
        when(alumnoRepository.generarEmail("Ossiel", "Acevedo", "Herrera"))
                .thenThrow(new RuntimeException("Error al invocar función de BD"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> alumnoService.registrar(request));
        verify(alumnoRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_alumnoExistente_retornaAlumno() {
        // Arrange
        Long id = 1L;
        Alumno alumno = Alumno.builder()
                .id(id)
                .nombre("Ossiel")
                .apellidoPaterno("Acevedo")
                .apellidoMaterno("Herrera")
                .email("ossiel@escuela.com.mx")
                .matricula("ACHEOS2601")
                .build();

        AlumnoResponse responseEsperado = new AlumnoResponse(
                id, "Ossiel Acevedo Herrera", "ossiel@escuela.com.mx", "ACHEOS2601",
                "03/12/2026", List.of(), BigDecimal.ZERO
        );

        when(alumnoRepository.findById(id)).thenReturn(Optional.of(alumno));
        when(alumnoMapper.entidadAResponse(alumno)).thenReturn(responseEsperado);

        // Act
        AlumnoResponse resultado = alumnoService.obtenerPorId(id);

        // Assert
        assertEquals(id, resultado.id());
        assertEquals("Ossiel Acevedo Herrera", resultado.nombre());
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        Long idInexistente = 999L;
        when(alumnoRepository.findById(idInexistente)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RecursoNoEncontradoException.class, () -> alumnoService.obtenerPorId(idInexistente));
    }

    @Test
    void listar_conAlumnos_retornaLista() {
        // Arrange
        Alumno alumno1 = Alumno.crear("Ossiel", "Acevedo", "Herrera");
        Alumno alumno2 = Alumno.crear("Alejandro", "López", "Pérez");

        AlumnoResponse resp1 = new AlumnoResponse(
                1L, "Ossiel Acevedo Herrera", "ossiel@escuela.com.mx", "ACHEOS2601",
                "03/12/2026", List.of(), BigDecimal.ZERO
        );
        AlumnoResponse resp2 = new AlumnoResponse(
                2L, "Alejandro López Pérez", "alejandro@escuela.com.mx", "LOPEAL2601",
                "03/12/2026", List.of(), BigDecimal.ZERO
        );

        when(alumnoRepository.findAll()).thenReturn(List.of(alumno1, alumno2));
        when(alumnoMapper.entidadAResponse(alumno1)).thenReturn(resp1);
        when(alumnoMapper.entidadAResponse(alumno2)).thenReturn(resp2);

        // Act
        List<AlumnoResponse> resultado = alumnoService.listar();

        // Assert
        assertEquals(2, resultado.size());
        assertEquals("Ossiel Acevedo Herrera", resultado.get(0).nombre());
        assertEquals("Alejandro López Pérez", resultado.get(1).nombre());
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {
        // Arrange
        when(alumnoRepository.findAll()).thenThrow(new RuntimeException("Fallo de conexión"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> alumnoService.listar());
    }

    @Test
    void actualizar_datosDistintos_regeneraEmailYMatriculaYGuarda() {
        // Arrange
        Long id = 1L;
        Alumno alumno = Alumno.builder()
                .id(id)
                .nombre("Ossiel")
                .apellidoPaterno("Acevedo")
                .apellidoMaterno("Herrera")
                .email("viejo@escuela.com.mx")
                .matricula("ACHEOS2601")
                .build();

        AlumnoRequest request = new AlumnoRequest("Alejandro", "López", "Pérez");
        String nuevoEmail = "tr.2026.alejandro.lopez.perez.lopeal2601@escuela.com.mx";
        String nuevaMatricula = "LOPEAL2601";

        AlumnoResponse responseEsperado = new AlumnoResponse(
                id, "Alejandro López Pérez", nuevoEmail, nuevaMatricula,
                "03/12/2026", List.of(), BigDecimal.ZERO
        );

        when(alumnoRepository.findById(id)).thenReturn(Optional.of(alumno));
        when(alumnoRepository.generarEmail("Alejandro", "López", "Pérez")).thenReturn(nuevoEmail);
        when(alumnoRepository.generarMatricula("Alejandro", "López", "Pérez")).thenReturn(nuevaMatricula);
        when(alumnoRepository.saveAndFlush(alumno)).thenReturn(alumno);
        when(alumnoMapper.entidadAResponse(alumno)).thenReturn(responseEsperado);

        // Act
        AlumnoResponse resultado = alumnoService.actualizar(request, id);

        // Assert
        assertEquals("Alejandro López Pérez", resultado.nombre());
        assertEquals(nuevoEmail, resultado.email());
        assertEquals(nuevaMatricula, resultado.matricula());
        verify(alumnoRepository).saveAndFlush(alumno);
    }

    @Test
    void actualizar_mismosDatos_noRegeneraNiGuarda() {
        // Arrange
        Long id = 1L;
        Alumno alumno = Alumno.builder()
                .id(id)
                .nombre("Ossiel")
                .apellidoPaterno("Acevedo")
                .apellidoMaterno("Herrera")
                .email("ossiel@escuela.com.mx")
                .matricula("ACHEOS2601")
                .build();

        AlumnoRequest request = new AlumnoRequest("Ossiel", "Acevedo", "Herrera");
        AlumnoResponse responseEsperado = new AlumnoResponse(
                id, "Ossiel Acevedo Herrera", "ossiel@escuela.com.mx", "ACHEOS2601",
                "03/12/2026", List.of(), BigDecimal.ZERO
        );

        when(alumnoRepository.findById(id)).thenReturn(Optional.of(alumno));
        when(alumnoMapper.entidadAResponse(alumno)).thenReturn(responseEsperado);

        // Act
        AlumnoResponse resultado = alumnoService.actualizar(request, id);

        // Assert
        assertEquals(id, resultado.id());
        verify(alumnoRepository, never()).generarEmail(any(), any(), any());
        verify(alumnoRepository, never()).generarMatricula(any(), any(), any());
        verify(alumnoRepository, never()).saveAndFlush(any());
    }

    @Test
    void actualizar_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        Long idInexistente = 999L;
        AlumnoRequest request = new AlumnoRequest("Ossiel", "Acevedo", "Herrera");
        when(alumnoRepository.findById(idInexistente)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RecursoNoEncontradoException.class, () -> alumnoService.actualizar(request, idInexistente));
        verify(alumnoRepository, never()).saveAndFlush(any());
    }

    @Test
    void eliminar_sinInscripciones_eliminaAlumno() {
        // Arrange
        Long id = 1L;
        Alumno alumno = Alumno.builder()
                .id(id)
                .nombre("Ossiel")
                .apellidoPaterno("Acevedo")
                .apellidoMaterno("Herrera")
                .build();

        when(alumnoRepository.findById(id)).thenReturn(Optional.of(alumno));
        when(inscripcionRepository.existsByAlumnoId(id)).thenReturn(false);

        // Act
        alumnoService.eliminar(id);

        // Assert
        verify(alumnoRepository).delete(alumno);
        verify(alumnoRepository).flush();
    }

    @Test
    void eliminar_conInscripciones_lanzaEntidadRelacionadaException() {
        // Arrange
        Long id = 1L;
        Alumno alumno = Alumno.builder()
                .id(id)
                .nombre("Ossiel")
                .apellidoPaterno("Acevedo")
                .apellidoMaterno("Herrera")
                .build();

        when(alumnoRepository.findById(id)).thenReturn(Optional.of(alumno));
        when(inscripcionRepository.existsByAlumnoId(id)).thenReturn(true);

        // Act & Assert
        assertThrows(EntidadRelacionadaException.class, () -> alumnoService.eliminar(id));
        verify(alumnoRepository, never()).delete(any());
        verify(alumnoRepository, never()).flush();
    }

    @Test
    void eliminar_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        Long idInexistente = 999L;
        when(alumnoRepository.findById(idInexistente)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RecursoNoEncontradoException.class, () -> alumnoService.eliminar(idInexistente));
        verify(alumnoRepository, never()).delete(any());
    }
}