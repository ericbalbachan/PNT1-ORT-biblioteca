const URL_API = "/api/libros";

// ---------- Referencias a elementos del HTML ----------
const contenido = document.getElementById("contenido");
const usuarioActual = document.getElementById("usuario-actual");
const botonSalir = document.getElementById("boton-salir");
const mensaje = document.getElementById("mensaje");
const tabla = document.getElementById("tabla-libros");
const cuerpoTabla = document.getElementById("cuerpo-tabla");
const formulario = document.getElementById("formulario-libro");
const tituloFormulario = document.getElementById("titulo-formulario");
const botonNuevo = document.getElementById("boton-nuevo");
const botonCancelar = document.getElementById("boton-cancelar");

const campoId = document.getElementById("id");
const campoTitulo = document.getElementById("titulo");
const campoAutor = document.getElementById("autor");
const campoIsbn = document.getElementById("isbn");
const campoAnio = document.getElementById("anioPublicacion");
const campoGenero = document.getElementById("genero");
const campoDisponible = document.getElementById("disponible");

// ---------- Sesión ----------
async function verificarSesion() {
    try {
        const respuesta = await fetch("/api/auth/sesion");
        if (!respuesta.ok) {
            location.replace("login.html");
            return false;
        }
        const datos = await respuesta.json();
        usuarioActual.textContent = "👤 " + datos.usuario;
        contenido.hidden = false;
        return true;
    } catch {
        location.replace("login.html");
        return false;
    }
}

async function cerrarSesion() {
    try {
        await fetch("/api/auth/logout", { method: "POST" });
    } finally {
        location.replace("login.html");
    }
}

// Si el backend respondió 401, la sesión venció: volver al login
function sesionVencida(respuesta) {
    if (respuesta.status === 401) {
        alert("Tu sesión expiró. Volvé a iniciar sesión.");
        location.replace("login.html");
        return true;
    }
    return false;
}

// ---------- Listar (GET) ----------
async function cargarLibros() {
    try {
        const respuesta = await fetch(URL_API);
        if (!respuesta.ok) {
            throw new Error("El servidor respondió con el código " + respuesta.status);
        }
        const libros = await respuesta.json();
        mostrarLibros(libros);
    } catch (error) {
        mostrarMensaje("No se pudieron cargar los libros. " + error.message, "error");
    }
}

function mostrarLibros(libros) {
    cuerpoTabla.innerHTML = "";
    tabla.hidden = libros.length === 0;

    for (const libro of libros) {
        const fila = document.createElement("tr");
        agregarCelda(fila, libro.titulo);
        agregarCelda(fila, libro.autor);
        agregarCelda(fila, libro.isbn);
        agregarCelda(fila, libro.anioPublicacion ?? "-");
        agregarCelda(fila, libro.genero ?? "-");
        agregarCelda(fila, libro.disponible ? "Disponible" : "Prestado");

        const celdaAcciones = document.createElement("td");
        celdaAcciones.className = "acciones";
        celdaAcciones.appendChild(crearBoton("✏️", "Editar", () => editarLibro(libro)));
        celdaAcciones.appendChild(crearBoton("🗑️", "Eliminar", () => eliminarLibro(libro)));
        fila.appendChild(celdaAcciones);

        cuerpoTabla.appendChild(fila);
    }
}

function agregarCelda(fila, texto) {
    const celda = document.createElement("td");
    celda.textContent = texto;
    fila.appendChild(celda);
}

function crearBoton(icono, descripcion, alHacerClic) {
    const boton = document.createElement("button");
    boton.type = "button";
    boton.textContent = icono;
    boton.title = descripcion;
    boton.setAttribute("aria-label", descripcion);
    boton.addEventListener("click", alHacerClic);
    return boton;
}

// ---------- Formulario: abrir, completar y cerrar ----------
function nuevoLibro() {
    limpiarErrores();
    formulario.reset();
    campoId.value = "";
    tituloFormulario.textContent = "Nuevo libro";
    formulario.hidden = false;
    campoTitulo.focus();
}

