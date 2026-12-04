package com.rodrigo.escuela.entities;

import com.rodrigo.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class MaestroTest {

    // ---------- crear() ----------

    @Test
    void crear_datosValidos_retornaMaestroConDatos() {
        // Act
        Maestro maestro = Maestro.crear("Ossciel", "Acevedo", "Herrera",
                "ossciel.herrera@gmail.com", "5512345678");

        // Assert
        assertThat(maestro.getNombre()).isEqualTo("Ossciel");
        assertThat(maestro.getApellidoPaterno()).isEqualTo("Acevedo");
        assertThat(maestro.getApellidoMaterno()).isEqualTo("Herrera");
        assertThat(maestro.getEmail()).isEqualTo("ossciel.herrera@gmail.com");
        assertThat(maestro.getTelefono()).isEqualTo("5512345678");
    }

    @Test
    void crear_nombreCorto_lanzaDatoInvalidoException() {
        // Act + Assert: "Ab" tiene menos de 5 caracteres
        assertThatThrownBy(() -> Maestro.crear(
                "Ab", "Acevedo", "Herrera", "ossciel.herrera@gmail.com", "5512345678"))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("El nombre es requerido y debe tener entre 5 y 50 caracteres");
    }

    @Test
    void crear_telefonoDeLongitudDistintaA10_lanzaDatoInvalidoException() {
        // Act + Assert: "12345" no tiene 10 caracteres
        assertThatThrownBy(() -> Maestro.crear(
                "Ossciel", "Acevedo", "Herrera", "ossciel.herrera@gmail.com", "12345"))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("El telefono es requerido y debe de tener 10 caracteres");
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_datosValidos_actualizaTodosLosCamposSinEspacios() {
        // Arrange
        Maestro maestro = Maestro.crear("Ossciel", "Acevedo", "Herrera",
                "ossciel.herrera@gmail.com", "5512345678");

        // Act
        maestro.actualizar("  Laura  ", " Martinez ", "Martinez ", " laura.martinez@gmail.com ", "5551010789");

        // Assert
        assertThat(maestro.getNombre()).isEqualTo("Laura");
        assertThat(maestro.getApellidoPaterno()).isEqualTo("Martinez");
        assertThat(maestro.getApellidoMaterno()).isEqualTo("Martinez");
        assertThat(maestro.getEmail()).isEqualTo("laura.martinez@gmail.com");
        assertThat(maestro.getTelefono()).isEqualTo("5551010789");
    }

    @Test
    void actualizar_emailCorto_lanzaDatoInvalidoException() {
        // Arrange
        Maestro maestro = Maestro.crear("Ossciel", "Acevedo", "Herrera",
                "ossciel.herrera@gmail.com", "5512345678");

        // Act + Assert: "a@b.co" tiene menos de 10 caracteres
        assertThatThrownBy(() -> maestro.actualizar(
                "Ossciel", "Acevedo", "Herrera", "a@b.co", "5512345678"))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("El email es requerido y debe de tener entre 10 y 100 caracteres");
    }

    // ---------- obtenerNombreCompleto() ----------

    @Test
    void obtenerNombreCompleto_tresCampos_losUneEnOrden() {
        // Arrange
        Maestro maestro = Maestro.crear("Ossciel", "Acevedo", "Herrera",
                "ossciel.herrera@gmail.com", "5512345678");

        // Act + Assert
        assertThat(maestro.obtenerNombreCompleto()).isEqualTo("Ossciel Acevedo Herrera");
    }
}
