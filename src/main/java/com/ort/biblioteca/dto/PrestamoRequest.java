package com.ort.biblioteca.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PrestamoRequest(
        @NotNull(message = "Tenés que elegir un libro")
        Long libroId,

        @NotBlank(message = "El nombre del lector es obligatorio")
        @Size(max = 100, message = "El nombre del lector no puede superar los 100 caracteres")
        @Pattern(regexp = "[^<>]*", message = "El nombre no puede contener los caracteres < o >")
        String nombreLector
) {
}