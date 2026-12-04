package com.ossiel.escuela.services.grupos;

import com.ossiel.escuela.dto.grupos.GrupoRequest;
import com.ossiel.escuela.dto.grupos.GrupoResponse;
import com.ossiel.escuela.entities.Aula;
import com.ossiel.escuela.entities.Curso;
import com.ossiel.escuela.entities.Grupo;
import com.ossiel.escuela.entities.Maestro;
import com.ossiel.escuela.exceptions.ConflictoException;
import com.ossiel.escuela.exceptions.EntidadRelacionadaException;
import com.ossiel.escuela.mappers.GrupoMapper;
import com.ossiel.escuela.repositories.AulaRepository;
import com.ossiel.escuela.repositories.CursoRepository;
import com.ossiel.escuela.repositories.GrupoRepository;
import com.ossiel.escuela.repositories.HorarioRepository;
import com.ossiel.escuela.repositories.InscripcionRepository;
import com.ossiel.escuela.repositories.MaestroRepository;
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
public class GrupoServiceImpl implements GrupoService {

    private final GrupoRepository grupoRepository;
    private final CursoRepository cursoRepository;
    private final MaestroRepository maestroRepository;
    private final AulaRepository aulaRepository;
    private final HorarioRepository horarioRepository;
    private final InscripcionRepository inscripcionRepository;
    private final GrupoMapper grupoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<GrupoResponse> listar() {
        log.info("Listando todos los grupos");
        return grupoRepository.findAll().stream()
                .map(grupoMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public GrupoResponse obtenerPorId(Long id) {
        log.info("Obteniendo grupo con id: {}", id);
        return grupoMapper.entidadAResponse(obtenerGrupo(id));
    }

    @Override
    public GrupoResponse registrar(GrupoRequest request) {
        log.info("Registrando nuevo grupo...");

        Curso curso = obtenerCurso(request.idCurso());
        Maestro maestro = obtenerMaestro(request.idMaestro());
        Aula aula = obtenerAula(request.idAula());

        validarCombinacionUnica(request);

        Grupo grupo = grupoMapper.requestAEntidad(request, curso, maestro, aula);
        grupoRepository.saveAndFlush(grupo);

        log.info("Nuevo grupo {} registrado", grupo.getId());

        return grupoMapper.entidadAResponse(grupo);
    }

    @Override
    public GrupoResponse actualizar(GrupoRequest request, Long id) {
        Grupo grupo = obtenerGrupo(id);

        log.info("Actualizando grupo con id: {}", id);

        Curso curso = obtenerCurso(request.idCurso());
        Maestro maestro = obtenerMaestro(request.idMaestro());
        Aula aula = obtenerAula(request.idAula());

        validarCambiosUnicos(request, id);

        grupo.actualizar(curso, maestro, aula, request.periodo());
        grupoRepository.saveAndFlush(grupo);

        log.info("Grupo {} actualizado", id);

        return grupoMapper.entidadAResponse(grupo);
    }

    @Override
    public void eliminar(Long id) {
        Grupo grupo = obtenerGrupo(id);

        log.info("Eliminando grupo con id: {}", id);

        if (inscripcionRepository.existsByGrupoId(id))
            throw new EntidadRelacionadaException(
                    "No se puede eliminar el grupo ya que tiene inscripciones asociadas");

        if (horarioRepository.existsByGrupoId(id))
            throw new EntidadRelacionadaException(
                    "No se puede eliminar el grupo ya que tiene horarios asociados");

        grupoRepository.delete(grupo);
        grupoRepository.flush();

        log.info("Grupo {} eliminado", id);
    }

    private Grupo obtenerGrupo(Long id) {
        return ServiceUtils.obtenerEntidadOException(
                grupoRepository, id, Grupo.class);
    }

    private Curso obtenerCurso(Long id) {
        return ServiceUtils.obtenerEntidadOException(
                cursoRepository, id, Curso.class);
    }

    private Maestro obtenerMaestro(Long id) {
        return ServiceUtils.obtenerEntidadOException(
                maestroRepository, id, Maestro.class);
    }

    private Aula obtenerAula(Long id) {
        return ServiceUtils.obtenerEntidadOException(
                aulaRepository, id, Aula.class);
    }

    private void validarCombinacionUnica(GrupoRequest request) {
        log.info("Validando combinación única de curso, maestro, aula y periodo...");

        if (grupoRepository.existsByCursoIdAndMaestroIdAndAulaIdAndPeriodo(
                request.idCurso(), request.idMaestro(), request.idAula(), request.periodo().trim()))
            throw new ConflictoException(
                    "Ya existe un grupo registrado con el mismo curso, maestro, aula y periodo");
    }

    private void validarCambiosUnicos(GrupoRequest request, Long id) {
        log.info("Validando cambio en combinación única de curso, maestro, aula y periodo...");

        if (grupoRepository.existsByCursoIdAndMaestroIdAndAulaIdAndPeriodoAndIdNot(
                request.idCurso(), request.idMaestro(), request.idAula(), request.periodo().trim(), id))
            throw new ConflictoException(
                    "Ya existe un grupo registrado con el mismo curso, maestro, aula y periodo");
    }
}