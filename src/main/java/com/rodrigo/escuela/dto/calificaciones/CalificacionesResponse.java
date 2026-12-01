package com.rodrigo.escuela.dto.calificaciones;

import com.rodrigo.escuela.dto.datos.DatosInscripcion;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Informacion de las calificaciones")
public record CalificacionesResponse(

        @Schema(description = "ID unico de la calificacion", example = "2")
        Long id,

        @Schema(description = "Inscripcion asociada con alumno y grupo")
        DatosInscripcion inscripcion,

        @Schema(description = "Calificacion del alumno", example = "9")
        BigDecimal calificacion,

        @Schema(description = "Fecha de registro de la calificacion", example = "11/02/2026")
        String fechaRegistro
) {
}
