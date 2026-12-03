package com.ort.biblioteca.controller;

import com.ort.biblioteca.service.NoEncontradoException;
import com.ort.biblioteca.dto.ErrorRespuesta;
import com.ort.biblioteca.service.ConflictoException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Datos que no cumplen las anotaciones (@NotBlank, @Size...) → 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorRespuesta> manejarValidacion(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errores.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        return ResponseEntity.badRequest()
                .body(new ErrorRespuesta("Hay datos inválidos", errores));
    }

    // JSON mal formado o con tipos incorrectos (por ejemplo, "abc" en el año) → 400
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorRespuesta> manejarJsonInvalido(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest()
                .body(new ErrorRespuesta("El formato de los datos enviados no es válido", Map.of()));
    }

    // Reglas de negocio (ISBN repetido) → 409
    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<ErrorRespuesta> manejarConflicto(ConflictoException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorRespuesta(ex.getMessage(), Map.of()));
    }

    // Se pidió algo que no existe (un libro o un préstamo) → 404
    @ExceptionHandler(NoEncontradoException.class)
    public ResponseEntity<ErrorRespuesta> manejarNoEncontrado(NoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorRespuesta(ex.getMessage(), Map.of()));
    }

    // Última línea de defensa: la base rechazó los datos (por ejemplo, UNIQUE) → 409
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorRespuesta> manejarIntegridad(DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorRespuesta("Los datos entran en conflicto con información existente", Map.of()));
    }
}