package com.rodrigo.escuela.controllers;

import com.rodrigo.escuela.dto.horarios.HorariosRequest;
import com.rodrigo.escuela.dto.horarios.HorariosResponse;
import com.rodrigo.escuela.services.horarios.HorariosService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/horarios")
@Tag(name = "API horarios", description = "Metodos para la gestion de horarios")
public class HorarioController extends CrudController<HorariosRequest, HorariosResponse, HorariosService>{
    public HorarioController (HorariosService service){
        super(service);
    }
}
