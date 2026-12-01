package com.rodrigo.escuela.dto.grupos;

import com.rodrigo.escuela.dto.datos.DatosAula;
import com.rodrigo.escuela.dto.datos.DatosCurso;
import com.rodrigo.escuela.dto.datos.DatosMaestro;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Informacion de los grupos")
public record GruposResponse(

        @Schema(description = "ID unico del grupo", example = "1")
        Long id,

        @Schema(description = "Curso del grupo")
        DatosCurso curso,

        @Schema(description = "Maestro asignado al grupo")
        DatosMaestro maestro,

        @Schema(description = "Aula donde se imparte")
        DatosAula aula,

        @Schema(description = "Horarios del grupo",
                example = "[\"Lunes 08:00 - 10:00\", \"Miércoles 08:00 - 10:00\"]")
        List<String> horarios,

        @Schema(description = "Periodo academico", example = "2026-01")
        String periodo
) {
}
