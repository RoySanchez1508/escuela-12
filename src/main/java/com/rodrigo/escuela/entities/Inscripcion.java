package com.rodrigo.escuela.entities;

import com.rodrigo.escuela.exceptions.DatoInvalidoException;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "INSCRIPCIONES", uniqueConstraints = @UniqueConstraint(
        name = "INSCRIPCION_ALU_GRU_UK",
        columnNames = {"ID_ALUMNO", "ID_GRUPO"}
))
@AllArgsConstructor
@NoArgsConstructor
@Getter @Builder
public class Inscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_INSCRIPCION")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_ALUMNO",nullable = false)
    private Alumno alumno;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_GRUPO",nullable = false)
    private Grupo grupo;

    @Builder.Default
    @Column(name = "FECHA_INSCRIPCION",nullable = false)
    private LocalDate fechaInscripcion = LocalDate.now();

    @OneToOne(mappedBy = "inscripcion")
    private Calificacion calificacion;


    public static Inscripcion create(Alumno alumno, Grupo grupo) {

        validarDatos(alumno, grupo);

        return Inscripcion.builder()
                .alumno(alumno)
                .grupo(grupo)
                .fechaInscripcion(LocalDate.now())
                .build();
    }

    public void actualizar(Alumno alumno, Grupo grupo) {

        validarDatos(alumno, grupo);

        this.alumno = alumno;
        this.grupo = grupo;
    }

    private static void validarDatos(Alumno alumno, Grupo grupo) {

        if (alumno == null) {
            throw new DatoInvalidoException("Alumno requerido");
        }

        if (grupo == null) {
            throw new DatoInvalidoException("Grupo requerido");
        }
    }
}
