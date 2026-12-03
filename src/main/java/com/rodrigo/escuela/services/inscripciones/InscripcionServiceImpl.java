package com.rodrigo.escuela.services.inscripciones;

import com.rodrigo.escuela.dto.inscripciones.InscripcionesRequest;
import com.rodrigo.escuela.dto.inscripciones.InscripcionesResponse;
import com.rodrigo.escuela.entities.Alumno;
import com.rodrigo.escuela.entities.Grupo;
import com.rodrigo.escuela.entities.Inscripcion;
import com.rodrigo.escuela.exceptions.ConflictoException;
import com.rodrigo.escuela.exceptions.EntidadRelacionadaException;
import com.rodrigo.escuela.mappers.InscripcionMapper;
import com.rodrigo.escuela.repositories.AlumnoRepository;
import com.rodrigo.escuela.repositories.GrupoRepository;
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
public class InscripcionServiceImpl implements InscripcionService {

    private final InscripcionRepository inscripcionRepository;
    private final AlumnoRepository alumnoRepository;
    private final GrupoRepository grupoRepository;
    private final InscripcionMapper inscripcionMapper;

    @Override
    @Transactional(readOnly = true)
    public List<InscripcionesResponse> listar() {
        log.info("Listando todas las inscripciones");

        return inscripcionRepository.findAll().stream()
                .map(inscripcionMapper::entidadAResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InscripcionesResponse obtenerPorId(Long id) {
        return inscripcionMapper.entidadAResponse(obtenerInscripcion(id));
    }

    @Override
    public InscripcionesResponse registrar(InscripcionesRequest request) {
        log.info("Registrando nueva inscripcion...");

        if (inscripcionRepository.existsByAlumnoIdAndGrupoId(
                request.idAlumno(), request.idGrupo())) {
            throw new ConflictoException("El alumno ya esta inscrito en ese grupo");
        }

        // El mapper resuelve alumno y grupo (404 si no existen)
        Inscripcion inscripcion = inscripcionMapper.requestAEntidad(request);

        inscripcionRepository.saveAndFlush(inscripcion);

        log.info("Nueva inscripcion {} registrada", inscripcion.getId());

        return inscripcionMapper.entidadAResponse(inscripcion);
    }

    @Override
    public InscripcionesResponse actualizar(InscripcionesRequest request, Long id) {
        log.info("Actualizando inscripción con id: {}", id);

        Inscripcion inscripcion = ServiceUtils.obtenerEntidadException(
                inscripcionRepository, id, Inscripcion.class);

        Alumno alumno = ServiceUtils.obtenerEntidadException(
                alumnoRepository, request.idAlumno(), Alumno.class);

        Grupo grupo = ServiceUtils.obtenerEntidadException(
                grupoRepository, request.idGrupo(), Grupo.class);

        if (inscripcionRepository.existsByAlumnoIdAndGrupoIdAndIdNot(
                request.idAlumno(), request.idGrupo(), id)) {
            throw new ConflictoException(
                    "El alumno ya está inscrito en ese grupo");
        }

        inscripcion.actualizar(alumno, grupo);
        inscripcionRepository.saveAndFlush(inscripcion);

        return inscripcionMapper.entidadAResponse(inscripcion);
    }

    @Override
    public void eliminar(Long id) {
        log.info("Eliminando inscripcion con id: {}", id);

        Inscripcion inscripcion = obtenerInscripcion(id);

        if (inscripcion.getCalificacion() != null) {
            throw new EntidadRelacionadaException(
                    "No se puede eliminar: la inscripcion tiene una calificacion registrada");
        }

        inscripcionRepository.delete(inscripcion);
    }

    private Inscripcion obtenerInscripcion(Long id) {
        return ServiceUtils.obtenerEntidadException(
                inscripcionRepository, id, Inscripcion.class);
    }
}
