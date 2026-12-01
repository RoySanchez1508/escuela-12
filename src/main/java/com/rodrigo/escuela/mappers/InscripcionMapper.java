package com.rodrigo.escuela.mappers;

import com.rodrigo.escuela.dto.inscripciones.InscripcionesRequest;
import com.rodrigo.escuela.dto.inscripciones.InscripcionesResponse;
import com.rodrigo.escuela.entities.Alumno;
import com.rodrigo.escuela.entities.Grupo;
import com.rodrigo.escuela.entities.Inscripcion;
import com.rodrigo.escuela.utils.StringCustomUtils;
import org.springframework.stereotype.Component;

@Component
public class InscripcionMapper {

    public Inscripcion requestAEntidad(InscripcionesRequest request,
                                       Alumno alumno, Grupo grupo){

        return request == null
                ? null
                : Inscripcion.create(
                        alumno,
                        grupo);
    }

    public InscripcionesResponse entidadResponse(Inscripcion inscripcion){
        return inscripcion == null
                ? null
                : new InscripcionesResponse(
                        inscripcion.getId(),
                        inscripcion.getAlumno().getId(),
                        inscripcion.getGrupo().getId(),
                        StringCustomUtils.localDateString(inscripcion.getFechaInscripcion()));
    }
}
