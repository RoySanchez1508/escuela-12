package com.rodrigo.escuela.entities;

import com.rodrigo.escuela.enums.DiaSemana;
import com.rodrigo.escuela.exceptions.DatoInvalidoException;
import com.rodrigo.escuela.utils.StringCustomUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Entity
@Table(name = "HORARIOS")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
public class Horario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_HORARIO")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_GRUPO", nullable = false)
    private Grupo grupo;

    @Enumerated(EnumType.STRING)
    @Column(name = "DIA", nullable = false)
    private DiaSemana diaSemana;

    @Column(name = "HORA_INICIO", length = 5, nullable = false)
    private String horaInicio;

    @Column(name = "HORA_FIN", length = 5, nullable = false)
    private String horaFin;

    public static Horario create(Grupo grupo, DiaSemana dia,
                                 String horaInicio, String horaFin) {

        validarDatos(grupo, dia, horaInicio, horaFin);

        return Horario.builder()
                .grupo(grupo)
                .diaSemana(dia)
                .horaInicio(horaInicio)
                .horaFin(horaFin)
                .build();
    }

    public void actualizar(Grupo grupo, DiaSemana dia, String horaInicio, String horaFin) {

        validarDatos(grupo, dia, horaInicio, horaFin);

        this.grupo = grupo;
        this.diaSemana = dia;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }

    public static void validarDatos(
            Grupo grupo, DiaSemana diaSemana,
            String horaInicio, String horaFin){

        if(grupo == null)
            throw new DatoInvalidoException("El grupo es requerido");

        if(diaSemana == null)
            throw new DatoInvalidoException("El dia es requerido");

        StringCustomUtils.validarFormatoHora(horaInicio,
                "La hora es requerida y tiene que tener formato HH:mm.");

        StringCustomUtils.validarFormatoHora(horaFin,
                "La hora es requerida y tiene que tener formato HH:mm.");

        if (!LocalTime.parse(horaFin).isAfter(LocalTime.parse(horaInicio))) {
            throw new DatoInvalidoException(
                    "La hora de fin debe ser posterior a la hora de inicio");
        }

    }

    public boolean traslapaCon(DiaSemana dia, String horaInicio, String horaFin) {

        if (this.diaSemana != dia)
            return false;

        LocalTime miInicio = LocalTime.parse(this.horaInicio);
        LocalTime miFin = LocalTime.parse(this.horaFin);
        LocalTime otraInicio = LocalTime.parse(horaInicio);
        LocalTime otraFin = LocalTime.parse(horaFin);

        return otraInicio.isBefore(miFin) && miInicio.isBefore(otraFin);
    }

    public String obtenerHorarioCompleto(){

        return String.format("%s %s - %s",
                this.getDiaSemana().getDescripcion(),
                this.getHoraInicio(),
                this.getHoraFin());
    }
}
