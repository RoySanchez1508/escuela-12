package com.rodrigo.escuela.controllers;

import com.rodrigo.escuela.dto.maestros.MaestrosRequest;
import com.rodrigo.escuela.dto.maestros.MaestrosResponse;
import com.rodrigo.escuela.services.maestros.MaestroService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/maestros")
@Tag(name = "API maestros", description = "Metodos para la gestion de maestros")
public class MaestroController extends CrudController<MaestrosRequest, MaestrosResponse, MaestroService>{

    public MaestroController(MaestroService service) {
        super(service);

    }
}
