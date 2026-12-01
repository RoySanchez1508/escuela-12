package com.rodrigo.escuela.dto.cursos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Datos necesarios para actualizar o crear un nuevo curso")
public record CursosRequest(

        @Schema(description = "Nombre del curso", example = "Historia")
        @NotBlank(message = "El nombre es requerido")
        @Size(min = 3, max = 100, message = "El nombre tiene que tener de 3 a 100 caracteres")
        String nombre,

        @Schema(description = "Descripcion del curso", example = "Curso de la escuela completo")
        @Size(max = 200, message = "La descripcion no puede superar los 200 caracteres")
        String descripcion,

        @Schema(description = "Creditos del curso", example = "8")
        @NotNull(message = "Los creditos son requeridos")
        @Min(value = 1, message = "Los creditos deben ser minimo 1")
        @Max(value = 99, message = "Los creditos deben ser maximo 99")
        Integer creditos
) {
}
