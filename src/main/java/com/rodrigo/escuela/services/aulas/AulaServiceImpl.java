package com.rodrigo.escuela.services.aulas;


import com.rodrigo.escuela.dto.aulas.AulasRequest;
import com.rodrigo.escuela.dto.aulas.AulasResponse;
import com.rodrigo.escuela.dto.maestros.MaestrosRequest;
import com.rodrigo.escuela.entities.Aula;
import com.rodrigo.escuela.exceptions.ConflictoException;
import com.rodrigo.escuela.exceptions.EntidadRelacionadaException;
import com.rodrigo.escuela.mappers.AulaMapper;
import com.rodrigo.escuela.repositories.AulaRepository;
import com.rodrigo.escuela.repositories.GrupoRepository;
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
public class AulaServiceImpl implements AulaService {

    private final AulaMapper aulaMapper;
    private final GrupoRepository grupoRepository;
    private final AulaRepository aulaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AulasResponse> listar() {
        return aulaRepository.findAll().stream()
                .map(aulaMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AulasResponse obtenerPorId(Long id) {
        return aulaMapper.entidadAResponse(obtenerAula(id));
    }

    @Override
    public AulasResponse registrar(AulasRequest request) {
        log.info("Registrando nueva aula...");

        validarDatosUnicos(request);

        Aula aula = aulaMapper.requestAEntidad(request);
        aulaRepository.saveAndFlush(aula);

        log.info("Nueva aula {} registro", aula);

        return aulaMapper.entidadAResponse(aula);
    }

    @Override
    public AulasResponse actualizar(AulasRequest request, Long id) {
        Aula aula = obtenerAula(id);
        log.info("Actualizando aula con id: {}", id);

        validarCambiosUnicos(request, id);

        aula.actualizar(
                request.nombre(),
                request.capacidad());

        aulaRepository.saveAndFlush(aula);

        log.info("Aula {} actualizado", aula);

        return aulaMapper.entidadAResponse(aula);
    }

    @Override
    public void eliminar(Long id) {
        Aula aula = obtenerAula(id);

        log.info("Eliminando aula con el id {}", id);

        if (grupoRepository.existsByAulaId(id))
            throw new EntidadRelacionadaException(
                    "No se puede eliminar el alumno ya que: " +
                            "tiene inscripciones asignadas ");


        aulaRepository.delete(aula);

        aulaRepository.flush();

        log.info("Aula con id {} eliminado", aula);

    }

    private Aula obtenerAula(Long id) {
        return ServiceUtils.obtenerEntidadException(
                aulaRepository, id, Aula.class);
    }

    private void validarDatosUnicos(AulasRequest request) {
        log.info("Validadno email unico... ");

        if (aulaRepository.existsByNombreIgnoreCase(request.nombre().trim()))
            throw new ConflictoException("Ya existe una aula con el nombre: " + request.nombre());

    }

    private void validarCambiosUnicos(AulasRequest request, Long id) {

        log.info("Validadno cambio de aula unico... ");

        if (aulaRepository.existsByNombreIgnoreCaseAndIdNot(request.nombre().trim(), id))
            throw new ConflictoException("Ya existe una aula con el nombre: " +
                    request.nombre());
    }
}