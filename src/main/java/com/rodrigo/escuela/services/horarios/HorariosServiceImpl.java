package com.rodrigo.escuela.services.horarios;


import com.rodrigo.escuela.dto.horarios.HorariosRequest;
import com.rodrigo.escuela.dto.horarios.HorariosResponse;
import com.rodrigo.escuela.entities.Grupo;
import com.rodrigo.escuela.entities.Horario;
import com.rodrigo.escuela.enums.DiaSemana;
import com.rodrigo.escuela.exceptions.ConflictoException;
import com.rodrigo.escuela.mappers.HorarioMapper;
import com.rodrigo.escuela.repositories.GrupoRepository;
import com.rodrigo.escuela.repositories.HorarioRepository;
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
public class HorariosServiceImpl implements HorariosService {

    private final HorarioRepository horarioRepository;
    private final GrupoRepository grupoRepository;
    private final HorarioMapper horarioMapper;

    @Override
    @Transactional(readOnly = true)
    public List<HorariosResponse> listar() {
        log.info("Listando todos los horarios");

        return horarioRepository.findAll().stream()
                .map(horarioMapper::entidadAResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HorariosResponse obtenerPorId(Long id) {
        return horarioMapper.entidadAResponse(obtenerHorario(id));
    }

    @Override
    public HorariosResponse registrar(HorariosRequest request) {
        log.info("Registrando nuevo horario...");

        Horario horario = horarioMapper.requestAEntidad(request);
        Grupo grupo = horario.getGrupo();

        validarTraslapeGrupo(grupo, horario, null);
        validarTraslapeAula(grupo, horario, null);

        horarioRepository.saveAndFlush(horario);

        log.info("Nuevo horario {} registrado", horario.obtenerHorarioCompleto());

        return horarioMapper.entidadAResponse(horario);
    }

    @Override
    public HorariosResponse actualizar(HorariosRequest request, Long id) {
        log.info("Actualizando horario id {}", id);

        Horario horario = obtenerHorario(id);

        Grupo grupo = ServiceUtils.obtenerEntidadException(
                grupoRepository, request.idGrupo(), Grupo.class);

        DiaSemana dia = DiaSemana.obtenerCategoriaPorDescripcion(request.dia());

        validarTraslapeGrupo(grupo, dia, request.horaInicio(), request.horaFin(), id);
        validarTraslapeAula(grupo, dia, request.horaInicio(), request.horaFin(), id);

        horario.actualizar(grupo, dia, request.horaInicio(), request.horaFin());

        return horarioMapper.entidadAResponse(horario);
    }

    @Override
    public void eliminar(Long id) {
        log.info("Eliminando horario id {}", id);

        horarioRepository.delete(obtenerHorario(id));
    }

    private void validarTraslapeGrupo(Grupo grupo, Horario horario, Long exceptoId) {
        validarTraslapeGrupo(grupo, horario.getDiaSemana(),
                horario.getHoraInicio(), horario.getHoraFin(), exceptoId);
    }

    private void validarTraslapeGrupo(Grupo grupo, DiaSemana dia,
                                      String horaInicio, String horaFin, Long exceptoId) {

        horarioRepository.findByGrupoId(grupo.getId()).stream()
                .filter(h -> exceptoId == null || !h.getId().equals(exceptoId))
                .filter(h -> h.traslapaCon(dia, horaInicio, horaFin))
                .findFirst()
                .ifPresent(h -> {
                    throw new ConflictoException(
                            "El horario se traslapa con " + h.obtenerHorarioCompleto()
                                    + " del mismo grupo");
                });
    }

    private void validarTraslapeAula(Grupo grupo, Horario horario, Long exceptoId) {
        validarTraslapeAula(grupo, horario.getDiaSemana(),
                horario.getHoraInicio(), horario.getHoraFin(), exceptoId);
    }

    private void validarTraslapeAula(Grupo grupo, DiaSemana dia,
                                     String horaInicio, String horaFin, Long exceptoId) {

        horarioRepository.findByGrupoAulaIdAndGrupoPeriodo(
                        grupo.getAula().getId(), grupo.getPeriodo()).stream()
                .filter(h -> !h.getGrupo().getId().equals(grupo.getId()))
                .filter(h -> exceptoId == null || !h.getId().equals(exceptoId))
                .filter(h -> h.traslapaCon(dia, horaInicio, horaFin))
                .findFirst()
                .ifPresent(h -> {
                    throw new ConflictoException(
                            "El aula " + grupo.getAula().getNombre()
                                    + " ya esta ocupada: " + h.obtenerHorarioCompleto());
                });
    }

    private Horario obtenerHorario(Long id) {
        return ServiceUtils.obtenerEntidadException(
                horarioRepository, id, Horario.class);
    }
}
