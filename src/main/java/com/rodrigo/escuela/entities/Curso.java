package com.rodrigo.escuela.entities;

import com.rodrigo.escuela.exceptions.DatoInvalidoException;
import com.rodrigo.escuela.utils.StringCustomUtils;
import com.rodrigo.escuela.utils.ValoresNumericosUtils;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "CURSOS")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
@Getter
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CURSO")
    private Long id;

    @Column(name = "NOMBRE", length = 100, nullable = false, unique = true)
    private String nombre;

    @Column(name = "DESCRIPCION", length = 200)
    private String descripcion;

    @Column(name = "CREDITOS", nullable = false)
    private Integer creditos;

    @Builder.Default
    @OneToMany(mappedBy = "curso", fetch = FetchType.LAZY)
    private List<Grupo> grupos = new ArrayList<>();

    public static Curso create(String nombre, String descripcion,
                               Integer creditos) {

        validarDatos(nombre, descripcion, creditos);

        return Curso.builder()
                .nombre(nombre)
                .descripcion(descripcion)
                .creditos(creditos)
                .build();
    }

    public void actualizar(String nombre, String descripcion,
                           Integer creditos) {

        validarDatos(nombre, descripcion, creditos);

        this.nombre = nombre;
        this.descripcion = descripcion;
        this.creditos = creditos;
    }

    private static void validarDatos(String nombre, String descripcion,
                                     Integer creditos) {

        StringCustomUtils.validarTamanio(nombre, 3, 100,
                "El nombre debe contener entre 3 y 100 caracteres");

        if (descripcion != null && descripcion.length() > 200) {
            throw new DatoInvalidoException(
                    "La descripción no puede superar los 200 caracteres");
        }

        ValoresNumericosUtils.validarRangoEntero(creditos, 1, 99,
                "Los créditos deben encontrarse entre 1 y 99");
    }
}
