package com.ossiel.escuela.dto.grupos;

import com.ossiel.escuela.dto.datos.DatosAula;
import com.ossiel.escuela.dto.datos.DatosCurso;
import com.ossiel.escuela.dto.datos.DatosMaestro;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Datos de un grupo")
public record GrupoResponse(
        @Schema(description = "ID de grupo", example = "1")
        Long idGrupo,

        @Schema(description = "curso")
        DatosCurso datosCurso,

        @Schema(description = "maestro")
        DatosMaestro datosMaestro,

        @Schema(description = "aula")
        DatosAula datosAula,

        @Schema(description = "Horario")
        List<String> datosHorario,

        @Schema(description = "Periodo del curso", example = "2025-B")
        String periodo

) {
}
