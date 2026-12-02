package com.ossiel.escuela.mappers;

import com.ossiel.escuela.dto.aulas.AulaRequest;
import com.ossiel.escuela.dto.aulas.AulaResponse;
import com.ossiel.escuela.entities.Aula;
import org.springframework.stereotype.Component;

@Component
public class AulaMapper implements CommonMapper<AulaRequest, AulaResponse, Aula> {

    @Override
    public Aula requestAEntidad(AulaRequest request) {
        return request == null
                ? null
                : Aula.crear(request.nombre(), request.capacidad());
    }

    @Override
    public AulaResponse entidadAResponse(Aula aula) {
        return aula == null
                ? null
                : new AulaResponse(
                aula.getId(),
                aula.getNombre(),
                aula.getCapacidad());
    }
}
