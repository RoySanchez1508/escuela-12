package com.rodrigo.escuela.dto.inscripciones;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Informacion de una inscripcion")
public record InscripcionesResponse(

        @Schema(description = "ID unico de la inscripcion", example = "1")
        Long id,

        @Schema(description = "ID del alumno", example = "1")
        Long idAlumno,

        @Schema(description = "ID del grupo", example = "1")
        Long idGrupo,

        @Schema(description = "Fecha de inscripcion", example = "29/11/2026")
        String fechaInscripcion
) {
}
