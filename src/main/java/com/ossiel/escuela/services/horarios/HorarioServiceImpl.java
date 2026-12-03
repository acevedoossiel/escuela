package com.ossiel.escuela.services.horarios;

import com.ossiel.escuela.dto.horarios.HorarioRequest;
import com.ossiel.escuela.dto.horarios.HorarioResponse;
import com.ossiel.escuela.mappers.HorarioMapper;
import com.ossiel.escuela.repositories.HorarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class HorarioServiceImpl implements HorarioService{

    private final HorarioRepository horarioRepository;
    private final HorarioMapper horarioMapper;

    @Override
    @Transactional
    public List<HorarioResponse> listar() {
        return horarioRepository.findAll().stream()
                .map(horarioMapper::entidadAResponse)
                .toList();
    }

    @Override
    public HorarioResponse obtenerPorId(Long id) {
        return null;
    }

    @Override
    public HorarioResponse registrar(HorarioRequest request) {
        return null;
    }

    @Override
    public HorarioResponse actualizar(HorarioRequest request, Long id) {
        return null;
    }

    @Override
    public void eliminar(Long id) {

    }
}
