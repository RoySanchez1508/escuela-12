package com.rodrigo.escuela.utils;

import com.rodrigo.escuela.exceptions.RecursoNoEncontradoException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.repository.JpaRepository;

@Slf4j
public class ServiceUtils {

    public static <E, ID> E obtenerEntidadException(
            JpaRepository<E, ID> repository,
            ID id,
            Class<E> clase
    ){
        String entidad = clase.getSimpleName();

        log.info("Buscando {} con ide {}", entidad, id);

        return repository.findById(id).orElseThrow(
                () -> new RecursoNoEncontradoException(
                        entidad + " no encontrado con id: "+ id));
    }
}

