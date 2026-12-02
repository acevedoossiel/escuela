package com.ossiel.escuela.services.cursos;

import com.ossiel.escuela.dto.cursos.CursoRequest;
import com.ossiel.escuela.dto.cursos.CursoResponse;
import com.ossiel.escuela.entities.Curso;
import com.ossiel.escuela.exceptions.ConflictoException;
import com.ossiel.escuela.mappers.CursoMapper;
import com.ossiel.escuela.repositories.CursoRepository;
import com.ossiel.escuela.utils.ServiceUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CursoServiceImpl implements CursoService{

    private final CursoMapper cursoMapper;
    private final CursoRepository cursoRepository;

    @Override
    @Transactional
    public List<CursoResponse> listar() {
        return cursoRepository.findAll().stream()
                .map(cursoMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional
    public CursoResponse obtenerPorId(Long id) {
        log.info("Obteniendo curso con id: {}", id);
        Curso curso = obtenerCurso(id);
        return cursoMapper.entidadAResponse(curso);
    }

    @Override
    public CursoResponse registrar(CursoRequest request) {
        log.info("Registrando curso");
        validarDatosUnicos(request);

        Curso curso = cursoMapper.requestAEntidad(request);
        cursoRepository.saveAndFlush(curso);

        log.info("Nuevo curso {} registrado: ", curso);

        return cursoMapper.entidadAResponse(curso);
    }

    @Override
    public CursoResponse actualizar(CursoRequest request, Long id) {
        Curso curso = obtenerCurso(id);
        log.info("Actualizando curso con id: {}", id);
        validarCambiosUnicos(request, id);
        curso.actualizar(
                request.nombre(),
                request.descripcion(),
                request.creditos()
        );
        cursoRepository.saveAndFlush(curso);
        return cursoMapper.entidadAResponse(curso);
    }


    @Override
    public void eliminar(Long id) {
        Curso curso = obtenerCurso(id);

        log.info("Eliminando curso con el id: {}", id);

        cursoRepository.delete(curso);
        cursoRepository.flush();

        log.info("Curso {} eliminado", curso);
    }

    private Curso obtenerCurso(Long id) {
        return ServiceUtils.obtenerEntidadOException(
                cursoRepository, id, Curso.class
        );
    }

    private void validarDatosUnicos(CursoRequest request) {

        log.info("Validando nombre único...");

        if (cursoRepository.existsByNombreIgnoreCase(request.nombre().trim()))
            throw new ConflictoException("Ya existe un curso registrado con el nombre: " +
                    request.nombre());
    }

    private void validarCambiosUnicos(CursoRequest request, Long id) {

        log.info("Validando cambio en nombre único...");

        if (cursoRepository.existsByNombreIgnoreCaseAndIdNot(request.nombre().trim(), id))
            throw new ConflictoException("Ya existe un curso registrado con el nombre: " +
                    request.nombre());
    }
}
