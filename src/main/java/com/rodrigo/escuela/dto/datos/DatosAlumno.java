package com.rodrigo.escuela.dto.datos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos basicos de un alumno")
public record DatosAlumno(

        @Schema(description = "Nombre completo del alumno", example = "María Gómez Ramos")
        String nombre,

        @Schema(description = "Matricula del alumno", example = "A2025002")
        String matricula,

        @Schema(description = "Email institucional del alumno", example = "maria.gomez@alumnos.com")
        String email,

        @Schema(description = "Fecha de ingreso", example = "11/01/2025")
        String fechaIngreso
) {
}
