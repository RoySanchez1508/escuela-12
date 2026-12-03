package com.rodrigo.escuela.controllers;

import com.rodrigo.escuela.dto.inscripciones.InscripcionesRequest;
import com.rodrigo.escuela.dto.inscripciones.InscripcionesResponse;
import com.rodrigo.escuela.services.inscripciones.InscripcionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inscripcion")
@Tag(name = "API inscripcion", description = "Metodos para la gestion de inscripciones")
public class InscripcionController extends CrudController<InscripcionesRequest, InscripcionesResponse, InscripcionService> {
    public InscripcionController(InscripcionService service){
        super(service);
    }
}
