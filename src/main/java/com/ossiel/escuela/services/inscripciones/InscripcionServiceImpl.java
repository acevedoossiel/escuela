package com.ossiel.escuela.services.inscripciones;

import com.ossiel.escuela.dto.inscripciones.InscripcionRequest;
import com.ossiel.escuela.dto.inscripciones.InscripcionResponse;
import com.ossiel.escuela.mappers.InscripcionMapper;
import com.ossiel.escuela.repositories.InscripcionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class InscripcionServiceImpl implements InscripcionService{

    private final InscripcionRepository inscripcionRepository;
    private final InscripcionMapper inscripcionMapper;

    @Override
    @Transactional
    public List<InscripcionResponse> listar() {
        return inscripcionRepository.findAll().stream()
                .map(inscripcionMapper::entidadAResponse)
                .toList();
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
