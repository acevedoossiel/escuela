package com.ossiel.escuela.repositories;

import com.ossiel.escuela.entities.Aula;
import com.ossiel.escuela.entities.Calificacion;
import org.springframework.data.jpa.repository.JpaRepository;

    public interface CalificacionRepository extends JpaRepository<Calificacion, Long> {
}
