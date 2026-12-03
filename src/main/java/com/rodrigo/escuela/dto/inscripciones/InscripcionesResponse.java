package com.rodrigo.escuela.dto.inscripciones;

import com.rodrigo.escuela.dto.datos.DatosAlumno;
import com.rodrigo.escuela.dto.datos.DatosGrupo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Informacion de una inscripcion")
public record InscripcionesResponse(

        @Schema(description = "ID unico de la inscripcion", example = "1")
        Long id,

        @Schema(description = "Alumno inscrito")
        DatosAlumno alumno,

        @Schema(description = "Grupo inscrito")
        DatosGrupo grupo,

        @Schema(description = "Calificacion registrada, null si aun no existe", example = "9")
        BigDecimal calificacion,

        @Schema(description = "Fecha de inscripcion", example = "11/02/2026")
        String fechaInscripcion
) {
}
