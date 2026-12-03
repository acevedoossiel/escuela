package com.ossiel.escuela.services.grupos;

import com.ossiel.escuela.dto.grupos.GrupoRequest;
import com.ossiel.escuela.dto.grupos.GrupoResponse;
import com.ossiel.escuela.mappers.GrupoMapper;
import com.ossiel.escuela.repositories.GrupoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class GrupoServiceImpl implements GrupoService{

    private final GrupoRepository grupoRepository;
    private final GrupoMapper grupoMapper;

    @Override
    @Transactional
    public List<GrupoResponse> listar() {
        return grupoRepository.findAll().stream()
                .map(grupoMapper::entidadAResponse)
                .toList();
    }

    @Override
    public GrupoResponse obtenerPorId(Long id) {
        return null;
    }

    @Override
    public GrupoResponse registrar(GrupoRequest request) {
        return null;
    }

    @Override
    public GrupoResponse actualizar(GrupoRequest request, Long id) {
        return null;
    }

    @Override
    public void eliminar(Long id) {

    }
}
