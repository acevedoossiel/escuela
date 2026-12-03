package com.ossiel.escuela.entities;

import com.ossiel.escuela.utils.StringCustomUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "GRUPOS", uniqueConstraints = @UniqueConstraint(
        name = "GRUPO_CU_MA_AU_PE_UK",
        columnNames = { "ID_CURSO", "ID_MAESTRO", "ID_AULA", "PERIODO" }
))
@AllArgsConstructor
@NoArgsConstructor
@Builder @Getter
public class Grupo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_GRUPO")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_CURSO", nullable = false)
    private Curso curso;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_MAESTRO", nullable = false)
    private Maestro maestro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_AULA", nullable = false)
    private Aula aula;

    @Column(name = "PERIODO", length = 20, nullable = false)
    private String periodo;

    @Builder.Default
    @OneToMany(mappedBy = "grupo", fetch = FetchType.LAZY)
    private List<Horario> horarios = new ArrayList<>();

    @OneToMany(mappedBy = "grupo", fetch = FetchType.LAZY)
    private List<Inscripcion> inscripciones = new ArrayList<>();


//    private static void validarDatos(String nombre, String apellidoPaterno) {
//
//    }

    public void actualizar(Curso curso, Maestro maestro, Aula aula, Horario horario) {

        //validarDatos(nombre, apellidoPaterno, apellidoMaterno, email, telefono);
        //validarUnicidad()

        this.curso= curso;
        this.maestro=maestro;
        this.aula= aula;
        this.periodo=horario.getGrupo().getPeriodo();
    }

    public static Grupo crear(String periodo ) {

        //validarDatos(nombre, apellidoPaterno, apellidoMaterno, email, telefono);
        //validarUnicidad()

        return Grupo.builder()
                .periodo(periodo)
                .build();
    }

    public void asignarCurso(Curso curso){
        //validar datos

        this.curso= curso;
    }

    public void asignarMaestro(Maestro maestro){
        //validar datos

        this.maestro= maestro;
    }

    public void asignarAula(Aula aula){

        this.aula=aula;
    }
}
