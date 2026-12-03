package com.ossiel.escuela.controllers;

import com.ossiel.escuela.dto.cursos.CursoRequest;
import com.ossiel.escuela.dto.cursos.CursoResponse;
import com.ossiel.escuela.services.cursos.CursoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cursos")
@Tag(name = "API Cursos", description = "Métodos para gestión de cursos")
public class CursoController extends CrudController<CursoRequest, CursoResponse, CursoService> {
    public CursoController(CursoService service) {
        super(service);
    }
}
