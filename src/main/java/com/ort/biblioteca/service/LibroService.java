package com.ort.biblioteca.service;

import com.ort.biblioteca.model.Libro;
import com.ort.biblioteca.repository.LibroRepository;
import com.ort.biblioteca.repository.PrestamoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LibroService {

    private final LibroRepository libroRepository;
    private final PrestamoRepository prestamoRepository;

    public LibroService(LibroRepository libroRepository, PrestamoRepository prestamoRepository) {
        this.libroRepository = libroRepository;
        this.prestamoRepository = prestamoRepository;
    }

    public List<Libro> listar() {
        return libroRepository.findAll();
    }

    public Optional<Libro> buscarPorId(Long id) {
        return libroRepository.findById(id);
    }

    public Libro crear(Libro libro) {
        if (libroRepository.existsByIsbn(libro.getIsbn())) {
            throw new ConflictoException("Ya existe un libro con el ISBN " + libro.getIsbn());
        }
        libro.setId(null);
        libro.setDisponible(true);
        return libroRepository.save(libro);
    }

    public Optional<Libro> actualizar(Long id, Libro datos) {
        Optional<Libro> existente = libroRepository.findById(id);
        if (existente.isEmpty()) {
            return Optional.empty();
        }
        if (libroRepository.existsByIsbnAndIdNot(datos.getIsbn(), id)) {
            throw new ConflictoException("Ya existe otro libro con el ISBN " + datos.getIsbn());
        }
        datos.setId(id);
        datos.setDisponible(existente.get().isDisponible());
        return Optional.of(libroRepository.save(datos));
    }

    public boolean eliminar(Long id) {
        if (!libroRepository.existsById(id)) {
            return false;
        }
        if (prestamoRepository.existsByLibroId(id)) {
            throw new ConflictoException("No se puede eliminar un libro que tiene préstamos registrados");
        }
        libroRepository.deleteById(id);
        return true;
    }
}