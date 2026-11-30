# 📚 Biblioteca — TP PNT1

Sistema web para gestionar el catálogo y los préstamos de una biblioteca.
Trabajo práctico grupal de **Programación en Nuevas Tecnologías 1** (ORT, 2do cuatrimestre 2026).

## 👥 Integrantes

- Eric Balbachan

## 🎯 Descripción

- **Sitio público:** cualquier persona puede buscar libros por título o autor y ver si están disponibles.
- **Administración:** el bibliotecario inicia sesión para dar de alta, modificar y eliminar libros, y registrar préstamos.

## 🧩 Tecnologías

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 25 |
| Backend | Spring Boot (Spring Web, Spring Data JPA, Validation) |
| Build | Maven (wrapper incluido) |
| Frontend | HTML, CSS y JavaScript (`fetch`) |
| Base de datos | MySQL 8.4 en Docker |
| Herramientas | IntelliJ IDEA, Postman, Git y GitHub |

## 🏗️ Arquitectura

```
Navegador (HTML + JS)
      │  HTTP + JSON
      ▼
Spring Boot: Controller → Service → Repository → Entity
      │  JDBC
      ▼
MySQL (Docker)
```

## ▶️ Cómo ejecutarlo

### Requisitos

- JDK 25
- Docker Desktop (abierto)
- IntelliJ IDEA (u otro IDE)

### Pasos

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/ericbalbachan/PNT1-ORT-biblioteca.git
   ```
2. Levantar la base de datos (desde la carpeta del proyecto):
   ```bash
   docker compose up -d
   ```
3. Ejecutar la aplicación desde IntelliJ (`BibliotecaApplication`) o con:
   ```bash
   .\mvnw.cmd spring-boot:run
   ```
4. Abrir en el navegador: http://localhost:8080

## 🚧 Estado del proyecto

- [x] Proyecto inicial (Spring Initializr)
- [x] Base de datos MySQL con Docker
- [ ] Entidad Libro y API REST
- [ ] Pantallas HTML con CRUD
- [ ] Validaciones
- [ ] Login de administrador
- [ ] Préstamos