function editarLibro(libro) {
    limpiarErrores();
    campoId.value = libro.id;
    campoTitulo.value = libro.titulo;
    campoAutor.value = libro.autor;
    campoIsbn.value = libro.isbn;
    campoAnio.value = libro.anioPublicacion ?? "";
    campoGenero.value = libro.genero ?? "";
    campoDisponible.checked = libro.disponible;

    tituloFormulario.textContent = "Editar libro";
    formulario.hidden = false;
    campoTitulo.focus();
}

function cerrarFormulario() {
    limpiarErrores();
    formulario.reset();
    campoId.value = "";
    formulario.hidden = true;
}

function leerFormulario() {
    return {
        titulo: campoTitulo.value.trim(),
        autor: campoAutor.value.trim(),
        isbn: campoIsbn.value.trim(),
        anioPublicacion: campoAnio.value === "" ? null : Number(campoAnio.value),
        genero: campoGenero.value === "" ? null : campoGenero.value,
        disponible: campoDisponible.checked
    };
}

// ---------- Guardar: crear (POST) o modificar (PUT) ----------
async function guardarLibro(evento) {
    evento.preventDefault();
    limpiarErrores();

    const libro = leerFormulario();
    const id = campoId.value;
    const esEdicion = id !== "";

    const url = esEdicion ? URL_API + "/" + id : URL_API;
    const metodo = esEdicion ? "PUT" : "POST";

    try {
        const respuesta = await fetch(url, {
            method: metodo,
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(libro)
        });

        if (sesionVencida(respuesta)) {
            return;
        }

        if (!respuesta.ok) {
            const error = await leerError(respuesta);
            mostrarMensaje("No se pudo guardar. " + error.mensaje, "error");
            mostrarErroresDeCampos(error.errores);
            return;
        }

        mostrarMensaje(esEdicion ? "Libro modificado correctamente." : "Libro creado correctamente.", "exito");
        cerrarFormulario();
        cargarLibros();
    } catch (error) {
        mostrarMensaje("No se pudo conectar con el servidor.", "error");
    }
}

// ---------- Eliminar (DELETE) ----------
async function eliminarLibro(libro) {
    const confirmado = confirm("¿Eliminar \"" + libro.titulo + "\"? Esta acción no se puede deshacer.");
    if (!confirmado) {
        return;
    }

    try {
        const respuesta = await fetch(URL_API + "/" + libro.id, { method: "DELETE" });

        if (sesionVencida(respuesta)) {
            return;
        }

        if (!respuesta.ok) {
            const error = await leerError(respuesta);
            mostrarMensaje("No se pudo eliminar. " + error.mensaje, "error");
            return;
        }

        if (campoId.value === String(libro.id)) {
            cerrarFormulario();
        }
        mostrarMensaje("Libro eliminado.", "exito");
        cargarLibros();
    } catch (error) {
        mostrarMensaje("No se pudo conectar con el servidor.", "error");
    }
}

// ---------- Mensajes ----------
function mostrarMensaje(texto, tipo) {
    mensaje.textContent = texto;
    mensaje.className = tipo;
}

// Lee el error que devolvió el backend con el formato { mensaje, errores }
async function leerError(respuesta) {
    try {
        const datos = await respuesta.json();
        return {
            mensaje: datos.mensaje ?? "Error " + respuesta.status,
            errores: datos.errores ?? {}
        };
    } catch {
        return { mensaje: "Error " + respuesta.status, errores: {} };
    }
}

// Muestra cada error debajo de su campo
function mostrarErroresDeCampos(errores) {
    for (const campo in errores) {
        const span = document.getElementById("error-" + campo);
        if (span) {
            span.textContent = errores[campo];
        }
    }
}

// Borra los errores de todos los campos
function limpiarErrores() {
    for (const span of document.querySelectorAll(".error-campo")) {
        span.textContent = "";
    }
}

// ---------- Conectar los eventos e iniciar ----------
botonNuevo.addEventListener("click", nuevoLibro);
botonCancelar.addEventListener("click", cerrarFormulario);
formulario.addEventListener("submit", guardarLibro);

botonSalir.addEventListener("click", cerrarSesion);

async function iniciar() {
    if (await verificarSesion()) {
        cargarLibros();
    }
}

iniciar();