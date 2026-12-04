package com.rodrigo.escuela.entities;

import com.rodrigo.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class InscripcionTest {

    //fixtures
    private Alumno alumno = Alumno.builder()
            .id(1L)
            .nombre("Carlos")
            .apellidoPaterno("Gonzalez")
            .apellidoMaterno("Ramirez")
            .email("carlos.gonzalez@alumnos.com")
            .matricula("2021392790")
            .build();

    private Grupo grupo = Grupo.builder()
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
            .build();

    // ---------- create() ----------

    @Test
    void create_datosValidos_retornaInscripcionConFechaDeHoy() {
        // Act
        Inscripcion inscripcion = Inscripcion.create(alumno, grupo);

        // Assert
        assertThat(inscripcion.getAlumno()).isSameAs(alumno);
        assertThat(inscripcion.getGrupo()).isSameAs(grupo);
        assertThat(inscripcion.getFechaInscripcion()).isEqualTo(LocalDate.now());
        assertThat(inscripcion.getCalificacion()).isNull();
    }

    @Test
    void create_alumnoNulo_lanzaDatoInvalidoException() {
        // Act + Assert
        assertThatThrownBy(() -> Inscripcion.create(null, grupo))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("Alumno requerido");
    }

    @Test
    void create_grupoNulo_lanzaDatoInvalidoException() {
        // Act + Assert
        assertThatThrownBy(() -> Inscripcion.create(alumno, null))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("Grupo requerido");
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_grupoDistinto_cambiaGrupoYConservaFecha() {
        // Arrange
        Inscripcion inscripcion = Inscripcion.create(alumno, grupo);

        Grupo otroGrupo = Grupo.builder()
                .id(2L)
                .curso(grupo.getCurso())
                .maestro(grupo.getMaestro())
                .aula(grupo.getAula())
                .periodo("2026-02")
                .build();

        // Act
        inscripcion.actualizar(alumno, otroGrupo);

        // Assert
        assertThat(inscripcion.getGrupo()).isSameAs(otroGrupo);
        assertThat(inscripcion.getFechaInscripcion()).isEqualTo(LocalDate.now());
    }

    @Test
    void actualizar_alumnoNulo_lanzaDatoInvalidoException() {
        // Arrange
        Inscripcion inscripcion = Inscripcion.create(alumno, grupo);

        // Act + Assert
        assertThatThrownBy(() -> inscripcion.actualizar(null, grupo))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("Alumno requerido");

        assertThat(inscripcion.getAlumno()).isSameAs(alumno);
    }
}
