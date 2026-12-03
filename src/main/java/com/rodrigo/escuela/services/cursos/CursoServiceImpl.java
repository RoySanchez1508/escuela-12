package com.rodrigo.escuela.services.cursos;

import com.rodrigo.escuela.dto.cursos.CursosRequest;
import com.rodrigo.escuela.dto.cursos.CursosResponse;
import com.rodrigo.escuela.entities.Curso;
import com.rodrigo.escuela.exceptions.ConflictoException;
import com.rodrigo.escuela.exceptions.EntidadRelacionadaException;
import com.rodrigo.escuela.mappers.CursoMapper;
import com.rodrigo.escuela.repositories.CursoRepository;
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
public class CursoServiceImpl implements CursoService {

    private final CursoRepository cursoRepository;
    private final GrupoRepository grupoRepository;
    private final CursoMapper cursoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CursosResponse> listar() {
        log.info("Listando todos los curso...");
        return cursoRepository.findAll().stream()
                .map(cursoMapper::entidadAResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CursosResponse obtenerPorId(Long id) {
        return cursoMapper.entidadAResponse(obtenerCurso(id));
    }

    @Override
    public CursosResponse registrar(CursosRequest request) {
        log.info("Registrando nuevo curso...");

        validarDatosUnicos(request);

        Curso curso = cursoMapper.requestAEntidad(request);
        cursoRepository.saveAndFlush(curso);

        log.info("Nuevo curso {} registrado", curso.getId());

        return cursoMapper.entidadAResponse(curso);
    }

    @Override
    public CursosResponse actualizar(CursosRequest request, Long id) {
        Curso curso = obtenerCurso(id);
        log.info("Actualizando curso con id: {}", id);

        validarCambiosUnicos(request, id);

        curso.actualizar(
                request.nombre(),
                request.descripcion(),
                request.creditos());

        cursoRepository.saveAndFlush(curso);

        log.info("Curso {} actualizado", curso);

        return cursoMapper.entidadAResponse(curso);
    }

    @Override
    public void eliminar(Long id) {

        Curso curso = obtenerCurso(id);

        log.info("Eliminando curso con el id {}", id);

        if(grupoRepository.existsByCursoId(id))
            throw new EntidadRelacionadaException(
                    "No se puede eliminar el curso ya que: " +
                            "tiene grupos asignados "
            );

        cursoRepository.delete(curso);

        cursoRepository.flush();

        log.info("Curso con id {} eliminado", curso.getId());
    }

    private Curso obtenerCurso(Long id){
        return ServiceUtils.obtenerEntidadException(cursoRepository, id, Curso.class);
    }

    private void validarDatosUnicos(CursosRequest request) {
        log.info("Validadno nombre unico... ");

        if (cursoRepository.existsByNombreIgnoreCase(request.nombre().trim()))
            throw new ConflictoException("Ya existe un curso con el nombre: " + request.nombre());

    }

    private void validarCambiosUnicos(CursosRequest request, Long id) {

        log.info("Validando cambio de curso unico... ");

        if (cursoRepository.existsByNombreIgnoreCaseAndIdNot(request.nombre().trim(), id))
            throw new ConflictoException("Ya existe un curso con el nombre: " +
                    request.nombre());
    }
}
