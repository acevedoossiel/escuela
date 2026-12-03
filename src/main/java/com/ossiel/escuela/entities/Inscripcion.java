package com.ossiel.escuela.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "INSCRIPCIONES", uniqueConstraints = @UniqueConstraint(
        name = "INSCRIPCION_ALU_GRU_UK",
        columnNames = { "ID_ALUMNO", "ID_GRUPO" }
))
@AllArgsConstructor
@NoArgsConstructor
@Builder @Getter
public class Inscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_INSCRIPCION")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_ALUMNO", nullable = false)
    private Alumno alumno;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_GRUPO", nullable = false)
    private Grupo grupo;

    @Builder.Default
    @Column(name = "FECHA_INSCRIPCION")
    private LocalDate fechaInscripcion = LocalDate.now();

    @OneToOne(mappedBy = "inscripcion")
    private Calificacion calificacion;


    public static Inscripcion crear(LocalDate fechaInscripcion) {
            //validarDatos(nombre, capacidad);

            return Inscripcion.builder()
//                    .alumno(alumno)
//                    .grupo(grupo)
                    .fechaInscripcion(fechaInscripcion)
                    //.calificacion(calificacion)
                    .build();
            }



    public void actualizar(Alumno alumno, Grupo grupo, LocalDate fechaInscripcion, Calificacion calificacion) {
        //validarDatos(nombre, capacidad);

        this.alumno=alumno;
        this.grupo= grupo;
        this.fechaInscripcion = fechaInscripcion;
        this.calificacion= calificacion;
    }

    public void asignarDatosAlumno(Alumno alumno){
        //validacion
        this.alumno= alumno;
    }

    public void asignarDatosGrupo(Grupo grupo){
        //validacion
        this.grupo= grupo;
    }

    public void asignarDatosCalificacion(Calificacion calificacion){
        this.calificacion= calificacion;
    }


}