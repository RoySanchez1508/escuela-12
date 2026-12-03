package com.rodrigo.escuela.services.calificaciones;

import com.rodrigo.escuela.dto.calificaciones.CalificacionesRequest;
import com.rodrigo.escuela.dto.calificaciones.CalificacionesResponse;
import com.rodrigo.escuela.entities.Calificacion;
import com.rodrigo.escuela.entities.Inscripcion;
import com.rodrigo.escuela.exceptions.ConflictoException;
import com.rodrigo.escuela.mappers.CalificacionMapper;
import com.rodrigo.escuela.repositories.CalificacionRepository;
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
public class CalificacionServiceImpl implements CalificacionService {

    private final CalificacionRepository calificacionRepository;
    private final InscripcionRepository inscripcionRepository;
    private final CalificacionMapper calificacionMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CalificacionesResponse> listar() {
        log.info("Listando todas las calificaciones");

        return calificacionRepository.findAll().stream()
                .map(calificacionMapper::entidadAResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CalificacionesResponse obtenerPorId(Long id) {
        return calificacionMapper.entidadAResponse(obtenerCalificacion(id));
    }

    @Override
    public CalificacionesResponse registrar(CalificacionesRequest request) {
        log.info("Registrando nueva calificacion...");

        Inscripcion inscripcion = ServiceUtils.obtenerEntidadException(
                inscripcionRepository, request.idInscripcion(), Inscripcion.class);

        if (calificacionRepository.existsByInscripcionId(inscripcion.getId())) {
            throw new ConflictoException(
                    "La inscripcion " + inscripcion.getId()
                            + " ya tiene una calificacion registrada");
        }

        Calificacion calificacion = calificacionMapper.requestAEntidad(request);

        calificacionRepository.saveAndFlush(calificacion);

        log.info("Nueva calificacion {} registrada", calificacion.getId());

        return calificacionMapper.entidadAResponse(calificacion);
    }

    @Override
    public CalificacionesResponse actualizar(CalificacionesRequest request, Long id) {
        log.info("Actualizando calificacion con id: {}", id);

        Calificacion calificacion = obtenerCalificacion(id);

        Inscripcion inscripcion = ServiceUtils.obtenerEntidadException(
                inscripcionRepository, request.idInscripcion(), Inscripcion.class);

        // Solo choca si OTTRA calificacion ya ocupa esa inscripcion
        if (calificacionRepository.existsByInscripcionIdAndIdNot(
                inscripcion.getId(), id)) {
            throw new ConflictoException(
                    "La inscripcion " + inscripcion.getId()
                            + " ya tiene otra calificacion registrada");
        }

        // Se conserva la fecha de registro original
        calificacion.actualizar(
                calificacion.getId(),
                inscripcion,
                request.calificacion(),
                calificacion.getFechaRegistro());

        return calificacionMapper.entidadAResponse(calificacion);
    }

    @Override
    public void eliminar(Long id) {
        log.info("Eliminando calificacion con id: {}", id);

        calificacionRepository.delete(obtenerCalificacion(id));
    }

    private Calificacion obtenerCalificacion(Long id) {
        return ServiceUtils.obtenerEntidadException(
                calificacionRepository, id, Calificacion.class);
    }
}
