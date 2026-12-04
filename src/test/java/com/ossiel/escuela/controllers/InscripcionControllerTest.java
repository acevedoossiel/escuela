package com.ossiel.escuela.controllers;

import com.ossiel.escuela.dto.inscripciones.InscripcionRequest;
import com.ossiel.escuela.entities.*;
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

import java.math.BigDecimal;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class InscripcionControllerTest {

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

    private Alumno crearAlumnoBase(String nombre, String paterno, String materno) {
        Alumno alumno = Alumno.crear(nombre, paterno, materno);
        alumno.asignarDatosAcademicos(
                alumnoRepository.generarEmail(nombre, paterno, materno),
                alumnoRepository.generarMatricula(nombre, paterno, materno)
        );
        return alumnoRepository.saveAndFlush(alumno);
    }

    private Grupo crearGrupoBase(String periodo) {
        Curso curso = cursoRepository.saveAndFlush(Curso.crear("Java " + periodo, "Curso", 7));
        Maestro maestro = maestroRepository.saveAndFlush(
                Maestro.crear("Máximo", "Décimo", "Meridio",
                        "maestro" + periodo + "@escuela.edu.mx",
                        String.format("%010d", Math.abs(periodo.hashCode()) % 1000000000L))
        );
        Aula aula = aulaRepository.saveAndFlush(Aula.crear("Aula " + periodo, 30));
        Grupo grupo = Grupo.crear(periodo);
        grupo.asignarCurso(curso);
        grupo.asignarMaestro(maestro);
        grupo.asignarAula(aula);
        return grupoRepository.saveAndFlush(grupo);
    }

    @Test
    void registrar_datosValidos_retorna201YInscripcionCreada() throws Exception {
        // Arrange
        Alumno alumno = crearAlumnoBase("Ossiel", "Acevedo", "Herrera");
        Grupo grupo = crearGrupoBase("2026-01");
        InscripcionRequest request = new InscripcionRequest(alumno.getId(), grupo.getId());

        // Act & Assert
        mockMvc.perform(post("/api/inscripciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.calificacion").doesNotExist());
    }

    @Test
    void registrar_datosInvalidos_retorna400BadRequest() throws Exception {
        // Arrange
        InscripcionRequest request = new InscripcionRequest(-1L, 0L);

        // Act & Assert
        mockMvc.perform(post("/api/inscripciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores").isArray());
    }

    @Test
    void registrar_alumnoYaInscritoEnGrupo_retorna409Conflict() throws Exception {
        // Arrange
        Alumno alumno = crearAlumnoBase("Ossiel", "Acevedo", "Herrera");
        Grupo grupo = crearGrupoBase("2026-01");
        Inscripcion existente = Inscripcion.crear();
        existente.actualizar(alumno, grupo);
        inscripcionRepository.saveAndFlush(existente);

        InscripcionRequest duplicado = new InscripcionRequest(alumno.getId(), grupo.getId());

        // Act & Assert
        mockMvc.perform(post("/api/inscripciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicado)))
                .andExpect(status().isConflict());
    }

    @Test
    void obtenerPorId_inscripcionExistente_retorna200YInscripcion() throws Exception {
        // Arrange
        Alumno alumno = crearAlumnoBase("Ossiel", "Acevedo", "Herrera");
        Grupo grupo = crearGrupoBase("2026-01");
        Inscripcion inscripcion = Inscripcion.crear();
        inscripcion.actualizar(alumno, grupo);
        Inscripcion guardada = inscripcionRepository.saveAndFlush(inscripcion);

        // Act & Assert
        mockMvc.perform(get("/api/inscripciones/{id}", guardada.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(guardada.getId()));
    }

    @Test
    void obtenerPorId_idInexistente_retorna404NotFound() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/inscripciones/{id}", 99999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void obtenerPorId_idNegativo_retorna400BadRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/inscripciones/{id}", -1L))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listar_conInscripciones_retorna200YLista() throws Exception {
        // Arrange
        Alumno alumno1 = crearAlumnoBase("Ossiel", "Acevedo", "Herrera");
        Alumno alumno2 = crearAlumnoBase("Alejandro", "López", "Pérez");
        Grupo grupo = crearGrupoBase("2026-01");

        Inscripcion i1 = Inscripcion.crear();
        i1.actualizar(alumno1, grupo);
        inscripcionRepository.saveAndFlush(i1);

        Inscripcion i2 = Inscripcion.crear();
        i2.actualizar(alumno2, grupo);
        inscripcionRepository.saveAndFlush(i2);

        // Act & Assert
        mockMvc.perform(get("/api/inscripciones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void actualizar_otroGrupoValido_retorna200YInscripcionActualizada() throws Exception {
        // Arrange
        Alumno alumno = crearAlumnoBase("Ossiel", "Acevedo", "Herrera");
        Grupo grupo1 = crearGrupoBase("2026-01");
        Grupo grupo2 = crearGrupoBase("2026-02");

        Inscripcion inscripcion = Inscripcion.crear();
        inscripcion.actualizar(alumno, grupo1);
        Inscripcion guardada = inscripcionRepository.saveAndFlush(inscripcion);

        InscripcionRequest request = new InscripcionRequest(alumno.getId(), grupo2.getId());

        // Act & Assert
        mockMvc.perform(put("/api/inscripciones/{id}", guardada.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(guardada.getId()));
    }

    @Test
    void eliminar_sinCalificacion_retorna204NoContent() throws Exception {
        // Arrange
        Alumno alumno = crearAlumnoBase("Ossiel", "Acevedo", "Herrera");
        Grupo grupo = crearGrupoBase("2026-01");
        Inscripcion inscripcion = Inscripcion.crear();
        inscripcion.actualizar(alumno, grupo);
        Inscripcion guardada = inscripcionRepository.saveAndFlush(inscripcion);

        // Act & Assert
        mockMvc.perform(delete("/api/inscripciones/{id}", guardada.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void eliminar_conCalificacion_retorna409Conflict() throws Exception {
        // Arrange
        Alumno alumno = crearAlumnoBase("Ossiel", "Acevedo", "Herrera");
        Grupo grupo = crearGrupoBase("2026-01");
        Inscripcion inscripcion = Inscripcion.crear();
        inscripcion.actualizar(alumno, grupo);
        inscripcion = inscripcionRepository.saveAndFlush(inscripcion);

        Calificacion calificacion = Calificacion.crear(new BigDecimal("9.50"));
        calificacion.actualizar(inscripcion, new BigDecimal("9.50"));
        inscripcion.asignarDatosCalificacion(calificacion);
        calificacionRepository.saveAndFlush(calificacion);

        // Act & Assert
        mockMvc.perform(delete("/api/inscripciones/{id}", inscripcion.getId()))
                .andExpect(status().isConflict());
    }
}