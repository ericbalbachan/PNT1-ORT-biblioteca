package com.ort.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Max;        // NUEVO
import jakarta.validation.constraints.Min;        // NUEVO
import jakarta.validation.constraints.NotBlank;   // NUEVO
import jakarta.validation.constraints.Pattern;    // NUEVO
import jakarta.validation.constraints.Size;       // NUEVO

@Entity
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El título es obligatorio")                                       // NUEVO
    @Size(max = 150, message = "El título no puede superar los 150 caracteres")             // NUEVO
    @Pattern(regexp = "[^<>]*", message = "El título no puede contener los caracteres < o >") // NUEVO
    @Column(nullable = false, length = 150)
    private String titulo;

    @NotBlank(message = "El autor es obligatorio")                                         // NUEVO
    @Size(max = 100, message = "El autor no puede superar los 100 caracteres")              // NUEVO
    @Pattern(regexp = "[^<>]*", message = "El autor no puede contener los caracteres < o >")  // NUEVO
    @Column(nullable = false, length = 100)
    private String autor;

    @NotBlank(message = "El ISBN es obligatorio")                                          // NUEVO
    @Pattern(regexp = "[0-9X-]{10,17}",                                                    // NUEVO
            message = "El ISBN debe tener entre 10 y 17 caracteres: solo números, guiones y la letra X")
    @Column(nullable = false, unique = true, length = 20)
    private String isbn;

    @Min(value = 1, message = "El año no es válido")                                        // NUEVO
    @Max(value = 2100, message = "El año no es válido")                                     // NUEVO
    private Integer anioPublicacion;

    @Pattern(regexp = "Novela|Cuentos|Poesía|Ensayo|Historia|Ciencia",                      // NUEVO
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
        this.titulo = (titulo == null) ? null : titulo.trim();   // NUEVO (paso 9.3)
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = (autor == null) ? null : autor.trim();      // NUEVO (paso 9.3)
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = (isbn == null) ? null : isbn.trim();         // NUEVO (paso 9.3)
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