package com.rodrigo.escuela.services.alumnos;

import com.rodrigo.escuela.dto.alumnos.AlumnosRequest;
import com.rodrigo.escuela.dto.alumnos.AlumnosResponse;
import com.rodrigo.escuela.entities.Alumno;
import com.rodrigo.escuela.exceptions.EntidadRelacionadaException;
import com.rodrigo.escuela.mappers.AlumnoMapper;
import com.rodrigo.escuela.repositories.AlumnoRepository;
import com.rodrigo.escuela.repositories.InscripcionRepository;
import com.rodrigo.escuela.utils.ServiceUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AlumnosServiceImpl implements AlumnoService {

    private final AlumnoRepository alumnoRepository;

    private final InscripcionRepository inscripcionRepository;

    private final AlumnoMapper alumnoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<AlumnosResponse> listar() {
        log.info("Listando todos los alumnos...");
        return alumnoRepository.findAll().stream()
                .map(alumnoMapper::entidadAResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AlumnosResponse obtenerPorId(Long id) {
        return alumnoMapper.entidadAResponse(obtenerAlumno(id));
    }

    @Override
    public AlumnosResponse registrar(AlumnosRequest request) {

        log.info("Registrando un nuevo alumno...");

        Alumno alumno = alumnoMapper.requestAEntidad(
                request,
                generarEmail(request),
                generarMatricula(request));

        alumnoRepository.saveAndFlush(alumno);

        log.info("Nuevo alumno {} registrado ", alumno.obtenerNombreCompleto());

        return alumnoMapper.entidadAResponse(alumno);
    }

    @Override
    public AlumnosResponse actualizar(AlumnosRequest request, Long id) {
        Alumno alumno = obtenerAlumno(id);

        if (alumno.cambioEnDatos(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno()
        )){
            log.info("Actualizando alumno con id: {}", id);

            alumno.actualizar(
                    request.nombre(),
                    request.apellidoPaterno(),
                    request.apellidoMaterno(),
                    generarEmail(request),
                    generarMatricula(request));

            alumnoRepository.saveAndFlush(alumno);

            log.info("Datos del alumno {} actualizados",
                    alumno.obtenerNombreCompleto());
        }
        return alumnoMapper.entidadAResponse(alumno);
    }

    @Override
    public void eliminar(Long id) {
        Alumno alumno = obtenerAlumno(id);

        log.info("Eliminando alumno con id: {}", id);

        if (inscripcionRepository.existsByAlumnoId(id))
            throw new EntidadRelacionadaException(
                    "No se puede eliminar el alumno ya que: " +
                            "tiene inscripciones asignadas ");

        alumnoRepository.delete(alumno);
        alumnoRepository.flush();

        log.info("Alumno {} eliminado", alumno.obtenerNombreCompleto());
    }

    private Alumno obtenerAlumno(Long id){
        return ServiceUtils.obtenerEntidadException(alumnoRepository, id, Alumno.class);
    }

    private String generarEmail (AlumnosRequest request){
        log.info("Generando email... ");

        return alumnoRepository.generarEmail(
                request.nombre().trim(),
                request.apellidoPaterno().trim(),
                request.apellidoMaterno().trim());

    }

    private String generarMatricula (AlumnosRequest request){
        log.info("Generando Matricula... ");

        return alumnoRepository.generarMatricula(
                request.nombre().trim(),
                request.apellidoPaterno().trim(),
                request.apellidoMaterno().trim());

    }
}


