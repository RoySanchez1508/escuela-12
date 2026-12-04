package com.rodrigo.escuela.entities;

import com.rodrigo.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class AulaTest {

    // ---------- crear() ----------

    @Test
    void crear_datosValidos_retornaAulaSinEspacios() {
        // Act
        Aula aula = Aula.crear("  Aula 101  ", 30);

        // Assert
        assertThat(aula.getNombre()).isEqualTo("Aula 101");
        assertThat(aula.getCapacidad()).isEqualTo(30);
    }

    @Test
    void crear_nombreCorto_lanzaDatoInvalidoException() {
        // Act + Assert: "A1" tiene menos de 5 caracteres
        assertThatThrownBy(() -> Aula.crear("A1", 30))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("El nombre es requerido y debe tener entre 5 y 30 caracteres");
    }

    @Test
    void crear_capacidadNegativa_lanzaDatoInvalidoException() {
        // Act + Assert
        assertThatThrownBy(() -> Aula.crear("Aula 101", -5))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("La cantidad debe de ser positivo");
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_datosValidos_actualizaNombreYSinEspacios() {
        // Arrange
        Aula aula = Aula.crear("Aula 101", 30);

        // Act
        aula.actualizar("  Aula 202  ", 45);

        // Assert
        assertThat(aula.getNombre()).isEqualTo("Aula 202");
        assertThat(aula.getCapacidad()).isEqualTo(45);
    }

    @Test
    void actualizar_capacidadNula_lanzaDatoInvalidoException() {
        // Arrange
        Aula aula = Aula.crear("Aula 101", 30);

        // Act + Assert
        assertThatThrownBy(() -> aula.actualizar("Aula 202", null))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("La cantidad debe de ser positivo");
    }
}
