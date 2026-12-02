package com.ossiel.escuela.dto.alumnos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos del curso")
public record AlumnoRequest(

        @Schema(description = "Nombre del alumno", example = "Juan")
        @Size(max = 50, message = "El nombre debe de tener entre 5 y 50 caracteres")
        @NotNull(message = "El Nombre del alumno es requerido")
        String nombre,

        @Schema(description = "Apellido Paterno del alumno", example = "Gomez")
        @Size(max = 50, message = "El Apellido Paterno debe de tener entre 5 y 50 caracteres")
        @NotNull(message = "El Curso es requerido")
        String apellidoPaterno,

        @Schema(description = "Apellido Paterno del alumno", example = "Gomez")
        @Size(max = 200, message = "El Apellido Paterno debe de tener entre 5 y 50 caracteres")
        @NotNull(message = "El Curso es requerido")
        String apellidoMaterno

) {}
