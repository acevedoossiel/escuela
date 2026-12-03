package com.ossiel.escuela.entities;

import com.ossiel.escuela.enums.DiaSemana;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "HORARIOS")
@AllArgsConstructor
@NoArgsConstructor
@Builder @Getter
public class Horario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_HORARIO")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_GRUPO", nullable = false)
    private Grupo grupo;

    @Enumerated(EnumType.STRING)
    @Column(name = "DIA", nullable = false)
    private DiaSemana diaSemana;

    @Column(name = "HORA_INICIO", length = 5, nullable = false)
    private String horaInicio;

    @Column(name = "HORA_FIN", length = 5, nullable = false)
    private String horaFin;

    private static void validarDatos(String nombre, String apellidoPaterno) {

    }

    public void asignarDatosGrupo(Grupo grupo){
        //validar datos

        this.grupo= grupo;
    }

    public void actualizar(Grupo grupo, DiaSemana dia, String horaInicio, String horaFin) {

        //validar datos
        //validar unicidad con la funcion en base

        this.grupo = grupo;
        this.diaSemana = dia;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }

    public static Horario crear(DiaSemana dia, String horaInicio, String horaFin) {

        //validar datos
        //validar unicidad con la funcion en base

        return Horario.builder()
                .diaSemana(dia)
                .horaInicio(horaInicio)
                .horaFin(horaFin)
                .build();
    }

    public String obtenerHorario() {
        return String.join(" ",
                this.getDiaSemana().getDescripcion(),
                this.getHoraInicio(),
                this.getHoraFin());
    }
}
