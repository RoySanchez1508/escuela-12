package com.rodrigo.escuela.mappers;

import com.rodrigo.escuela.dto.datos.DatosCurso;
import com.rodrigo.escuela.dto.maestros.MaestrosRequest;
import com.rodrigo.escuela.dto.maestros.MaestrosResponse;
import com.rodrigo.escuela.entities.Grupo;
import com.rodrigo.escuela.entities.Maestro;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
@RequiredArgsConstructor
public class MaestroMapper implements CommonMapper<MaestrosRequest, MaestrosResponse, Maestro>{

    private final  CursoMapper cursoMapper;

    @Override
    public Maestro requestAEntidad(MaestrosRequest request){

        return request == null
                ? null
                : Maestro.crear(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                request.email(),
                request.telefono());
    }

    @Override
    public MaestrosResponse entidadAResponse(Maestro entidad){
        return entidad == null
                ? null
                : new MaestrosResponse(
                        entidad.getId(),
                        entidad.obtenerNombreCompleto(),
                        entidad.getEmail(),
                        entidad.getTelefono(),
                        entidadADatosCurso(entidad));
    }

    public List<DatosCurso> entidadADatosCurso(Maestro entidad){
        return entidad.getGrupos() == null
                ? List.of()
                : entidad.getGrupos().stream()
                        .map(Grupo::getCurso)
                        .map(cursoMapper::entidadADatosCurso)
                        .toList();
    }
}
