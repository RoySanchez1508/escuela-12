package com.rodrigo.escuela.mappers;

import com.rodrigo.escuela.dto.datos.DatosAula;
import com.rodrigo.escuela.dto.datos.DatosCurso;
import com.rodrigo.escuela.dto.datos.DatosMaestro;
import com.rodrigo.escuela.dto.grupos.GruposRequest;
import com.rodrigo.escuela.dto.grupos.GruposResponse;
import com.rodrigo.escuela.entities.Aula;
import com.rodrigo.escuela.entities.Curso;
import com.rodrigo.escuela.entities.Grupo;
import com.rodrigo.escuela.entities.Horario;
import com.rodrigo.escuela.entities.Maestro;
import com.rodrigo.escuela.repositories.AulaRepository;
import com.rodrigo.escuela.repositories.CursoRepository;
import com.rodrigo.escuela.repositories.MaestroRepository;
import com.rodrigo.escuela.utils.ServiceUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class GrupoMapper implements CommonMapper<GruposRequest, GruposResponse, Grupo> {

    private final CursoRepository cursoRepository;
    private final MaestroRepository maestroRepository;
    private final AulaRepository aulaRepository;

    @Override
    public Grupo requestAEntidad(GruposRequest request) {

        if (request == null)
            return null;

        Curso curso = ServiceUtils.obtenerEntidadException(
                cursoRepository, request.idCurso(), Curso.class);

        Maestro maestro = ServiceUtils.obtenerEntidadException(
                maestroRepository, request.idMaestro(), Maestro.class);

        Aula aula = ServiceUtils.obtenerEntidadException(
                aulaRepository, request.idAula(), Aula.class);

        return Grupo.create(
                curso,
                maestro,
                aula,
                request.periodo());
    }

    public GruposResponse entidadAResponse(Grupo grupo){
        return grupo == null
                ? null
                : new GruposResponse(
                        grupo.getId(),
                        new DatosCurso(
                                grupo.getCurso().getNombre(),
                                grupo.getCurso().getDescripcion(),
                                grupo.getCurso().getCreditos()),
                        new DatosMaestro(
                                grupo.getMaestro().obtenerNombreCompleto(),
                                grupo.getMaestro().getEmail(),
                                grupo.getMaestro().getTelefono()),
                        new DatosAula(
                                grupo.getAula().getNombre(),
                                grupo.getAula().getCapacidad()),
                        obtenerHorarios(grupo),
                        grupo.getPeriodo());
    }

    private List<String> obtenerHorarios(Grupo grupo) {

        if (grupo.getHorarios() == null)
            return List.of();

        return grupo.getHorarios().stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(Horario::getDiaSemana)
                        .thenComparing(Horario::getHoraInicio))
                .map(Horario::obtenerHorarioCompleto)
                .toList();
    }
}
