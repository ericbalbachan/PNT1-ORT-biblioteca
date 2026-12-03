# 📚 Biblioteca — TP PNT1

Sistema web para gestionar el catálogo y los préstamos de una biblioteca.
Trabajo práctico grupal de **Programación en Nuevas Tecnologías 1** (ORT, 2do cuatrimestre 2026).

## 👥 Integrantes

- Eric Balbachan

## 🎯 Funcionalidades

**Sitio público (sin iniciar sesión)**
- Catálogo de libros con su estado (Disponible / Prestado).
- Búsqueda por título o autor, sin distinguir mayúsculas ni acentos.

**Panel de administración (requiere iniciar sesión)**
- Alta, modificación y baja de libros, con validaciones en el frontend y en el backend.
- Registro de préstamos y devoluciones, con préstamos vencidos resaltados.
- Historial de préstamos.

## 📏 Reglas de negocio

| # | Regla |
|---|---|
| R1 | No se puede prestar un libro que ya está prestado |
| R2 | Al prestar, el libro pasa a "Prestado"; al devolver, vuelve a "Disponible" |
| R3 | La fecha límite de devolución es la fecha del préstamo + 14 días (la calcula el sistema) |
| R4 | Un préstamo no se puede devolver dos veces |
| R5 | No se puede eliminar un libro que tiene préstamos registrados |
| R6 | La disponibilidad de un libro solo la modifican los préstamos |
| R7 | Las operaciones de administración y la consulta de préstamos requieren sesión iniciada |

## 🧩 Tecnologías

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 25 |
| Backend | Spring Boot 4 (Spring Web, Spring Data JPA, Validation, Spring Security Crypto) |
| Build | Maven (wrapper incluido) |
| Frontend | HTML, CSS y JavaScript (`fetch`) |
| Base de datos | MySQL 8.4 en Docker |
| Herramientas | IntelliJ IDEA, Postman, Git y GitHub |

## 🏗️ Arquitectura

```
Navegador (HTML + CSS + JS)
      │  HTTP + JSON  (cookie de sesión JSESSIONID)
      ▼
Spring Boot
  Interceptor de autenticación
  Controller → Service → Repository → Entity
      │  JDBC
      ▼
MySQL (Docker)
```

| Paquete | Contenido |
|---|---|
| `model` | Entidades JPA: `Libro`, `Prestamo`, `Usuario` |
| `repository` | Acceso a datos (Spring Data JPA) |
| `service` | Reglas de negocio y transacciones |
| `controller` | API REST y manejo global de errores |
| `dto` | Datos de entrada y de error de la API |
| `config` | Seguridad, interceptor y datos iniciales |

## 🔌 API REST

| Método | Ruta | Descripción | Sesión |
|---|---|---|---|
| GET | `/api/libros` | Listar libros | No |
| GET | `/api/libros/{id}` | Ver un libro | No |
| POST | `/api/libros` | Crear un libro | Sí |
| PUT | `/api/libros/{id}` | Modificar un libro | Sí |
| DELETE | `/api/libros/{id}` | Eliminar un libro | Sí |
| GET | `/api/prestamos` | Listar préstamos | Sí |
| POST | `/api/prestamos` | Registrar un préstamo | Sí |
| POST | `/api/prestamos/{id}/devolucion` | Registrar una devolución | Sí |
| POST | `/api/auth/login` | Iniciar sesión | — |
| POST | `/api/auth/logout` | Cerrar sesión | — |
| GET | `/api/auth/sesion` | Consultar la sesión actual | — |

Los errores se devuelven con el formato `{ "mensaje": "...", "errores": { "campo": "..." } }`
y los códigos `400` (datos inválidos), `401` (sin sesión o credenciales incorrectas),
`404` (no encontrado) y `409` (conflicto con una regla de negocio).

## ▶️ Cómo ejecutarlo

### Requisitos

- JDK 25
- Docker Desktop (abierto)
- IntelliJ IDEA (opcional)

### Pasos

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/ericbalbachan/PNT1-ORT-biblioteca.git
   cd PNT1-ORT-biblioteca
   ```
2. Levantar la base de datos:
   ```bash
   docker compose up -d
   ```
3. Ejecutar la aplicación desde IntelliJ (`BibliotecaApplication`) o con:
   ```bash
   .\mvnw.cmd spring-boot:run
   ```
4. Abrir http://localhost:8080

La primera vez se crean automáticamente el usuario administrador y un conjunto de libros de ejemplo.

### Usuario de prueba

| Usuario | Contraseña |
|---|---|
| `admin` | `admin1234` |

> Credenciales solo para desarrollo local; se configuran en `application.yaml`.
> En la base de datos la contraseña se guarda cifrada con BCrypt.

## 🔒 Seguridad

- Contraseñas guardadas con hash BCrypt.
- Sesión HTTP en el servidor (cookie `HttpOnly`) y nueva sesión en cada login.
- Interceptor que protege las rutas de administración en el backend.
- Mensaje de error genérico en el login (no revela si el usuario existe).
- Validación de datos en el backend y en el frontend; uso de `textContent` para evitar XSS.

## 🚀 Mejoras futuras

- Gestión de socios como entidad propia (DNI, contacto, historial).
- Búsqueda y paginación en el backend para catálogos grandes.
- Spring Security completo y HTTPS.
- Control de concurrencia en préstamos simultáneos (bloqueo optimista).
- Tests automatizados de servicios y endpoints.

## ✅ Estado del proyecto

- [x] Proyecto inicial (Spring Initializr)
- [x] Base de datos MySQL con Docker
- [x] Entidad Libro y API REST
- [x] Pantallas HTML con CRUD
- [x] Validaciones
- [x] Login de administrador
- [x] Préstamos
- [x] Búsqueda en el catálogo y datos de ejemplo