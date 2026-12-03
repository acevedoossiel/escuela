package com.ossiel.escuela.mappers;

import com.ossiel.escuela.dto.inscripciones.InscripcionRequest;
import com.ossiel.escuela.dto.inscripciones.InscripcionResponse;
import com.ossiel.escuela.entities.Inscripcion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InscripcionMapper implements CommonMapper<InscripcionRequest, InscripcionResponse, Inscripcion>{
    @Override
    public Inscripcion requestAEntidad(InscripcionRequest request) {
        return null;
    }

    @Override
    public InscripcionResponse entidadAResponse(Inscripcion entidad) {
        return null;
    }
}
