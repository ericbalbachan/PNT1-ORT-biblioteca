package com.ort.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El título es obligatorio")
    @Size(max = 150, message = "El título no puede superar los 150 caracteres")
    @Pattern(regexp = "[^<>]*", message = "El título no puede contener los caracteres < o >")
    @Column(nullable = false, length = 150)
    private String titulo;

    @NotBlank(message = "El autor es obligatorio")
    @Size(max = 100, message = "El autor no puede superar los 100 caracteres")
    @Pattern(regexp = "[^<>]*", message = "El autor no puede contener los caracteres < o >")
    @Column(nullable = false, length = 100)
    private String autor;

    @NotBlank(message = "El ISBN es obligatorio")
    @Pattern(regexp = "[0-9X-]{10,17}",
            message = "El ISBN debe tener entre 10 y 17 caracteres: solo números, guiones y la letra X")
    @Column(nullable = false, unique = true, length = 20)
    private String isbn;

    @Min(value = 1, message = "El año no es válido")
    @Max(value = 2100, message = "El año no es válido")
    private Integer anioPublicacion;

    @Pattern(regexp = "Novela|Cuentos|Poesía|Ensayo|Historia|Ciencia",
            message = "El género no es válido")
    @Column(length = 50)
    private String genero;

    @Column(nullable = false)
    private boolean disponible = true;

    public Libro() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = (titulo == null) ? null : titulo.trim();
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = (autor == null) ? null : autor.trim();
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = (isbn == null) ? null : isbn.trim();
    }

    public Integer getAnioPublicacion() {
        return anioPublicacion;
    }

    public void setAnioPublicacion(Integer anioPublicacion) {
        this.anioPublicacion = anioPublicacion;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }
}