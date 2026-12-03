package com.ossiel.escuela.mappers;

import com.ossiel.escuela.dto.datos.DatosAlumno;
import com.ossiel.escuela.dto.datos.DatosCurso;
import com.ossiel.escuela.dto.datos.DatosGrupo;
import com.ossiel.escuela.dto.datos.DatosMaestro;
import com.ossiel.escuela.dto.inscripciones.InscripcionRequest;
import com.ossiel.escuela.dto.inscripciones.InscripcionResponse;
import com.ossiel.escuela.entities.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class InscripcionMapper implements CommonMapper<InscripcionRequest, InscripcionResponse, Inscripcion>{

    @Override
    public Inscripcion requestAEntidad(InscripcionRequest request) {
        return request == null
                ? null
                : Inscripcion.crear(
                        LocalDate.now()
        );
    }

    public Inscripcion requestAEntidad(InscripcionRequest request, Alumno alumno, Grupo grupo, Calificacion calificacion){
        if (request == null){
            return null;
        }
        Inscripcion inscripcion = requestAEntidad(request);
        inscripcion.asignarDatosAlumno(alumno);
        inscripcion.asignarDatosGrupo(grupo);
        inscripcion.asignarDatosCalificacion(calificacion);
        return inscripcion;
    }

    @Override
    public InscripcionResponse entidadAResponse(Inscripcion entidad) {
        return entidad == null
                ? null
                : new InscripcionResponse(
                        entidad.getId(),
                        entidadADatosAlumno(entidad),
                        entidadADatosGrupo(entidad),
                        entidad.getCalificacion().getCalificacion(),
                        entidad.getFechaInscripcion().toString()
        );
    }

    public DatosAlumno entidadADatosAlumno(Inscripcion entidad) {
        if (entidad == null) {
            return null;
        }
        return new DatosAlumno(
                entidad.getAlumno().getNombre(),
                entidad.getAlumno().getMatricula(),
                entidad.getAlumno().getEmail(),
                entidad.getAlumno().getFechaIngreso().toString()
        );
    }

    public DatosGrupo entidadADatosGrupo(Inscripcion entidad){
        if (entidad == null){
            return null;
        }
        return new DatosGrupo(
                entidad.getGrupo().getCurso().getNombre(),
                entidad.getGrupo().getMaestro().getNombre(),
                entidad.getGrupo().getAula().getNombre(),
                entidad.getGrupo().getPeriodo()
        );
    }
}
