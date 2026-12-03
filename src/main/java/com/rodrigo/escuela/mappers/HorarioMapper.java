package com.rodrigo.escuela.mappers;

import com.rodrigo.escuela.dto.datos.DatosGrupo;
import com.rodrigo.escuela.dto.horarios.HorariosRequest;
import com.rodrigo.escuela.dto.horarios.HorariosResponse;
import com.rodrigo.escuela.entities.Grupo;
import com.rodrigo.escuela.entities.Horario;
import com.rodrigo.escuela.enums.DiaSemana;
import com.rodrigo.escuela.repositories.GrupoRepository;
import com.rodrigo.escuela.utils.ServiceUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class HorarioMapper implements CommonMapper<HorariosRequest, HorariosResponse, Horario> {

    private final GrupoRepository grupoRepository;

    @Override
    public Horario requestAEntidad(HorariosRequest request) {

        if (request == null)
            return null;

        Grupo grupo = ServiceUtils.obtenerEntidadException(
                grupoRepository, request.idGrupo(), Grupo.class);

        return Horario.create(
                grupo,
                DiaSemana.obtenerCategoriaPorDescripcion(request.dia()),
                request.horaInicio(),
                request.horaFin());
    }

    @Override
    public HorariosResponse entidadAResponse(Horario entidad) {
        return entidad == null
                ? null
                : new HorariosResponse(
                        entidad.getId(),
                        aDatosGrupo(entidad.getGrupo()),
                        formatear(entidad));
    }

    public static String formatear(Horario horario) {
        return horario.obtenerHorarioCompleto();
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
