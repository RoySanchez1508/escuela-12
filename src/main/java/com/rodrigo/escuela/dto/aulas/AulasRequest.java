package com.rodrigo.escuela.dto.aulas;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos necesarios para actualizar o crear una nueva aula")
public record AulasRequest(

        @Schema(description = "Nombre del aula", example = "Aula 101")
        @NotBlank(message = "El nombre es requerido")
        @Size(min = 5, max = 30, message = "El nombre tiene que tener de 5 a 30 caracteres")
        String nombre,

        @Schema(description = "Capacidad del aula", example = "30")
        @NotNull(message = "La capacidad es requerida")
        @Positive(message = "La capacidad debe ser positiva")
        Integer capacidad
) {
}
