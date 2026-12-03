package com.ossiel.escuela.dto.calificaciones;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Datos necesarios para crear una calificacion")
public record CalificacionRequest(
        @Schema(description = "Id de la inscripcion", example = "1")
        Long idInscripcion,

        @Schema(description = "Calificacion", example = "9.4")
        BigDecimal calificacion
) {
}
