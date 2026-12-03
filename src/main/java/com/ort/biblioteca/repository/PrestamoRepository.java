package com.ort.biblioteca.repository;

import com.ort.biblioteca.model.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    List<Prestamo> findAllByOrderByFechaPrestamoDescIdDesc();

    boolean existsByLibroId(Long libroId);
}