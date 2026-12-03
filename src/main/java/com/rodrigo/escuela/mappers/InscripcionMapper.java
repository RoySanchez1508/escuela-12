package com.rodrigo.escuela.mappers;

import com.rodrigo.escuela.dto.inscripciones.InscripcionesRequest;
import com.rodrigo.escuela.dto.inscripciones.InscripcionesResponse;
import com.rodrigo.escuela.entities.Alumno;
import com.rodrigo.escuela.entities.Grupo;
import com.rodrigo.escuela.entities.Inscripcion;
import com.rodrigo.escuela.repositories.AlumnoRepository;
import com.rodrigo.escuela.repositories.GrupoRepository;
import com.rodrigo.escuela.utils.ServiceUtils;
import com.rodrigo.escuela.utils.StringCustomUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InscripcionMapper implements CommonMapper<InscripcionesRequest, InscripcionesResponse, Inscripcion> {

    private final AlumnoRepository alumnoRepository;
    private final GrupoRepository grupoRepository;

    @Override
    public Inscripcion requestAEntidad(InscripcionesRequest request){

        if (request == null)
            return null;

        Alumno alumno = ServiceUtils.obtenerEntidadException(
                alumnoRepository, request.idAlumno(), Alumno.class);

        Grupo grupo = ServiceUtils.obtenerEntidadException(
                grupoRepository, request.idGrupo(), Grupo.class);

        return Inscripcion.create(
                alumno,
                grupo);
    }

    @Override
    public InscripcionesResponse entidadAResponse(Inscripcion inscripcion){
        return inscripcion == null
                ? null
                : new InscripcionesResponse(
                        inscripcion.getId(),
                        CalificacionMapper.aDatosAlumno(inscripcion.getAlumno()),
                        HorarioMapper.aDatosGrupo(inscripcion.getGrupo()),
                        inscripcion.getCalificacion() == null
                                ? null
                                : inscripcion.getCalificacion().getCalificacion(),
                        StringCustomUtils.localDateString(inscripcion.getFechaInscripcion()));
    }
}
