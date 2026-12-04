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

    @Column(name = "PERIODO", length = 7, nullable = false)
    private String periodo;

    @Builder.Default
    @OneToMany(mappedBy = "grupo", fetch = FetchType.LAZY)
    private List<Inscripcion> inscripciones = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "grupo", fetch = FetchType.LAZY)
    private List<Horario> horarios = new ArrayList<>();


    public static Grupo create(Curso curso, Maestro maestro, Aula aula, String periodo) {
        String periodoLimpio = periodo == null ? null : periodo.trim();

        validarDatos(curso, maestro, aula, periodoLimpio);

        return Grupo.builder()
                .curso(curso)
                .maestro(maestro)
                .aula(aula)
                .periodo(periodoLimpio)
                .build();
    }

    public void actualizar(Curso curso, Maestro maestro,
                           Aula aula, String periodo) {

        String periodoLimpio = periodo == null ? null : periodo.trim();

        validarDatos(curso, maestro, aula, periodoLimpio);

        this.curso = curso;
        this.maestro = maestro;
        this.aula = aula;
        this.periodo = periodoLimpio;
    }

    public static void validarDatos(
            Curso curso, Maestro maestro, Aula aula, String periodo
    ){

        if(curso == null)
            throw new DatoInvalidoException("El grupo es requerido");

        if(maestro == null)
            throw new DatoInvalidoException("El maestro es requerido");

        if (aula == null)
            throw new DatoInvalidoException("El aula es requerida");

        StringCustomUtils.validarFormatoPeriodo(periodo,"El periodo debe de tener el formato yyyy-dd");

}
}
