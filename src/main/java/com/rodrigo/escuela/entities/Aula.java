package com.rodrigo.escuela.entities;

import com.rodrigo.escuela.utils.StringCustomUtils;
import com.rodrigo.escuela.utils.ValoresNumericosUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "AULAS")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
public class Aula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_AULA")
    private Long id;

    @Column(name = "NOMBRE", length = 30, nullable = false, unique = true)
    private String nombre;

    @Column(name = "CAPACIDAD", length = 4, nullable = false)
    private Integer capacidad;

    @Builder.Default
    @OneToMany(mappedBy = "aula", fetch = FetchType.LAZY)
    private List<Grupo> grupos = new ArrayList<>();

    public static void validarDatos(String nombre, Integer capacidad){

        StringCustomUtils.validarTamanio(nombre, 5,30, "El nombre es requerido y debe tener entre 5 y 30 caracteres");

        ValoresNumericosUtils.validarEnteroPositivo(capacidad, "La cantidad debe de ser positivo");
    }

    public void actualizar(String nombre, Integer capacidad){
        validarDatos(nombre, capacidad);

        this.nombre=nombre.trim();
        this.capacidad=capacidad;
    }

    public static Aula crear (String nombre, Integer capacidad){

        validarDatos(nombre, capacidad);

        return Aula.builder()
                .nombre(nombre.trim())
                .capacidad(capacidad)
                .build();
    }

}
