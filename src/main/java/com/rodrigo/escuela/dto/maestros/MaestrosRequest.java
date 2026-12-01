package com.rodrigo.escuela.dto.maestros;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos necesarios para actualizar o crear un nuevo maestro")
public record MaestrosRequest(

        @Schema(description = "Nombre del maestro", example = "Ossciel")
        @NotBlank(message = "El nombre es requerido")
        @Size(min = 5, max = 50, message = "El nombre tiene que tener de 5 a 50 caracteres")
        String nombre,

        @Schema(description = "Apellido paterno del maestro", example = "Acevedo")
        @NotBlank(message = "El apellido paterno es requerido")
        @Size(min = 5, max = 50, message = "El apellido paterno tiene que tener de 5 a 50 caracteres")
        String apellidoPaterno,

        @Schema(description = "Apellido materno del maestro", example = "Herrera")
        @NotBlank(message = "El apellido materno es requerido")
        @Size(min = 5, max = 50, message = "El apellido materno tiene que tener de 5 a 50 caracteres")
        String apellidoMaterno,

        @Schema(description = "Email del maestro", example = "ossciel.herrera@gmail.com")
        @NotBlank(message = "El email es requerido")
        @Size(min = 10, max = 100, message = "El email tiene que tener de 10 a 100 caracteres")
        @Email(message = "El email debe de tener un formato valido")
        String email,

        @Schema(description = "Telefono del maestro", example = "5512345678")
        @NotBlank(message = "El telefono es requerido")
        @Pattern(regexp = "^[0-9]{10}$", message = "El telefono solo debe de contener 10 digitos")
        String telefono
) {
}
