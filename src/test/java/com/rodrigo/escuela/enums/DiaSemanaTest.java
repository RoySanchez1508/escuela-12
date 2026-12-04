package com.rodrigo.escuela.enums;

import com.rodrigo.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class DiaSemanaTest {

    @Test
    void obtenerCategoriaPorDescripcion_debeEncontrarDia_ignorandoMayusculas() {
        // Act
        DiaSemana dia = DiaSemana.obtenerCategoriaPorDescripcion("lunes");

        // Assert
        assertThat(dia).isEqualTo(DiaSemana.LUNES);
    }

    @Test
    void obtenerCategoriaPorDescripcion_debeEncontrarDia_conTilde() {
        // Act: Miércoles y Sábado llevan acento en su descripcion
        DiaSemana miercoles = DiaSemana.obtenerCategoriaPorDescripcion("Miércoles");
        DiaSemana sabado = DiaSemana.obtenerCategoriaPorDescripcion("Sábado");

        // Assert
        assertThat(miercoles).isEqualTo(DiaSemana.MIERCOLES);
        assertThat(sabado).isEqualTo(DiaSemana.SABADO);
    }

    @Test
    void obtenerCategoriaPorDescripcion_debeEncontrarDia_normalizadoYAcentoJuntos() {
        // Act: "MIERCOLES" sin tilde pero en mayusculas
        DiaSemana dia = DiaSemana.obtenerCategoriaPorDescripcion("MIERCOLES");

        // Assert
        assertThat(dia).isEqualTo(DiaSemana.MIERCOLES);
    }

    @Test
    void obtenerCategoriaPorDescripcion_debeLanzarExcepcion_cuandoNoExisteElDia() {
        // Act + Assert: DOMINGO no esta en el enum
        assertThatThrownBy(() -> DiaSemana.obtenerCategoriaPorDescripcion("Domingo"))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessageContaining("No exíste una dia de la semana con la descripción: Domingo");
    }

    @Test
    void obtenerCategoriaPorDescripcion_debeLanzarExcepcion_cuandoLaDescripcionEsSoloEspacios() {
        // Act + Assert: en escuela validarNoVacio ya no usa isBlank(),
        // asi que "   " pasa la validacion y cae en la busqueda sin exito
        assertThatThrownBy(() -> DiaSemana.obtenerCategoriaPorDescripcion("   "))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessageContaining("No exíste una dia de la semana con la descripción:");
    }

    @Test
    void obtenerCategoriaPorDescripcion_debeLanzarExcepcion_cuandoLaDescripcionEsNula() {
        // Act + Assert
        assertThatThrownBy(() -> DiaSemana.obtenerCategoriaPorDescripcion(null))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("La descripción es requqerida");
    }

    @Test
    void getDescripcion_retornaElNombreEnEspanol() {
        // Assert: la descripcion es la que usa el mapper al formar el horario completo
        assertThat(DiaSemana.MIERCOLES.getDescripcion()).isEqualTo("Miércoles");
        assertThat(DiaSemana.VIERNES.getDescripcion()).isEqualTo("Viernes");
    }
}
