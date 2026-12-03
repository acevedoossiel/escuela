package com.ossiel.escuela.dto.inscripciones;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos necesarios para crear una inscripción")
public record InscripcionRequest(
        @Schema(description = "Id del alumno", nullable = false)
        Long idAlumnos,

        @Schema(description = "Id del grupo", nullable = false)
        Long idGrupo
) {
}
