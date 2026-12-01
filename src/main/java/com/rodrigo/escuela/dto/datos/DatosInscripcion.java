package com.rodrigo.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos resumidos de una inscripcion")
public record DatosInscripcion(

        @Schema(description = "Alumno inscrito")
        DatosAlumno alumno,

        @Schema(description = "Grupo inscrito")
        DatosGrupo grupo,

        @Schema(description = "Fecha de inscripcion", example = "11/02/2026")
        String fechaInscripcion
) {
}
