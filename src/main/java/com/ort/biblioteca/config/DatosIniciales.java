package com.ort.biblioteca.config;

import com.ort.biblioteca.model.Libro;
import com.ort.biblioteca.model.Usuario;
import com.ort.biblioteca.repository.LibroRepository;
import com.ort.biblioteca.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DatosIniciales implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final LibroRepository libroRepository;
    private final PasswordEncoder passwordEncoder;
    private final String usuarioAdmin;
    private final String passwordAdmin;

    public DatosIniciales(UsuarioRepository usuarioRepository,
                          LibroRepository libroRepository,
                          PasswordEncoder passwordEncoder,
                          @Value("${biblioteca.admin.usuario}") String usuarioAdmin,
                          @Value("${biblioteca.admin.password}") String passwordAdmin) {
        this.usuarioRepository = usuarioRepository;
        this.libroRepository = libroRepository;
        this.passwordEncoder = passwordEncoder;
        this.usuarioAdmin = usuarioAdmin;
        this.passwordAdmin = passwordAdmin;
    }

    @Override
    public void run(String... args) {
        crearAdministrador();
        cargarLibrosDeEjemplo();
    }

    private void crearAdministrador() {
        if (usuarioRepository.count() == 0) {
            String hash = passwordEncoder.encode(passwordAdmin);
            usuarioRepository.save(new Usuario(usuarioAdmin, hash));
            System.out.println("Usuario administrador creado: " + usuarioAdmin);
        }
    }

    private void cargarLibrosDeEjemplo() {
        if (libroRepository.count() > 0) {
            return;
        }
        libroRepository.saveAll(List.of(
                crearLibro("Ficciones", "Jorge Luis Borges", "978-950-07-0001-1", 1944, "Cuentos"),
                crearLibro("Rayuela", "Julio Cortázar", "978-950-07-0002-8", 1963, "Novela"),
                crearLibro("El Aleph", "Jorge Luis Borges", "978-950-07-0003-5", 1949, "Cuentos"),
                crearLibro("Martín Fierro", "José Hernández", "978-950-07-0004-2", 1872, "Poesía"),
                crearLibro("1984", "George Orwell", "978-014-01-2671-6", 1949, "Novela"),
                crearLibro("Cien años de soledad", "Gabriel García Márquez", "978-950-07-0005-9", 1967, "Novela"),
                crearLibro("Facundo", "Domingo F. Sarmiento", "978-950-07-0006-6", 1845, "Ensayo"),
                crearLibro("Breve historia del tiempo", "Stephen Hawking", "978-950-07-0007-3", 1988, "Ciencia")
        ));
        System.out.println("Libros de ejemplo cargados: " + libroRepository.count());
    }

    private Libro crearLibro(String titulo, String autor, String isbn, Integer anio, String genero) {
        Libro libro = new Libro();
        libro.setTitulo(titulo);
        libro.setAutor(autor);
        libro.setIsbn(isbn);
        libro.setAnioPublicacion(anio);
        libro.setGenero(genero);
        return libro;
    }
}