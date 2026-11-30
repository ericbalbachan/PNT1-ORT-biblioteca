package com.ort.biblioteca.service;

import com.ort.biblioteca.model.Libro;
import com.ort.biblioteca.repository.LibroRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LibroService {

    private final LibroRepository libroRepository;

    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    public List<Libro> listar() {
        return libroRepository.findAll();
    }

    public Optional<Libro> buscarPorId(Long id) {
        return libroRepository.findById(id);
    }

    public Libro crear(Libro libro) {
        if (libroRepository.existsByIsbn(libro.getIsbn())) {
            throw new IllegalArgumentException("Ya existe un libro con el ISBN " + libro.getIsbn());
        }
        libro.setId(null);
        return libroRepository.save(libro);
    }

    public Optional<Libro> actualizar(Long id, Libro datos) {
        if (!libroRepository.existsById(id)) {
            return Optional.empty();
        }
        if (libroRepository.existsByIsbnAndIdNot(datos.getIsbn(), id)) {
            throw new IllegalArgumentException("Ya existe otro libro con el ISBN " + datos.getIsbn());
        }
        datos.setId(id);
        return Optional.of(libroRepository.save(datos));
    }

    public boolean eliminar(Long id) {
        if (!libroRepository.existsById(id)) {
            return false;
        }
        libroRepository.deleteById(id);
        return true;
    }
}