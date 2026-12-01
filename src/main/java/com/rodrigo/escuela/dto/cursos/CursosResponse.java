package com.rodrigo.escuela.dto.cursos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Informacion de los cursos")
public record CursosResponse(

        @Schema(description = "ID unico del curso", example = "1")
        Long id,

        @Schema(description = "Nombre del curso", example = "Historia")
        String nombre,

        @Schema(description = "Descripcion del curso", example = "Curso de la escuela completo")
        String descripcion,

        @Schema(description = "Creditos del curso", example = "8")
        Integer creditos
) {
}
