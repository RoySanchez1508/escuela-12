package com.rodrigo.escuela.services.maestros;

import com.rodrigo.escuela.dto.maestros.MaestrosRequest;
import com.rodrigo.escuela.dto.maestros.MaestrosResponse;
import com.rodrigo.escuela.entities.Maestro;
import com.rodrigo.escuela.exceptions.ConflictoException;
import com.rodrigo.escuela.exceptions.EntidadRelacionadaException;
import com.rodrigo.escuela.mappers.MaestroMapper;
import com.rodrigo.escuela.repositories.GrupoRepository;
import com.rodrigo.escuela.repositories.MaestroRepository;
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
public class MaestroServiceImpl implements MaestroService {

    private final MaestroRepository maestroRepository;

    private final MaestroMapper maestroMapper;

    private final GrupoRepository grupoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<MaestrosResponse> listar(){
        log.info("Listando todos los maestros");

        return maestroRepository.findAll().stream()
                .map(maestroMapper::entidadAResponse).toList();
    }

    @Override
    public MaestrosResponse registrar(MaestrosRequest request) {
        log.info("Registrando nuevo maestro...");

        validarDatosUnicos(request);

        Maestro maestro = maestroMapper.requestAEntidad(request);

        maestroRepository.saveAndFlush(maestro);

        log.info("Nuevo maestro {} registro", maestro.obtenerNombreCompleto());

        return maestroMapper.entidadAResponse(maestro);
    }

    @Override
    public MaestrosResponse actualizar(MaestrosRequest request, Long id) {
        Maestro maestro = obtenerMaestro(id);
        log.info("Actualizando maestro con id: {}", id);

        validarCambiosUnicos(request, id);

        maestro.actualizar(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                request.email(),
                request.telefono());

        maestroRepository.saveAndFlush(maestro);

        log.info("Maestro {} actualizado", maestro.obtenerNombreCompleto());

        return maestroMapper.entidadAResponse(maestro);
    }

    // Aqui se elimina el maestro pero si se encuentra en algun grupo este no lo puede eliminar por eso se ocupa
    // el Gruporepository
    @Override
    public void eliminar(Long id) {

        Maestro maestro = obtenerMaestro(id);

        log.info("Eliminando maestro con el id {}", id);

        if (grupoRepository.existsByMaestroId(id))
            throw new EntidadRelacionadaException(
                    "No se puede eliminar el maestro "+
                            "Ya que tiene grupos asignados");

        maestroRepository.delete(maestro);

        maestroRepository.flush();

        log.info("Maestro con id {} eliminado", maestro.obtenerNombreCompleto());

    }

    @Override
    @Transactional(readOnly = true)
    public MaestrosResponse obtenerPorId (Long id){
        return maestroMapper.entidadAResponse(obtenerMaestro(id));
    }

    private Maestro obtenerMaestro (Long id){
        return ServiceUtils.obtenerEntidadException(
                maestroRepository, id, Maestro.class);
    }

    private void validarDatosUnicos(MaestrosRequest request){
        log.info("Validando email unico... ");

        if (maestroRepository.existsByEmailIgnoreCase(request.email().trim()))
            throw new ConflictoException("Ya existe un maestro con el email: "+ request.email());

        log.info("Validando telefono unico... ");

        if (maestroRepository.existsByTelefono(request.telefono().trim()))
            throw new ConflictoException("Ya existe un maestro con el telefono: "+ request.telefono());
    }

    private void validarCambiosUnicos (MaestrosRequest request, Long id){

        log.info("Validadno cambio de email unico... ");

        if (maestroRepository.existsByEmailIgnoreCaseAndIdNot(request.email().trim(),id))
            throw new ConflictoException("Ya existe un maestro con el email: "+
                    request.email());

        log.info("Validadno cambio de telefono unico... ");

        if (maestroRepository.existsByTelefonoIgnoreCaseAndIdNot(request.telefono().trim(),id))
            throw new ConflictoException("Ya existe un maestro con el telefono: "+
                    request.telefono());
    }
    }


