package com.ossiel.escuela.controllers;

import com.ossiel.escuela.dto.horarios.HorarioRequest;
import com.ossiel.escuela.entities.*;
import com.ossiel.escuela.enums.DiaSemana;
import com.ossiel.escuela.repositories.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class HorarioControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private CalificacionRepository calificacionRepository;
    @Autowired private InscripcionRepository inscripcionRepository;
    @Autowired private HorarioRepository horarioRepository;
    @Autowired private GrupoRepository grupoRepository;
    @Autowired private AlumnoRepository alumnoRepository;
    @Autowired private CursoRepository cursoRepository;
    @Autowired private MaestroRepository maestroRepository;
    @Autowired private AulaRepository aulaRepository;

    @BeforeEach
    void limpiarBaseDeDatos() {
        calificacionRepository.deleteAll();
        inscripcionRepository.deleteAll();
        horarioRepository.deleteAll();
        grupoRepository.deleteAll();
        alumnoRepository.deleteAll();
        cursoRepository.deleteAll();
        maestroRepository.deleteAll();
        aulaRepository.deleteAll();
    }

    private Grupo crearGrupoConPeriodo(String nombreCurso, String periodo, Aula aula) {
        Curso curso = cursoRepository.saveAndFlush(Curso.crear(nombreCurso, "Descripción", 7));
        Maestro maestro = maestroRepository.saveAndFlush(
                Maestro.crear("Máximo", "Décimo", "Meridio",
                        nombreCurso.toLowerCase().replace(" ", "") + "@escuela.edu.mx",
                        String.format("%010d", Math.abs(nombreCurso.hashCode()) % 1000000000L))
        );
        Grupo grupo = Grupo.crear(periodo);
        grupo.asignarCurso(curso);
        grupo.asignarMaestro(maestro);
        grupo.asignarAula(aula);
        return grupoRepository.saveAndFlush(grupo);
    }

    @Test
    void registrar_datosValidos_retorna201YHorarioCreado() throws Exception {
        // Arrange
        Aula aula = aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));
        Grupo grupo = crearGrupoConPeriodo("Java", "2026-01", aula);
        HorarioRequest request = new HorarioRequest(grupo.getId(), "Lunes", "08:00", "10:00");

        // Act & Assert
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.horario").value("Lunes 08:00 - 10:00"));
    }

    @Test
    void registrar_mismaAulaDistintoPeriodo_retorna201Created() throws Exception {
        // Arrange
        Aula aula = aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));
        Grupo grupo1 = crearGrupoConPeriodo("Java", "2026-01", aula);
        Grupo grupo2 = crearGrupoConPeriodo("Python", "2026-02", aula);

        Horario h1 = Horario.crear(DiaSemana.LUNES, "08:00", "10:00");
        h1.actualizar(grupo1, DiaSemana.LUNES, "08:00", "10:00");
        horarioRepository.saveAndFlush(h1);

        HorarioRequest request = new HorarioRequest(grupo2.getId(), "Lunes", "08:00", "10:00");

        // Act & Assert
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.horario").value("Lunes 08:00 - 10:00"));
    }

    @Test
    void registrar_horaInicioMayorAHoraFin_retorna400BadRequest() throws Exception {
        // Arrange
        Aula aula = aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));
        Grupo grupo = crearGrupoConPeriodo("Java", "2026-01", aula);
        HorarioRequest request = new HorarioRequest(grupo.getId(), "Lunes", "10:00", "08:00");

        // Act & Assert
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registrar_aulaOcupadaMismoPeriodo_retorna409Conflict() throws Exception {
        // Arrange
        Aula aula = aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));
        Grupo grupo1 = crearGrupoConPeriodo("Java", "2026-01", aula);
        Grupo grupo2 = crearGrupoConPeriodo("Python", "2026-01", aula);

        Horario h1 = Horario.crear(DiaSemana.LUNES, "08:00", "10:00");
        h1.actualizar(grupo1, DiaSemana.LUNES, "08:00", "10:00");
        horarioRepository.saveAndFlush(h1);

        HorarioRequest traslape = new HorarioRequest(grupo2.getId(), "Lunes", "09:00", "11:00");

        // Act & Assert
        mockMvc.perform(post("/api/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(traslape)))
                .andExpect(status().isConflict());
    }

    @Test
    void obtenerPorId_horarioExistente_retorna200YHorario() throws Exception {
        // Arrange
        Aula aula = aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));
        Grupo grupo = crearGrupoConPeriodo("Java", "2026-01", aula);
        Horario h = Horario.crear(DiaSemana.LUNES, "08:00", "10:00");
        h.actualizar(grupo, DiaSemana.LUNES, "08:00", "10:00");
        Horario guardado = horarioRepository.saveAndFlush(h);

        // Act & Assert
        mockMvc.perform(get("/api/horarios/{id}", guardado.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(guardado.getId()))
                .andExpect(jsonPath("$.horario").value("Lunes 08:00 - 10:00"));
    }

    @Test
    void obtenerPorId_idInexistente_retorna404NotFound() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/horarios/{id}", 99999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void obtenerPorId_idNegativo_retorna400BadRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/horarios/{id}", -1L))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listar_conHorarios_retorna200YLista() throws Exception {
        // Arrange
        Aula aula = aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));
        Grupo grupo = crearGrupoConPeriodo("Java", "2026-01", aula);

        Horario h1 = Horario.crear(DiaSemana.LUNES, "08:00", "10:00");
        h1.actualizar(grupo, DiaSemana.LUNES, "08:00", "10:00");
        horarioRepository.saveAndFlush(h1);

        Horario h2 = Horario.crear(DiaSemana.MIERCOLES, "08:00", "10:00");
        h2.actualizar(grupo, DiaSemana.MIERCOLES, "08:00", "10:00");
        horarioRepository.saveAndFlush(h2);

        // Act & Assert
        mockMvc.perform(get("/api/horarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void actualizar_datosValidos_retorna200YHorarioActualizado() throws Exception {
        // Arrange
        Aula aula = aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));
        Grupo grupo = crearGrupoConPeriodo("Java", "2026-01", aula);

        Horario h = Horario.crear(DiaSemana.LUNES, "08:00", "10:00");
        h.actualizar(grupo, DiaSemana.LUNES, "08:00", "10:00");
        Horario guardado = horarioRepository.saveAndFlush(h);

        HorarioRequest request = new HorarioRequest(grupo.getId(), "Martes", "10:00", "12:00");

        // Act & Assert
        mockMvc.perform(put("/api/horarios/{id}", guardado.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.horario").value("Martes 10:00 - 12:00"));
    }

    @Test
    void eliminar_horarioExistente_retorna204NoContent() throws Exception {
        // Arrange
        Aula aula = aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));
        Grupo grupo = crearGrupoConPeriodo("Java", "2026-01", aula);

        Horario h = Horario.crear(DiaSemana.LUNES, "08:00", "10:00");
        h.actualizar(grupo, DiaSemana.LUNES, "08:00", "10:00");
        Horario guardado = horarioRepository.saveAndFlush(h);

        // Act & Assert
        mockMvc.perform(delete("/api/horarios/{id}", guardado.getId()))
                .andExpect(status().isNoContent());
    }
}