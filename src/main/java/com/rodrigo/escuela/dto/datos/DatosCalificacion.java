package com.rodrigo.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Curso inscrito por el alumno con su calificacion (null si aun no existe)")
public record DatosCalificacion(

        @Schema(description = "Nombre del curso", example = "Matemáticas I")
        String curso,

        @Schema(description = "Periodo del grupo", example = "2025-01")
        String periodo,

        @Schema(description = "Calificacion obtenida, null si no tiene", example = "8.0")
        BigDecimal calificacion
) {
}
