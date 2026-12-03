package com.rodrigo.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos basicos de un horario")
public record DatosHorarios(
        @Schema(description = "Horario formateado", example = "Lunes 08:00 - 10:00")
        String horario
) {
}
