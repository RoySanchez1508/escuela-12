package com.rodrigo.escuela.entities;


import com.rodrigo.escuela.utils.StringCustomUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "MAESTROS")
@NoArgsConstructor
@AllArgsConstructor
@Getter @Builder

public class Maestro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_MAESTRO", length = 50, nullable = false)
    private Long id;

    @Column(name = "NOMBRE", length = 50, nullable = false)
    private String nombre;

    @Column(name = "APELLIDO_PATERNO", length = 50, nullable = false)
    private String apellidoPaterno;

    @Column(name = "APELLIDO_MATERNO", length = 50, nullable = false)
    private String apellidoMaterno;

    @Column(name = "EMAIL", length = 100, unique = true)
    private String email;

    @Column(name = "TELEFONO", length = 10, unique = true)
    private String telefono;

    @Builder.Default
    @OneToMany(mappedBy = "maestro", fetch = FetchType.LAZY)
    private List<Grupo> grupos = new ArrayList<>();


    public static void validarDatos(
            String nombre, String apellidoPaterno,
            String apellidoMaterno, String email,
            String telefono){

        StringCustomUtils.validarTamanio(nombre,
                5, 50,"El nombre es requerido y debe tener entre 5 y 50 caracteres");

        StringCustomUtils.validarTamanio(apellidoPaterno,
                5, 50, "El apellido paterno es requerido y debe de tener entre 5 y 50 caracteres");

        StringCustomUtils.validarTamanio(apellidoMaterno,
                5, 50, "El apellido materno es requerido y debe de tener entre 5 y 50 caracteres");

        StringCustomUtils.validarTamanio(email,
                10, 100, "El email es requerido y debe de tener entre 10 y 100 caracteres");

        StringCustomUtils.validarTamanio(telefono,
                10, 10, "El telefono es requerido y debe de tener 10 caracteres");

    }

    public void actualizar(String nombre, String apellidoPaterno,
                                  String apellidoMaterno, String email,
                                  String telefono){

        validarDatos(nombre,apellidoPaterno,apellidoMaterno,email ,telefono);
        this.nombre=nombre.trim();
        this.apellidoPaterno=apellidoPaterno.trim();
        this.apellidoMaterno=apellidoMaterno.trim();
        this.email=email.trim();
        this.telefono=telefono.trim();

    }

    public static Maestro crear(String nombre, String apellidoPaterno,
                                String apellidoMaterno, String email,
                                String telefono){

        validarDatos(nombre, apellidoPaterno, apellidoMaterno, email, telefono);

        return Maestro.builder()
                .nombre(nombre)
                .apellidoPaterno(apellidoPaterno)
                .apellidoMaterno(apellidoMaterno)
                .email(email)
                .telefono(telefono)
                .build();
    }

    public String obtenerNombreCompleto(){
        return String.join(" ",
                this.getNombre(),
                this.getApellidoPaterno(),
                this.getApellidoMaterno());
    }
}
