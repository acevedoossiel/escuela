package com.ossiel.escuela.dto.horarios;

import com.ossiel.escuela.enums.DiaSemana;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.EnumeratedValue;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Datos necesarios para crear un horario")
public record HorarioRequest(
        @Schema(description = "Id del Grupo", example = "1")
        @NotNull(message = "El id del grupo es requerido")
        Long idGrupo,

        @EnumeratedValue
        @Schema(description = "Dia del horario", example = "Lunes")
        @NotNull(message="El dia es requerido")
        DiaSemana dia,

        @Schema(description = "Hora inicio", example = "08:00")
        @NotNull(message="La hora de inicio es  requerida")
        String horaInicio,

        @Schema(description = "Hora fin", example = "09:00")
        @NotNull(message="La hora de fin es requerida")
        String horaFin
) {
}
