package com.ossiel.escuela.entities;

import com.ossiel.escuela.utils.StringCustomUtils;
import com.ossiel.escuela.utils.ValoresNumericosUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "CALIFICACIONES")
@AllArgsConstructor
@NoArgsConstructor
@Builder @Getter
public class Calificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CALIFICACION")
    private Long id;

    @Column(name = "CALIFICACION", nullable = false)
    private BigDecimal calificacion;

    @Builder.Default
    @Column(name = "FECHA_REGISTRO", nullable = false)
    private LocalDate fechaRegistro = LocalDate.now();

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_INSCRIPCION", nullable = false, unique = true)
    private Inscripcion inscripcion;


    public static Calificacion crear(BigDecimal calificacion) {
        //validarDatos(nombre, descripcion, creditos);

        return Calificacion.builder()
                //.inscripcion(inscripcion)
                .calificacion(calificacion)
                .fechaRegistro(LocalDate.now())
                .build();
    }

    public void actualizar(BigDecimal calificacion){
        //validar datos
        this.calificacion=calificacion;
        this.fechaRegistro= LocalDate.now();

    }

    private static void validarDatos(String nombre, String descripcion, Integer creditos) {
        StringCustomUtils.validarNoVacio(nombre, "El nombre del curso es requerido");
        StringCustomUtils.validarTamanio(nombre, 1,100,"El nombre no debe exceder los 100 caracteres");
        ValoresNumericosUtils.validarEnteroPositivo(creditos, "Los créditos deben ser positivos");
        ValoresNumericosUtils.validarNumeroRequerido(creditos,"Los créditos son requeridos");
    }

    public void asignarDatosInscripcion(Inscripcion inscripcion){
        //validacion
        this.inscripcion= inscripcion;
    }

}