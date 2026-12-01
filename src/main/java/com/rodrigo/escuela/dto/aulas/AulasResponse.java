package com.rodrigo.escuela.dto.aulas;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Informacion de las aulas")
public record AulasResponse(

        @Schema(description = "ID unico del aula", example = "1")
        Long id,

        @Schema(description = "Nombre del aula", example = "Aula 101")
        String nombre,

        @Schema(description = "Capacidad del aula", example = "30")
        Integer capacidad
) {
}
