package com.ossiel.escuela.controllers;

import com.ossiel.escuela.dto.alumnos.AlumnoRequest;
import com.ossiel.escuela.entities.Alumno;
import com.ossiel.escuela.entities.Aula;
import com.ossiel.escuela.entities.Curso;
import com.ossiel.escuela.entities.Grupo;
import com.ossiel.escuela.entities.Inscripcion;
import com.ossiel.escuela.entities.Maestro;
import com.ossiel.escuela.repositories.AlumnoRepository;
import com.ossiel.escuela.repositories.AulaRepository;
import com.ossiel.escuela.repositories.CalificacionRepository;
import com.ossiel.escuela.repositories.CursoRepository;
import com.ossiel.escuela.repositories.GrupoRepository;
import com.ossiel.escuela.repositories.HorarioRepository;
import com.ossiel.escuela.repositories.InscripcionRepository;
import com.ossiel.escuela.repositories.MaestroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AlumnoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CalificacionRepository calificacionRepository;

    @Autowired
    private InscripcionRepository inscripcionRepository;

    @Autowired
    private HorarioRepository horarioRepository;

    @Autowired
    private GrupoRepository grupoRepository;

    @Autowired
    private AlumnoRepository alumnoRepository;

    @Autowired
    private CursoRepository cursoRepository;

    @Autowired
    private MaestroRepository maestroRepository;

    @Autowired
    private AulaRepository aulaRepository;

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

    private Alumno guardarAlumnoBase(String nombre, String paterno, String materno) {
        Alumno alumno = Alumno.crear(nombre, paterno, materno);
        String email = alumnoRepository.generarEmail(nombre, paterno, materno);
        String matricula = alumnoRepository.generarMatricula(nombre, paterno, materno);
        alumno.asignarDatosAcademicos(email, matricula);
        return alumnoRepository.saveAndFlush(alumno);
    }

    @Test
    void registrar_datosValidos_retorna201YAlumnoCreado() throws Exception {
        // Arrange
        AlumnoRequest request = new AlumnoRequest("Ossiel", "Acevedo", "Herrera");

        // Act & Assert
        mockMvc.perform(post("/api/alumnos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("Ossiel Acevedo Herrera"))
                .andExpect(jsonPath("$.email", containsString("@escuela.com.mx")))
                .andExpect(jsonPath("$.matricula", hasLength(10)));
    }

    @Test
    void registrar_nombreVacio_retorna400BadRequest() throws Exception {
        // Arrange
        AlumnoRequest request = new AlumnoRequest("", "Acevedo", "Herrera");

        // Act & Assert
        mockMvc.perform(post("/api/alumnos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores").isArray());
    }

    @Test
    void obtenerPorId_alumnoExistente_retorna200YAlumno() throws Exception {
        // Arrange
        Alumno guardado = guardarAlumnoBase("Ossiel", "Acevedo", "Herrera");

        // Act & Assert
        mockMvc.perform(get("/api/alumnos/{id}", guardado.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(guardado.getId()))
                .andExpect(jsonPath("$.nombre").value("Ossiel Acevedo Herrera"));
    }

    @Test
    void obtenerPorId_idInexistente_retorna404NotFound() throws Exception {
        // Arrange & Act & Assert
        mockMvc.perform(get("/api/alumnos/{id}", 99999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void obtenerPorId_idNegativo_retorna400BadRequest() throws Exception {
        // Arrange & Act & Assert
        mockMvc.perform(get("/api/alumnos/{id}", -1L))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listar_conAlumnos_retorna200YLista() throws Exception {
        // Arrange
        guardarAlumnoBase("Ossiel", "Acevedo", "Herrera");
        guardarAlumnoBase("Alejandro", "López", "Pérez");

        // Act & Assert
        mockMvc.perform(get("/api/alumnos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void actualizar_datosValidos_retorna200YAlumnoActualizado() throws Exception {
        // Arrange
        Alumno guardado = guardarAlumnoBase("Ossiel", "Acevedo", "Herrera");
        AlumnoRequest request = new AlumnoRequest("Alejandro", "López", "Pérez");

        // Act & Assert
        mockMvc.perform(put("/api/alumnos/{id}", guardado.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(guardado.getId()))
                .andExpect(jsonPath("$.nombre").value("Alejandro López Pérez"));
    }

    @Test
    void actualizar_idInexistente_retorna404NotFound() throws Exception {
        // Arrange
        AlumnoRequest request = new AlumnoRequest("Alejandro", "López", "Pérez");

        // Act & Assert
        mockMvc.perform(put("/api/alumnos/{id}", 99999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void eliminar_sinInscripciones_retorna204NoContent() throws Exception {
        // Arrange
        Alumno guardado = guardarAlumnoBase("Ossiel", "Acevedo", "Herrera");

        // Act & Assert
        mockMvc.perform(delete("/api/alumnos/{id}", guardado.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void eliminar_conInscripciones_retorna409Conflict() throws Exception {
        // Arrange
        Alumno alumno = guardarAlumnoBase("Ossiel", "Acevedo", "Herrera");
        Curso curso = cursoRepository.saveAndFlush(Curso.crear("Java", "Curso base", 7));
        Maestro maestro = maestroRepository.saveAndFlush(
                Maestro.crear("Héctor", "Ramírez", "Soto", "hector@escuela.edu.mx", "9531234567"));
        Aula aula = aulaRepository.saveAndFlush(Aula.crear("Aula 101", 30));

        Grupo grupo = Grupo.crear("2026-01");
        grupo.asignarCurso(curso);
        grupo.asignarMaestro(maestro);
        grupo.asignarAula(aula);
        grupo = grupoRepository.saveAndFlush(grupo);

        Inscripcion inscripcion = Inscripcion.crear();
        inscripcion.actualizar(alumno, grupo);
        inscripcionRepository.saveAndFlush(inscripcion);

        // Act & Assert
        mockMvc.perform(delete("/api/alumnos/{id}", alumno.getId()))
                .andExpect(status().isConflict());
    }
}