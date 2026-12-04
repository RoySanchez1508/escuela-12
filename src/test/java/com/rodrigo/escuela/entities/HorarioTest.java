package com.rodrigo.escuela.entities;

import com.rodrigo.escuela.enums.DiaSemana;
import com.rodrigo.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class HorarioTest {

    //fixtures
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
    void create_datosValidos_retornaHorarioConDatos() {
        // Act
        Horario horario = Horario.create(grupo, DiaSemana.LUNES, "08:00", "10:00");

        // Assert
        assertThat(horario.getGrupo()).isSameAs(grupo);
        assertThat(horario.getDiaSemana()).isEqualTo(DiaSemana.LUNES);
        assertThat(horario.getHoraInicio()).isEqualTo("08:00");
        assertThat(horario.getHoraFin()).isEqualTo("10:00");
    }

    @Test
    void create_grupoNulo_lanzaDatoInvalidoException() {
        // Act + Assert
        assertThatThrownBy(() -> Horario.create(null, DiaSemana.LUNES, "08:00", "10:00"))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("El grupo es requerido");
    }

    @Test
    void create_diaNulo_lanzaDatoInvalidoException() {
        // Act + Assert
        assertThatThrownBy(() -> Horario.create(grupo, null, "08:00", "10:00"))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("El dia es requerido");
    }

    @Test
    void create_formatoHoraInvalido_lanzaDatoInvalidoException() {
        // Act + Assert: "8:00" no cumple HH:mm
        assertThatThrownBy(() -> Horario.create(grupo, DiaSemana.LUNES, "8:00", "10:00"))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("La hora es requerida y tiene que tener formato HH:mm.");
    }

    @Test
    void create_horaInicioMayorAHoraFin_lanzaDatoInvalidoException() {
        // Act + Assert: 10:00 -> 08:00
        assertThatThrownBy(() -> Horario.create(grupo, DiaSemana.LUNES, "10:00", "08:00"))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("La hora de fin debe ser posterior a la hora de inicio");
    }

    @Test
    void create_horaInicioIgualAHoraFin_lanzaDatoInvalidoException() {
        // Act + Assert: 08:00 -> 08:00 tampoco es rango valido
        assertThatThrownBy(() -> Horario.create(grupo, DiaSemana.LUNES, "08:00", "08:00"))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("La hora de fin debe ser posterior a la hora de inicio");
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_datosValidos_actualizaTodosLosCampos() {
        // Arrange
        Horario horario = Horario.create(grupo, DiaSemana.LUNES, "08:00", "10:00");

        // Act
        horario.actualizar(grupo, DiaSemana.MIERCOLES, "12:00", "14:00");

        // Assert
        assertThat(horario.getDiaSemana()).isEqualTo(DiaSemana.MIERCOLES);
        assertThat(horario.getHoraInicio()).isEqualTo("12:00");
        assertThat(horario.getHoraFin()).isEqualTo("14:00");
    }

    @Test
    void actualizar_horaFinInvalida_lanzaDatoInvalidoException() {
        // Arrange
        Horario horario = Horario.create(grupo, DiaSemana.LUNES, "08:00", "10:00");

        // Act + Assert
        assertThatThrownBy(() -> horario.actualizar(grupo, DiaSemana.LUNES, "09:00", "25:00"))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("La hora es requerida y tiene que tener formato HH:mm.");

        assertThat(horario.getHoraInicio()).isEqualTo("08:00");
    }

    // ---------- traslapaCon() ----------

    @Test
    void traslapaCon_mismoDiaHorariosEncimados_retornaTrue() {
        // Arrange: LUNES 08:00-10:00 contra 09:00-11:00
        Horario horario = Horario.create(grupo, DiaSemana.LUNES, "08:00", "10:00");

        // Act + Assert
        assertThat(horario.traslapaCon(DiaSemana.LUNES, "09:00", "11:00")).isTrue();
    }

    @Test
    void traslapaCon_mismoDiaHorariosContiguos_retornaFalse() {
        // Arrange: LUNES 08:00-10:00 contra 10:00-12:00: se tocan pero no se traslapan
        Horario horario = Horario.create(grupo, DiaSemana.LUNES, "08:00", "10:00");

        // Act + Assert
        assertThat(horario.traslapaCon(DiaSemana.LUNES, "10:00", "12:00")).isFalse();
        assertThat(horario.traslapaCon(DiaSemana.LUNES, "06:00", "08:00")).isFalse();
    }

    @Test
    void traslapaCon_diaDistinto_retornaFalse() {
        // Arrange: mismo horario pero en otro dia
        Horario horario = Horario.create(grupo, DiaSemana.LUNES, "08:00", "10:00");

        // Act + Assert
        assertThat(horario.traslapaCon(DiaSemana.MARTES, "08:00", "10:00")).isFalse();
    }

    @Test
    void traslapaCon_horarioContenidoCompletamente_retornaTrue() {
        // Arrange: 08:00-10:00 contra 09:00-09:30 queda dentro
        Horario horario = Horario.create(grupo, DiaSemana.LUNES, "08:00", "10:00");

        // Act + Assert
        assertThat(horario.traslapaCon(DiaSemana.LUNES, "09:00", "09:30")).isTrue();
    }

    // ---------- obtenerHorarioCompleto() ----------

    @Test
    void obtenerHorarioCompleto_usaDescripcionDelDia() {
        // Arrange
        Horario horario = Horario.create(grupo, DiaSemana.MIERCOLES, "08:00", "10:00");

        // Act + Assert
        assertThat(horario.obtenerHorarioCompleto()).isEqualTo("Miércoles 08:00 - 10:00");
    }
}
