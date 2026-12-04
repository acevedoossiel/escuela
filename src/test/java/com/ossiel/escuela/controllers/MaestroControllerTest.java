package com.ossiel.escuela.controllers;

import com.ossiel.escuela.dto.maestros.MaestroRequest;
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
class MaestroControllerTest {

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
    void registrar_datosValidos_retorna201YMaestroCreado() throws Exception {
        // Arrange
        MaestroRequest request = new MaestroRequest(
                "Máximo", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890"
        );

        // Act & Assert
        mockMvc.perform(post("/api/maestros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("Máximo Décimo Meridio"))
                .andExpect(jsonPath("$.email").value("maximo@escuela.edu.mx"));
    }

    @Test
    void registrar_datosInvalidos_retorna400BadRequest() throws Exception {
        // Arrange
        MaestroRequest request = new MaestroRequest(
                "Máximo", "Décimo", "Meridio", "correo-invalido", "123"
        );

        // Act & Assert
        mockMvc.perform(post("/api/maestros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores").isArray());
    }

    @Test
    void registrar_emailDuplicado_retorna409Conflict() throws Exception {
        // Arrange
        maestroRepository.saveAndFlush(
                Maestro.crear("Máximo", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890")
        );
        MaestroRequest duplicado = new MaestroRequest(
                "Héctor", "Ramírez", "Soto", "maximo@escuela.edu.mx", "9999999999"
        );

        // Act & Assert
        mockMvc.perform(post("/api/maestros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicado)))
                .andExpect(status().isConflict());
    }

    @Test
    void obtenerPorId_maestroExistente_retorna200YMaestro() throws Exception {
        // Arrange
        Maestro guardado = maestroRepository.saveAndFlush(
                Maestro.crear("Máximo", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890")
        );

        // Act & Assert
        mockMvc.perform(get("/api/maestros/{id}", guardado.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(guardado.getId()))
                .andExpect(jsonPath("$.nombre").value("Máximo Décimo Meridio"));
    }

    @Test
    void obtenerPorId_idInexistente_retorna404NotFound() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/maestros/{id}", 99999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void obtenerPorId_idNegativo_retorna400BadRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/maestros/{id}", -1L))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listar_conMaestros_retorna200YLista() throws Exception {
        // Arrange
        maestroRepository.saveAndFlush(
                Maestro.crear("Máximo", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890")
        );
        maestroRepository.saveAndFlush(
                Maestro.crear("Héctor", "Ramírez", "Soto", "hector@escuela.edu.mx", "9531234567")
        );

        // Act & Assert
        mockMvc.perform(get("/api/maestros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void actualizar_datosValidos_retorna200YMaestroActualizado() throws Exception {
        // Arrange
        Maestro guardado = maestroRepository.saveAndFlush(
                Maestro.crear("Máximo", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890")
        );
        MaestroRequest request = new MaestroRequest(
                "Máximo Aurelio", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890"
        );

        // Act & Assert
        mockMvc.perform(put("/api/maestros/{id}", guardado.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Máximo Aurelio Décimo Meridio"));
    }

    @Test
    void eliminar_sinGrupos_retorna204NoContent() throws Exception {
        // Arrange
        Maestro guardado = maestroRepository.saveAndFlush(
                Maestro.crear("Máximo", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890")
        );

        // Act & Assert
        mockMvc.perform(delete("/api/maestros/{id}", guardado.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void eliminar_conGrupos_retorna409Conflict() throws Exception {
        // Arrange
        Maestro maestro = maestroRepository.saveAndFlush(
                Maestro.crear("Máximo", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890")
        );
        Curso curso = cursoRepository.saveAndFlush(Curso.crear("Java", "Curso base", 7));
        Aula aula = aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));

        Grupo grupo = Grupo.crear("2026-01");
        grupo.asignarCurso(curso);
        grupo.asignarMaestro(maestro);
        grupo.asignarAula(aula);
        grupoRepository.saveAndFlush(grupo);

        // Act & Assert
        mockMvc.perform(delete("/api/maestros/{id}", maestro.getId()))
                .andExpect(status().isConflict());
    }
}