package com.ossiel.escuela.services;

import com.ossiel.escuela.dto.aulas.AulaRequest;
import com.ossiel.escuela.dto.aulas.AulaResponse;
import com.ossiel.escuela.entities.Aula;
import com.ossiel.escuela.exceptions.ConflictoException;
import com.ossiel.escuela.exceptions.EntidadRelacionadaException;
import com.ossiel.escuela.exceptions.RecursoNoEncontradoException;
import com.ossiel.escuela.mappers.AulaMapper;
import com.ossiel.escuela.repositories.AulaRepository;
import com.ossiel.escuela.repositories.GrupoRepository;
import com.ossiel.escuela.services.aulas.AulaServiceImpl;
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
class AulaServiceImplTest {

    @Mock
    private AulaMapper aulaMapper;

    @Mock
    private AulaRepository aulaRepository;

    @Mock
    private GrupoRepository grupoRepository;

    @InjectMocks
    private AulaServiceImpl aulaService;

    @Test
    void registrar_datosValidos_registraAula() {
        // Arrange
        AulaRequest request = new AulaRequest("Aula 101", 30);
        Aula aulaEntidad = Aula.crear("Aula 101", 30);
        AulaResponse responseEsperado = new AulaResponse(1L, "Aula 101", 30);

        when(aulaRepository.existsByNombreIgnoreCase("Aula 101")).thenReturn(false);
        when(aulaMapper.requestAEntidad(request)).thenReturn(aulaEntidad);
        when(aulaRepository.saveAndFlush(aulaEntidad)).thenReturn(aulaEntidad);
        when(aulaMapper.entidadAResponse(aulaEntidad)).thenReturn(responseEsperado);

        // Act
        AulaResponse resultado = aulaService.registrar(request);

        // Assert
        assertNotNull(resultado);
        assertEquals("Aula 101", resultado.nombre());
        assertEquals(30, resultado.capacidad());
        verify(aulaRepository).saveAndFlush(aulaEntidad);
    }

    @Test
    void registrar_nombreDuplicado_lanzaConflictoException() {
        // Arrange
        AulaRequest request = new AulaRequest("Aula 101", 30);
        when(aulaRepository.existsByNombreIgnoreCase("Aula 101")).thenReturn(true);

        // Act & Assert
        assertThrows(ConflictoException.class, () -> aulaService.registrar(request));
        verify(aulaRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_aulaExistente_retornaAula() {
        // Arrange
        Long id = 1L;
        Aula aula = Aula.builder()
                .id(id)
                .nombre("Aula 101")
                .capacidad(30)
                .build();
        AulaResponse responseEsperado = new AulaResponse(id, "Aula 101", 30);

        when(aulaRepository.findById(id)).thenReturn(Optional.of(aula));
        when(aulaMapper.entidadAResponse(aula)).thenReturn(responseEsperado);

        // Act
        AulaResponse resultado = aulaService.obtenerPorId(id);

        // Assert
        assertEquals(id, resultado.id());
        assertEquals("Aula 101", resultado.nombre());
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        Long idInexistente = 999L;
        when(aulaRepository.findById(idInexistente)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RecursoNoEncontradoException.class, () -> aulaService.obtenerPorId(idInexistente));
    }

    @Test
    void listar_conAulas_retornaLista() {
        // Arrange
        Aula aula1 = Aula.crear("Aula 101", 30);
        Aula aula2 = Aula.crear("Aula 102", 25);

        AulaResponse resp1 = new AulaResponse(1L, "Aula 101", 30);
        AulaResponse resp2 = new AulaResponse(2L, "Aula 102", 25);

        when(aulaRepository.findAll()).thenReturn(List.of(aula1, aula2));
        when(aulaMapper.entidadAResponse(aula1)).thenReturn(resp1);
        when(aulaMapper.entidadAResponse(aula2)).thenReturn(resp2);

        // Act
        List<AulaResponse> resultado = aulaService.listar();

        // Assert
        assertEquals(2, resultado.size());
        assertEquals("Aula 101", resultado.get(0).nombre());
        assertEquals("Aula 102", resultado.get(1).nombre());
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {
        // Arrange
        when(aulaRepository.findAll()).thenThrow(new RuntimeException("Error de conexión"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> aulaService.listar());
    }

    @Test
    void actualizar_mismoNombrePropio_noLanzaConflicto() {
        // Arrange
        Long id = 1L;
        Aula aula = Aula.builder()
                .id(id)
                .nombre("Aula 101")
                .capacidad(30)
                .build();

        AulaRequest request = new AulaRequest("Aula 101", 35);
        AulaResponse responseEsperado = new AulaResponse(id, "Aula 101", 35);

        when(aulaRepository.findById(id)).thenReturn(Optional.of(aula));
        when(aulaRepository.existsByNombreIgnoreCaseAndIdNot("Aula 101", id)).thenReturn(false);
        when(aulaRepository.saveAndFlush(aula)).thenReturn(aula);
        when(aulaMapper.entidadAResponse(aula)).thenReturn(responseEsperado);

        // Act
        AulaResponse resultado = aulaService.actualizar(request, id);

        // Assert
        assertEquals(35, resultado.capacidad());
        verify(aulaRepository).saveAndFlush(aula);
    }

    @Test
    void actualizar_nombreDeOtraAula_lanzaConflictoException() {
        // Arrange
        Long id = 1L;
        Aula aula = Aula.builder()
                .id(id)
                .nombre("Aula 101")
                .capacidad(30)
                .build();

        AulaRequest request = new AulaRequest("Aula 102", 30);

        when(aulaRepository.findById(id)).thenReturn(Optional.of(aula));
        when(aulaRepository.existsByNombreIgnoreCaseAndIdNot("Aula 102", id)).thenReturn(true);

        // Act & Assert
        assertThrows(ConflictoException.class, () -> aulaService.actualizar(request, id));
        verify(aulaRepository, never()).saveAndFlush(any());
    }

    @Test
    void eliminar_sinGrupos_eliminaAula() {
        // Arrange
        Long id = 1L;
        Aula aula = Aula.builder()
                .id(id)
                .nombre("Aula 101")
                .capacidad(30)
                .build();

        when(aulaRepository.findById(id)).thenReturn(Optional.of(aula));
        when(grupoRepository.existsByAulaId(id)).thenReturn(false);

        // Act
        aulaService.eliminar(id);

        // Assert
        verify(aulaRepository).delete(aula);
        verify(aulaRepository).flush();
    }

    @Test
    void eliminar_conGrupos_lanzaEntidadRelacionadaException() {
        // Arrange
        Long id = 1L;
        Aula aula = Aula.builder()
                .id(id)
                .nombre("Aula 101")
                .capacidad(30)
                .build();

        when(aulaRepository.findById(id)).thenReturn(Optional.of(aula));
        when(grupoRepository.existsByAulaId(id)).thenReturn(true);

        // Act & Assert
        assertThrows(EntidadRelacionadaException.class, () -> aulaService.eliminar(id));
        verify(aulaRepository, never()).delete(any());
        verify(aulaRepository, never()).flush();
    }
}