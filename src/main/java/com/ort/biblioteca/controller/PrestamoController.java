package com.ort.biblioteca.controller;

import com.ort.biblioteca.dto.PrestamoRequest;
import com.ort.biblioteca.model.Prestamo;
import com.ort.biblioteca.service.PrestamoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @GetMapping
    public List<Prestamo> listar() {
        return prestamoService.listar();
    }

    @PostMapping
    public ResponseEntity<Prestamo> prestar(@Valid @RequestBody PrestamoRequest datos) {
        Prestamo prestamo = prestamoService.prestar(datos.libroId(), datos.nombreLector());
        return ResponseEntity.status(HttpStatus.CREATED).body(prestamo);
    }

    @PostMapping("/{id}/devolucion")
    public Prestamo devolver(@PathVariable Long id) {
        return prestamoService.devolver(id);
    }
}