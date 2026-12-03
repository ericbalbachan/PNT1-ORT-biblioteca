const formularioLogin = document.getElementById("formulario-login");
const campoUsuario = document.getElementById("usuario");
const campoPassword = document.getElementById("password");
const mensaje = document.getElementById("mensaje");

// Si ya hay una sesión iniciada, no tiene sentido mostrar el login
async function verificarSesionExistente() {
    try {
        const respuesta = await fetch("/api/auth/sesion");
        if (respuesta.ok) {
            location.replace("admin.html");
        }
    } catch {
        // Si el servidor no responde, simplemente se queda en el login
    }
}

async function iniciarSesion(evento) {
    evento.preventDefault();
    limpiarErrores();
    mensaje.textContent = "";

    const datos = {
        usuario: campoUsuario.value.trim(),
        password: campoPassword.value
    };

    try {
        const respuesta = await fetch("/api/auth/login", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(datos)
        });

        if (respuesta.ok) {
            location.replace("admin.html");
            return;
        }

        const error = await respuesta.json().catch(() => ({}));
        mensaje.textContent = error.mensaje ?? "No se pudo iniciar sesión.";
        mensaje.className = "error";
        mostrarErroresDeCampos(error.errores ?? {});

        campoPassword.value = "";
        campoPassword.focus();
    } catch {
        mensaje.textContent = "No se pudo conectar con el servidor.";
        mensaje.className = "error";
    }
}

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

formularioLogin.addEventListener("submit", iniciarSesion);
verificarSesionExistente();