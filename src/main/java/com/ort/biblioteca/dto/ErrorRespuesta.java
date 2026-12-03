package com.ort.biblioteca.dto;

import java.util.Map;

public record ErrorRespuesta(String mensaje, Map<String, String> errores) {
}