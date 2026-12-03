package com.ossiel.escuela.dto.grupos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Datos necesarios para crear un grupo")
public record GrupoRequest(
        @Schema(description = "ID de curso", example = "1")
        @NotNull(message = "El ID del curso es requerido")
        Long idCurso,

        @Schema(description = "ID de maestro", example = "2")
        @NotNull(message = "El ID del maestro es requerido")
        Long idMaestro,

        @Schema(description = "ID de aula", example = "3")
        @NotNull(message = "El ID del aula es requerido")
        Long idAula,

        @Schema(description = "Periodo académico en formato yyyy-MM", example = "2026-01")
        @NotBlank(message = "El periodo es requerido")
        @Pattern(regexp = "^\\d{4}-(0[1-9]|1[0-2])$",
                message = "El periodo debe tener el formato yyyy-MM, por ejemplo 2026-01")
        String periodo
) {
}
