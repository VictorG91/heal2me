# Heal2Me

Aplicación web para buscar médicos por especialidad y provincia, pedir cita online y consultar los informes.

![Heal2Me en el móvil](docs/portada.png)

| Carpeta | Contenido | Tecnologías |
|---|---|---|
| [`backend`](backend) | API REST | Java 21, Spring Boot 3.4, Spring Security con JWT, JPA/Hibernate, PostgreSQL, MapStruct, Swagger |
| [`frontend`](frontend) | Web | Angular 18, TypeScript, Angular Material, Bootstrap |

## Qué hace

- **Pacientes:** se registran, piden, cambian o cancelan citas, consultan sus informes y valoran a los doctores.
- **Doctores:** ven su agenda y sus pacientes, y escriben los informes.
- **Administración:** aprueba o rechaza a los doctores nuevos y bloquea cuentas.

## Decisiones técnicas

- **Dos pacientes no pueden reservar la misma hora.** Al crear o mover una cita se bloquea la fila del doctor en la base de datos y después se comprueba el hueco. Así, dos peticiones simultáneas se resuelven una detrás de otra ([AppointmentService](backend/src/main/java/com/heal2me/heal2me/services/AppointmentService.java)).
- **Cada uno ve solo sus datos.** Los permisos se comprueban en el servidor con el rol y el DNI del token. El administrador tampoco puede leer informes médicos ([AccessPolicy](backend/src/main/java/com/heal2me/heal2me/security/AccessPolicy.java)).
- **El login admite 5 fallos cada 15 minutos**, por cuenta y dirección IP, para que nadie pueda bloquear a otra persona. Los intentos se guardan en memoria, así que solo sirve con un único servidor ([LoginAttemptLimiter](backend/src/main/java/com/heal2me/heal2me/security/LoginAttemptLimiter.java)).
- **La API no devuelve las entidades de la base de datos**, sino objetos de respuesta propios. Si se olvida mapear un campo, el proyecto no compila.
- **Carga ligera:** cada página, el login y el registro se descargan al abrirlos.

## Arrancarlo en local

Necesitas JDK 21 o superior, Node 20 y PostgreSQL.

**Backend**

1. Crea una base de datos vacía llamada `heal2me`.
2. En la carpeta `backend`, copia `.env.example` como `.env` y rellena los valores.
3. Desde ahí, ejecuta `./mvnw spring-boot:run` (en Windows, `.\mvnw.cmd spring-boot:run`). Las tablas se crean solas.
4. Ejecuta una vez [`backend/db/catalogo.sql`](backend/db/catalogo.sql) para cargar especialidades y provincias.

La API queda en `http://localhost:8080/api` y la documentación en `http://localhost:8080/swagger-ui/index.html`.

**Frontend**

```
cd frontend
npm install
npm start
```

La web queda en `http://localhost:4200`.

## Tests

- **Backend:** `./mvnw test`. Usan una base de datos en memoria, así que no necesitan PostgreSQL. Cubren los permisos entre usuarios, el ciclo de una cita, las altas de doctores y el bloqueo del login.
- **Frontend:** `npm test`. Cubren el login, el registro y las fechas en formato español.

## Publicarlo

**Backend:** la carpeta `backend` incluye un `Dockerfile`. Configura estas variables en el servidor:

| Variable | Valor |
|---|---|
| `DB_URL` | `jdbc:postgresql://servidor/base?sslmode=require` |
| `DB_USERNAME`, `DB_PASSWORD` | Acceso a la base de datos |
| `JWT_SECRET` | Clave aleatoria de 64 caracteres o más |
| `ADMIN_DNI`, `ADMIN_PASSWORD` | Administrador inicial |
| `CORS_ALLOWED_ORIGINS` | Dirección del front, sin barra final |

**Frontend:** pon la dirección del back en [`environment.ts`](frontend/src/environments/environment.ts), ejecuta `npm run build` y publica `frontend/dist/heal2me/browser`. El servidor debe devolver `index.html` en las rutas que no existan como archivo.

## Origen y equipo

Nació como proyecto del ciclo de Desarrollo de Aplicaciones Web, hecho por Victor García, Bruno Escobedo y Daniel Villegas. Los repositorios originales, con el historial del equipo, son [heal2meBACK](https://github.com/brunoescobedo/heal2meBACK) y [heal2meFRONT](https://github.com/brunoescobedo/heal2meFRONT). Este repositorio parte de aquel trabajo e incluye mejoras posteriores.
