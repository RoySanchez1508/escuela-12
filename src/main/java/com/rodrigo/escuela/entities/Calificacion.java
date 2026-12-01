package com.rodrigo.escuela.entities;

import com.rodrigo.escuela.exceptions.DatoInvalidoException;
import com.rodrigo.escuela.utils.ValoresNumericosUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "CALIFICACIONES")
@AllArgsConstructor
@NoArgsConstructor
@Getter @Builder
public class Calificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CALIFICACION")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_INSCRIPCION", nullable = false, unique = true)
    private Inscripcion inscripcion;

    @Column(name = "CALIFICACION")
    private BigDecimal calificacion;

    @Builder.Default
    @Column(name = "FECHA_REGISTRO", nullable = false)
    private LocalDate fechaRegistro = LocalDate.now();

    public static Calificacion create(Long id, Inscripcion inscripcion,
                                      BigDecimal calificacion, LocalDate fechaRegistro) {

        if (inscripcion == null) {
            throw new DatoInvalidoException("Inscripción requerida");
        }

        validarDatos(id, inscripcion, calificacion, fechaRegistro);

        return Calificacion.builder()
                .id(id)
                .inscripcion(inscripcion)
                .calificacion(calificacion)
                .fechaRegistro(fechaRegistro)
                .build();
    }

    public void actualizar(Long id, Inscripcion inscripcion, BigDecimal calificacion, LocalDate fechaRegistro) {

        validarDatos(id, inscripcion, calificacion, fechaRegistro);

        this.id=id;
        this.inscripcion=inscripcion;
        this.calificacion = calificacion;
        this.fechaRegistro = fechaRegistro;
    }

    private static void validarDatos(Long id, Inscripcion inscripcion, BigDecimal calificacion, LocalDate fechaRegistro) {

        ValoresNumericosUtils.validarNumeroRequerido(id,"El id de la calificacion es requerido");

        if (inscripcion == null)
            throw new DatoInvalidoException("La inscripcion es requerida");

        ValoresNumericosUtils.validarNumeroRequerido(calificacion, "La calificacion es requerida");

        if (fechaRegistro == null)
            throw new DatoInvalidoException("La fecha de registro es requerida");

        ValoresNumericosUtils.validarRangoBigDecimal(
                calificacion, BigDecimal.ZERO, BigDecimal.TEN,
                "La calificación debe encontrarse entre 0 y 10");

        ValoresNumericosUtils.validarEscalaBigDecimal(calificacion, 1,
                "La calificación solo puede contener un decimal");
    }
}