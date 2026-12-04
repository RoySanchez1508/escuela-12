package com.rodrigo.escuela.entities;

import com.rodrigo.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class CursoTest {

    // ---------- create() ----------

    @Test
    void create_datosValidos_retornaCursoConDatos() {
        // Act
        Curso curso = Curso.create("Historia", "Curso de historia universal", 8);

        // Assert
        assertThat(curso.getNombre()).isEqualTo("Historia");
        assertThat(curso.getDescripcion()).isEqualTo("Curso de historia universal");
        assertThat(curso.getCreditos()).isEqualTo(8);
    }

    @Test
    void create_descripcionNula_retornaCursoSinDescripcion() {
        // Act: la descripcion es opcional
        Curso curso = Curso.create("Historia", null, 8);

        // Assert
        assertThat(curso.getDescripcion()).isNull();
    }

    @Test
    void create_nombreCorto_lanzaDatoInvalidoException() {
        // Act + Assert: "Ab" tiene menos de 3 caracteres
        assertThatThrownBy(() -> Curso.create("Ab", "descripcion", 8))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("El nombre debe contener entre 3 y 100 caracteres");
    }

    @Test
    void create_descripcionMayorA200_lanzaDatoInvalidoException() {
        // Act + Assert
        assertThatThrownBy(() -> Curso.create("Historia", "x".repeat(201), 8))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("La descripción no puede superar los 200 caracteres");
    }

    @Test
    void create_creditosFueraDeRango_lanzaDatoInvalidoException() {
        // Act + Assert: 0 esta fuera del rango 1 - 99
        assertThatThrownBy(() -> Curso.create("Historia", "descripcion", 0))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("Los créditos deben encontrarse entre 1 y 99");
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_datosValidos_actualizaTodosLosCampos() {
        // Arrange
        Curso curso = Curso.create("Historia", "Curso de historia universal", 8);

        // Act
        curso.actualizar("Geografia", "Curso de geografia", 10);

        // Assert
        assertThat(curso.getNombre()).isEqualTo("Geografia");
        assertThat(curso.getDescripcion()).isEqualTo("Curso de geografia");
        assertThat(curso.getCreditos()).isEqualTo(10);
    }

    @Test
    void actualizar_creditosNulos_lanzaDatoInvalidoException() {
        // Arrange
        Curso curso = Curso.create("Historia", "Curso de historia universal", 8);

        // Act + Assert
        assertThatThrownBy(() -> curso.actualizar("Geografia", "Curso de geografia", null))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("Los créditos deben encontrarse entre 1 y 99");
    }
}
