package com.rodrigo.escuela.mappers;

import com.rodrigo.escuela.dto.datos.DatosAula;
import com.rodrigo.escuela.dto.datos.DatosCurso;
import com.rodrigo.escuela.dto.datos.DatosMaestro;
import com.rodrigo.escuela.dto.grupos.GruposRequest;
import com.rodrigo.escuela.dto.grupos.GruposResponse;
import com.rodrigo.escuela.entities.*;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class GrupoMapper {

    public Grupo requestAEntidad(GruposRequest request, Curso curso,
                                 Maestro maestro, Aula aula){

        return request == null
                ? null
                : Grupo.create(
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
                .filter(java.util.Objects::nonNull)
                .sorted(Comparator.comparing(Horario::getDiaSemana)
                        .thenComparing(Horario::getHoraInicio))
                .map(HorarioMapper::formatear)
                .toList();
    }
}
