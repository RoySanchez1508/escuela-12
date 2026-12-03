package com.rodrigo.escuela.controllers;

import com.rodrigo.escuela.dto.cursos.CursosRequest;
import com.rodrigo.escuela.dto.cursos.CursosResponse;
import com.rodrigo.escuela.services.cursos.CursoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/curso")
@Tag(name = "API curso", description = "Metodos para la gestion de aulas")
public class CursoController extends CrudController<CursosRequest, CursosResponse, CursoService>{
    public CursoController(CursoService service){
        super(service);
    }
}
