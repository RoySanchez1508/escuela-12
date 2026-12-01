package com.rodrigo.escuela.dto.horarios;

import com.rodrigo.escuela.dto.datos.DatosGrupo;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Informacion de los horarios")
public record HorariosResponse(

        @Schema(description = "ID unico del horario", example = "1")
        Long id,

        @Schema(description = "Grupo al que pertenece el horario")
        DatosGrupo grupo,

        @Schema(description = "Horario formateado", example = "Lunes 08:00 - 10:00")
        String horario
) {
}
