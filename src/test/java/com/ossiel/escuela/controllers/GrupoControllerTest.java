package com.ossiel.escuela.controllers;

import com.ossiel.escuela.dto.grupos.GrupoRequest;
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
class GrupoControllerTest {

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

    private Grupo crearGrupoBase(Curso curso, Maestro maestro, Aula aula, String periodo) {
        Grupo grupo = Grupo.crear(periodo);
        grupo.asignarCurso(curso);
        grupo.asignarMaestro(maestro);
        grupo.asignarAula(aula);
        return grupoRepository.saveAndFlush(grupo);
    }

    @Test
    void registrar_datosValidos_retorna201YGrupoCreado() throws Exception {
        // Arrange
        Curso curso = cursoRepository.saveAndFlush(Curso.crear("Java", "Curso base", 7));
        Maestro maestro = maestroRepository.saveAndFlush(
                Maestro.crear("Máximo", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890")
        );
        Aula aula = aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));
        GrupoRequest request = new GrupoRequest(curso.getId(), maestro.getId(), aula.getId(), "2026-01");

        // Act & Assert
        mockMvc.perform(post("/api/grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.periodo").value("2026-01"));
    }

    @Test
    void registrar_periodoInvalido_retorna400BadRequest() throws Exception {
        // Arrange
        GrupoRequest request = new GrupoRequest(1L, 1L, 1L, "2026-13");

        // Act & Assert
        mockMvc.perform(post("/api/grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores").isArray());
    }

    @Test
    void registrar_combinacionDuplicada_retorna409Conflict() throws Exception {
        // Arrange
        Curso curso = cursoRepository.saveAndFlush(Curso.crear("Java", "Curso base", 7));
        Maestro maestro = maestroRepository.saveAndFlush(
                Maestro.crear("Máximo", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890")
        );
        Aula aula = aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));
        crearGrupoBase(curso, maestro, aula, "2026-01");

        GrupoRequest duplicado = new GrupoRequest(curso.getId(), maestro.getId(), aula.getId(), "2026-01");

        // Act & Assert
        mockMvc.perform(post("/api/grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicado)))
                .andExpect(status().isConflict());
    }

    @Test
    void obtenerPorId_grupoExistente_retorna200YGrupo() throws Exception {
        // Arrange
        Curso curso = cursoRepository.saveAndFlush(Curso.crear("Java", "Curso base", 7));
        Maestro maestro = maestroRepository.saveAndFlush(
                Maestro.crear("Máximo", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890")
        );
        Aula aula = aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));
        Grupo guardado = crearGrupoBase(curso, maestro, aula, "2026-01");

        // Act & Assert
        mockMvc.perform(get("/api/grupos/{id}", guardado.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(guardado.getId()))
                .andExpect(jsonPath("$.periodo").value("2026-01"));
    }

    @Test
    void obtenerPorId_idInexistente_retorna404NotFound() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/grupos/{id}", 99999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void obtenerPorId_idNegativo_retorna400BadRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/grupos/{id}", -1L))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listar_conGrupos_retorna200YLista() throws Exception {
        // Arrange
        Curso curso = cursoRepository.saveAndFlush(Curso.crear("Java", "Curso base", 7));
        Maestro maestro = maestroRepository.saveAndFlush(
                Maestro.crear("Máximo", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890")
        );
        Aula aula = aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));
        crearGrupoBase(curso, maestro, aula, "2026-01");
        crearGrupoBase(curso, maestro, aula, "2026-02");

        // Act & Assert
        mockMvc.perform(get("/api/grupos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void actualizar_datosValidos_retorna200YGrupoActualizado() throws Exception {
        // Arrange
        Curso curso = cursoRepository.saveAndFlush(Curso.crear("Java", "Curso base", 7));
        Maestro maestro = maestroRepository.saveAndFlush(
                Maestro.crear("Máximo", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890")
        );
        Aula aula = aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));
        Grupo guardado = crearGrupoBase(curso, maestro, aula, "2026-01");

        GrupoRequest request = new GrupoRequest(curso.getId(), maestro.getId(), aula.getId(), "2026-02");

        // Act & Assert
        mockMvc.perform(put("/api/grupos/{id}", guardado.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.periodo").value("2026-02"));
    }

    @Test
    void eliminar_sinInscripcionesNiHorarios_retorna204NoContent() throws Exception {
        // Arrange
        Curso curso = cursoRepository.saveAndFlush(Curso.crear("Java", "Curso base", 7));
        Maestro maestro = maestroRepository.saveAndFlush(
                Maestro.crear("Máximo", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890")
        );
        Aula aula = aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));
        Grupo guardado = crearGrupoBase(curso, maestro, aula, "2026-01");

        // Act & Assert
        mockMvc.perform(delete("/api/grupos/{id}", guardado.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void eliminar_conHorarios_retorna409Conflict() throws Exception {
        // Arrange
        Curso curso = cursoRepository.saveAndFlush(Curso.crear("Java", "Curso base", 7));
        Maestro maestro = maestroRepository.saveAndFlush(
                Maestro.crear("Máximo", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890")
        );
        Aula aula = aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));
        Grupo grupo = crearGrupoBase(curso, maestro, aula, "2026-01");

        Horario horario = Horario.crear(DiaSemana.LUNES, "08:00", "10:00");
        horario.actualizar(grupo, DiaSemana.LUNES, "08:00", "10:00");
        horarioRepository.saveAndFlush(horario);

        // Act & Assert
        mockMvc.perform(delete("/api/grupos/{id}", grupo.getId()))
                .andExpect(status().isConflict());
    }
}