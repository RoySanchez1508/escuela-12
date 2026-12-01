package com.rodrigo.escuela.dto.maestros;

import com.rodrigo.escuela.dto.datos.DatosCurso;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Informacion de un maestro")
public record MaestrosResponse(

        @Schema(description = "ID unico del maestro", example = "1")
        Long id,

        @Schema(description = "Nombre completo del maestro", example = "Laura Martínez Martínez")
        String nombre,

        @Schema(description = "Email del maestro", example = "laura.martinez@escuela.com")
        String email,

        @Schema(description = "Telefono del maestro", example = "5551010789")
        String telefono,

        @Schema(description = "Cursos que imparte el maestro")
        List<DatosCurso> cursos
) {
}
