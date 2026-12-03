package com.ort.biblioteca.service;

import com.ort.biblioteca.model.Libro;
import com.ort.biblioteca.model.Prestamo;
import com.ort.biblioteca.repository.LibroRepository;
import com.ort.biblioteca.repository.PrestamoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PrestamoService {

    public static final int DIAS_DE_PRESTAMO = 14;

    private final PrestamoRepository prestamoRepository;
    private final LibroRepository libroRepository;

    public PrestamoService(PrestamoRepository prestamoRepository, LibroRepository libroRepository) {
        this.prestamoRepository = prestamoRepository;
        this.libroRepository = libroRepository;
    }

    public List<Prestamo> listar() {
        return prestamoRepository.findAllByOrderByFechaPrestamoDescIdDesc();
    }

    @Transactional
    public Prestamo prestar(Long libroId, String nombreLector) {
        Libro libro = libroRepository.findById(libroId)
                .orElseThrow(() -> new NoEncontradoException("Libro no encontrado"));

        // R1: no se puede prestar un libro que ya está prestado
        if (!libro.isDisponible()) {
            throw new ConflictoException("El libro \"" + libro.getTitulo() + "\" ya está prestado");
        }

        // R2: el libro pasa a estar prestado
        libro.setDisponible(false);
        libroRepository.save(libro);

        // R3: la fecha límite la calcula el sistema
        LocalDate hoy = LocalDate.now();
        Prestamo prestamo = new Prestamo(libro, nombreLector.trim(), hoy, hoy.plusDays(DIAS_DE_PRESTAMO));
        return prestamoRepository.save(prestamo);
    }

    @Transactional
    public Prestamo devolver(Long prestamoId) {
        Prestamo prestamo = prestamoRepository.findById(prestamoId)
                .orElseThrow(() -> new NoEncontradoException("Préstamo no encontrado"));

        // R4: no se puede devolver dos veces
        if (!prestamo.isActivo()) {
            throw new ConflictoException("Este préstamo ya fue devuelto");
        }

        prestamo.registrarDevolucion(LocalDate.now());

        // R2: el libro vuelve a estar disponible
        Libro libro = prestamo.getLibro();
        libro.setDisponible(true);
        libroRepository.save(libro);

        return prestamoRepository.save(prestamo);
    }
}