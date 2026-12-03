package com.rodrigo.escuela.services.grupos;

import com.rodrigo.escuela.dto.grupos.GruposRequest;
import com.rodrigo.escuela.dto.grupos.GruposResponse;
import com.rodrigo.escuela.entities.Aula;
import com.rodrigo.escuela.entities.Curso;
import com.rodrigo.escuela.entities.Grupo;
import com.rodrigo.escuela.entities.Maestro;
import com.rodrigo.escuela.exceptions.ConflictoException;
import com.rodrigo.escuela.exceptions.EntidadRelacionadaException;
import com.rodrigo.escuela.mappers.GrupoMapper;
import com.rodrigo.escuela.repositories.*;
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
public class GrupoServiceImpl implements GrupoService {

    private final GrupoRepository grupoRepository;
    private final GrupoMapper grupoMapper;

    private final MaestroRepository maestroRepository;
    private final CursoRepository cursoRepository;
    private final AulaRepository aulaRepository;

    private final InscripcionRepository inscripcionRepository;
    private final HorarioRepository horarioRepository;

    @Override
    public List<GruposResponse> listar() {
        log.info("Listando todos los maestros");

        return grupoRepository.findAll().stream()
                .map(grupoMapper::entidadAResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public GruposResponse obtenerPorId(Long id) {
        return grupoMapper.entidadAResponse(obtenerGrupo(id));
    }

    @Override
    public GruposResponse registrar(GruposRequest request) {
        log.info("Registrando nuevo grupo...");

        validarDatosUnicos(request);

        Grupo grupo = grupoMapper.requestAEntidad(request);

        grupoRepository.saveAndFlush(grupo);

        log.info("Nuevo grupo {} registrado", grupo.getId());

        return grupoMapper.entidadAResponse(grupo);
    }

    @Override
    public GruposResponse actualizar(GruposRequest request, Long id) {

        Grupo grupo = obtenerGrupo(id);

        validarCambiosDatosUnicos(request, id);

        Curso curso = ServiceUtils.obtenerEntidadException(
                cursoRepository, request.idCurso(), Curso.class);

        Maestro maestro = ServiceUtils.obtenerEntidadException(
                maestroRepository, request.idMaestro(), Maestro.class);

        Aula aula = ServiceUtils.obtenerEntidadException(
                aulaRepository, request.idAula(), Aula.class);

        grupo.actualizar(curso, maestro, aula, request.periodo());

        grupoRepository.saveAndFlush(grupo);

        log.info("Grupo {} actualizado", grupo.getId());

        return grupoMapper.entidadAResponse(grupo);

    }

    @Override
    public void eliminar(Long id) {

        Grupo grupo = obtenerGrupo(id);

        log.info("Eliminando el grupo con el id {}", id);

        if (inscripcionRepository.existsByGrupoId(id) || horarioRepository.existsByGrupoId(id))
            throw new EntidadRelacionadaException(
                    "No se puede eliminar el grupo "+
                            "Ya que tiene inscripciones y horarios asignados");


        grupoRepository.delete(grupo);

        grupoRepository.flush();

        log.info("Grupo con id {} eliminado", grupo.getId());
    }

    private Grupo obtenerGrupo(Long id) {
        return ServiceUtils.obtenerEntidadException(
                grupoRepository, id, Grupo.class);
    }

    private void validarDatosUnicos(GruposRequest request) {
        log.info("Validadno grupos unico... ");


        if (grupoRepository.existsByCursoIdAndMaestroIdAndAulaIdAndPeriodoIgnoreCase(
                request.idCurso(), request.idMaestro(), request.idAula(), request.periodo().trim()))
            throw new ConflictoException("Ya existe un grupo con los registros");

    }

    private void validarCambiosDatosUnicos(GruposRequest request, Long id) {
        log.info("Validadno grupo unico... ");


        if (grupoRepository.existsByCursoIdAndMaestroIdAndAulaIdAndPeriodoIgnoreCaseAndIdNot(
                request.idCurso(), request.idMaestro(), request.idAula(), request.periodo().trim(), id))
            throw new ConflictoException("Ya existe un grupo con los registros");

    }

}