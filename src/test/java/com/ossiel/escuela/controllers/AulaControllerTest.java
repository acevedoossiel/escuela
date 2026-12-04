package com.ossiel.escuela.controllers;

import com.ossiel.escuela.dto.aulas.AulaRequest;
import com.ossiel.escuela.entities.Aula;
import com.ossiel.escuela.entities.Curso;
import com.ossiel.escuela.entities.Grupo;
import com.ossiel.escuela.entities.Maestro;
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
class AulaControllerTest {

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

    @Test
    void registrar_datosValidos_retorna201YAulaCreada() throws Exception {
        // Arrange
        AulaRequest request = new AulaRequest("Aula 101", 30);

        // Act & Assert
        mockMvc.perform(post("/api/aulas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("Aula 101"))
                .andExpect(jsonPath("$.capacidad").value(30));
    }

    @Test
    void registrar_capacidadInvalida_retorna400BadRequest() throws Exception {
        // Arrange
        AulaRequest request = new AulaRequest("Aula 101", 0);

        // Act & Assert
        mockMvc.perform(post("/api/aulas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores").isArray());
    }

    @Test
    void registrar_nombreDuplicado_retorna409Conflict() throws Exception {
        // Arrange
        aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));
        AulaRequest duplicado = new AulaRequest("Aula 101", 25);

        // Act & Assert
        mockMvc.perform(post("/api/aulas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicado)))
                .andExpect(status().isConflict());
    }

    @Test
    void obtenerPorId_aulaExistente_retorna200YAula() throws Exception {
        // Arrange
        Aula guardada = aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));

        // Act & Assert
        mockMvc.perform(get("/api/aulas/{id}", guardada.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(guardada.getId()))
                .andExpect(jsonPath("$.nombre").value("Aula 101"));
    }

    @Test
    void obtenerPorId_idInexistente_retorna404NotFound() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/aulas/{id}", 99999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void obtenerPorId_idNegativo_retorna400BadRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/aulas/{id}", -1L))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listar_conAulas_retorna200YLista() throws Exception {
        // Arrange
        aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));
        aulaRepository.saveAndFlush(Aula.crear("Aula 102", 25));

        // Act & Assert
        mockMvc.perform(get("/api/aulas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void actualizar_datosValidos_retorna200YAulaActualizada() throws Exception {
        // Arrange
        Aula guardada = aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));
        AulaRequest request = new AulaRequest("Aula 101", 35);

        // Act & Assert
        mockMvc.perform(put("/api/aulas/{id}", guardada.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.capacidad").value(35));
    }

    @Test
    void eliminar_sinGrupos_retorna204NoContent() throws Exception {
        // Arrange
        Aula guardada = aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));

        // Act & Assert
        mockMvc.perform(delete("/api/aulas/{id}", guardada.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void eliminar_conGrupos_retorna409Conflict() throws Exception {
        // Arrange
        Aula aula = aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));
        Curso curso = cursoRepository.saveAndFlush(Curso.crear("Java", "Curso base", 7));
        Maestro maestro = maestroRepository.saveAndFlush(
                Maestro.crear("Máximo", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890")
        );

        Grupo grupo = Grupo.crear("2026-01");
        grupo.asignarCurso(curso);
        grupo.asignarMaestro(maestro);
        grupo.asignarAula(aula);
        grupoRepository.saveAndFlush(grupo);

        // Act & Assert
        mockMvc.perform(delete("/api/aulas/{id}", aula.getId()))
                .andExpect(status().isConflict());
    }
}