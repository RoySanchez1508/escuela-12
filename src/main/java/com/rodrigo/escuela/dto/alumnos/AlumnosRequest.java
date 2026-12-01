package com.rodrigo.escuela.dto.alumnos;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos necesarios para actualizar o crear un nuevo alumno (email y matricula se autogeneran)")
public record AlumnosRequest(

        @Schema(description = "Nombre del alumno", example = "Carlos")
        @NotBlank(message = "El nombre es requerido")
        @Size(min = 5, max = 50, message = "El nombre tiene que tener de 5 a 50 caracteres")
        String nombre,

        @Schema(description = "Apellido paterno del alumno", example = "González")
        @NotBlank(message = "El apellido paterno es requerido")
        @Size(min = 5, max = 50, message = "El apellido paterno tiene que tener de 5 a 50 caracteres")
        String apellidoPaterno,

        @Schema(description = "Apellido materno del alumno", example = "Ramírez")
        @NotBlank(message = "El apellido materno es requerido")
        @Size(min = 5, max = 50, message = "El apellido materno tiene que tener de 5 a 50 caracteres")
        String apellidoMaterno


) {
}
