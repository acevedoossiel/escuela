package com.ossiel.escuela.services;

import com.ossiel.escuela.dto.datos.DatosAula;
import com.ossiel.escuela.dto.datos.DatosCurso;
import com.ossiel.escuela.dto.datos.DatosMaestro;
import com.ossiel.escuela.dto.grupos.GrupoRequest;
import com.ossiel.escuela.dto.grupos.GrupoResponse;
import com.ossiel.escuela.entities.Aula;
import com.ossiel.escuela.entities.Curso;
import com.ossiel.escuela.entities.Grupo;
import com.ossiel.escuela.entities.Maestro;
import com.ossiel.escuela.exceptions.ConflictoException;
import com.ossiel.escuela.exceptions.EntidadRelacionadaException;
import com.ossiel.escuela.exceptions.RecursoNoEncontradoException;
import com.ossiel.escuela.mappers.GrupoMapper;
import com.ossiel.escuela.repositories.AulaRepository;
import com.ossiel.escuela.repositories.CursoRepository;
import com.ossiel.escuela.repositories.GrupoRepository;
import com.ossiel.escuela.repositories.HorarioRepository;
import com.ossiel.escuela.repositories.InscripcionRepository;
import com.ossiel.escuela.repositories.MaestroRepository;
import com.ossiel.escuela.services.grupos.GrupoServiceImpl;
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
class GrupoServiceImplTest {

    @Mock
    private GrupoRepository grupoRepository;

    @Mock
    private CursoRepository cursoRepository;

    @Mock
    private MaestroRepository maestroRepository;

    @Mock
    private AulaRepository aulaRepository;

    @Mock
    private HorarioRepository horarioRepository;

    @Mock
    private InscripcionRepository inscripcionRepository;

    @Mock
    private GrupoMapper grupoMapper;

    @InjectMocks
    private GrupoServiceImpl grupoService;

    @Test
    void registrar_datosValidos_registraGrupo() {
        // Arrange
        GrupoRequest request = new GrupoRequest(2L, 1L, 3L, "2026-01");
        Curso curso = Curso.builder().id(2L).nombre("Java").creditos(7).build();
        Maestro maestro = Maestro.builder().id(1L).nombre("Máximo").apellidoPaterno("Décimo").apellidoMaterno("Meridio").build();
        Aula aula = Aula.builder().id(3L).nombre("Aula 101").capacidad(30).build();
        Grupo grupoEntidad = Grupo.crear("2026-01");

        GrupoResponse responseEsperado = new GrupoResponse(
                1L,
                new DatosCurso("Java", "Datos del curso", 7),
                new DatosMaestro("Ossiel", "maximo@escuela.edu.mx", "9531233847"),
                new DatosAula("Aula 101", 30),
                List.of(),
                "2026-01"
        );

        when(cursoRepository.findById(2L)).thenReturn(Optional.of(curso));
        when(maestroRepository.findById(1L)).thenReturn(Optional.of(maestro));
        when(aulaRepository.findById(3L)).thenReturn(Optional.of(aula));
        when(grupoRepository.existsByCursoIdAndMaestroIdAndAulaIdAndPeriodo(2L, 1L, 3L, "2026-01")).thenReturn(false);
        when(grupoMapper.requestAEntidad(request, curso, maestro, aula)).thenReturn(grupoEntidad);
        when(grupoRepository.saveAndFlush(grupoEntidad)).thenReturn(grupoEntidad);
        when(grupoMapper.entidadAResponse(grupoEntidad)).thenReturn(responseEsperado);

        // Act
        GrupoResponse resultado = grupoService.registrar(request);

        // Assert
        assertNotNull(resultado);
        assertEquals("2026-01", resultado.periodo());
        verify(grupoRepository).saveAndFlush(grupoEntidad);
    }

