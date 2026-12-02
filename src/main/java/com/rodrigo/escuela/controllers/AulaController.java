package com.rodrigo.escuela.controllers;

import com.rodrigo.escuela.dto.aulas.AulasRequest;
import com.rodrigo.escuela.dto.aulas.AulasResponse;
import com.rodrigo.escuela.services.aulas.AulaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/aulas")
@Tag(name = "API aulas", description = "Metodos para la gestion de aulas")
public class AulaController extends CrudController<AulasRequest, AulasResponse, AulaService>{
    public AulaController (AulaService service){
        //Super manda a llamar el controlador del servicio
        super(service);
    }
}
