# Blossom Cafetería — Proyecto Final

Saludos a todos, les doy una cálida bienvenida a mi sitio web de la cafetería Blossom (de Bahía Blanca),
hecho con Jakarta EE 10 (Servlets/JSP) sobre Apache Tomcat 10.1 y PostgreSQL, 100% orquestado con Docker. Lo bueno de todo esto
es que **no va a ser necesario instalar java, gradle, tomcat ni PostgreSQL en tu pc**: gracias a Docker,
solo se necesitara la instalacion de docker, que es el que se va a encargar de compilar, levantar el servidor
de aplicaciones, crear la base de datos y cargarle los datos iniciales.

## ¿Cómo arranco la App?

El único requisito es: tener **Docker** y **Docker Compose** instalados.
## Una vez instalado (lo del paso anterior)

Ejecutaremos el siguendo comando de codigo:

```bash
docker compose up --build
```

ATENCIÓN!: La primera vez va a tardar varios minutos debido a la descarga de las imágenes base
y compilacion el WAR con Gradle. Cuando termine vas a ver los tres servicios arriba: `blossom-db`,
`blossom-app` y `blossom-pgadmin`.

Una vez levantado, simplemente abrí:

Sitio web --> http://localhost:8080/

administrador de la base de datos --> http://localhost:5050/                    

¡ACLARACIÓN!, Postgres va a crear las tablas y cargar el menú/eventos de ejemplo automáticamente la primera
vez que se crea el volumen (`db/init.sql`).

Para dar de baja a todo el proyecto, colocamos este otro comando de código:

```bash
docker compose down
```

Para dar de baja a todo el proyecto y ademas borrar tambien los datos de la base, colocamos este otro comando de código

```bash
docker compose down -v
```

### Acceso al administrador de base de datos

- Email: `admin@blossomcafeteria.com`
- Contraseña: `admin`

## Arquitectura

| Capa | Tecnología |
|---|---|
| Framework web | Jakarta EE 10 |
| Patrón arquitectónico | MVC clásico (Servlets como controladores + JSP como vistas) |
| API REST | Servlets en `/api/*` (reservas, eventos, mi-reserva, newsletter, pasaporte, recomendar) con JSON propio |
| Inyección de dependencias | CDI |
| Vistas | JSP + JSTL |
| Base de datos | PostgreSQL |
| Acceso a datos | JDBC puro + patrón DAO |
| Frontend | HTML + CSS + JavaScript vanilla |
| Build | Gradle (plugin `war`) |
| Empaquetado | WAR (`ROOT.war`, publicado en la raíz del servidor) |
| Servidor de aplicaciones | Apache Tomcat 10.1 (Servlet 6.0 / JSP 3.1) + pool HikariCP |
| Contenedores | Docker + Docker Compose |
| Administración de BD | pgAdmin |
| Seguridad | Token CSRF por sesión, validado en los POST de `/api/*` |

### Estructura de páginas (6 secciones, según el boceto)

- **Home** (`/`) -> hero, propuesta de valor, adelanto del menú, horarios/ubicación con
  mapa embebido, y navegación por anclas locales.
- **Nosotros** (`/nosotros`) -> historia, valores y equipo.
- **Menú** (`/menu`) -> carta digital por categorías, es decir, cafés, desayunos, meriendas,
  postres, etc, leída dinámicamente desde PostgreSQL.
- **Galería** (`/galeria`) -> fotos del local y los productos, se abren en una pestaña
  nueva al hacer clic.
- **Eventos** (`/eventos`) -> novedades y degustaciones, leídas dinámicamente desde
  PostgreSQL.
- **Contacto** (`/contacto`) -> formulario de consultas/reservas (JAX-RS + validación
  cliente/servidor + protección CSRF) y mapa.

Además, el newsletter y los enlaces a redes sociales están disponibles en el
footer de todas las páginas, y hay un popup de promoción que aparece una vez por
sesión.

### Variables de entorno de la app (`app` en docker-compose.yml)

| Variable | Descripción | Default |
|---|---|---|
| `DB_HOST` | Host de PostgreSQL | `db` |
| `DB_PORT` | Puerto de PostgreSQL | `5432` |
| `DB_NAME` | Nombre de la base | `blossom` |
| `DB_USER` | Usuario | `blossom` |
| `DB_PASSWORD` | Contraseña | `blossom` |

## Agenda de reservas y eventos

- **Reservas de mesa** (`/contacto`): calendario con días disponibles / pocos lugares / completos / cerrados y franjas de 1 hora.
  Cada franja tiene una capacidad de comensales y el alta se hace en una transacción con lock por día (no hay sobreventa).
  Las reglas (horario, capacidad, anticipación, máximo de personas) están en `util/AgendaConfig.java`.
- **Eventos** (`/eventos`): grilla mensual/semanal con cupos, inscripción, lista de espera con promoción automática al liberarse lugar.
- **Mi reserva**: consulta y cancelación con código (`BLS-…` / `EVT-…`) + email.
- **Panel admin**: cupos y hora en eventos, inscriptos por evento y días cerrados (`/admin/cierres`).

## Pasaporte Blossom, check-in con QR y recomendador

- **Pase con QR**: al reservar una mesa o anotarse a un evento (y en "Mi reserva") se muestra un QR. Contiene la URL
  `/admin/checkin?codigo=BLS-XXXXXX`, así que el personal puede escanearlo con la cámara del celular.
- **Check-in** (`/admin/checkin`, panel admin): muestra a quién corresponde el código y, con un botón, registra la asistencia
  (solo el mismo día, una vez por reserva). También lista lo que se espera hoy, con un botón "Llegó" por persona, y
  tiene un botón de cámara para escanear directamente desde la página en los navegadores que soportan `BarcodeDetector`.
  Registrar la asistencia **suma un sello**.
- **Pasaporte Blossom** (`/pasaporte`): se abre con el código de una reserva + el email. Muestra los sellos, el nivel
  (Semilla, Brote, Flor, Jardín), 6 insignias y el historial de visitas. Cada 5 sellos hay un postre gratis, que el
  personal entrega desde el check-in (queda registrado en `pasaporte_canjes`, con lock por email para no entregarlo dos veces).
  Los sellos, niveles e insignias se calculan al momento a partir de las asistencias: no hay nada que mantener sincronizado.
  Las reglas están en `service/PasaporteService.java`.
- **¿Qué me pido?** (`/recomendador`): quiz de 5 preguntas (momento, dulce/salado, energía, hambre, compañía) que arma un combo
  con las etiquetas del menú (`tipo`, `momento`, `perfil`, `intensidad`, `porte`, `compartir` en `menu_items`).
  El puntaje está en `service/RecomendadorService.java`. Los productos nuevos que se carguen desde el panel entran como
  "comida / todo el día / neutro"; para afinarlos se pueden editar esas columnas en la base.

## Estructura del proyecto

```
Blossom-cafeteria/
├── Dockerfile
├── docker-compose.yml
├── build.gradle
├── db/
│   └── init.sql
└── src/main/
    ├── java/com/blossom/
    │   ├── controller/
    │   ├── dao/
    │   ├── datasource/
    │   ├── dto/
    │   ├── model/
    │   ├── rest/
    │   └── security/
    └── webapp/
        ├── WEB-INF/views/
        ├── css/style.css
        ├── js/main.js
        └── img/
```
