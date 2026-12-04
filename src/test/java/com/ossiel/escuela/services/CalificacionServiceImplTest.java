package com.ossiel.escuela.services;

import com.ossiel.escuela.dto.calificaciones.CalificacionRequest;
import com.ossiel.escuela.dto.calificaciones.CalificacionResponse;
import com.ossiel.escuela.entities.Calificacion;
import com.ossiel.escuela.entities.Inscripcion;
import com.ossiel.escuela.exceptions.ConflictoException;
import com.ossiel.escuela.exceptions.RecursoNoEncontradoException;
import com.ossiel.escuela.mappers.CalificacionMapper;
import com.ossiel.escuela.repositories.CalificacionRepository;
import com.ossiel.escuela.repositories.InscripcionRepository;
import com.ossiel.escuela.services.calificaciones.CalificacionServiceImpl;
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
class CalificacionServiceImplTest {

    @Mock
    private CalificacionRepository calificacionRepository;

    @Mock
    private InscripcionRepository inscripcionRepository;

    @Mock
    private CalificacionMapper calificacionMapper;

    @InjectMocks
    private CalificacionServiceImpl calificacionService;

    @Test
    void registrar_datosValidos_registraCalificacion() {
        // Arrange
        CalificacionRequest request = new CalificacionRequest(15L, new BigDecimal("8.50"));
        Inscripcion inscripcion = Inscripcion.builder().id(15L).build();
        Calificacion calificacionEntidad = Calificacion.crear(new BigDecimal("8.50"));

        CalificacionResponse responseEsperado = new CalificacionResponse(
                1L, null, new BigDecimal("8.50"), "04/12/2026"
        );

        when(inscripcionRepository.findById(15L)).thenReturn(Optional.of(inscripcion));
        when(calificacionRepository.existsByInscripcionId(15L)).thenReturn(false);
        when(calificacionMapper.requestAEntidad(request, inscripcion)).thenReturn(calificacionEntidad);
        when(calificacionRepository.saveAndFlush(calificacionEntidad)).thenReturn(calificacionEntidad);
        when(calificacionMapper.entidadAResponse(calificacionEntidad)).thenReturn(responseEsperado);

        // Act
        CalificacionResponse resultado = calificacionService.registrar(request);

        // Assert
        assertNotNull(resultado);
        assertEquals(new BigDecimal("8.50"), resultado.calificacion());
        assertEquals(calificacionEntidad, inscripcion.getCalificacion());
        verify(calificacionRepository).saveAndFlush(calificacionEntidad);
    }

    @Test
    void registrar_inscripcionYaCalificada_lanzaConflictoException() {
        // Arrange
        CalificacionRequest request = new CalificacionRequest(15L, new BigDecimal("8.50"));
        Inscripcion inscripcion = Inscripcion.builder().id(15L).build();

        when(inscripcionRepository.findById(15L)).thenReturn(Optional.of(inscripcion));
        when(calificacionRepository.existsByInscripcionId(15L)).thenReturn(true);

        // Act & Assert
        assertThrows(ConflictoException.class, () -> calificacionService.registrar(request));
        verify(calificacionRepository, never()).saveAndFlush(any());
    }

