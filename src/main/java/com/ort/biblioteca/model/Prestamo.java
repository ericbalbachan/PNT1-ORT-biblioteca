package com.ort.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDate;

@Entity
public class Prestamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "libro_id", nullable = false)
    private Libro libro;

    @Column(nullable = false, length = 100)
    private String nombreLector;

    @Column(nullable = false)
    private LocalDate fechaPrestamo;

    @Column(nullable = false)
    private LocalDate fechaLimite;

    private LocalDate fechaDevolucion;

    public Prestamo() {
    }

    public Prestamo(Libro libro, String nombreLector, LocalDate fechaPrestamo, LocalDate fechaLimite) {
        this.libro = libro;
        this.nombreLector = nombreLector;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaLimite = fechaLimite;
    }

    public void registrarDevolucion(LocalDate fecha) {
        this.fechaDevolucion = fecha;
    }

    public boolean isActivo() {
        return fechaDevolucion == null;
    }

    public boolean isVencido() {
        return isActivo() && LocalDate.now().isAfter(fechaLimite);
    }

    public Long getId() {
        return id;
    }

    public Libro getLibro() {
        return libro;
    }

    public String getNombreLector() {
        return nombreLector;
    }

    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    public LocalDate getFechaLimite() {
        return fechaLimite;
    }

    public LocalDate getFechaDevolucion() {
        return fechaDevolucion;
    }
}