package com.ossiel.escuela.controllers;

import com.ossiel.escuela.dto.alumnos.AlumnoRequest;
import com.ossiel.escuela.dto.alumnos.AlumnoResponse;
import com.ossiel.escuela.services.alumnos.AlumnoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/alumnos")
@Tag(name= "API Alumnos", description = "Metoods para gestion de alumnos")

public class AlumnoController extends CrudController<AlumnoRequest, AlumnoResponse, AlumnoService> {
    public AlumnoController(AlumnoService service){
        super(service);
    }
}
