package com.tecnocomfenalco.educhatnotes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "calificaciones")
public class Calificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "La asignatura es obligatoria")
    @Column(nullable = false, length = 100)
    private String asignatura;

    @NotNull(message = "La nota es obligatoria")
    @DecimalMin(value = "0.0", inclusive = true, message = "La nota no puede ser menor a 0.0")
    @DecimalMax(value = "5.0", inclusive = true, message = "La nota no puede ser mayor a 5.0")
    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal nota;

    @NotBlank(message = "El periodo es obligatorio")
    @Column(nullable = false, length = 20)
    private String periodo;

    @Column(length = 255)
    private String observacion;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDate fechaRegistro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estudiante_id", nullable = false)
    private Estudiante estudiante;

    public Calificacion() {
    }

    public Calificacion(Long id, String asignatura, BigDecimal nota, String periodo,
                        String observacion, LocalDate fechaRegistro, Estudiante estudiante) {
        this.id = id;
        this.asignatura = asignatura;
        this.nota = nota;
        this.periodo = periodo;
        this.observacion = observacion;
        this.fechaRegistro = fechaRegistro;
        this.estudiante = estudiante;
    }

    @PrePersist
    public void prePersist() {
        if (this.fechaRegistro == null) {
            this.fechaRegistro = LocalDate.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getAsignatura() {
        return asignatura;
    }

    public BigDecimal getNota() {
        return nota;
    }

    public String getPeriodo() {
        return periodo;
    }

    public String getObservacion() {
        return observacion;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public Estudiante getEstudiante() {
        return estudiante;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setAsignatura(String asignatura) {
        this.asignatura = asignatura;
    }

    public void setNota(BigDecimal nota) {
        this.nota = nota;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public void setEstudiante(Estudiante estudiante) {
        this.estudiante = estudiante;
    }
}