package com.rodrigo.escuela.entities;

import com.rodrigo.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class AlumnoTest {

    // ---------- crear() ----------

    @Test
    void crear_datosValidos_retornaAlumnoConDatosSinEspacios() {
        // Act
        Alumno alumno = Alumno.crear("  Rodrigo  ", " Sanchez ", "Aguilar  ");

        // Assert
        assertThat(alumno.getNombre()).isEqualTo("Rodrigo");
        assertThat(alumno.getApellidoPaterno()).isEqualTo("Sanchez");
        assertThat(alumno.getApellidoMaterno()).isEqualTo("Aguilar");
        assertThat(alumno.getFechaIngreso()).isEqualTo(LocalDate.now());
    }

    @Test
    void crear_nombreVacio_lanzaDatoInvalidoException() {
        // Act + Assert
        assertThatThrownBy(() -> Alumno.crear("", "Sanchez", "Aguilar"))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("El nombre es requerido y debe tener entre 1 y 50 caracteres");
    }

    // ---------- cambioEnDatos() ----------

    @Test
    void cambioEnDatos_nombreDistinto_retornaTrue() {
        // Arrange
        Alumno alumno = Alumno.crear("Rodrigo", "Sanchez", "Aguilar");

        // Act
        boolean resultado = alumno.cambioEnDatos("Oswaldo", "Sanchez", "Aguilar");

        // Assert
        assertThat(resultado).isTrue();
    }

    @Test
    void cambioEnDatos_mismosDatos_retornaFalse() {
        // Arrange
        Alumno alumno = Alumno.crear("Rodrigo", "Sanchez", "Aguilar");

        // Act
        boolean resultado = alumno.cambioEnDatos("Rodrigo", "Sanchez", "Aguilar");

        // Assert
        assertThat(resultado).isFalse();
    }

    @Test
    void cambioEnDatos_apellidoPaternoVacio_lanzaDatoInvalidoException() {
        // Arrange
        Alumno alumno = Alumno.crear("Rodrigo", "Sanchez", "Aguilar");

        // Act + Assert
        assertThatThrownBy(() -> alumno.cambioEnDatos("Rodrigo", "", "Aguilar"))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("El apellido paterno es requerido y debe tener entre 1 y 50 caracteres");
    }

    // ---------- asignarDatosAcademicos() ----------

    @Test
    void asignarDatosAcademicos_datosValidos_asignaEmailEnMinusculasYMatriculaSinEspacios() {
        // Arrange
        Alumno alumno = Alumno.crear("Rodrigo", "Sanchez", "Aguilar");

        // Act
        alumno.asignarDatosAcademicos("  Rodrigo.Sanchez@GMAIL.COM ", " 2021392790 ");

        // Assert
        assertThat(alumno.getEmail()).isEqualTo("rodrigo.sanchez@gmail.com");
        assertThat(alumno.getMatricula()).isEqualTo("2021392790");
    }

    @Test
    void asignarDatosAcademicos_matriculaDeLongitudDistintaA10_lanzaDatoInvalidoException() {
        // Arrange
        Alumno alumno = Alumno.crear("Rodrigo", "Sanchez", "Aguilar");

        // Act + Assert
        assertThatThrownBy(() -> alumno.asignarDatosAcademicos("rodrigo.sanchez@gmail.com", "123"))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("La matrícula es requerida y debe tener exactamente 10 caracteres");
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_datosValidos_actualizaDatosPersonalesYAcademicos() {
        // Arrange
        Alumno alumno = Alumno.crear("Rodrigo", "Sanchez", "Aguilar");

        // Act
        alumno.actualizar("  Oswaldo  ", " Acevedo ", "Herrera ", " OSFCIEL@GMAIL.COM ", " 1234567890 ");

        // Assert
        assertThat(alumno.getNombre()).isEqualTo("Oswaldo");
        assertThat(alumno.getApellidoPaterno()).isEqualTo("Acevedo");
        assertThat(alumno.getApellidoMaterno()).isEqualTo("Herrera");
        assertThat(alumno.getEmail()).isEqualTo("osfciel@gmail.com");
        assertThat(alumno.getMatricula()).isEqualTo("1234567890");
    }

    @Test
    void actualizar_emailVacio_lanzaDatoInvalidoException() {
        // Arrange
        Alumno alumno = Alumno.crear("Rodrigo", "Sanchez", "Aguilar");

        // Act + Assert
        assertThatThrownBy(() -> alumno.actualizar(
                "Rodrigo", "Sanchez", "Aguilar", "", "2021392790"))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("El email es requerido y debe tener entre 1 y 100 caracteres");
    }

    // ---------- calcularPromedio() ----------

    private Inscripcion inscripcionConCalificacion(BigDecimal calificacion) {
        return Inscripcion.builder()
                .calificacion(calificacion == null
                        ? null
                        : Calificacion.builder().calificacion(calificacion).build())
                .build();
    }

    @Test
    void calcularPromedio_conNulosYValores_ignoraNulos() {
        // Arrange
        Alumno alumno = Alumno.builder()
                .inscripciones(List.of(
                        inscripcionConCalificacion(null),
                        inscripcionConCalificacion(new BigDecimal("8.00")),
                        inscripcionConCalificacion(new BigDecimal("10.00"))))
                .build();

        // Act
        BigDecimal promedio = alumno.calcularPromedio();

        // Assert
        assertThat(promedio).isEqualByComparingTo("9.00");
    }

    @Test
    void calcularPromedio_resultadoConDecimales_redondeaADosDecimalesHalfUp() {
        // Arrange
        Alumno alumno = Alumno.builder()
                .inscripciones(List.of(
                        inscripcionConCalificacion(new BigDecimal("8.33")),
                        inscripcionConCalificacion(new BigDecimal("8.34")),
                        inscripcionConCalificacion(new BigDecimal("8.34"))))
                .build();

        // Act
        BigDecimal promedio = alumno.calcularPromedio();

        // Assert: 25.01 / 3 = 8.3366... -> 8.34
        assertThat(promedio).isEqualByComparingTo("8.34");
    }

    @Test
    void calcularPromedio_sinCalificaciones_retornaCero() {
        // Arrange
        Alumno alumno = Alumno.crear("Rodrigo", "Sanchez", "Aguilar");

        // Act
        BigDecimal promedio = alumno.calcularPromedio();

        // Assert
        assertThat(promedio).isEqualByComparingTo(BigDecimal.ZERO);
    }
}
