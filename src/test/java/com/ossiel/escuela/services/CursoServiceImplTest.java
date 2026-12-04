package com.ossiel.escuela.services;

import com.ossiel.escuela.dto.cursos.CursoRequest;
import com.ossiel.escuela.dto.cursos.CursoResponse;
import com.ossiel.escuela.entities.Curso;
import com.ossiel.escuela.exceptions.ConflictoException;
import com.ossiel.escuela.exceptions.EntidadRelacionadaException;
import com.ossiel.escuela.exceptions.RecursoNoEncontradoException;
import com.ossiel.escuela.mappers.CursoMapper;
import com.ossiel.escuela.repositories.CursoRepository;
import com.ossiel.escuela.repositories.GrupoRepository;
import com.ossiel.escuela.services.cursos.CursoServiceImpl;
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
class CursoServiceImplTest {

    @Mock
    private CursoMapper cursoMapper;

    @Mock
    private CursoRepository cursoRepository;

    @Mock
    private GrupoRepository grupoRepository;

    @InjectMocks
    private CursoServiceImpl cursoService;

    @Test
    void registrar_datosValidos_registraCurso() {
        // Arrange
        CursoRequest request = new CursoRequest("Java", "Curso de Java", 7);
        Curso cursoEntidad = Curso.crear("Java", "Curso de Java", 7);
        CursoResponse responseEsperado = new CursoResponse(1L, "Java", "Curso de Java", 7);

        when(cursoRepository.existsByNombreIgnoreCase("Java")).thenReturn(false);
        when(cursoMapper.requestAEntidad(request)).thenReturn(cursoEntidad);
        when(cursoRepository.saveAndFlush(cursoEntidad)).thenReturn(cursoEntidad);
        when(cursoMapper.entidadAResponse(cursoEntidad)).thenReturn(responseEsperado);

        // Act
        CursoResponse resultado = cursoService.registrar(request);

        // Assert
        assertNotNull(resultado);
        assertEquals("Java", resultado.nombre());
        assertEquals(7, resultado.creditos());
        verify(cursoRepository).saveAndFlush(cursoEntidad);
    }

    @Test
    void registrar_nombreDuplicado_lanzaConflictoException() {
        // Arrange
        CursoRequest request = new CursoRequest("Java", "Curso de Java", 7);
        when(cursoRepository.existsByNombreIgnoreCase("Java")).thenReturn(true);

        // Act & Assert
        assertThrows(ConflictoException.class, () -> cursoService.registrar(request));
        verify(cursoRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_cursoExistente_retornaCurso() {
        // Arrange
        Long id = 1L;
        Curso curso = Curso.builder()
                .id(id)
                .nombre("Java")
                .descripcion("Curso de Java")
                .creditos(7)
                .build();
        CursoResponse responseEsperado = new CursoResponse(id, "Java", "Curso de Java", 7);

        when(cursoRepository.findById(id)).thenReturn(Optional.of(curso));
        when(cursoMapper.entidadAResponse(curso)).thenReturn(responseEsperado);

        // Act
        CursoResponse resultado = cursoService.obtenerPorId(id);

        // Assert
        assertEquals(id, resultado.id());
        assertEquals("Java", resultado.nombre());
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        Long idInexistente = 999L;
        when(cursoRepository.findById(idInexistente)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RecursoNoEncontradoException.class, () -> cursoService.obtenerPorId(idInexistente));
    }

    @Test
    void listar_conCursos_retornaLista() {
        // Arrange
        Curso curso1 = Curso.crear("Java", "Curso de Java", 7);
        Curso curso2 = Curso.crear("Bases de Datos", "SQL y Oracle", 8);

        CursoResponse resp1 = new CursoResponse(1L, "Java", "Curso de Java", 7);
        CursoResponse resp2 = new CursoResponse(2L, "Bases de Datos", "SQL y Oracle", 8);

        when(cursoRepository.findAll()).thenReturn(List.of(curso1, curso2));
        when(cursoMapper.entidadAResponse(curso1)).thenReturn(resp1);
        when(cursoMapper.entidadAResponse(curso2)).thenReturn(resp2);

        // Act
        List<CursoResponse> resultado = cursoService.listar();

        // Assert
        assertEquals(2, resultado.size());
        assertEquals("Java", resultado.get(0).nombre());
        assertEquals("Bases de Datos", resultado.get(1).nombre());
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {
        // Arrange
        when(cursoRepository.findAll()).thenThrow(new RuntimeException("Error de conexión"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> cursoService.listar());
    }

    @Test
    void actualizar_mismoNombrePropio_noLanzaConflicto() {
        // Arrange
        Long id = 1L;
        Curso curso = Curso.builder()
                .id(id)
                .nombre("Java")
                .descripcion("Curso de Java")
                .creditos(7)
                .build();

        CursoRequest request = new CursoRequest("Java", "Curso de Java Avanzado", 8);
        CursoResponse responseEsperado = new CursoResponse(id, "Java", "Curso de Java Avanzado", 8);

        when(cursoRepository.findById(id)).thenReturn(Optional.of(curso));
        when(cursoRepository.existsByNombreIgnoreCaseAndIdNot("Java", id)).thenReturn(false);
        when(cursoRepository.saveAndFlush(curso)).thenReturn(curso);
        when(cursoMapper.entidadAResponse(curso)).thenReturn(responseEsperado);

        // Act
        CursoResponse resultado = cursoService.actualizar(request, id);

        // Assert
        assertEquals("Curso de Java Avanzado", resultado.descripcion());
        assertEquals(8, resultado.creditos());
        verify(cursoRepository).saveAndFlush(curso);
    }

    @Test
    void actualizar_nombreDeOtroCurso_lanzaConflictoException() {
        // Arrange
        Long id = 1L;
        Curso curso = Curso.builder()
                .id(id)
                .nombre("Java")
                .descripcion("Curso de Java")
                .creditos(7)
                .build();

        CursoRequest request = new CursoRequest("Bases de Datos", "SQL", 8);

        when(cursoRepository.findById(id)).thenReturn(Optional.of(curso));
        when(cursoRepository.existsByNombreIgnoreCaseAndIdNot("Bases de Datos", id)).thenReturn(true);

        // Act & Assert
        assertThrows(ConflictoException.class, () -> cursoService.actualizar(request, id));
        verify(cursoRepository, never()).saveAndFlush(any());
    }

    @Test
    void eliminar_sinGrupos_eliminaCurso() {
        // Arrange
        Long id = 1L;
        Curso curso = Curso.builder()
                .id(id)
                .nombre("Java")
                .descripcion("Curso de Java")
                .creditos(7)
                .build();

        when(cursoRepository.findById(id)).thenReturn(Optional.of(curso));
        when(grupoRepository.existsByCursoId(id)).thenReturn(false);

        // Act
        cursoService.eliminar(id);

        // Assert
        verify(cursoRepository).delete(curso);
        verify(cursoRepository).flush();
    }

    @Test
    void eliminar_conGrupos_lanzaEntidadRelacionadaException() {
        // Arrange
        Long id = 1L;
        Curso curso = Curso.builder()
                .id(id)
                .nombre("Java")
                .descripcion("Curso de Java")
                .creditos(7)
                .build();

        when(cursoRepository.findById(id)).thenReturn(Optional.of(curso));
        when(grupoRepository.existsByCursoId(id)).thenReturn(true);

        // Act & Assert
        assertThrows(EntidadRelacionadaException.class, () -> cursoService.eliminar(id));
        verify(cursoRepository, never()).delete(any());
        verify(cursoRepository, never()).flush();
    }
}