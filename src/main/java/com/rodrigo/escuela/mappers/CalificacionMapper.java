package com.rodrigo.escuela.mappers;

import com.rodrigo.escuela.dto.calificaciones.CalificacionesRequest;
import com.rodrigo.escuela.dto.calificaciones.CalificacionesResponse;
import com.rodrigo.escuela.dto.datos.DatosAlumno;
import com.rodrigo.escuela.dto.datos.DatosInscripcion;
import com.rodrigo.escuela.entities.Alumno;
import com.rodrigo.escuela.entities.Calificacion;
import com.rodrigo.escuela.entities.Inscripcion;
import com.rodrigo.escuela.utils.StringCustomUtils;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class CalificacionMapper {

    public Calificacion requestAEntidad(CalificacionesRequest request, Inscripcion inscripcion){

        return request == null
                ? null
                : Calificacion.create(
                        request.idInscripcion(),
                        inscripcion,
                        request.calificacion(),
                        LocalDate.now());
    }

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

    private static DatosAlumno aDatosAlumno(Alumno alumno) {

        if (alumno == null)
            return null;

        return new DatosAlumno(
                alumno.obtenerNombreCompleto(),
                alumno.getMatricula(),
                alumno.getEmail(),
                StringCustomUtils.localDateString(alumno.getFechaIngreso()));
    }
}
