package com.ossiel.escuela.services;

import com.ossiel.escuela.dto.horarios.HorarioRequest;
import com.ossiel.escuela.dto.horarios.HorarioResponse;
import com.ossiel.escuela.entities.Aula;
import com.ossiel.escuela.entities.Curso;
import com.ossiel.escuela.entities.Grupo;
import com.ossiel.escuela.entities.Horario;
import com.ossiel.escuela.entities.Maestro;
import com.ossiel.escuela.enums.DiaSemana;
import com.ossiel.escuela.exceptions.ConflictoException;
import com.ossiel.escuela.exceptions.DatoInvalidoException;
import com.ossiel.escuela.exceptions.RecursoNoEncontradoException;
import com.ossiel.escuela.mappers.HorarioMapper;
import com.ossiel.escuela.repositories.GrupoRepository;
import com.ossiel.escuela.repositories.HorarioRepository;
import com.ossiel.escuela.services.horarios.HorarioServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HorarioServiceImplTest {

    @Mock
    private HorarioRepository horarioRepository;

    @Mock
    private GrupoRepository grupoRepository;

    @Spy
    private HorarioMapper horarioMapper = new HorarioMapper();

    @InjectMocks
    private HorarioServiceImpl horarioService;

    private Grupo crearGrupoConAulaYPeriodo(Long idGrupo, Long idAula, String periodo) {
        Aula aula = Aula.builder().id(idAula).nombre("Aula 101").capacidad(30).build();
        Curso curso = Curso.builder().id(1L).nombre("Java").creditos(7).build();
        Maestro maestro = Maestro.builder().id(1L).nombre("Máximo").apellidoPaterno("Décimo").apellidoMaterno("Meridio").build();

        return Grupo.builder()
                .id(idGrupo)
                .curso(curso)
                .maestro(maestro)
                .aula(aula)
                .periodo(periodo)
                .build();
    }

    @Test
    void registrar_datosValidos_registraHorario() {
        // Arrange
        Grupo grupo = crearGrupoConAulaYPeriodo(1L, 3L, "2026-01");
        HorarioRequest request = new HorarioRequest(1L, "Lunes", "08:00", "10:00");

        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));
        when(horarioRepository.existsByGrupoIdAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThan(
                1L, DiaSemana.LUNES, "10:00", "08:00")).thenReturn(false);
        when(horarioRepository.existsByGrupoAulaIdAndGrupoPeriodoAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThan(
                3L, "2026-01", DiaSemana.LUNES, "10:00", "08:00")).thenReturn(false);
        when(horarioRepository.saveAndFlush(any(Horario.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        HorarioResponse resultado = horarioService.registrar(request);

        // Assert
        assertNotNull(resultado);
        assertEquals("Lunes 08:00 - 10:00", resultado.horario());
        verify(horarioRepository).saveAndFlush(any(Horario.class));
    }

    @Test
    void registrar_mismoGrupoDatosIgualesExceptoPeriodo_registraExitosamente() {
        // Arrange
        Grupo grupoPeriodo2 = crearGrupoConAulaYPeriodo(2L, 3L, "2026-02");
        HorarioRequest request = new HorarioRequest(2L, "Lunes", "08:00", "10:00");

        when(grupoRepository.findById(2L)).thenReturn(Optional.of(grupoPeriodo2));
        when(horarioRepository.existsByGrupoIdAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThan(
                2L, DiaSemana.LUNES, "10:00", "08:00")).thenReturn(false);
        when(horarioRepository.existsByGrupoAulaIdAndGrupoPeriodoAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThan(
                3L, "2026-02", DiaSemana.LUNES, "10:00", "08:00")).thenReturn(false);
        when(horarioRepository.saveAndFlush(any(Horario.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        HorarioResponse resultado = horarioService.registrar(request);

        // Assert
        assertNotNull(resultado);
        assertEquals("Lunes 08:00 - 10:00", resultado.horario());
        verify(horarioRepository).saveAndFlush(any(Horario.class));
    }

    @Test
    void registrar_horaInicioMayorAHoraFin_lanzaDatoInvalidoException() {
        // Arrange
        Grupo grupo = crearGrupoConAulaYPeriodo(1L, 3L, "2026-01");
        HorarioRequest request = new HorarioRequest(1L, "Lunes", "10:00", "08:00");

        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));

        // Act & Assert
        assertThrows(DatoInvalidoException.class, () -> horarioService.registrar(request));
        verify(horarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void registrar_horaInicioIgualAHoraFin_lanzaDatoInvalidoException() {
        // Arrange
        Grupo grupo = crearGrupoConAulaYPeriodo(1L, 3L, "2026-01");
        HorarioRequest request = new HorarioRequest(1L, "Lunes", "10:00", "10:00");

        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));

        // Act & Assert
        assertThrows(DatoInvalidoException.class, () -> horarioService.registrar(request));
        verify(horarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void registrar_aulaOcupadaPorOtroGrupo_lanzaConflictoException() {
        // Arrange
        Grupo grupo = crearGrupoConAulaYPeriodo(1L, 3L, "2026-01");
        HorarioRequest request = new HorarioRequest(1L, "Lunes", "08:00", "10:00");

        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));
        when(horarioRepository.existsByGrupoIdAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThan(
                1L, DiaSemana.LUNES, "10:00", "08:00")).thenReturn(false);
        when(horarioRepository.existsByGrupoAulaIdAndGrupoPeriodoAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThan(
                3L, "2026-01", DiaSemana.LUNES, "10:00", "08:00")).thenReturn(true);

        // Act & Assert
        assertThrows(ConflictoException.class, () -> horarioService.registrar(request));
        verify(horarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void registrar_traslapeEnElMismoGrupo_lanzaConflictoException() {
        // Arrange
        Grupo grupo = crearGrupoConAulaYPeriodo(1L, 3L, "2026-01");
        HorarioRequest request = new HorarioRequest(1L, "Lunes", "09:00", "11:00");

        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));
        when(horarioRepository.existsByGrupoIdAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThan(
                1L, DiaSemana.LUNES, "11:00", "09:00")).thenReturn(true);

        // Act & Assert
        assertThrows(ConflictoException.class, () -> horarioService.registrar(request));
        verify(horarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void registrar_grupoInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        HorarioRequest request = new HorarioRequest(999L, "Lunes", "08:00", "10:00");
        when(grupoRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RecursoNoEncontradoException.class, () -> horarioService.registrar(request));
        verify(horarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_horarioExistente_retornaHorario() {
        // Arrange
        Long id = 1L;
        Grupo grupo = crearGrupoConAulaYPeriodo(1L, 3L, "2026-01");
        Horario horario = Horario.builder()
                .id(id)
                .grupo(grupo)
                .diaSemana(DiaSemana.LUNES)
                .horaInicio("08:00")
                .horaFin("10:00")
                .build();

        when(horarioRepository.findById(id)).thenReturn(Optional.of(horario));

        // Act
        HorarioResponse resultado = horarioService.obtenerPorId(id);

        // Assert
        assertEquals(id, resultado.id());
        assertEquals("Lunes 08:00 - 10:00", resultado.horario());
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        Long idInexistente = 999L;
        when(horarioRepository.findById(idInexistente)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RecursoNoEncontradoException.class, () -> horarioService.obtenerPorId(idInexistente));
    }

    @Test
    void listar_conHorarios_retornaLista() {
        // Arrange
        Grupo grupo = crearGrupoConAulaYPeriodo(1L, 3L, "2026-01");
        Horario h1 = Horario.builder().id(1L).grupo(grupo).diaSemana(DiaSemana.LUNES).horaInicio("08:00").horaFin("10:00").build();
        Horario h2 = Horario.builder().id(2L).grupo(grupo).diaSemana(DiaSemana.MIERCOLES).horaInicio("08:00").horaFin("10:00").build();

        when(horarioRepository.findAll()).thenReturn(List.of(h1, h2));

        // Act
        List<HorarioResponse> resultado = horarioService.listar();

        // Assert
        assertEquals(2, resultado.size());
        assertEquals("Lunes 08:00 - 10:00", resultado.get(0).horario());
        assertEquals("Miércoles 08:00 - 10:00", resultado.get(1).horario());
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {
        // Arrange
        when(horarioRepository.findAll()).thenThrow(new RuntimeException("Error de conexión"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> horarioService.listar());
    }

    @Test
    void actualizar_datosValidos_actualizaHorario() {
        // Arrange
        Long id = 1L;
        Grupo grupo = crearGrupoConAulaYPeriodo(1L, 3L, "2026-01");
        Horario horarioExistente = Horario.builder()
                .id(id)
                .grupo(grupo)
                .diaSemana(DiaSemana.LUNES)
                .horaInicio("08:00")
                .horaFin("10:00")
                .build();

        HorarioRequest request = new HorarioRequest(1L, "Martes", "10:00", "12:00");

        when(horarioRepository.findById(id)).thenReturn(Optional.of(horarioExistente));
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));
        when(horarioRepository.existsByGrupoIdAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThanAndIdNot(
                1L, DiaSemana.MARTES, "12:00", "10:00", id)).thenReturn(false);
        when(horarioRepository.existsByGrupoAulaIdAndGrupoPeriodoAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThanAndIdNot(
                3L, "2026-01", DiaSemana.MARTES, "12:00", "10:00", id)).thenReturn(false);
        when(horarioRepository.saveAndFlush(horarioExistente)).thenReturn(horarioExistente);

        // Act
        HorarioResponse resultado = horarioService.actualizar(request, id);

        // Assert
        assertEquals("Martes 10:00 - 12:00", resultado.horario());
        verify(horarioRepository).saveAndFlush(horarioExistente);
    }

    @Test
    void actualizar_mismoGrupoDatosIgualesExceptoPeriodo_actualizaExitosamente() {
        // Arrange
        Long id = 1L;
        Grupo grupoPeriodo1 = crearGrupoConAulaYPeriodo(1L, 3L, "2026-01");
        Grupo grupoPeriodo2 = crearGrupoConAulaYPeriodo(2L, 3L, "2026-02");

        Horario horarioExistente = Horario.builder()
                .id(id)
                .grupo(grupoPeriodo1)
                .diaSemana(DiaSemana.LUNES)
                .horaInicio("08:00")
                .horaFin("10:00")
                .build();

        HorarioRequest request = new HorarioRequest(2L, "Lunes", "08:00", "10:00");

        when(horarioRepository.findById(id)).thenReturn(Optional.of(horarioExistente));
        when(grupoRepository.findById(2L)).thenReturn(Optional.of(grupoPeriodo2));
        when(horarioRepository.existsByGrupoIdAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThanAndIdNot(
                2L, DiaSemana.LUNES, "10:00", "08:00", id)).thenReturn(false);
        when(horarioRepository.existsByGrupoAulaIdAndGrupoPeriodoAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThanAndIdNot(
                3L, "2026-02", DiaSemana.LUNES, "10:00", "08:00", id)).thenReturn(false);
        when(horarioRepository.saveAndFlush(horarioExistente)).thenReturn(horarioExistente);

        // Act
        HorarioResponse resultado = horarioService.actualizar(request, id);

        // Assert
        assertEquals("Lunes 08:00 - 10:00", resultado.horario());
        verify(horarioRepository).saveAndFlush(horarioExistente);
    }

    @Test
    void actualizar_horaInicioMayorAHoraFin_lanzaDatoInvalidoException() {
        // Arrange
        Long id = 1L;
        Grupo grupo = crearGrupoConAulaYPeriodo(1L, 3L, "2026-01");
        Horario horarioExistente = Horario.builder()
                .id(id)
                .grupo(grupo)
                .diaSemana(DiaSemana.LUNES)
                .horaInicio("08:00")
                .horaFin("10:00")
                .build();

        HorarioRequest request = new HorarioRequest(1L, "Lunes", "10:00", "08:00");

        when(horarioRepository.findById(id)).thenReturn(Optional.of(horarioExistente));
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));

        // Act & Assert
        assertThrows(DatoInvalidoException.class, () -> horarioService.actualizar(request, id));
        verify(horarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void actualizar_aulaOcupadaPorOtroGrupo_lanzaConflictoException() {
        // Arrange
        Long id = 1L;
        Grupo grupo = crearGrupoConAulaYPeriodo(1L, 3L, "2026-01");
        Horario horarioExistente = Horario.builder()
                .id(id)
                .grupo(grupo)
                .diaSemana(DiaSemana.LUNES)
                .horaInicio("08:00")
                .horaFin("10:00")
                .build();

        HorarioRequest request = new HorarioRequest(1L, "Lunes", "08:00", "10:00");

        when(horarioRepository.findById(id)).thenReturn(Optional.of(horarioExistente));
        when(grupoRepository.findById(1L)).thenReturn(Optional.of(grupo));
        when(horarioRepository.existsByGrupoIdAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThanAndIdNot(
                1L, DiaSemana.LUNES, "10:00", "08:00", id)).thenReturn(false);
        when(horarioRepository.existsByGrupoAulaIdAndGrupoPeriodoAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThanAndIdNot(
                3L, "2026-01", DiaSemana.LUNES, "10:00", "08:00", id)).thenReturn(true);

        // Act & Assert
        assertThrows(ConflictoException.class, () -> horarioService.actualizar(request, id));
        verify(horarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void actualizar_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        Long idInexistente = 999L;
        HorarioRequest request = new HorarioRequest(1L, "Lunes", "08:00", "10:00");

        when(horarioRepository.findById(idInexistente)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RecursoNoEncontradoException.class, () -> horarioService.actualizar(request, idInexistente));
        verify(horarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void eliminar_horarioExistente_eliminaHorario() {
        // Arrange
        Long id = 1L;
        Horario horario = Horario.builder().id(id).diaSemana(DiaSemana.LUNES).horaInicio("08:00").horaFin("10:00").build();

        when(horarioRepository.findById(id)).thenReturn(Optional.of(horario));

        // Act
        horarioService.eliminar(id);

        // Assert
        verify(horarioRepository).delete(horario);
        verify(horarioRepository).flush();
    }

    @Test
    void eliminar_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        Long idInexistente = 999L;
        when(horarioRepository.findById(idInexistente)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RecursoNoEncontradoException.class, () -> horarioService.eliminar(idInexistente));
        verify(horarioRepository, never()).delete(any());
    }
}