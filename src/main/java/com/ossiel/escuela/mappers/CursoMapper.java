package com.ossiel.escuela.mappers;

import com.ossiel.escuela.dto.cursos.CursoRequest;
import com.ossiel.escuela.dto.cursos.CursoResponse;
import com.ossiel.escuela.dto.datos.DatosCurso;
import com.ossiel.escuela.entities.Curso;
import org.springframework.stereotype.Component;

@Component
public class CursoMapper implements CommonMapper<CursoRequest, CursoResponse, Curso> {

    @Override
    public Curso requestAEntidad(CursoRequest request) {
        return null;
    }

    @Override
    public CursoResponse entidadAResponse(Curso entidad) {
        return null;
    }

    public DatosCurso entidadADatosCurso(Curso entidad) {

        return entidad == null
                ? null
                : new DatosCurso(
                        entidad.getNombre(),
                        entidad.getDescripcion(),
                        entidad.getCreditos());
    }
}
