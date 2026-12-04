package com.ossiel.escuela.services;

import com.ossiel.escuela.dto.inscripciones.InscripcionRequest;
import com.ossiel.escuela.dto.inscripciones.InscripcionResponse;
import com.ossiel.escuela.entities.Alumno;
import com.ossiel.escuela.entities.Grupo;
import com.ossiel.escuela.entities.Inscripcion;
import com.ossiel.escuela.exceptions.ConflictoException;
import com.ossiel.escuela.exceptions.EntidadRelacionadaException;
import com.ossiel.escuela.exceptions.RecursoNoEncontradoException;
import com.ossiel.escuela.mappers.InscripcionMapper;
import com.ossiel.escuela.repositories.AlumnoRepository;
import com.ossiel.escuela.repositories.CalificacionRepository;
import com.ossiel.escuela.repositories.GrupoRepository;
import com.ossiel.escuela.repositories.InscripcionRepository;
import com.ossiel.escuela.services.inscripciones.InscripcionServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InscripcionServiceImplTest {

    @Mock
    private InscripcionRepository inscripcionRepository;

    @Mock
    private AlumnoRepository alumnoRepository;

    @Mock
    private GrupoRepository grupoRepository;

    @Mock
    private CalificacionRepository calificacionRepository;

    @Mock
    private InscripcionMapper inscripcionMapper;

    @InjectMocks
    private InscripcionServiceImpl inscripcionService;

    @Test
    void registrar_datosValidos_registraInscripcion() {
        // Arrange
        InscripcionRequest request = new InscripcionRequest(10L, 5L);
        Alumno alumno = Alumno.builder().id(10L).nombre("Ossiel").apellidoPaterno("Acevedo").apellidoMaterno("Herrera").build();
        Grupo grupo = Grupo.builder().id(5L).periodo("2026-01").build();
        Inscripcion inscripcionEntidad = Inscripcion.crear();
        inscripcionEntidad.actualizar(alumno, grupo);

        InscripcionResponse responseEsperado = new InscripcionResponse(
                1L, null, null, null, "03/12/2026"
        );

        when(alumnoRepository.findById(10L)).thenReturn(Optional.of(alumno));
        when(grupoRepository.findById(5L)).thenReturn(Optional.of(grupo));
        when(inscripcionRepository.existsByAlumnoIdAndGrupoId(10L, 5L)).thenReturn(false);
        when(inscripcionMapper.requestAEntidad(request, alumno, grupo)).thenReturn(inscripcionEntidad);
        when(inscripcionRepository.saveAndFlush(inscripcionEntidad)).thenReturn(inscripcionEntidad);
        when(inscripcionMapper.entidadAResponse(inscripcionEntidad)).thenReturn(responseEsperado);

        // Act
        InscripcionResponse resultado = inscripcionService.registrar(request);

        // Assert
        assertNotNull(resultado);
        assertEquals(1L, resultado.id());
        assertNull(resultado.calificacion());
        verify(inscripcionRepository).saveAndFlush(inscripcionEntidad);
    }

    @Test
    void registrar_alumnoYGrupoDuplicados_lanzaConflictoException() {
        // Arrange
        InscripcionRequest request = new InscripcionRequest(10L, 5L);
        Alumno alumno = Alumno.builder().id(10L).build();
        Grupo grupo = Grupo.builder().id(5L).build();

        when(alumnoRepository.findById(10L)).thenReturn(Optional.of(alumno));
        when(grupoRepository.findById(5L)).thenReturn(Optional.of(grupo));
        when(inscripcionRepository.existsByAlumnoIdAndGrupoId(10L, 5L)).thenReturn(true);

        // Act & Assert
        assertThrows(ConflictoException.class, () -> inscripcionService.registrar(request));
        verify(inscripcionRepository, never()).saveAndFlush(any());
    }

    @Test
    void registrar_alumnoInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        InscripcionRequest request = new InscripcionRequest(999L, 5L);
        when(alumnoRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RecursoNoEncontradoException.class, () -> inscripcionService.registrar(request));
        verify(inscripcionRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_inscripcionExistente_retornaInscripcion() {
        // Arrange
        Long id = 1L;
        Inscripcion inscripcion = Inscripcion.builder().id(id).build();
        InscripcionResponse responseEsperado = new InscripcionResponse(
                id, null, null, null, "03/12/2026"
        );

        when(inscripcionRepository.findById(id)).thenReturn(Optional.of(inscripcion));
        when(inscripcionMapper.entidadAResponse(inscripcion)).thenReturn(responseEsperado);

        // Act
        InscripcionResponse resultado = inscripcionService.obtenerPorId(id);

        // Assert
        assertEquals(id, resultado.id());
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        Long idInexistente = 999L;
        when(inscripcionRepository.findById(idInexistente)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RecursoNoEncontradoException.class, () -> inscripcionService.obtenerPorId(idInexistente));
    }

    @Test
    void listar_conInscripciones_retornaLista() {
        // Arrange
        Inscripcion i1 = Inscripcion.builder().id(1L).build();
        Inscripcion i2 = Inscripcion.builder().id(2L).build();

        InscripcionResponse resp1 = new InscripcionResponse(1L, null, null, null, "03/12/2026");
        InscripcionResponse resp2 = new InscripcionResponse(2L, null, null, null, "03/12/2026");

        when(inscripcionRepository.findAll()).thenReturn(List.of(i1, i2));
        when(inscripcionMapper.entidadAResponse(i1)).thenReturn(resp1);
        when(inscripcionMapper.entidadAResponse(i2)).thenReturn(resp2);

        // Act
        List<InscripcionResponse> resultado = inscripcionService.listar();

        // Assert
        assertEquals(2, resultado.size());
        assertEquals(1L, resultado.get(0).id());
        assertEquals(2L, resultado.get(1).id());
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {
        // Arrange
        when(inscripcionRepository.findAll()).thenThrow(new RuntimeException("Error de conexión"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> inscripcionService.listar());
    }

    @Test
    void actualizar_otroGrupoValido_actualizaInscripcion() {
        // Arrange
        Long id = 1L;
        Inscripcion inscripcion = Inscripcion.builder().id(id).build();
        Alumno alumno = Alumno.builder().id(10L).build();
        Grupo nuevoGrupo = Grupo.builder().id(6L).build();

        InscripcionRequest request = new InscripcionRequest(10L, 6L);
        InscripcionResponse responseEsperado = new InscripcionResponse(id, null, null, null, "03/12/2026");

        when(inscripcionRepository.findById(id)).thenReturn(Optional.of(inscripcion));
        when(alumnoRepository.findById(10L)).thenReturn(Optional.of(alumno));
        when(grupoRepository.findById(6L)).thenReturn(Optional.of(nuevoGrupo));
        when(inscripcionRepository.existsByAlumnoIdAndGrupoIdAndIdNot(10L, 6L, id)).thenReturn(false);
        when(inscripcionRepository.saveAndFlush(inscripcion)).thenReturn(inscripcion);
        when(inscripcionMapper.entidadAResponse(inscripcion)).thenReturn(responseEsperado);

        // Act
        InscripcionResponse resultado = inscripcionService.actualizar(request, id);

        // Assert
        assertEquals(id, resultado.id());
        verify(inscripcionRepository).saveAndFlush(inscripcion);
    }

    @Test
    void actualizar_combinacionYaExistente_lanzaConflictoException() {
        // Arrange
        Long id = 1L;
        Inscripcion inscripcion = Inscripcion.builder().id(id).build();
        Alumno alumno = Alumno.builder().id(10L).build();
        Grupo otroGrupo = Grupo.builder().id(6L).build();

        InscripcionRequest request = new InscripcionRequest(10L, 6L);

        when(inscripcionRepository.findById(id)).thenReturn(Optional.of(inscripcion));
        when(alumnoRepository.findById(10L)).thenReturn(Optional.of(alumno));
        when(grupoRepository.findById(6L)).thenReturn(Optional.of(otroGrupo));
        when(inscripcionRepository.existsByAlumnoIdAndGrupoIdAndIdNot(10L, 6L, id)).thenReturn(true);

        // Act & Assert
        assertThrows(ConflictoException.class, () -> inscripcionService.actualizar(request, id));
        verify(inscripcionRepository, never()).saveAndFlush(any());
    }

    @Test
    void eliminar_sinCalificacion_eliminaInscripcion() {
        // Arrange
        Long id = 1L;
        Inscripcion inscripcion = Inscripcion.builder().id(id).build();

        when(inscripcionRepository.findById(id)).thenReturn(Optional.of(inscripcion));
        when(calificacionRepository.existsByInscripcionId(id)).thenReturn(false);

        // Act
        inscripcionService.eliminar(id);

        // Assert
        verify(inscripcionRepository).delete(inscripcion);
        verify(inscripcionRepository).flush();
    }

    @Test
    void eliminar_conCalificacion_lanzaEntidadRelacionadaException() {
        // Arrange
        Long id = 1L;
        Inscripcion inscripcion = Inscripcion.builder().id(id).build();

        when(inscripcionRepository.findById(id)).thenReturn(Optional.of(inscripcion));
        when(calificacionRepository.existsByInscripcionId(id)).thenReturn(true);

        // Act & Assert
        assertThrows(EntidadRelacionadaException.class, () -> inscripcionService.eliminar(id));
        verify(inscripcionRepository, never()).delete(any());
        verify(inscripcionRepository, never()).flush();
    }
}