const URL_PRESTAMOS = "/api/prestamos";

// ---------- Referencias a elementos del HTML ----------
const formularioPrestamo = document.getElementById("formulario-prestamo");
const campoLibro = document.getElementById("libroId");
const campoLector = document.getElementById("nombreLector");
const casillaDevueltos = document.getElementById("mostrar-devueltos");
const tabla = document.getElementById("tabla-prestamos");
const cuerpoTabla = document.getElementById("cuerpo-tabla");
const sinPrestamos = document.getElementById("sin-prestamos");
const botonSalir = document.getElementById("boton-salir");

// Última lista recibida del servidor (para filtrar sin volver a pedirla)
let prestamos = [];

// ---------- Libros disponibles para el desplegable ----------
async function cargarLibrosDisponibles() {
    try {
        const respuesta = await fetch("/api/libros");
        if (!respuesta.ok) {
            throw new Error("El servidor respondió con el código " + respuesta.status);
        }
        const libros = await respuesta.json();
        const disponibles = libros.filter(libro => libro.disponible);

        campoLibro.innerHTML = "";
        agregarOpcion("", disponibles.length > 0 ? "-- Elegí un libro --" : "No hay libros disponibles");
        for (const libro of disponibles) {
            agregarOpcion(libro.id, libro.titulo + " — " + libro.autor);
        }
    } catch (error) {
        mostrarMensaje("No se pudieron cargar los libros. " + error.message, "error");
    }
}

function agregarOpcion(valor, texto) {
    const opcion = document.createElement("option");
    opcion.value = valor;
    opcion.textContent = texto;
    campoLibro.appendChild(opcion);
}

// ---------- Listar préstamos (GET) ----------
async function cargarPrestamos() {
    try {
        const respuesta = await fetch(URL_PRESTAMOS);
        if (sesionVencida(respuesta)) {
            return;
        }
        if (!respuesta.ok) {
            throw new Error("El servidor respondió con el código " + respuesta.status);
        }
        prestamos = await respuesta.json();
        mostrarPrestamos();
    } catch (error) {
        mostrarMensaje("No se pudieron cargar los préstamos. " + error.message, "error");
    }
}

function mostrarPrestamos() {
    const visibles = casillaDevueltos.checked
        ? prestamos
        : prestamos.filter(prestamo => prestamo.activo);

    cuerpoTabla.innerHTML = "";
    tabla.hidden = visibles.length === 0;
    sinPrestamos.hidden = visibles.length > 0;

    for (const prestamo of visibles) {
        const fila = document.createElement("tr");
        if (prestamo.vencido) {
            fila.className = "vencido";
        }

        agregarCelda(fila, prestamo.libro.titulo);
        agregarCelda(fila, prestamo.nombreLector);
        agregarCelda(fila, formatearFecha(prestamo.fechaPrestamo));
        agregarCelda(fila, formatearFecha(prestamo.fechaLimite));
        agregarCelda(fila, describirEstado(prestamo));

        const celdaAcciones = document.createElement("td");
        if (prestamo.activo) {
            celdaAcciones.appendChild(
                crearBoton("↩️ Devolver", "Registrar la devolución", () => devolver(prestamo)));
        }
        fila.appendChild(celdaAcciones);

        cuerpoTabla.appendChild(fila);
    }
}

function describirEstado(prestamo) {
    if (!prestamo.activo) {
        return "Devuelto el " + formatearFecha(prestamo.fechaDevolucion);
    }
    if (prestamo.vencido) {
        return "⚠️ Vencido";
    }
    return "Activo";
}

// "2026-12-03" → "03/12/2026"
function formatearFecha(fechaIso) {
    const [anio, mes, dia] = fechaIso.split("-");
    return dia + "/" + mes + "/" + anio;
}

// ---------- Prestar (POST) ----------
async function prestar(evento) {
    evento.preventDefault();
    limpiarErrores();

    const datos = {
        libroId: campoLibro.value === "" ? null : Number(campoLibro.value),
        nombreLector: campoLector.value.trim()
    };

    try {
        const respuesta = await fetch(URL_PRESTAMOS, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(datos)
        });

        if (sesionVencida(respuesta)) {
            return;
        }

        if (!respuesta.ok) {
            const error = await leerError(respuesta);
            mostrarMensaje("No se pudo registrar el préstamo. " + error.mensaje, "error");
            mostrarErroresDeCampos(error.errores);
            if (respuesta.status === 409) {
                cargarLibrosDisponibles();   // alguien lo prestó recién: actualizar la lista
            }
            return;
        }

        const prestamo = await respuesta.json();
        mostrarMensaje("\"" + prestamo.libro.titulo + "\" prestado a " + prestamo.nombreLector
            + ". Debe devolverse hasta el " + formatearFecha(prestamo.fechaLimite) + ".", "exito");
        formularioPrestamo.reset();
        cargarLibrosDisponibles();
        cargarPrestamos();
    } catch (error) {
        mostrarMensaje("No se pudo conectar con el servidor.", "error");
    }
}

// ---------- Devolver (POST /{id}/devolucion) ----------
async function devolver(prestamo) {
    const confirmado = confirm("¿Registrar la devolución de \"" + prestamo.libro.titulo
        + "\" (" + prestamo.nombreLector + ")?");
    if (!confirmado) {
        return;
    }

    try {
        const respuesta = await fetch(URL_PRESTAMOS + "/" + prestamo.id + "/devolucion", { method: "POST" });

        if (sesionVencida(respuesta)) {
            return;
        }

        if (!respuesta.ok) {
            const error = await leerError(respuesta);
            mostrarMensaje("No se pudo registrar la devolución. " + error.mensaje, "error");
            cargarPrestamos();
            return;
        }

        mostrarMensaje("Devolución de \"" + prestamo.libro.titulo + "\" registrada.", "exito");
        cargarLibrosDisponibles();
        cargarPrestamos();
    } catch (error) {
        mostrarMensaje("No se pudo conectar con el servidor.", "error");
    }
}

// ---------- Conectar los eventos e iniciar ----------
formularioPrestamo.addEventListener("submit", prestar);
casillaDevueltos.addEventListener("change", mostrarPrestamos);
botonSalir.addEventListener("click", cerrarSesion);

async function iniciar() {
    if (await verificarSesion()) {
        cargarLibrosDisponibles();
        cargarPrestamos();
    }
}

iniciar();