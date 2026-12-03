package com.ort.biblioteca.config;

import com.ort.biblioteca.model.Usuario;
import com.ort.biblioteca.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DatosIniciales implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String usuarioAdmin;
    private final String passwordAdmin;

    public DatosIniciales(UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder,
                          @Value("${biblioteca.admin.usuario}") String usuarioAdmin,
                          @Value("${biblioteca.admin.password}") String passwordAdmin) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.usuarioAdmin = usuarioAdmin;
        this.passwordAdmin = passwordAdmin;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            String hash = passwordEncoder.encode(passwordAdmin);
            usuarioRepository.save(new Usuario(usuarioAdmin, hash));
            System.out.println("Usuario administrador creado: " + usuarioAdmin);
        }
    }
}
