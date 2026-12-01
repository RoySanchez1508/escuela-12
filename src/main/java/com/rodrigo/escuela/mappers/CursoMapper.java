package com.rodrigo.escuela.mappers;

import com.rodrigo.escuela.dto.cursos.CursosRequest;
import com.rodrigo.escuela.dto.cursos.CursosResponse;
import com.rodrigo.escuela.dto.datos.DatosCurso;
import com.rodrigo.escuela.entities.Curso;
import org.springframework.stereotype.Component;

@Component
public class CursoMapper implements CommonMapper<CursosRequest, CursosResponse, Curso> {

    @Override
    public Curso requestAEntidad(CursosRequest request){

        return request == null
                ? null
                : Curso.create(
                        request.nombre().trim(),
                        request.descripcion() == null
                                ? null
                                : request.descripcion().trim(),
                        request.creditos());
    }

    @Override
    public CursosResponse entidadAResponse(Curso curso){
        return curso == null
                ? null
                : new CursosResponse(
                        curso.getId(),
                        curso.getNombre(),
                        curso.getDescripcion(),
                        curso.getCreditos());
    }


    public DatosCurso entidadADatosCurso (Curso entidad){
        return entidad == null
                ? null
                : new DatosCurso(
                        entidad.getNombre(),
                        entidad.getDescripcion(),
                        entidad.getCreditos());
    }
}
