package com.rodrigo.escuela.mappers;

import com.rodrigo.escuela.dto.aulas.AulasRequest;
import com.rodrigo.escuela.dto.aulas.AulasResponse;
import com.rodrigo.escuela.entities.Aula;
import org.springframework.stereotype.Component;

@Component
public class AulaMapper implements CommonMapper<AulasRequest, AulasResponse, Aula> {

    @Override
    public Aula requestAEntidad(AulasRequest request){

        return request == null
                ? null
                : Aula.crear(
                        request.nombre(),
                        request.capacidad());
    }

    @Override
    public AulasResponse entidadAResponse(Aula aula){
        return aula == null
                ? null
                : new AulasResponse(
                        aula.getId(),
                        aula.getNombre(),
                        aula.getCapacidad());
    }
}
