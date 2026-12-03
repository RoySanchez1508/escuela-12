package com.rodrigo.escuela.controllers;

import com.rodrigo.escuela.dto.alumnos.AlumnosRequest;
import com.rodrigo.escuela.dto.alumnos.AlumnosResponse;
import com.rodrigo.escuela.services.alumnos.AlumnoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/alumnos")
@Tag(name = "API Alumnos", description = "Metodos para la gestion de alumnos")
public class AlumnoController extends CrudController<AlumnosRequest, AlumnosResponse, AlumnoService> {

    public AlumnoController(AlumnoService service){
        super(service);
    }
}
