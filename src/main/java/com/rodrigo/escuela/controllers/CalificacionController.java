package com.rodrigo.escuela.controllers;

import com.rodrigo.escuela.dto.calificaciones.CalificacionesRequest;
import com.rodrigo.escuela.dto.calificaciones.CalificacionesResponse;
import com.rodrigo.escuela.services.calificaciones.CalificacionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/calificacion")
@Tag(name = "API calificacion", description = "Metodos para la gestion de calificaciones")
public class CalificacionController extends CrudController<CalificacionesRequest, CalificacionesResponse, CalificacionService> {
    public CalificacionController(CalificacionService service){
        super(service);
    }
}
