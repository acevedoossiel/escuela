package com.ossiel.escuela.controllers;

import com.ossiel.escuela.dto.cursos.CursoRequest;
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
class CursoControllerTest {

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
    void registrar_datosValidos_retorna201YCursoCreado() throws Exception {
        // Arrange
        CursoRequest request = new CursoRequest("Java", "Curso de Java", 7);

        // Act & Assert
        mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("Java"))
                .andExpect(jsonPath("$.creditos").value(7));
    }

    @Test
    void registrar_creditosInvalidos_retorna400BadRequest() throws Exception {
        // Arrange
        CursoRequest request = new CursoRequest("Java", "Curso de Java", -3);

        // Act & Assert
        mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores").isArray());
    }

    @Test
    void registrar_nombreDuplicado_retorna409Conflict() throws Exception {
        // Arrange
        cursoRepository.saveAndFlush(Curso.crear("Java", "Curso de Java", 7));
        CursoRequest duplicado = new CursoRequest("Java", "Otro curso", 8);

        // Act & Assert
        mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicado)))
                .andExpect(status().isConflict());
    }

    @Test
    void obtenerPorId_cursoExistente_retorna200YCurso() throws Exception {
        // Arrange
        Curso guardado = cursoRepository.saveAndFlush(Curso.crear("Java", "Curso de Java", 7));

        // Act & Assert
        mockMvc.perform(get("/api/cursos/{id}", guardado.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(guardado.getId()))
                .andExpect(jsonPath("$.nombre").value("Java"));
    }

    @Test
    void obtenerPorId_idInexistente_retorna404NotFound() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/cursos/{id}", 99999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void obtenerPorId_idNegativo_retorna400BadRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/cursos/{id}", -1L))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listar_conCursos_retorna200YLista() throws Exception {
        // Arrange
        cursoRepository.saveAndFlush(Curso.crear("Java", "Curso de Java", 7));
        cursoRepository.saveAndFlush(Curso.crear("Bases de Datos", "SQL y Oracle", 8));

        // Act & Assert
        mockMvc.perform(get("/api/cursos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void actualizar_datosValidos_retorna200YCursoActualizado() throws Exception {
        // Arrange
        Curso guardado = cursoRepository.saveAndFlush(Curso.crear("Java", "Curso de Java", 7));
        CursoRequest request = new CursoRequest("Java", "Java Avanzado", 8);

        // Act & Assert
        mockMvc.perform(put("/api/cursos/{id}", guardado.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descripcion").value("Java Avanzado"))
                .andExpect(jsonPath("$.creditos").value(8));
    }

    @Test
    void eliminar_sinGrupos_retorna204NoContent() throws Exception {
        // Arrange
        Curso guardado = cursoRepository.saveAndFlush(Curso.crear("Java", "Curso de Java", 7));

        // Act & Assert
        mockMvc.perform(delete("/api/cursos/{id}", guardado.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void eliminar_conGrupos_retorna409Conflict() throws Exception {
        // Arrange
        Curso curso = cursoRepository.saveAndFlush(Curso.crear("Java", "Curso de Java", 7));
        Maestro maestro = maestroRepository.saveAndFlush(
                Maestro.crear("Máximo", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890")
        );
        Aula aula = aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));

        Grupo grupo = Grupo.crear("2026-01");
        grupo.asignarCurso(curso);
        grupo.asignarMaestro(maestro);
        grupo.asignarAula(aula);
        grupoRepository.saveAndFlush(grupo);

        // Act & Assert
        mockMvc.perform(delete("/api/cursos/{id}", curso.getId()))
                .andExpect(status().isConflict());
    }
}