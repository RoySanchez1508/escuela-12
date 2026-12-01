package com.rodrigo.escuela.mappers;

import com.rodrigo.escuela.dto.alumnos.AlumnosRequest;
import com.rodrigo.escuela.dto.alumnos.AlumnosResponse;
import com.rodrigo.escuela.dto.datos.DatosCalificacion;
import com.rodrigo.escuela.entities.Alumno;
import com.rodrigo.escuela.entities.Inscripcion;
import com.rodrigo.escuela.utils.StringCustomUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Component
public class AlumnoMapper implements CommonMapper<AlumnosRequest, AlumnosResponse, Alumno> {



    @Override
    public Alumno requestAEntidad(AlumnosRequest request) {

        return request == null
                ? null
                : Alumno.crear(
                        request.nombre(),
                        request.apellidoPaterno(),
                        request.apellidoMaterno());
    }

    public Alumno requestAEntidad(AlumnosRequest request, String email, String matricula) {

        if (request == null) return null;

        Alumno alumno = requestAEntidad(request);
        alumno.asignarDatosAcademicos(email, matricula);
        return  alumno;
    }



    @Override
    public AlumnosResponse entidadAResponse(Alumno entidad) {

        return entidad == null
                ? null
                : new AlumnosResponse(
                        entidad.getId(),
                        entidad.obtenerNombreCompleto(),
                        entidad.getEmail(),
                        entidad.getMatricula(),
                        StringCustomUtils.localDateString(entidad.getFechaIngreso()),
                        entidadADatosCalificacion(entidad),
                        entidad.calcularPromedio());
    }




    private List<DatosCalificacion> entidadADatosCalificacion(Alumno entidad){
        if (entidad == null || entidad.getInscripciones() == null || entidad.getInscripciones().isEmpty())
            return List.of();

        return entidad.getInscripciones().stream()
                .map(inscripcion -> new DatosCalificacion(
                        inscripcion.getGrupo().getCurso().getNombre(),
                        inscripcion.getGrupo().getPeriodo(),
                        inscripcion.getCalificacion() != null
                                ? inscripcion.getCalificacion().getCalificacion()
                                : null
                )).toList();
    }

}
