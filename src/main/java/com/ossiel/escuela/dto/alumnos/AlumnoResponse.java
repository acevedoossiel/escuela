package com.ossiel.escuela.dto.alumnos;

import com.ossiel.escuela.dto.datos.DatosCalificacion;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Detalle de un Alumno")
public record AlumnoResponse(
        @Schema(description = "ID del alumno", example = "1")
        Long id,

        @Schema(description = "Nombre del alumno", example = "Susana")
        String nombre,

        @Schema(description = "Email del alumno", example = "susi@hotmail.com")
        String email,

        @Schema(description = "Matricula del alumno", example = "3456778998")
        String matricula,

        @Schema(description = "Fecha Ingreso del alumno", example = "28/11/2026")
        String fechaIngreso,

        @Schema(description = "Datos calificacion")
        List<DatosCalificacion> datosCalificacion,

        @Schema(description = "Promedio del alumno", example = "9.7")
        BigDecimal promedio
) {
}
