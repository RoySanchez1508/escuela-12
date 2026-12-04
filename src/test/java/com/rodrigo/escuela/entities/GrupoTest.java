package com.rodrigo.escuela.entities;

import com.rodrigo.escuela.exceptions.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class GrupoTest {

    //fixtures
    private Curso curso = Curso.create("Historia", "Curso de historia universal", 8);

    private Maestro maestro = Maestro.builder()
            .id(1L)
            .nombre("Ossciel")
            .apellidoPaterno("Acevedo")
            .apellidoMaterno("Herrera")
            .email("ossciel.herrera@gmail.com")
            .telefono("5512345678")
            .build();

    private Aula aula = Aula.builder()
            .id(1L)
            .nombre("Aula 101")
            .capacidad(30)
            .build();

    // ---------- create() ----------

    @Test
    void create_datosValidos_retornaGrupoConPeriodoSinEspacios() {
        // Act
        Grupo grupo = Grupo.create(curso, maestro, aula, " 2026-01 ");

        // Assert
        assertThat(grupo.getCurso()).isSameAs(curso);
        assertThat(grupo.getMaestro()).isSameAs(maestro);
        assertThat(grupo.getAula()).isSameAs(aula);
        assertThat(grupo.getPeriodo()).isEqualTo("2026-01");
    }

    @Test
    void create_cursoNulo_lanzaDatoInvalidoException() {
        // Act + Assert
        assertThatThrownBy(() -> Grupo.create(null, maestro, aula, "2026-01"))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("El grupo es requerido");
    }

    @Test
    void create_maestroNulo_lanzaDatoInvalidoException() {
        // Act + Assert
        assertThatThrownBy(() -> Grupo.create(curso, null, aula, "2026-01"))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("El maestro es requerido");
    }

    @Test
    void create_aulaNula_lanzaDatoInvalidoException() {
        // Act + Assert
        assertThatThrownBy(() -> Grupo.create(curso, maestro, null, "2026-01"))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("El aula es requerida");
    }

    @Test
    void create_periodoFormatoInvalido_lanzaDatoInvalidoException() {
        // Act + Assert: "2026-1" no es yyyy-MM
        assertThatThrownBy(() -> Grupo.create(curso, maestro, aula, "2026-1"))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("El periodo debe de tener el formato yyyy-dd");
    }

    @Test
    void create_periodoMesFueraDeRango_lanzaDatoInvalidoException() {
        // Act + Assert: el mes 13 no existe
        assertThatThrownBy(() -> Grupo.create(curso, maestro, aula, "2026-13"))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("El periodo debe de tener el formato yyyy-dd");
    }

    @Test
    void create_periodoVacio_lanzaDatoInvalidoException() {
        // Act + Assert
        assertThatThrownBy(() -> Grupo.create(curso, maestro, aula, "   "))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("El periodo debe de tener el formato yyyy-dd");
    }

    // ---------- actualizar() ----------

    @Test
    void actualizar_datosValidos_actualizaRelacionesYPeriodoSinEspacios() {
        // Arrange
        Grupo grupo = Grupo.create(curso, maestro, aula, "2026-01");

        Curso otroCurso = Curso.create("Geografia", "Curso de geografia", 10);

        // Act
        grupo.actualizar(otroCurso, maestro, aula, " 2026-02 ");

        // Assert
        assertThat(grupo.getCurso()).isSameAs(otroCurso);
        assertThat(grupo.getPeriodo()).isEqualTo("2026-02");
    }

    @Test
    void actualizar_cursoNulo_lanzaDatoInvalidoException() {
        // Arrange
        Grupo grupo = Grupo.create(curso, maestro, aula, "2026-01");

        // Act + Assert
        assertThatThrownBy(() -> grupo.actualizar(null, maestro, aula, "2026-02"))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("El grupo es requerido");

        assertThat(grupo.getCurso()).isSameAs(curso);
    }
}
