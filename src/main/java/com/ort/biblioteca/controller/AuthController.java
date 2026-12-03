package com.ort.biblioteca.controller;

import com.ort.biblioteca.dto.ErrorRespuesta;
import com.ort.biblioteca.dto.LoginRequest;
import com.ort.biblioteca.model.Usuario;
import com.ort.biblioteca.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public static final String ATRIBUTO_USUARIO = "usuario";

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest datos, HttpServletRequest request) {
        Optional<Usuario> usuario = authService.autenticar(datos.usuario(), datos.password());

        if (usuario.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorRespuesta("Usuario o contraseña incorrectos", Map.of()));
        }

        HttpSession sesionAnterior = request.getSession(false);
        if (sesionAnterior != null) {
            sesionAnterior.invalidate();
        }

        HttpSession sesion = request.getSession(true);
        sesion.setAttribute(ATRIBUTO_USUARIO, usuario.get().getNombreUsuario());

        return ResponseEntity.ok(Map.of("usuario", usuario.get().getNombreUsuario()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/sesion")
    public ResponseEntity<?> sesion(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion != null && sesion.getAttribute(ATRIBUTO_USUARIO) != null) {
            return ResponseEntity.ok(Map.of("usuario", sesion.getAttribute(ATRIBUTO_USUARIO)));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorRespuesta("No hay una sesión iniciada", Map.of()));
    }
}