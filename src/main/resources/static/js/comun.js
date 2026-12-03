// Funciones compartidas por login.html, admin.html y prestamos.html.
// Se carga ANTES que el script propio de cada página.
// No declara constantes globales para no chocar con las de cada página.

// ---------- Mensajes y errores ----------
function mostrarMensaje(texto, tipo) {
    const mensaje = document.getElementById("mensaje");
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

// Muestra cada error debajo de su campo (<span id="error-campo">)
function mostrarErroresDeCampos(errores) {
    for (const campo in errores) {
        const span = document.getElementById("error-" + campo);
        if (span) {
            span.textContent = errores[campo];
        }
    }
}

function limpiarErrores() {
    for (const span of document.querySelectorAll(".error-campo")) {
        span.textContent = "";
    }
}

// ---------- Tablas ----------
function agregarCelda(fila, texto) {
    const celda = document.createElement("td");
    celda.textContent = texto;
    fila.appendChild(celda);
}

function crearBoton(texto, descripcion, alHacerClic) {
    const boton = document.createElement("button");
    boton.type = "button";
    boton.textContent = texto;
    boton.title = descripcion;
    boton.setAttribute("aria-label", descripcion);
    boton.addEventListener("click", alHacerClic);
    return boton;
}

// ---------- Sesión (páginas del panel) ----------
async function verificarSesion() {
    try {
        const respuesta = await fetch("/api/auth/sesion");
        if (!respuesta.ok) {
            location.replace("login.html");
            return false;
        }
        const datos = await respuesta.json();
        document.getElementById("usuario-actual").textContent = "👤 " + datos.usuario;
        document.getElementById("contenido").hidden = false;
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