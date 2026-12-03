package com.ossiel.escuela.mappers;

import com.ossiel.escuela.dto.datos.DatosGrupo;
import com.ossiel.escuela.dto.horarios.HorarioRequest;
import com.ossiel.escuela.dto.horarios.HorarioResponse;
import com.ossiel.escuela.entities.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class HorarioMapper implements CommonMapper<HorarioRequest, HorarioResponse, Horario> {
    @Override
    public Horario requestAEntidad(HorarioRequest request) {
        return request == null
                ? null
                : Horario.crear(
                        request.dia(),
                        request.horaInicio(),
                        request.horaFin()
        );
    }

    public Horario requestAEntidad(HorarioRequest request, Grupo grupo){
        if (request == null){
            return null;
        }
        Horario horario = requestAEntidad(request);
        horario.asignarDatosGrupo(grupo);
        return horario;
    }


    @Override
    public HorarioResponse entidadAResponse(Horario entidad) {
        return entidad == null
                ? null
                : new HorarioResponse(
                entidad.getId(),
                entidadADatosGrupo(entidad),
                entidad.obtenerHorario()
        );
    }

    public DatosGrupo entidadADatosGrupo(Horario entidad){
        if (entidad.getGrupo() == null){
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
