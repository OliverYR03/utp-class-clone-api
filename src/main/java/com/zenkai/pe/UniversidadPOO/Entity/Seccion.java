package com.zenkai.pe.UniversidadPOO.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name="seccion")
public class Seccion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id_seccion;
    private String numero, turno, periodo;
    
    @OneToOne
    @JoinColumn(name="id_curso")
    private Curso curso;
    
    @ManyToOne
    @JoinColumn(name="id_aula")
    private Aula aula;
    
    @ManyToOne(optional = true)
    @JoinColumn(name = "id_profesor", nullable = true)
    private Profesor profesor;

    public Seccion(){}
    
    public Seccion(String numero, Curso curso, Aula aula, Profesor profesor, String turno, String periodo) {
        this.numero = numero;
        this.curso = curso;
        this.aula = aula;
        this.profesor = profesor;
        this.turno = turno;
        this.periodo = periodo;
    }

    public int getId_seccion() {
        return id_seccion;
    }

    public void setId_seccion(int id_seccion) {
        this.id_seccion = id_seccion;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getTurno() {
        return turno;
    }

    public void setTurno(String turno) {
        this.turno = turno;
    }

    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }

    public Curso getCurso() {
        return curso;
    }

    public void setCurso(Curso curso) {
        this.curso = curso;
    }

    public Aula getAula() {
        return aula;
    }

    public void setAula(Aula aula) {
        this.aula = aula;
    }

    public Profesor getProfesor() {
        return profesor;
    }

    public void setProfesor(Profesor profesor) {
        this.profesor = profesor;
    }

    
    
}