    @Test
    void registrar_combinacionDuplicada_lanzaConflictoException() {
        // Arrange
        GrupoRequest request = new GrupoRequest(2L, 1L, 3L, "2026-01");
        Curso curso = Curso.builder().id(2L).build();
        Maestro maestro = Maestro.builder().id(1L).build();
        Aula aula = Aula.builder().id(3L).build();

        when(cursoRepository.findById(2L)).thenReturn(Optional.of(curso));
        when(maestroRepository.findById(1L)).thenReturn(Optional.of(maestro));
        when(aulaRepository.findById(3L)).thenReturn(Optional.of(aula));
        when(grupoRepository.existsByCursoIdAndMaestroIdAndAulaIdAndPeriodo(2L, 1L, 3L, "2026-01")).thenReturn(true);

        // Act & Assert
        assertThrows(ConflictoException.class, () -> grupoService.registrar(request));
        verify(grupoRepository, never()).saveAndFlush(any());
    }

    @Test
    void registrar_cursoInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        GrupoRequest request = new GrupoRequest(999L, 1L, 3L, "2026-01");
        when(cursoRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RecursoNoEncontradoException.class, () -> grupoService.registrar(request));
        verify(grupoRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_grupoExistente_retornaGrupoConHorarios() {
        // Arrange
        Long id = 1L;
        Grupo grupo = Grupo.builder().id(id).periodo("2026-01").build();
        GrupoResponse responseEsperado = new GrupoResponse(
                id,
                new DatosCurso("Java", "Curso de java", 7),
                new DatosMaestro("Ossiel Acevedo Herrera", "ossiel@escuela.edu.mx", "9531233847"),
                new DatosAula("Aula 101", 30),
                List.of("Lunes 08:00 - 10:00"),
                "2026-01"
        );

        when(grupoRepository.findById(id)).thenReturn(Optional.of(grupo));
        when(grupoMapper.entidadAResponse(grupo)).thenReturn(responseEsperado);

        // Act
        GrupoResponse resultado = grupoService.obtenerPorId(id);

        // Assert
        assertEquals(id, resultado.id());
        assertEquals(1, resultado.horarios().size());
        assertEquals("Lunes 08:00 - 10:00", resultado.horarios().get(0));
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        Long idInexistente = 999L;
        when(grupoRepository.findById(idInexistente)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RecursoNoEncontradoException.class, () -> grupoService.obtenerPorId(idInexistente));
    }

    @Test
    void listar_conGrupos_retornaLista() {
        // Arrange
        Grupo grupo1 = Grupo.crear("2026-01");
        Grupo grupo2 = Grupo.crear("2026-02");

        GrupoResponse resp1 = new GrupoResponse(1L, null, null, null, List.of(), "2026-01");
        GrupoResponse resp2 = new GrupoResponse(2L, null, null, null, List.of(), "2026-02");

        when(grupoRepository.findAll()).thenReturn(List.of(grupo1, grupo2));
        when(grupoMapper.entidadAResponse(grupo1)).thenReturn(resp1);
        when(grupoMapper.entidadAResponse(grupo2)).thenReturn(resp2);

        // Act
        List<GrupoResponse> resultado = grupoService.listar();

        // Assert
        assertEquals(2, resultado.size());
        assertEquals("2026-01", resultado.get(0).periodo());
        assertEquals("2026-02", resultado.get(1).periodo());
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {
        // Arrange
        when(grupoRepository.findAll()).thenThrow(new RuntimeException("Error de conexión"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> grupoService.listar());
    }

    @Test
    void actualizar_datosValidos_actualizaGrupo() {
        // Arrange
        Long id = 1L;
        Grupo grupo = Grupo.builder().id(id).periodo("2026-01").build();
        Curso curso = Curso.builder().id(2L).build();
        Maestro maestro = Maestro.builder().id(1L).build();
        Aula aula = Aula.builder().id(3L).build();

        GrupoRequest request = new GrupoRequest(2L, 1L, 3L, "2026-02");
        GrupoResponse responseEsperado = new GrupoResponse(id, null, null, null, List.of(), "2026-02");

        when(grupoRepository.findById(id)).thenReturn(Optional.of(grupo));
        when(cursoRepository.findById(2L)).thenReturn(Optional.of(curso));
        when(maestroRepository.findById(1L)).thenReturn(Optional.of(maestro));
        when(aulaRepository.findById(3L)).thenReturn(Optional.of(aula));
        when(grupoRepository.existsByCursoIdAndMaestroIdAndAulaIdAndPeriodoAndIdNot(2L, 1L, 3L, "2026-02", id)).thenReturn(false);
        when(grupoRepository.saveAndFlush(grupo)).thenReturn(grupo);
        when(grupoMapper.entidadAResponse(grupo)).thenReturn(responseEsperado);

        // Act
        GrupoResponse resultado = grupoService.actualizar(request, id);

        // Assert
        assertEquals("2026-02", resultado.periodo());
        verify(grupoRepository).saveAndFlush(grupo);
    }

    @Test
    void actualizar_combinacionDeOtroGrupo_lanzaConflictoException() {
        // Arrange
        Long id = 1L;
        Grupo grupo = Grupo.builder().id(id).periodo("2026-01").build();
        Curso curso = Curso.builder().id(2L).build();
        Maestro maestro = Maestro.builder().id(1L).build();
        Aula aula = Aula.builder().id(3L).build();

        GrupoRequest request = new GrupoRequest(2L, 1L, 3L, "2026-02");

        when(grupoRepository.findById(id)).thenReturn(Optional.of(grupo));
        when(cursoRepository.findById(2L)).thenReturn(Optional.of(curso));
        when(maestroRepository.findById(1L)).thenReturn(Optional.of(maestro));
        when(aulaRepository.findById(3L)).thenReturn(Optional.of(aula));
        when(grupoRepository.existsByCursoIdAndMaestroIdAndAulaIdAndPeriodoAndIdNot(2L, 1L, 3L, "2026-02", id)).thenReturn(true);

        // Act & Assert
        assertThrows(ConflictoException.class, () -> grupoService.actualizar(request, id));
        verify(grupoRepository, never()).saveAndFlush(any());
    }

    @Test
    void eliminar_sinInscripcionesNiHorarios_eliminaGrupo() {
        // Arrange
        Long id = 1L;
        Grupo grupo = Grupo.builder().id(id).periodo("2026-01").build();

        when(grupoRepository.findById(id)).thenReturn(Optional.of(grupo));
        when(inscripcionRepository.existsByGrupoId(id)).thenReturn(false);
        when(horarioRepository.existsByGrupoId(id)).thenReturn(false);

        // Act
        grupoService.eliminar(id);

        // Assert
        verify(grupoRepository).delete(grupo);
        verify(grupoRepository).flush();
    }

    @Test
    void eliminar_conInscripciones_lanzaEntidadRelacionadaException() {
        // Arrange
        Long id = 1L;
        Grupo grupo = Grupo.builder().id(id).periodo("2026-01").build();

        when(grupoRepository.findById(id)).thenReturn(Optional.of(grupo));
        when(inscripcionRepository.existsByGrupoId(id)).thenReturn(true);

        // Act & Assert
        assertThrows(EntidadRelacionadaException.class, () -> grupoService.eliminar(id));
        verify(grupoRepository, never()).delete(any());
        verify(grupoRepository, never()).flush();
    }

    @Test
    void eliminar_conHorarios_lanzaEntidadRelacionadaException() {
        // Arrange
        Long id = 1L;
        Grupo grupo = Grupo.builder().id(id).periodo("2026-01").build();

        when(grupoRepository.findById(id)).thenReturn(Optional.of(grupo));
        when(inscripcionRepository.existsByGrupoId(id)).thenReturn(false);
        when(horarioRepository.existsByGrupoId(id)).thenReturn(true);

        // Act & Assert
        assertThrows(EntidadRelacionadaException.class, () -> grupoService.eliminar(id));
        verify(grupoRepository, never()).delete(any());
        verify(grupoRepository, never()).flush();
    }
}