package com.ossiel.escuela.repositories;

import com.ossiel.escuela.entities.Horario;
import com.ossiel.escuela.enums.DiaSemana;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HorarioRepository extends JpaRepository<Horario, Long> {

    boolean existsByGrupoId(Long idGrupo);

    boolean existsByGrupoIdAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThan(
            Long idGrupo, DiaSemana diaSemana, String horaFin, String horaInicio);

    boolean existsByGrupoIdAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThanAndIdNot(
            Long idGrupo, DiaSemana diaSemana, String horaFin, String horaInicio, Long id);

    boolean existsByGrupoAulaIdAndGrupoPeriodoAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThan(
            Long idAula, String periodo, DiaSemana diaSemana, String horaFin, String horaInicio);

    boolean existsByGrupoAulaIdAndGrupoPeriodoAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThanAndIdNot(
            Long idAula, String periodo, DiaSemana diaSemana, String horaFin, String horaInicio, Long id);
}