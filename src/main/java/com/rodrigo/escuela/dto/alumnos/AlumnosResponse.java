package com.rodrigo.escuela.dto.alumnos;

import com.rodrigo.escuela.dto.datos.DatosCalificacion;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Informacion de un alumno")
public record AlumnosResponse(

        @Schema(description = "ID unico del alumno", example = "1")
        Long id,

        @Schema(description = "Nombre completo del alumno", example = "Juan Pérez López")
        String nombre,

        @Schema(description = "Email institucional autogenerado", example = "juan.perez@alumnos.com")
        String email,

        @Schema(description = "Matricula autogenerada", example = "A2025001")
        String matricula,

        @Schema(description = "Fecha de ingreso del alumno", example = "10/01/2025")
        String fechaIngreso,

        @Schema(description = "Materias inscritas con su calificacion (null si no existe)")
        List<DatosCalificacion> calificaciones,

        @Schema(description = "Promedio de las calificaciones registradas", example = "8.0")
        BigDecimal promedio
) {
}
