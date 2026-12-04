package com.rodrigo.escuela.entities;

import com.rodrigo.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class CalificacionTest {

    //fixtures
    private Inscripcion inscripcion = Inscripcion.builder()
            .id(1L)
            .alumno(Alumno.builder()
                    .id(1L)
                    .nombre("Carlos")
                    .apellidoPaterno("Gonzalez")
                    .apellidoMaterno("Ramirez")
                    .email("carlos.gonzalez@alumnos.com")
                    .matricula("2021392790")
                    .build())
            .grupo(Grupo.builder()
                    .id(1L)
                    .curso(Curso.create("Historia", "Curso de historia universal", 8))
                    .maestro(Maestro.builder()
                            .id(1L)
                            .nombre("Ossciel")
                            .apellidoPaterno("Acevedo")
                            .apellidoMaterno("Herrera")
                            .email("ossciel.herrera@gmail.com")
                            .telefono("5512345678")
                            .build())
                    .aula(Aula.builder()
                            .id(1L)
                            .nombre("Aula 101")
                            .capacidad(30)
                            .build())
                    .periodo("2026-01")
                    .build())
            .build();

    // ---------- create() ----------

    @Test
    void create_datosValidos_retornaCalificacionConDatos() {
        // Act
        Calificacion calificacion = Calificacion.create(
                1L, inscripcion, new BigDecimal("9.5"), LocalDate.now());

        // Assert
        assertThat(calificacion.getId()).isEqualTo(1L);
        assertThat(calificacion.getInscripcion()).isSameAs(inscripcion);
        assertThat(calificacion.getCalificacion()).isEqualByComparingTo("9.5");
        assertThat(calificacion.getFechaRegistro()).isEqualTo(LocalDate.now());
    }

    @Test
    void create_idNulo_lanzaDatoInvalidoException() {
        // Act + Assert
        assertThatThrownBy(() -> Calificacion.create(
                null, inscripcion, new BigDecimal("9.5"), LocalDate.now()))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("El id de la calificacion es requerido");
    }

    @Test
    void create_inscripcionNula_lanzaDatoInvalidoException() {
        // Act + Assert: create valida la inscripcion antes que el resto
        assertThatThrownBy(() -> Calificacion.create(
                1L, null, new BigDecimal("9.5"), LocalDate.now()))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("Inscripción requerida");
    }

    @Test
    void create_calificacionNula_lanzaDatoInvalidoException() {
        // Act + Assert
        assertThatThrownBy(() -> Calificacion.create(
                1L, inscripcion, null, LocalDate.now()))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("La calificacion es requerida");
    }

    @Test
    void create_fechaRegistroNula_lanzaDatoInvalidoException() {
        // Act + Assert
        assertThatThrownBy(() -> Calificacion.create(
                1L, inscripcion, new BigDecimal("9.5"), null))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("La fecha de registro es requerida");
    }

    @Test
    void create_calificacionFueraDeRango_lanzaDatoInvalidoException() {
        // Act + Assert: 10.5 supera el maximo
        assertThatThrownBy(() -> Calificacion.create(
                1L, inscripcion, new BigDecimal("10.5"), LocalDate.now()))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("La calificación debe encontrarse entre 0 y 10");

        // Act + Assert: -1 es negativa
        assertThatThrownBy(() -> Calificacion.create(
                1L, inscripcion, new BigDecimal("-1"), LocalDate.now()))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("La calificación debe encontrarse entre 0 y 10");
    }

    @Test
    void create_calificacionConDosDecimales_lanzaDatoInvalidoException() {
        // Act + Assert: 9.55 tiene dos decimales
        assertThatThrownBy(() -> Calificacion.create(
                1L, inscripcion, new BigDecimal("9.55"), LocalDate.now()))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("La calificación solo puede contener un decimal");
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_valorValido_actualizaCalificacion() {
        // Arrange
        Calificacion calificacion = Calificacion.create(
                1L, inscripcion, new BigDecimal("8.0"), LocalDate.now());

        // Act
        calificacion.actualizar(1L, inscripcion, new BigDecimal("9.9"), LocalDate.now());

        // Assert
        assertThat(calificacion.getCalificacion()).isEqualByComparingTo("9.9");
    }

    @Test
    void actualizar_valorInvalido_lanzaDatoInvalidoExceptionYConservaOriginal() {
        // Arrange
        Calificacion calificacion = Calificacion.create(
                1L, inscripcion, new BigDecimal("8.0"), LocalDate.now());

        // Act + Assert
        assertThatThrownBy(() -> calificacion.actualizar(
                1L, inscripcion, new BigDecimal("11"), LocalDate.now()))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("La calificación debe encontrarse entre 0 y 10");

        assertThat(calificacion.getCalificacion()).isEqualByComparingTo("8.0");
    }
}
