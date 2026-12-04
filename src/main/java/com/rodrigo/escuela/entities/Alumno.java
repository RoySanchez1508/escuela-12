package com.rodrigo.escuela.entities;

import com.rodrigo.escuela.dto.datos.DatosCalificacion;
import com.rodrigo.escuela.utils.StringCustomUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "ALUMNOS")
@AllArgsConstructor
@NoArgsConstructor
@Getter @Builder
public class Alumno {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_ALUMNO")
    private Long id;

    @Column(name = "NOMBRE", length = 50, nullable = false)
    private String nombre;

    @Column(name = "APELLIDO_PATERNO", length = 50, nullable = false)
    private String apellidoPaterno;

    @Column(name = "APELLIDO_MATERNO", length = 50, nullable = false)
    private String apellidoMaterno;

    @Column(name = "EMAIL", length = 100, nullable = false, unique = true)
    private String email;

    @Column(name = "MATRICULA", length = 10, nullable = false, unique = true)
    private String matricula;

    @Builder.Default
    @Column(name = "FECHA_INGRESO")
    private LocalDate fechaIngreso = LocalDate.now();

    @Builder.Default
    @OneToMany(mappedBy = "alumno", fetch = FetchType.LAZY)
    private List<Inscripcion> inscripciones = new ArrayList<>();



    private static void validarDatos(String nombre, String apellidoPaterno, String apellidoMaterno) {
        StringCustomUtils.validarTamanio(nombre,  1,  50,
                 "El nombre es requerido y debe tener entre 1 y 50 caracteres");
        StringCustomUtils.validarTamanio(apellidoPaterno, 1,  50,
                 "El apellido paterno es requerido y debe tener entre 1 y 50 caracteres");
        StringCustomUtils.validarTamanio(apellidoMaterno, 1, 50,
                 "El apellido materno es requerido y debe tener entre 1 y 50 caracteres");
    }

    public void asignarDatosAcademicos(String email, String matricula) {
        String emailLimpio = email == null ? null : email.trim();
        String matriculaLimpia = matricula == null ? null : matricula.trim();

        StringCustomUtils.validarTamanio(emailLimpio, 1,  200,
                 "El email es requerido y debe tener entre 1 y 100 caracteres");
        StringCustomUtils.validarTamanio(matriculaLimpia, 10,  10,
                 "La matrícula es requerida y debe tener exactamente 10 caracteres");

        this.email = emailLimpio.toLowerCase();
        this.matricula = matriculaLimpia;
    }

    public boolean cambioEnDatos(String nombre, String apellidoPaterno, String apellidoMaterno) {
        validarDatos(nombre, apellidoPaterno, apellidoMaterno);

        return !this.nombre.equals(nombre) ||
                !this.apellidoPaterno.equals(apellidoPaterno) ||
                !this.apellidoMaterno.equals(apellidoMaterno);
    }

    public void actualizar(String nombre, String apellidoPaterno, String apellidoMaterno,
                           String email, String matricula) {
        validarDatos(nombre, apellidoPaterno, apellidoMaterno);

        asignarDatosAcademicos(email, matricula);

        this.nombre = nombre.trim();
        this.apellidoPaterno = apellidoPaterno.trim();
        this.apellidoMaterno = apellidoMaterno.trim();
    }

    public static Alumno crear (
            String nombre, String apellidoPaterno,
            String apellidoMaterno
    ){

        validarDatos(nombre, apellidoPaterno, apellidoMaterno);
        return Alumno.builder()
                .nombre(nombre.trim())
                .apellidoPaterno(apellidoPaterno.trim())
                .apellidoMaterno(apellidoMaterno.trim())
                .build();

    }


    public String obtenerNombreCompleto(){
        return String.join(" ",
                this.getNombre(),
                this.getApellidoPaterno(),
                this.getApellidoMaterno());
    }

    public BigDecimal calcularPromedio(){

        List<BigDecimal> calificaciones = inscripciones.stream()
                .map(Inscripcion::getCalificacion)
                .filter(Objects::nonNull)
                .map(Calificacion::getCalificacion)
                .filter(Objects::nonNull).toList();

        if(calificaciones.isEmpty())
            return BigDecimal.ZERO;

        BigDecimal suma = calificaciones.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return suma.divide(BigDecimal.valueOf(calificaciones.size()),
                2,
                RoundingMode.HALF_UP);
    }
}

