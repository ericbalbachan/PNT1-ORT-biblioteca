// Referencias a los elementos del HTML que vamos a modificar
const mensaje = document.getElementById("mensaje");
const tabla = document.getElementById("tabla-libros");
const cuerpoTabla = document.getElementById("cuerpo-tabla");

// Pide los libros al backend y los muestra
async function cargarLibros() {
    try {
        const respuesta = await fetch("/api/libros");

        if (!respuesta.ok) {
            throw new Error("El servidor respondió con el código " + respuesta.status);
        }

        const libros = await respuesta.json();
        mostrarLibros(libros);
    } catch (error) {
        mensaje.textContent = "No se pudieron cargar los libros. " + error.message;
        mensaje.className = "error";
    }
}

// Recibe la lista de libros y arma la tabla
function mostrarLibros(libros) {
    cuerpoTabla.innerHTML = "";

    if (libros.length === 0) {
        mensaje.textContent = "Todavía no hay libros cargados.";
        tabla.hidden = true;
        return;
    }

    for (const libro of libros) {
        const fila = document.createElement("tr");
        agregarCelda(fila, libro.titulo);
        agregarCelda(fila, libro.autor);
        agregarCelda(fila, libro.anioPublicacion ?? "-");
        agregarCelda(fila, libro.genero ?? "-");
        agregarCelda(fila, libro.disponible ? "Disponible" : "Prestado");
        cuerpoTabla.appendChild(fila);
    }

    mensaje.textContent = "";
    tabla.hidden = false;
}

// Crea una celda <td> con el texto indicado y la agrega a la fila
function agregarCelda(fila, texto) {
    const celda = document.createElement("td");
    celda.textContent = texto;
    fila.appendChild(celda);
}

// Al cargar el script, pedimos los libros
cargarLibros();