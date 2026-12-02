package com.ossiel.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema
public record DatosAula(
        @Schema(description = "Nombre del aula", example = "Alua 1")
        String nombre,

        @Schema(description = "Capacidad del aula", example = "30")
        Integer capacidad
) {
}