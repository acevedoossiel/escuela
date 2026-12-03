package com.ossiel.escuela.mappers;

import com.ossiel.escuela.dto.calificaciones.CalificacionRequest;
import com.ossiel.escuela.dto.calificaciones.CalificacionResponse;
import com.ossiel.escuela.dto.datos.DatosAlumno;
import com.ossiel.escuela.dto.datos.DatosGrupo;
import com.ossiel.escuela.dto.datos.DatosInscripcion;
import com.ossiel.escuela.entities.Calificacion;
import com.ossiel.escuela.entities.Inscripcion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class CalificacionMapper implements CommonMapper<CalificacionRequest, CalificacionResponse, Calificacion> {
    @Override
    public Calificacion requestAEntidad(CalificacionRequest request) {
        return request == null
                ? null
                : Calificacion.crear(
                request.calificacion()
        );
    }

    public Calificacion requestAEntidad(CalificacionRequest request, Inscripcion inscripcion){
        if (request== null){
            return null;
        }
        Calificacion calificacion = requestAEntidad(request);
        calificacion.asignarDatosInscripcion(inscripcion);
        return calificacion;

    }

    @Override
    public CalificacionResponse entidadAResponse(Calificacion entidad) {
        return entidad == null
                ? null
                : new CalificacionResponse(
                        entidad.getId(),
                        entidadADatosInscripcion(entidad),
                        entidad.getCalificacion(),
                entidad.getFechaRegistro().toString()
        );
    }

    public DatosInscripcion entidadADatosInscripcion(Calificacion entidad){
        if (entidad == null){
            return null;
        }
        return new DatosInscripcion(
                entidadADatosAlumno(entidad),
                entidadADatosGrupo(entidad),
                LocalDate.now().toString()
        );
    }

    public DatosAlumno entidadADatosAlumno(Calificacion entidad) {
        if (entidad == null) {
            return null;
        }
        return new DatosAlumno(
                entidad.getInscripcion().getAlumno().getNombre(),
                entidad.getInscripcion().getAlumno().getMatricula(),
                entidad.getInscripcion().getAlumno().getEmail(),
                entidad.getInscripcion().getAlumno().getFechaIngreso().toString()
        );
    }

    public DatosGrupo entidadADatosGrupo(Calificacion entidad){
        if (entidad == null){
            return null;
        }
        return new DatosGrupo(
                entidad.getInscripcion().getGrupo().getCurso().getNombre(),
                entidad.getInscripcion().getGrupo().getMaestro().getNombre(),
                entidad.getInscripcion().getGrupo().getAula().getNombre(),
                entidad.getInscripcion().getGrupo().getPeriodo()
        );
    }
}