    @Test
    void registrar_inscripcionInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        CalificacionRequest request = new CalificacionRequest(999L, new BigDecimal("8.50"));
        when(inscripcionRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RecursoNoEncontradoException.class, () -> calificacionService.registrar(request));
        verify(calificacionRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_calificacionExistente_retornaCalificacion() {
        // Arrange
        Long id = 1L;
        Calificacion calificacion = Calificacion.builder()
                .id(id)
                .calificacion(new BigDecimal("9.00"))
                .build();
        CalificacionResponse responseEsperado = new CalificacionResponse(
                id, null, new BigDecimal("9.00"), "04/12/2026"
        );

        when(calificacionRepository.findById(id)).thenReturn(Optional.of(calificacion));
        when(calificacionMapper.entidadAResponse(calificacion)).thenReturn(responseEsperado);

        // Act
        CalificacionResponse resultado = calificacionService.obtenerPorId(id);

        // Assert
        assertEquals(id, resultado.id());
        assertEquals(new BigDecimal("9.00"), resultado.calificacion());
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        Long idInexistente = 999L;
        when(calificacionRepository.findById(idInexistente)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RecursoNoEncontradoException.class, () -> calificacionService.obtenerPorId(idInexistente));
    }

    @Test
    void listar_conCalificaciones_retornaLista() {
        // Arrange
        Calificacion c1 = Calificacion.crear(new BigDecimal("8.50"));
        Calificacion c2 = Calificacion.crear(new BigDecimal("9.50"));

        CalificacionResponse resp1 = new CalificacionResponse(1L, null, new BigDecimal("8.50"), "04/12/2026");
        CalificacionResponse resp2 = new CalificacionResponse(2L, null, new BigDecimal("9.50"), "04/12/2026");

        when(calificacionRepository.findAll()).thenReturn(List.of(c1, c2));
        when(calificacionMapper.entidadAResponse(c1)).thenReturn(resp1);
        when(calificacionMapper.entidadAResponse(c2)).thenReturn(resp2);

        // Act
        List<CalificacionResponse> resultado = calificacionService.listar();

        // Assert
        assertEquals(2, resultado.size());
        assertEquals(new BigDecimal("8.50"), resultado.get(0).calificacion());
        assertEquals(new BigDecimal("9.50"), resultado.get(1).calificacion());
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {
        // Arrange
        when(calificacionRepository.findAll()).thenThrow(new RuntimeException("Error de conexión"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> calificacionService.listar());
    }

    @Test
    void actualizar_valorValido_actualizaCalificacion() {
        // Arrange
        Long id = 1L;
        Inscripcion inscripcion = Inscripcion.builder().id(15L).build();
        Calificacion calificacion = Calificacion.builder()
                .id(id)
                .calificacion(new BigDecimal("8.00"))
                .inscripcion(inscripcion)
                .build();

        CalificacionRequest request = new CalificacionRequest(15L, new BigDecimal("9.80"));
        CalificacionResponse responseEsperado = new CalificacionResponse(
                id, null, new BigDecimal("9.80"), "04/12/2026"
        );

        when(calificacionRepository.findById(id)).thenReturn(Optional.of(calificacion));
        when(inscripcionRepository.findById(15L)).thenReturn(Optional.of(inscripcion));
        when(calificacionRepository.existsByInscripcionIdAndIdNot(15L, id)).thenReturn(false);
        when(calificacionRepository.saveAndFlush(calificacion)).thenReturn(calificacion);
        when(calificacionMapper.entidadAResponse(calificacion)).thenReturn(responseEsperado);

        // Act
        CalificacionResponse resultado = calificacionService.actualizar(request, id);

        // Assert
        assertEquals(new BigDecimal("9.80"), resultado.calificacion());
        verify(calificacionRepository).saveAndFlush(calificacion);
    }

    @Test
    void actualizar_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        Long idInexistente = 999L;
        CalificacionRequest request = new CalificacionRequest(15L, new BigDecimal("9.80"));
        when(calificacionRepository.findById(idInexistente)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RecursoNoEncontradoException.class, () -> calificacionService.actualizar(request, idInexistente));
        verify(calificacionRepository, never()).saveAndFlush(any());
    }

    @Test
    void eliminar_calificacionExistente_eliminaCalificacion() {
        // Arrange
        Long id = 1L;
        Inscripcion inscripcion = Inscripcion.builder().id(15L).build();
        Calificacion calificacion = Calificacion.builder()
                .id(id)
                .calificacion(new BigDecimal("9.00"))
                .inscripcion(inscripcion)
                .build();
        inscripcion.asignarDatosCalificacion(calificacion);

        when(calificacionRepository.findById(id)).thenReturn(Optional.of(calificacion));

        // Act
        calificacionService.eliminar(id);

        // Assert
        assertNull(inscripcion.getCalificacion());
        verify(calificacionRepository).delete(calificacion);
        verify(calificacionRepository).flush();
    }

    @Test
    void eliminar_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        Long idInexistente = 999L;
        when(calificacionRepository.findById(idInexistente)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RecursoNoEncontradoException.class, () -> calificacionService.eliminar(idInexistente));
        verify(calificacionRepository, never()).delete(any());
    }
}