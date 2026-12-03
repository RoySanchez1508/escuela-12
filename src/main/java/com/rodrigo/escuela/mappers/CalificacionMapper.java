package com.rodrigo.escuela.mappers;

import com.rodrigo.escuela.dto.calificaciones.CalificacionesRequest;
import com.rodrigo.escuela.dto.calificaciones.CalificacionesResponse;
import com.rodrigo.escuela.dto.datos.DatosAlumno;
import com.rodrigo.escuela.dto.datos.DatosInscripcion;
import com.rodrigo.escuela.entities.Alumno;
import com.rodrigo.escuela.entities.Calificacion;
import com.rodrigo.escuela.entities.Inscripcion;
import com.rodrigo.escuela.repositories.InscripcionRepository;
import com.rodrigo.escuela.utils.ServiceUtils;
import com.rodrigo.escuela.utils.StringCustomUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class CalificacionMapper implements CommonMapper<CalificacionesRequest, CalificacionesResponse, Calificacion> {

    private final InscripcionRepository inscripcionRepository;

    @Override
    public Calificacion requestAEntidad(CalificacionesRequest request){

        if (request == null)
            return null;

        Inscripcion inscripcion = ServiceUtils.obtenerEntidadException(
                inscripcionRepository, request.idInscripcion(), Inscripcion.class);

        return Calificacion.create(
                request.idInscripcion(),
                inscripcion,
                request.calificacion(),
                LocalDate.now());
    }

    @Override
    public CalificacionesResponse entidadAResponse(Calificacion calificacion){
        return calificacion == null
                ? null
                : new CalificacionesResponse(
                        calificacion.getId(),
                        aDatosInscripcion(calificacion.getInscripcion()),
                        calificacion.getCalificacion(),
                        StringCustomUtils.localDateString(calificacion.getFechaRegistro()));
    }

    private static DatosInscripcion aDatosInscripcion(Inscripcion inscripcion) {

        if (inscripcion == null)
            return null;

        return new DatosInscripcion(
                aDatosAlumno(inscripcion.getAlumno()),
                HorarioMapper.aDatosGrupo(inscripcion.getGrupo()),
                StringCustomUtils.localDateString(inscripcion.getFechaInscripcion()));
    }

    public static DatosAlumno aDatosAlumno(Alumno alumno) {

        if (alumno == null)
            return null;

        return new DatosAlumno(
                alumno.obtenerNombreCompleto(),
                alumno.getMatricula(),
                alumno.getEmail(),
                StringCustomUtils.localDateString(alumno.getFechaIngreso()));
    }
}
