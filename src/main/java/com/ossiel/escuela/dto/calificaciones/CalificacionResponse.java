package com.ossiel.escuela.dto.calificaciones;

import com.ossiel.escuela.dto.datos.DatosAlumno;
import com.ossiel.escuela.dto.datos.DatosGrupo;
import com.ossiel.escuela.dto.datos.DatosInscripcion;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

@Schema(description = "Datos de una calificacion")
public record CalificacionResponse(
        @Schema(description = "Id de la calificacion")
        Long id,

        @Schema(description = "Datos de la inscripcion")
        DatosInscripcion inscripcion,

        @Schema(description = "Calificacion")
        BigDecimal calificacion,

        @Schema(
                description = "Fecha de registro de la calificación",
                example = "11/02/2026",
                pattern = "^(0[1-9]|[12][0-9]|3[01])/(0[1-9]|1[0-2])/\\d{4}$"
        )
        @Pattern(
                regexp = "^(0[1-9]|[12][0-9]|3[01])/(0[1-9]|1[0-2])/\\d{4}$",
                message = "El formato debe ser dd/MM/yyyy"
        )
        String fechaRegistro
) {
}
