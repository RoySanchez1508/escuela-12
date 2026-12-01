package com.rodrigo.escuela.entities;

import com.rodrigo.escuela.enums.DiaSemana;
import com.rodrigo.escuela.exceptions.DatoInvalidoException;
import com.rodrigo.escuela.utils.StringCustomUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "GRUPOS", uniqueConstraints = @UniqueConstraint(
                        name = "GRUPO_CU_MA_AU_PE_UK",
                        columnNames = {"ID_CURSO", "ID_MAESTRO", "ID_AULA", "PERIODO"}
))
@NoArgsConstructor
@AllArgsConstructor
@Getter@Builder
public class Grupo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_GRUPO")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_CURSO", nullable = false)
    private Curso curso;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_MAESTRO", nullable = false)
    private Maestro maestro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_AULA", nullable = false)
    private Aula aula;

    @Column(name = "PERIODO", length = 20, nullable = false)
    private String periodo;

    @Builder.Default
    @OneToMany(mappedBy = "grupo", fetch = FetchType.LAZY)
    private List<Inscripcion> inscripciones = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "grupo", fetch = FetchType.LAZY)
    private List<Horario> horarios = new ArrayList<>();

    public boolean tieneTraslape(DiaSemana dia, String horaInicio, String horaFin) {

        return horarios != null && horarios.stream()
                .anyMatch(horario -> horario.traslapaCon(dia, horaInicio, horaFin));
    }

    public static Grupo create(Curso curso, Maestro maestro, Aula aula, String periodo) {
        validarDatos(curso, maestro, aula, periodo);

        return Grupo.builder()
                .curso(curso)
                .maestro(maestro)
                .aula(aula)
                .periodo(periodo.trim())
                .build();
    }

    public void actualizar(Curso curso, Maestro maestro,
                           Aula aula, String periodo) {

        validarDatos(curso, maestro, aula, periodo);

        this.curso = curso;
        this.maestro = maestro;
        this.aula = aula;
        this.periodo = periodo.trim();
    }

    private static void validarDatos(Curso curso, Maestro maestro,
                                     Aula aula, String periodo) {

        if (curso == null) {
            throw new DatoInvalidoException("Curso requerido");
        }

        if (maestro == null) {
            throw new DatoInvalidoException("Maestro requerido");
        }

        if (aula == null) {
            throw new DatoInvalidoException("Aula requerida");
        }

        StringCustomUtils.validarFormatoPeriodo(periodo,
                "El periodo debe tener el formato yyyy-MM, por ejemplo 2026-01");
    }
}
