const formularioLogin = document.getElementById("formulario-login");
const campoUsuario = document.getElementById("usuario");
const campoPassword = document.getElementById("password");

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
    mostrarMensaje("", "");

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

        const error = await leerError(respuesta);
        mostrarMensaje(error.mensaje, "error");
        mostrarErroresDeCampos(error.errores);

        campoPassword.value = "";
        campoPassword.focus();
    } catch {
        mostrarMensaje("No se pudo conectar con el servidor.", "error");
    }
}

formularioLogin.addEventListener("submit", iniciarSesion);
verificarSesionExistente();