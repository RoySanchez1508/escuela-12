package com.rodrigo.escuela.mappers;

import com.rodrigo.escuela.dto.datos.DatosGrupo;
import com.rodrigo.escuela.dto.horarios.HorariosRequest;
import com.rodrigo.escuela.dto.horarios.HorariosResponse;
import com.rodrigo.escuela.entities.Grupo;
import com.rodrigo.escuela.entities.Horario;
import com.rodrigo.escuela.enums.DiaSemana;
import org.springframework.stereotype.Component;

@Component
public class HorarioMapper {

    public Horario requestAEntidad(HorariosRequest request, Grupo grupo){

        return request == null
                ? null
                : Horario.create(
                        grupo,
                        DiaSemana.obtenerCategoriaPorDescripcion(request.dia()),
                        request.horaInicio(),
                        request.horaFin());
    }

    public HorariosResponse entidadAResponse(Horario horario){
        return horario == null
                ? null
                : new HorariosResponse(
                        horario.getId(),
                        aDatosGrupo(horario.getGrupo()),
                        formatear(horario));
    }

    public static String formatear(Horario horario) {
        return String.format("%s %s - %s",
                horario.getDiaSemana().getDescripcion(),
                horario.getHoraInicio(),
                horario.getHoraFin());
    }

    public static DatosGrupo aDatosGrupo(Grupo grupo) {

        if (grupo == null)
            return null;

        return new DatosGrupo(
                grupo.getCurso() == null
                        ? null : grupo.getCurso().getNombre(),
                grupo.getMaestro() == null
                        ? null : grupo.getMaestro().obtenerNombreCompleto(),
                grupo.getAula() == null
                        ? null : grupo.getAula().getNombre(),
                grupo.getPeriodo());
    }
}
