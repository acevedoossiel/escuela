package com.ossiel.escuela.controllers;

import com.ossiel.escuela.dto.calificaciones.CalificacionRequest;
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
class CalificacionControllerTest {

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

    private Inscripcion crearInscripcionBase(String sufijo) {
        Alumno alumno = Alumno.crear("Alumno" + sufijo, "Paterno", "Materno");
        alumno.asignarDatosAcademicos(
                alumnoRepository.generarEmail("Alumno" + sufijo, "Paterno", "Materno"),
                alumnoRepository.generarMatricula("Alumno" + sufijo, "Paterno", "Materno")
        );
        alumno = alumnoRepository.saveAndFlush(alumno);

        Curso curso = cursoRepository.saveAndFlush(Curso.crear("Curso " + sufijo, "Desc", 7));
        Maestro maestro = maestroRepository.saveAndFlush(
                Maestro.crear("Máximo", "Décimo", "Meridio",
                        "m" + sufijo + "@escuela.edu.mx",
                        String.format("%010d", Math.abs(sufijo.hashCode()) % 1000000000L))
        );
        Aula aula = aulaRepository.saveAndFlush(Aula.crear("Aula " + sufijo, 30));

        Grupo grupo = Grupo.crear("2026-01");
        grupo.asignarCurso(curso);
        grupo.asignarMaestro(maestro);
        grupo.asignarAula(aula);
        grupo = grupoRepository.saveAndFlush(grupo);

        Inscripcion inscripcion = Inscripcion.crear();
        inscripcion.actualizar(alumno, grupo);
        return inscripcionRepository.saveAndFlush(inscripcion);
    }

    @Test
    void registrar_datosValidos_retorna201YCalificacionCreada() throws Exception {
        // Arrange
        Inscripcion inscripcion = crearInscripcionBase("Uno");
        CalificacionRequest request = new CalificacionRequest(inscripcion.getId(), new BigDecimal("8.50"));

        // Act & Assert
        mockMvc.perform(post("/api/calificaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.calificacion").value(8.5));
    }

    @Test
    void registrar_calificacionFueraDeRango_retorna400BadRequest() throws Exception {
        // Arrange
        CalificacionRequest request = new CalificacionRequest(1L, new BigDecimal("11.00"));

        // Act & Assert
        mockMvc.perform(post("/api/calificaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores").isArray());
    }

    @Test
    void registrar_inscripcionYaCalificada_retorna409Conflict() throws Exception {
        // Arrange
        Inscripcion inscripcion = crearInscripcionBase("Uno");
        Calificacion existente = Calificacion.crear(new BigDecimal("9.00"));
        existente.actualizar(inscripcion, new BigDecimal("9.00"));
        inscripcion.asignarDatosCalificacion(existente);
        calificacionRepository.saveAndFlush(existente);

        CalificacionRequest duplicada = new CalificacionRequest(inscripcion.getId(), new BigDecimal("8.50"));

        // Act & Assert
        mockMvc.perform(post("/api/calificaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicada)))
                .andExpect(status().isConflict());
    }

    @Test
    void obtenerPorId_calificacionExistente_retorna200YCalificacion() throws Exception {
        // Arrange
        Inscripcion inscripcion = crearInscripcionBase("Uno");
        Calificacion calificacion = Calificacion.crear(new BigDecimal("9.00"));
        calificacion.actualizar(inscripcion, new BigDecimal("9.00"));
        inscripcion.asignarDatosCalificacion(calificacion);
        Calificacion guardada = calificacionRepository.saveAndFlush(calificacion);

        // Act & Assert
        mockMvc.perform(get("/api/calificaciones/{id}", guardada.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(guardada.getId()))
                .andExpect(jsonPath("$.calificacion").value(9.0));
    }

    @Test
    void obtenerPorId_idInexistente_retorna404NotFound() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/calificaciones/{id}", 99999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void obtenerPorId_idNegativo_retorna400BadRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/calificaciones/{id}", -1L))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listar_conCalificaciones_retorna200YLista() throws Exception {
        // Arrange
        Inscripcion i1 = crearInscripcionBase("Uno");
        Calificacion c1 = Calificacion.crear(new BigDecimal("8.50"));
        c1.actualizar(i1, new BigDecimal("8.50"));
        i1.asignarDatosCalificacion(c1);
        calificacionRepository.saveAndFlush(c1);

        Inscripcion i2 = crearInscripcionBase("Dos");
        Calificacion c2 = Calificacion.crear(new BigDecimal("9.50"));
        c2.actualizar(i2, new BigDecimal("9.50"));
        i2.asignarDatosCalificacion(c2);
        calificacionRepository.saveAndFlush(c2);

        // Act & Assert
        mockMvc.perform(get("/api/calificaciones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void actualizar_datosValidos_retorna200YCalificacionActualizada() throws Exception {
        // Arrange
        Inscripcion inscripcion = crearInscripcionBase("Uno");
        Calificacion calificacion = Calificacion.crear(new BigDecimal("8.00"));
        calificacion.actualizar(inscripcion, new BigDecimal("8.00"));
        inscripcion.asignarDatosCalificacion(calificacion);
        Calificacion guardada = calificacionRepository.saveAndFlush(calificacion);

        CalificacionRequest request = new CalificacionRequest(inscripcion.getId(), new BigDecimal("9.80"));

        // Act & Assert
        mockMvc.perform(put("/api/calificaciones/{id}", guardada.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.calificacion").value(9.8));
    }

    @Test
    void eliminar_calificacionExistente_retorna204NoContent() throws Exception {
        // Arrange
        Inscripcion inscripcion = crearInscripcionBase("Uno");
        Calificacion calificacion = Calificacion.crear(new BigDecimal("9.00"));
        calificacion.actualizar(inscripcion, new BigDecimal("9.00"));
        inscripcion.asignarDatosCalificacion(calificacion);
        Calificacion guardada = calificacionRepository.saveAndFlush(calificacion);

        // Act & Assert
        mockMvc.perform(delete("/api/calificaciones/{id}", guardada.getId()))
                .andExpect(status().isNoContent());
    }
}