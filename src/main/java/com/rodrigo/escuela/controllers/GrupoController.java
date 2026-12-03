package com.rodrigo.escuela.controllers;

import com.rodrigo.escuela.dto.grupos.GruposRequest;
import com.rodrigo.escuela.dto.grupos.GruposResponse;
import com.rodrigo.escuela.services.grupos.GrupoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/grupo")
@Tag(name = "API grupo", description = "Metodos para la gestion de grupos")
public class GrupoController extends CrudController<GruposRequest, GruposResponse, GrupoService>{
    public GrupoController (GrupoService service){
        super(service);
    }
}
