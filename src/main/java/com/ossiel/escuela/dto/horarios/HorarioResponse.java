package com.ossiel.escuela.dto.horarios;

import com.ossiel.escuela.dto.datos.DatosGrupo;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un horario")
public record HorarioResponse(
        @Schema(description = "ID del horario")
        Long id,

        @Schema(description = "Datos dle grupo")
        DatosGrupo grupo,

        @Schema(description = "Datos del horario")
        String horario
) {
}
