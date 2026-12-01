package com.rodrigo.escuela.dto.calificaciones;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

@Schema(description = "Datos necesarios para actualizar o crear una calificacion")
public record CalificacionesRequest(

        @Schema(description = "ID de la inscripcion", example = "1")
        @NotNull(message = "El ID de la inscripcion es requerido")
        @Positive(message = "El ID de la inscripcion debe ser positivo")
        Long idInscripcion,

        @Schema(description = "Calificacion del alumno", example = "9.9")
        @NotNull(message = "La calificacion es requerida")
        @DecimalMin(value = "0.0", message = "La calificacion no puede ser negativa")
        @DecimalMax(value = "10.0", message = "La calificacion no puede ser mayor a 10")
        BigDecimal calificacion
) {
}
