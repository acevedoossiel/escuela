package com.ossiel.escuela.services.inscripciones;

import com.ossiel.escuela.dto.inscripciones.InscripcionRequest;
import com.ossiel.escuela.dto.inscripciones.InscripcionResponse;

import java.util.List;

public class InscripcionServiceImpl implements InscripcionService{
    @Override
    public List<InscripcionResponse> listar() {
        return List.of();
    }

    @Override
    public InscripcionResponse obtenerPorId(Long id) {
        return null;
    }

    @Override
    public InscripcionResponse registrar(InscripcionRequest request) {
        return null;
    }

    @Override
    public InscripcionResponse actualizar(InscripcionRequest request, Long id) {
        return null;
    }

    @Override
    public void eliminar(Long id) {

    }
}
