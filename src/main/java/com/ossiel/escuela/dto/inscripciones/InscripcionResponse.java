package com.ossiel.escuela.dto.inscripciones;

import com.ossiel.escuela.dto.datos.DatosAlumno;
import com.ossiel.escuela.dto.datos.DatosGrupo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Datos de una inscripcion")
public record InscripcionResponse(
        @Schema(description = "Id de la inscripcion")
        Long id,

        @Schema(description = "Datos del alumno")
        DatosAlumno alumno,

        @Schema(description = "Datos del grupo")
        DatosGrupo grupo,

        @Schema(description = "Calificacion")
        BigDecimal calificacion,

        @Schema(description = "Fecha de inscripcion")
        String fechaInscripcion
) {
}
