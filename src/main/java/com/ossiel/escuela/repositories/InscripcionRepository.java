package com.ossiel.escuela.repositories;

import com.ossiel.escuela.entities.Inscripcion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InscripcionRepository extends JpaRepository<Inscripcion, Long> {

    boolean existsByAlumnoId(Long idAlumno);

    List<Inscripcion> id(Long id);
}
