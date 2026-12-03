package com.ort.biblioteca.config;

import com.ort.biblioteca.controller.AuthController;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

public class AutenticacionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        // Consultar el catálogo es público; los préstamos tienen datos personales y no
        if ("GET".equals(request.getMethod()) && request.getRequestURI().startsWith("/api/libros")) {
            return true;
        }

        HttpSession sesion = request.getSession(false);
        if (sesion != null && sesion.getAttribute(AuthController.ATRIBUTO_USUARIO) != null) {
            return true;
        }

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"mensaje\":\"Tenés que iniciar sesión\",\"errores\":{}}");
        return false;
    }
}