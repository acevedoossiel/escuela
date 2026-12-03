package com.ossiel.escuela.services.calificaciones;

import com.ossiel.escuela.dto.calificaciones.CalificacionRequest;
import com.ossiel.escuela.dto.calificaciones.CalificacionResponse;
import com.ossiel.escuela.mappers.CalificacionMapper;
import com.ossiel.escuela.repositories.CalificacionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CalificacionServiceImpl implements CalificacionService{
    private final CalificacionRepository calificacionRepository;
    private final CalificacionMapper calificacionMapper;

    @Override
    @Transactional
    public List<CalificacionResponse> listar() {
        return calificacionRepository.findAll().stream()
                .map(calificacionMapper::entidadAResponse)
                .toList();
    }

    @Override
    public CalificacionResponse obtenerPorId(Long id) {
        return null;
    }

    @Override
    public CalificacionResponse registrar(CalificacionRequest request) {
        return null;
    }

    @Override
    public CalificacionResponse actualizar(CalificacionRequest request, Long id) {
        return null;
    }

    @Override
    public void eliminar(Long id) {

    }
}
