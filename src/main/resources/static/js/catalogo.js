// ---------- Referencias a elementos del HTML ----------
const tabla = document.getElementById("tabla-libros");
const cuerpoTabla = document.getElementById("cuerpo-tabla");
const campoBusqueda = document.getElementById("busqueda");

// Última lista recibida del servidor (para filtrar sin volver a pedirla)
let libros = [];

// ---------- Cargar (GET) ----------
async function cargarLibros() {
    try {
        const respuesta = await fetch("/api/libros");
        if (!respuesta.ok) {
            throw new Error("El servidor respondió con el código " + respuesta.status);
        }
        libros = await respuesta.json();
        mostrarLibros();
    } catch (error) {
        mostrarMensaje("No se pudieron cargar los libros. " + error.message, "error");
    }
}

// Pasa a minúsculas y quita los acentos: "Cortázar" → "cortazar"
function normalizar(texto) {
    return texto.toLowerCase().normalize("NFD").replace(/[\u0300-\u036f]/g, "");
}

// ---------- Mostrar (aplicando la búsqueda) ----------
function mostrarLibros() {
    const buscado = normalizar(campoBusqueda.value.trim());
    const visibles = libros.filter(libro =>
        normalizar(libro.titulo).includes(buscado) || normalizar(libro.autor).includes(buscado));

    cuerpoTabla.innerHTML = "";
    tabla.hidden = visibles.length === 0;

    if (libros.length === 0) {
        mostrarMensaje("Todavía no hay libros cargados.", "");
        return;
    }
    if (visibles.length === 0) {
        mostrarMensaje("Ningún libro coincide con \"" + campoBusqueda.value.trim() + "\".", "");
        return;
    }
    mostrarMensaje("", "");

    for (const libro of visibles) {
        const fila = document.createElement("tr");
        agregarCelda(fila, libro.titulo);
        agregarCelda(fila, libro.autor);
        agregarCelda(fila, libro.anioPublicacion ?? "-");
        agregarCelda(fila, libro.genero ?? "-");
        agregarCelda(fila, libro.disponible ? "Disponible" : "Prestado");
        cuerpoTabla.appendChild(fila);
    }
}

// ---------- Eventos e inicio ----------
campoBusqueda.addEventListener("input", mostrarLibros);
cargarLibros();