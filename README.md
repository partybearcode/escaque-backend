# Escaque Backend

Escaque es una plataforma para entrenar ajedrez resolviendo puzzles. Este repositorio contiene su servidor, una API REST hecha con Spring Boot que guarda los datos en MariaDB a través de Hibernate y que usan tanto la web (React) como la app Android.

Forma parte del proyecto interdisciplinar de 2º de DAM de Raúl Arroyo Santana. Aquí está la parte de Acceso a Datos (AED) y la de Programación de Servicios y Procesos (PGV).

- Gestor de tareas en el [tablero Escaque AED](https://github.com/users/partybearcode/projects/3)
- [Manual de instalación](docs/Manual_de_instalacion.pdf)
- [Manual de usuario](docs/Manual_de_usuario.pdf)

## Pila tecnológica

Escaque tiene tres partes que hablan entre sí por HTTP con JSON. Este repositorio es el servidor. La web y la app Android están en sus propios repositorios y usan esta API.

**Backend (este repositorio)**

| Parte | Tecnología | Para qué se usa |
|---|---|---|
| Lenguaje | Java 21 | Todo el servidor |
| Framework | Spring Boot 3.5.16 | Arranque, inyección de dependencias y configuración |
| API REST | Spring Web con Tomcat 10.1 embebido | Controladores que reciben y devuelven JSON |
| Validación | Jakarta Bean Validation (Hibernate Validator) | `@Valid`, `@NotBlank`, `@Min`, `@Max` y `@Pattern` en los DTO |
| Seguridad | Spring Security y JWT con jjwt 0.12.6 | Inicio de sesión sin estado, roles JUGADOR y ADMIN, CORS |
| Contraseñas | BCrypt | Se guardan cifradas, nunca en claro |
| Acceso a datos | Spring Data JPA | Repositorios con métodos derivados y `@Query` |
| ORM | Hibernate 6.6 | Mapeo de las clases de `entity` a las tablas |
| Base de datos | MariaDB 10.11 o posterior (probado también en 12.3) | Las 9 tablas del modelo |
| Conector | MariaDB Connector/J 3.5 y HikariCP | Conexión JDBC y pool de conexiones |
| Migraciones | Flyway (V1 a V4) | Crea y versiona el esquema, Hibernate solo lo valida |
| Pruebas | JUnit 5, MockMvc, AssertJ y Spring Security Test | Pruebas contra una base MariaDB real |
| Construcción | Maven con el wrapper `mvnw` | Compilar, probar y arrancar |
| Contenedores | Docker Compose (opcional) | Levantar MariaDB sin instalarla |
| Datos iniciales | Python con python-chess (`herramientas/`) | Convertir el PGN de puzzles en `tactica.csv` |

**Frontend web ([escaque-web](https://github.com/partybearcode/escaque-web))**

| Parte | Tecnología | Para qué se usa |
|---|---|---|
| Lenguaje | TypeScript 6 | Todo el código de la web |
| Librería de interfaz | React 18 | Componentes y estado |
| Rutas | React Router 7 | Navegación entre pantallas y rutas solo para el administrador |
| Construcción | Vite 8 | Servidor de desarrollo y build de producción |
| Ajedrez | chess.js y react-chessboard | Reglas, jugadas y tablero interactivo |
| Motores | Stockfish 19 (WASM) y Maia 3 con onnxruntime-web | Pistas, análisis y bots por nivel, todo en el navegador |
| Estilos | CSS Modules y fuentes Figtree, Bricolage Grotesque y JetBrains Mono | Diseño adaptable a móvil y escritorio, modo claro y oscuro |
| PWA | Manifest y service worker propios | Instalar la web y abrirla sin conexión |
| Comunicación | `fetch` con un servicio por entidad | Llamadas a esta API con el token JWT |
| Calidad | ESLint, Vitest y Testing Library | Revisión del código y 112 pruebas |
| Diseño | Figma | Bocetos, prototipo y guía de estilos |

**App Android ([escaque-android](https://github.com/partybearcode/escaque-android))**

Kotlin 2.2 con vistas XML y Jetpack Compose, arquitectura MVVM, Retrofit 3 y OkHttp para llamar a esta API, y Stockfish en el propio móvil.

**Herramientas comunes.** Git con GitHub y un tablero de tareas por módulo, IntelliJ IDEA para el backend y la web, Android Studio para la app, draw.io para los diagramas, HeidiSQL o el cliente `mariadb` para la base de datos y Postman para probar la API.

## Requisitos

**Requisitos de los módulos y dónde se cumplen**

| Módulo | Requisito | Dónde está |
|---|---|---|
| AED | Base de datos relacional con su SGBD | MariaDB, esquema en `src/main/resources/db/migration` |
| AED | Modelos E/R, UML y relacional | Apartado 3 y carpeta `docs/modelo` |
| AED | Pruebas iniciales del SGBD | `bd/pruebas-sgbd.sql`, apartado 8 |
| AED | Acceso a datos con un ORM | Hibernate con Spring Data JPA, apartado 4 |
| AED | CRUD completo de al menos tres entidades desde el frontend | Usuario, Coleccion, Puzzle y Logro, apartado 4 |
| AED | Manual de instalación y manual de usuario | Apartados 5 y 6 y carpeta `docs` |
| AED | Control de versiones y gestor de tareas | Ramas por issue y tablero Escaque AED, apartado 9 |
| PGV | Endpoints CRUD con validación sobre una relación N:M | `coleccion_puzzle` y `puzzle_tema`, apartado 7 |
| PGV | Respuestas de error claras y códigos HTTP correctos | Manejador global `ManejadorErrores`, apartado 7 |

**Requisitos funcionales**

| Id | Requisito |
|---|---|
| RF-01 | Registrarse, iniciar sesión y cerrar sesión con un token JWT |
| RF-02 | Consultar, editar y borrar la propia cuenta y cambiar la contraseña |
| RF-03 | Buscar colecciones públicas por texto, tema, dificultad y número de puzzles |
| RF-04 | Resolver puzzles y guardar cada intento con su tiempo y resultado |
| RF-05 | Calcular el rating Elo, la experiencia y la racha de días del jugador |
| RF-06 | Desbloquear logros al llegar a su umbral |
| RF-07 | Crear colecciones propias, públicas o privadas, y añadir, quitar y ordenar sus puzzles |
| RF-08 | Importar un PGN como colección oficial (administrador) |
| RF-09 | Editar y borrar puzzles y gestionar sus temas (administrador) |
| RF-10 | Crear, editar y borrar logros (administrador) |

**Requisitos no funcionales**

| Id | Requisito |
|---|---|
| RNF-01 | Las contraseñas se guardan cifradas con BCrypt y las rutas de administración exigen el rol ADMIN |
| RNF-02 | Los datos se validan dos veces, en la API con Bean Validation y en la base de datos con CHECK, UNIQUE y claves ajenas |
| RNF-03 | Los listados van paginados para no cargar miles de filas de golpe |
| RNF-04 | El esquema está versionado con Flyway y se crea igual en cualquier equipo |
| RNF-05 | Dos cambios a la vez sobre la misma colección se atienden uno detrás de otro, sin errores |
| RNF-06 | La configuración (base de datos, secreto JWT y administrador) se cambia con variables de entorno |
| RNF-07 | La API funciona en MariaDB 10.11 y posteriores y responde a la web y a la app desde la red local |

**Requisitos para ejecutarlo.** Java 21, MariaDB 10.11 o posterior (o Docker) y Git. Para la web hace falta además Node.js 22.12 o posterior, y para la app Android Studio.

## Puesta en marcha rápida

Con Java 21 y MariaDB instalados, se lanzan estos comandos desde la carpeta del proyecto.

```bash
mariadb -u root -p < bd/crear-bd.sql
./mvnw spring-boot:run
```

La API queda en `http://localhost:8080/api`. Al arrancar la primera vez Flyway crea las tablas y se cargan 1.440 puzzles en 102 colecciones. El usuario administrador es `admin@escaque.local` con contraseña `admin1234`.

Si no se quiere instalar MariaDB, `docker compose up -d` levanta una base de datos ya preparada. Los pasos completos, con capturas, están en el [manual de instalación](docs/Manual_de_instalacion.pdf).

## Estructura del proyecto

```
escaque-backend
  bd                        scripts para crear la base de datos y probarla
  herramientas              script que convierte el PGN de puzzles en CSV
  docs                      manuales y modelos de datos (draw.io, PDF y PNG)
  src/main/java/com/escaque/backend
    controller              recibe las peticiones HTTP y devuelve JSON
    service                 lógica de negocio y transacciones
    repository              acceso a datos con Spring Data JPA
    entity                  clases mapeadas a tablas con Hibernate
    dto                     objetos que entran y salen de la API
    security                JWT y configuración de Spring Security
    exception               errores propios y manejador global
    config                  carga inicial de datos
  src/main/resources
    db/migration            SQL de Flyway (V1 a V4)
    datos/tactica.csv       puzzles iniciales
  src/test                  pruebas automáticas
```

## Contenido

1. [Descripción del sistema](#1-descripción-del-sistema)
2. [Casos de uso](#2-casos-de-uso)
3. [Modelo de datos](#3-modelo-de-datos)
4. [ORM](#4-orm)
5. [Manual de instalación](#5-manual-de-instalación)
6. [Manual de usuario](#6-manual-de-usuario)
7. [PGV, endpoints sobre relaciones N:M](#7-pgv-endpoints-sobre-relaciones-nm)
8. [Pruebas](#8-pruebas)
9. [Control de versiones](#9-control-de-versiones)

## 1. Descripción del sistema

Escaque guarda puzzles de ajedrez agrupados en colecciones. Cada puzzle es una posición (en notación FEN) y la secuencia de jugadas que la resuelve. Los jugadores eligen una colección, resuelven sus puzzles y van subiendo de nivel.

Estas son sus funcionalidades.

- **Cuentas.** Registro, inicio de sesión con token JWT, edición del perfil, cambio de contraseña y borrado de la cuenta.
- **Explorar.** Listado de colecciones públicas con búsqueda por texto, filtros por dificultad y número de puzzles, y ordenación.
- **Jugar.** Cada intento queda guardado y actualiza el rating del jugador con el sistema Elo, le da experiencia, mantiene su racha de días y puede desbloquear logros.
- **Colecciones propias.** Cada jugador crea colecciones públicas o privadas y añade, ordena, anota y quita puzzles.
- **Administración.** El administrador importa colecciones oficiales desde ficheros PGN, asigna temas a los puzzles y puede cambiar el rating y la fuente de un puzzle o eliminarlo.

## 2. Casos de uso

![Diagrama de casos de uso](docs/img/casos-de-uso.png)

Hay tres actores. El **visitante** no ha iniciado sesión. El **jugador** puede hacer todo lo del visitante y además jugar y gestionar sus colecciones. El **administrador** puede hacer todo lo del jugador y además gestionar el contenido oficial.

| Caso de uso | Actor | Descripción |
|---|---|---|
| CU-01 Registrarse | Visitante | Crea una cuenta con nombre de usuario, correo, contraseña y nivel preferido. El nombre y el correo no pueden estar ya usados. |
| CU-02 Iniciar sesión | Visitante | Entra con correo y contraseña y recibe un token JWT que usa en el resto de peticiones. |
| CU-03 Explorar colecciones y puzzles | Visitante | Busca colecciones públicas, las filtra y ve sus puzzles. |
| CU-04 Resolver puzzle | Jugador | Resuelve un puzzle. Incluye registrar el intento, que actualiza rating, experiencia y racha y puede desbloquear un logro. |
| CU-05 Gestionar mis colecciones | Jugador | Crea, edita y borra sus colecciones y decide si son públicas o privadas. |
| CU-06 Gestionar los puzzles de una colección | Jugador | Añade, ordena, anota y quita puzzles de una colección suya. |
| CU-07 Ver perfil y estadísticas | Jugador | Consulta su rating, experiencia, racha, logros y puzzles resueltos, y edita sus datos. |
| CU-08 Consultar la ayuda | Visitante | Lee cómo se juega y cómo se calculan los puntos. |
| CU-09 Importar PGN como colección oficial | Administrador | Sube un PGN ya convertido en puzzles y se publica como colección oficial. |
| CU-10 Asignar temas a un puzzle | Administrador | Añade, sustituye o quita los temas de un puzzle. Desde la misma pantalla puede cambiar su rating y su fuente o eliminarlo. |

## 3. Modelo de datos

En este apartado se documenta el modelo de datos en tres pasos, en este orden.

1. **Modelo entidad relación (E/R).** Diagrama, entidades con sus atributos y restricciones, y relaciones con su cardinalidad, atributos, reglas de negocio y restricciones.
2. **Modelo UML.** Diagrama y cómo quedan las clases, sus atributos con tipo, sus claves y sus asociaciones.
3. **Modelo relacional.** Diagrama, esquema de cada tabla con sus campos, claves y restricciones, y el SQL con el que se crean.

Los diagramas están hechos con draw.io. El fichero editable, con una pestaña por diagrama, es [docs/modelo/escaque_modelo_datos.drawio](docs/modelo/escaque_modelo_datos.drawio). Los cuatro diagramas están también en [PDF](docs/modelo/escaque_modelo_datos.pdf) y como imagen en `docs/img`.

### 3.1 Modelo entidad relación

![Diagrama entidad relación](docs/img/entidad-relacion.png)

El modelo tiene **6 entidades** (Usuario, Coleccion, Puzzle, Tema, Intento y Logro) y **6 relaciones**, todas de grado 2. Tres son 1:N (Crea, Realiza y Sobre) y tres son N:M (Contiene, Clasifica y Consigue).

#### Entidades

**Usuario.** Persona registrada en la aplicación.

| Atributo | Descripción | Restricciones |
|---|---|---|
| id | Identificador | Clave primaria |
| nombre_usuario | Nombre que se muestra | Obligatorio, único, hasta 30 caracteres |
| email | Correo con el que inicia sesión | Obligatorio, único, hasta 120 caracteres |
| hash_contrasena | Contraseña cifrada con BCrypt | Obligatorio |
| rol | Tipo de usuario | JUGADOR o ADMIN, por defecto JUGADOR |
| rating | Nivel del jugador según el sistema Elo | Entre 100 y 3500, por defecto 1200 |
| xp | Experiencia acumulada | No negativa, por defecto 0 |
| racha_actual | Días seguidos jugando | No negativa |
| racha_maxima | Mejor racha conseguida | No puede ser menor que racha_actual |
| ultimo_dia_jugado | Último día en que jugó, para calcular la racha | Opcional |
| avatar_url | Imagen de perfil | Opcional |
| nivel_preferido | Dificultad que elige al registrarse | FACIL, MEDIA o DIFICIL, por defecto FACIL |
| creado_en | Fecha de alta | Obligatorio, la pone el sistema |

**Coleccion.** Conjunto de puzzles. Puede ser oficial (sin autor) o de un jugador.

| Atributo | Descripción | Restricciones |
|---|---|---|
| id | Identificador | Clave primaria |
| nombre | Título de la colección | Obligatorio, hasta 80 caracteres |
| descripcion | Texto que la explica | Opcional, hasta 500 caracteres |
| imagen_url | Portada | Opcional |
| publica | Si la ven todos o solo su autor | Obligatorio, por defecto falso |
| importada | Si viene de un PGN importado | Obligatorio, por defecto falso |
| creada_en | Fecha de creación | Obligatorio |
| actualizada_en | Fecha del último cambio | Obligatorio |

**Puzzle.** Posición de ajedrez con su solución.

| Atributo | Descripción | Restricciones |
|---|---|---|
| id | Identificador | Clave primaria |
| fen | Posición inicial en notación FEN | Obligatorio, hasta 100 caracteres |
| solucion | Jugadas de la solución en notación UCI | Obligatorio, hasta 400 caracteres |
| rating | Dificultad del puzzle | Entre 100 y 3500, por defecto 1200 |
| fuente | Origen del puzzle | Opcional |
| creado_en | Fecha de alta | Obligatorio |

La pareja fen y solucion no se puede repetir y así un mismo puzzle no se guarda dos veces.

**Tema.** Tipo de táctica (mate en 2, sacrificio, final...). La base de datos trae 8.

| Atributo | Descripción | Restricciones |
|---|---|---|
| id | Identificador | Clave primaria |
| codigo | Código interno | Obligatorio, único, hasta 30 caracteres |
| nombre | Nombre que se muestra | Obligatorio, hasta 50 caracteres |
| descripcion | Explicación | Opcional |
| icono_url | Icono | Opcional |

**Intento.** Cada vez que un jugador intenta resolver un puzzle.

| Atributo | Descripción | Restricciones |
|---|---|---|
| id | Identificador | Clave primaria |
| resuelto | Si lo resolvió o no | Obligatorio |
| fallos | Jugadas equivocadas | No negativo, por defecto 0 |
| pistas | Pistas pedidas | No negativo, por defecto 0 |
| segundos | Tiempo empleado | Obligatorio, no negativo |
| rating_antes | Rating del jugador antes del intento | Obligatorio |
| rating_despues | Rating del jugador después del intento | Obligatorio |
| xp_ganada | Experiencia conseguida | No negativa, por defecto 0 |
| realizado_en | Fecha y hora del intento | Obligatorio |

**Logro.** Objetivo que el jugador desbloquea. La base de datos trae 6.

| Atributo | Descripción | Restricciones |
|---|---|---|
| id | Identificador | Clave primaria |
| codigo | Código interno | Obligatorio, único |
| nombre | Nombre que se muestra | Obligatorio |
| descripcion | Qué hay que hacer | Obligatorio |
| icono_url | Icono | Opcional |
| tipo | Qué se mide | RESUELTOS, RACHA o RATING |
| umbral | Valor que hay que alcanzar | Mayor que 0 |
| xp_recompensa | Experiencia que da | No negativa |

#### Relaciones

**Crea (Usuario y Coleccion, 1:N).** Un usuario crea de 0 a N colecciones y cada colección tiene 0 o 1 autor.
- Una colección sin autor es oficial y tiene que ser pública.
- Solo el autor puede cambiar o borrar su colección. Las oficiales solo las gestiona el administrador.
- Si se borra el usuario se borran sus colecciones.

**Contiene (Coleccion y Puzzle, N:M).** Una colección tiene de 0 a N puzzles y un puzzle puede estar en varias colecciones.
- Tiene los atributos orden (posición dentro de la colección), nota (comentario del autor) y anadido_en (fecha).
- Un puzzle no se repite dentro de la misma colección.
- orden empieza en 1 y nota tiene como mucho 200 caracteres.
- Quitar un puzzle de una colección no borra el puzzle.

**Clasifica (Puzzle y Tema, N:M).** Un puzzle puede tener varios temas y un tema agrupa muchos puzzles.
- No tiene atributos.
- Solo el administrador asigna y quita temas.

**Consigue (Usuario y Logro, N:M).** Un usuario consigue de 0 a N logros y un logro lo consiguen muchos usuarios.
- Tiene el atributo conseguido_en (fecha).
- Cada usuario consigue cada logro una sola vez, cuando llega a su umbral.

**Realiza (Usuario e Intento, 1:N).** Un usuario hace de 0 a N intentos y cada intento es de un solo usuario.
- El intento no puede existir sin usuario. Si se borra el usuario se borran sus intentos.

**Sobre (Puzzle e Intento, 1:N).** Un puzzle se intenta de 0 a N veces y cada intento es de un solo puzzle.
- El intento no puede existir sin puzzle.
- Un puzzle que ya tiene intentos no se borra al borrar una colección importada.

### 3.2 Modelo UML

![Diagrama UML](docs/img/uml.png)

Cada entidad pasa a ser una clase con sus atributos y su clave primaria (PK). Las relaciones se representan así.

- Las relaciones **1:N** se convierten en una clave ajena (FK) en la clase del lado N, que son `Coleccion.autor_id`, `Intento.usuario_id` e `Intento.puzzle_id`.
- Las relaciones **N:M** se convierten en una clase intermedia con dos claves ajenas que forman juntas su clave primaria, que son `coleccion_puzzle`, `puzzle_tema` y `usuario_logro`. Si la relación tenía atributos, pasan a esa clase.

Estas son las clases del diagrama con el tipo de cada atributo.

| Clase | PK | FK | Atributos |
|---|---|---|---|
| Usuario | id: Long |  | nombreUsuario: String, email: String, hashContrasena: String, rol: Rol, rating: int, xp: int, rachaActual: int, rachaMaxima: int, ultimoDiaJugado: LocalDate, avatarUrl: String, nivelPreferido: NivelPreferido, creadoEn: LocalDateTime |
| Coleccion | id: Long | autor_id (Usuario) | nombre: String, descripcion: String, imagenUrl: String, publica: boolean, importada: boolean, creadaEn: LocalDateTime, actualizadaEn: LocalDateTime |
| Puzzle | id: Long |  | fen: String, solucion: String, rating: int, fuente: String, creadoEn: LocalDateTime |
| Tema | id: Long |  | codigo: String, nombre: String, descripcion: String, iconoUrl: String |
| Intento | id: Long | usuario_id (Usuario), puzzle_id (Puzzle) | resuelto: boolean, fallos: int, pistas: int, segundos: int, ratingAntes: int, ratingDespues: int, xpGanada: int, realizadoEn: LocalDateTime |
| Logro | id: Long |  | codigo: String, nombre: String, descripcion: String, iconoUrl: String, tipo: TipoLogro, umbral: int, xpRecompensa: int |
| ColeccionPuzzle | coleccion_id + puzzle_id | coleccion_id (Coleccion), puzzle_id (Puzzle) | orden: int, nota: String, anadidoEn: LocalDateTime |
| PuzzleTema | puzzle_id + tema_id | puzzle_id (Puzzle), tema_id (Tema) |  |
| UsuarioLogro | usuario_id + logro_id | usuario_id (Usuario), logro_id (Logro) | conseguidoEn: LocalDateTime |

`Rol`, `NivelPreferido` y `TipoLogro` son enumerados con los valores indicados en el modelo E/R.

Estas son las asociaciones y sus multiplicidades.

| Asociación | Multiplicidad | Clase intermedia |
|---|---|---|
| Usuario crea Coleccion | Usuario 0..1, Coleccion 0..* | |
| Usuario realiza Intento | Usuario 1, Intento 0..* | |
| Puzzle tiene Intento | Puzzle 1, Intento 0..* | |
| Coleccion contiene Puzzle | 0..* a 0..* | ColeccionPuzzle |
| Puzzle clasificado en Tema | 0..* a 0..* | PuzzleTema |
| Usuario consigue Logro | 0..* a 0..* | UsuarioLogro |

### 3.3 Modelo relacional

![Modelo relacional](docs/img/relacional.png)

En el esquema relacional la clave primaria va en **negrita** y las claves ajenas en *cursiva*.

- usuario (**id**, nombre_usuario, email, hash_contrasena, rol, rating, xp, racha_actual, racha_maxima, ultimo_dia_jugado, avatar_url, nivel_preferido, creado_en)
- coleccion (**id**, nombre, descripcion, imagen_url, publica, importada, *autor_id*, creada_en, actualizada_en)
- puzzle (**id**, fen, solucion, rating, fuente, creado_en)
- tema (**id**, codigo, nombre, descripcion, icono_url)
- intento (**id**, *usuario_id*, *puzzle_id*, resuelto, fallos, pistas, segundos, rating_antes, rating_despues, xp_ganada, realizado_en)
- logro (**id**, codigo, nombre, descripcion, icono_url, tipo, umbral, xp_recompensa)
- coleccion_puzzle (***coleccion_id***, ***puzzle_id***, orden, nota, anadido_en)
- puzzle_tema (***puzzle_id***, ***tema_id***)
- usuario_logro (***usuario_id***, ***logro_id***, conseguido_en)

Estas son las claves ajenas.

| Tabla | Campo | Referencia | Al borrar |
|---|---|---|---|
| coleccion | autor_id | usuario (id) | CASCADE |
| intento | usuario_id | usuario (id) | CASCADE |
| intento | puzzle_id | puzzle (id) | CASCADE |
| coleccion_puzzle | coleccion_id | coleccion (id) | CASCADE |
| coleccion_puzzle | puzzle_id | puzzle (id) | CASCADE |
| puzzle_tema | puzzle_id | puzzle (id) | CASCADE |
| puzzle_tema | tema_id | tema (id) | CASCADE |
| usuario_logro | usuario_id | usuario (id) | CASCADE |
| usuario_logro | logro_id | logro (id) | CASCADE |

Y estas las restricciones.

| Tabla | Restricción | Regla |
|---|---|---|
| usuario | UNIQUE | nombre_usuario y email |
| usuario | ck_usuario_rol | rol IN ('JUGADOR', 'ADMIN') |
| usuario | ck_usuario_rating | rating BETWEEN 100 AND 3500 |
| usuario | ck_usuario_xp | xp >= 0 |
| usuario | ck_usuario_racha | racha_actual >= 0 AND racha_maxima >= racha_actual |
| usuario | ck_usuario_nivel_preferido | nivel_preferido IN ('FACIL', 'MEDIA', 'DIFICIL') |
| coleccion | ck_oficial_publica | autor_id IS NOT NULL OR publica (una colección oficial siempre es pública) |
| puzzle | uq_puzzle_posicion | UNIQUE (fen, solucion) |
| puzzle | ck_puzzle_rating | rating BETWEEN 100 AND 3500 |
| tema | UNIQUE | codigo |
| coleccion_puzzle | ck_coleccion_puzzle_orden | orden >= 1 |
| intento | ck_intento_valores | fallos, pistas, segundos y xp_ganada >= 0 |
| logro | UNIQUE | codigo |
| logro | ck_logro_tipo | tipo IN ('RESUELTOS', 'RACHA', 'RATING') |
| logro | ck_logro_umbral | umbral > 0 AND xp_recompensa >= 0 |

Además de las claves hay dos índices, `ix_puzzle_rating` en puzzle (rating) para filtrar por dificultad e `ix_intento_usuario_fecha` en intento (usuario_id, realizado_en) para el historial del jugador.

#### SQL

Las tablas no las genera Hibernate. Están escritas a mano en `src/main/resources/db/migration` y Flyway las ejecuta en orden la primera vez que arranca el backend.

| Script | Qué hace |
|---|---|
| `V1__esquema.sql` | Crea las 9 tablas con sus claves y restricciones |
| `V2__datos_base.sql` | Inserta los 8 temas y los 6 logros |
| `V3__colecciones_importadas.sql` | Añade la columna `importada` a `coleccion` |
| `V4__nivel_preferido.sql` | Añade `nivel_preferido` a `usuario` con su CHECK |

[V1__esquema.sql](src/main/resources/db/migration/V1__esquema.sql)

```sql
CREATE TABLE usuario (
    id                BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nombre_usuario    VARCHAR(30)  NOT NULL UNIQUE,
    email             VARCHAR(120) NOT NULL UNIQUE,
    hash_contrasena   VARCHAR(100) NOT NULL,
    rol               VARCHAR(10)  NOT NULL DEFAULT 'JUGADOR',
    rating            INT          NOT NULL DEFAULT 1200,
    xp                INT          NOT NULL DEFAULT 0,
    racha_actual      INT          NOT NULL DEFAULT 0,
    racha_maxima      INT          NOT NULL DEFAULT 0,
    ultimo_dia_jugado DATE,
    avatar_url        VARCHAR(255),
    creado_en         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_usuario_rol    CHECK (rol IN ('JUGADOR', 'ADMIN')),
    CONSTRAINT ck_usuario_rating CHECK (rating BETWEEN 100 AND 3500),
    CONSTRAINT ck_usuario_xp     CHECK (xp >= 0),
    CONSTRAINT ck_usuario_racha  CHECK (racha_actual >= 0 AND racha_maxima >= racha_actual)
);

CREATE TABLE tema (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    codigo      VARCHAR(30)  NOT NULL UNIQUE,
    nombre      VARCHAR(50)  NOT NULL,
    descripcion VARCHAR(255),
    icono_url   VARCHAR(255)
);

CREATE TABLE puzzle (
    id        BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    fen       VARCHAR(100) NOT NULL,
    solucion  VARCHAR(400) NOT NULL,
    rating    INT          NOT NULL DEFAULT 1200,
    fuente    VARCHAR(100),
    creado_en DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_puzzle_posicion UNIQUE (fen, solucion),
    CONSTRAINT ck_puzzle_rating CHECK (rating BETWEEN 100 AND 3500),
    INDEX ix_puzzle_rating (rating)
);

CREATE TABLE puzzle_tema (
    puzzle_id BIGINT NOT NULL,
    tema_id   BIGINT NOT NULL,
    PRIMARY KEY (puzzle_id, tema_id),
    CONSTRAINT fk_puzzle_tema_puzzle FOREIGN KEY (puzzle_id) REFERENCES puzzle (id) ON DELETE CASCADE,
    CONSTRAINT fk_puzzle_tema_tema   FOREIGN KEY (tema_id)   REFERENCES tema (id)   ON DELETE CASCADE
);

CREATE TABLE coleccion (
    id             BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nombre         VARCHAR(80)  NOT NULL,
    descripcion    VARCHAR(500),
    imagen_url     VARCHAR(255),
    publica        BOOLEAN      NOT NULL DEFAULT FALSE,
    autor_id       BIGINT,
    creada_en      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizada_en DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_coleccion_autor FOREIGN KEY (autor_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT ck_oficial_publica CHECK (autor_id IS NOT NULL OR publica)
);

CREATE TABLE coleccion_puzzle (
    coleccion_id BIGINT       NOT NULL,
    puzzle_id    BIGINT       NOT NULL,
    orden        INT          NOT NULL,
    nota         VARCHAR(200),
    anadido_en   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (coleccion_id, puzzle_id),
    CONSTRAINT fk_coleccion_puzzle_coleccion FOREIGN KEY (coleccion_id) REFERENCES coleccion (id) ON DELETE CASCADE,
    CONSTRAINT fk_coleccion_puzzle_puzzle    FOREIGN KEY (puzzle_id)    REFERENCES puzzle (id)    ON DELETE CASCADE,
    CONSTRAINT ck_coleccion_puzzle_orden CHECK (orden >= 1)
);

CREATE TABLE intento (
    id             BIGINT   NOT NULL AUTO_INCREMENT PRIMARY KEY,
    usuario_id     BIGINT   NOT NULL,
    puzzle_id      BIGINT   NOT NULL,
    resuelto       BOOLEAN  NOT NULL,
    fallos         INT      NOT NULL DEFAULT 0,
    pistas         INT      NOT NULL DEFAULT 0,
    segundos       INT      NOT NULL,
    rating_antes   INT      NOT NULL,
    rating_despues INT      NOT NULL,
    xp_ganada      INT      NOT NULL DEFAULT 0,
    realizado_en   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_intento_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT fk_intento_puzzle  FOREIGN KEY (puzzle_id)  REFERENCES puzzle (id)  ON DELETE CASCADE,
    CONSTRAINT ck_intento_valores CHECK (fallos >= 0 AND pistas >= 0 AND segundos >= 0 AND xp_ganada >= 0),
    INDEX ix_intento_usuario_fecha (usuario_id, realizado_en)
);

CREATE TABLE logro (
    id            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    codigo        VARCHAR(30)  NOT NULL UNIQUE,
    nombre        VARCHAR(50)  NOT NULL,
    descripcion   VARCHAR(255) NOT NULL,
    icono_url     VARCHAR(255),
    tipo          VARCHAR(20)  NOT NULL,
    umbral        INT          NOT NULL,
    xp_recompensa INT          NOT NULL DEFAULT 0,
    CONSTRAINT ck_logro_tipo   CHECK (tipo IN ('RESUELTOS', 'RACHA', 'RATING')),
    CONSTRAINT ck_logro_umbral CHECK (umbral > 0 AND xp_recompensa >= 0)
);

CREATE TABLE usuario_logro (
    usuario_id    BIGINT   NOT NULL,
    logro_id      BIGINT   NOT NULL,
    conseguido_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (usuario_id, logro_id),
    CONSTRAINT fk_usuario_logro_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT fk_usuario_logro_logro   FOREIGN KEY (logro_id)   REFERENCES logro (id)   ON DELETE CASCADE
);
```

[V2__datos_base.sql](src/main/resources/db/migration/V2__datos_base.sql)

```sql
INSERT INTO tema (codigo, nombre, descripcion) VALUES
 ('mate_en_1',  'Mate en 1',       'Da mate en una jugada'),
 ('mate_en_2',  'Mate en 2',       'Da mate en dos jugadas'),
 ('mate_en_3',  'Mate en 3',       'Da mate en tres jugadas'),
 ('mate_largo', 'Mate en 4 o más', 'Combinaciones de mate largas'),
 ('ventaja',    'Ganar material',  'La solución no da mate: gana material o posición'),
 ('sacrificio', 'Sacrificio',      'La solución entrega material'),
 ('promocion',  'Promoción',       'La solución corona un peón'),
 ('final',      'Final',           'Quedan pocas piezas en el tablero');

INSERT INTO logro (codigo, nombre, descripcion, tipo, umbral, xp_recompensa) VALUES
 ('RESUELTOS_1',   'Primer movimiento', 'Resuelve tu primer puzzle', 'RESUELTOS', 1,    20),
 ('RESUELTOS_100', 'Centenario',        'Resuelve 100 puzzles',      'RESUELTOS', 100,  200),
 ('RACHA_7',       'Semana perfecta',   'Juega 7 días seguidos',     'RACHA',     7,    100),
 ('RACHA_30',      'Constancia',        'Juega 30 días seguidos',    'RACHA',     30,   500),
 ('RATING_1500',   'Buen ojo',          'Alcanza 1500 de rating',    'RATING',    1500, 200),
 ('RATING_1800',   'Táctico',           'Alcanza 1800 de rating',    'RATING',    1800, 500);
```

[V3__colecciones_importadas.sql](src/main/resources/db/migration/V3__colecciones_importadas.sql) y [V4__nivel_preferido.sql](src/main/resources/db/migration/V4__nivel_preferido.sql)

```sql
ALTER TABLE coleccion ADD COLUMN importada BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE usuario ADD COLUMN nivel_preferido VARCHAR(10) NOT NULL DEFAULT 'FACIL';
ALTER TABLE usuario ADD CONSTRAINT ck_usuario_nivel_preferido CHECK (nivel_preferido IN ('FACIL', 'MEDIA', 'DIFICIL'));
```

Los 1.440 puzzles y las 102 colecciones oficiales no van en SQL. La clase `CargaInicial` los inserta desde `src/main/resources/datos/tactica.csv` al arrancar por primera vez.

## 4. ORM

El mapeo se hace con Hibernate (JPA). Hibernate arranca con `spring.jpa.hibernate.ddl-auto=validate`, así que no crea ni cambia tablas y solo comprueba que cada entidad coincide con su tabla. Si falta una columna o tiene otro tipo, la aplicación no arranca.

### Clases de entidad

Están en el paquete `entity`.

| Clase | Tabla | Clave |
|---|---|---|
| `Usuario` | usuario | `id` con `@GeneratedValue(IDENTITY)` |
| `Coleccion` | coleccion | `id` con `@GeneratedValue(IDENTITY)` |
| `Puzzle` | puzzle | `id` con `@GeneratedValue(IDENTITY)` |
| `Tema` | tema | `id` con `@GeneratedValue(IDENTITY)` |
| `Intento` | intento | `id` con `@GeneratedValue(IDENTITY)` |
| `Logro` | logro | `id` con `@GeneratedValue(IDENTITY)` |
| `ColeccionPuzzle` | coleccion_puzzle | `@EmbeddedId ColeccionPuzzleId` (coleccionId, puzzleId) |
| `UsuarioLogro` | usuario_logro | `@EmbeddedId UsuarioLogroId` (usuarioId, logroId) |

Cada clase lleva `@Entity` y `@Table(name = ...)`. Los campos usan `@Column` cuando el nombre de la columna es distinto (`nombreUsuario` y `nombre_usuario`) o para indicar `nullable`, `unique` y `length`. Los campos con valores cerrados (`Rol`, `NivelPreferido`, `TipoLogro`) son enumerados guardados como texto con `@Enumerated(EnumType.STRING)`.

Este es un trozo de `Usuario`.

```java
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre_usuario", nullable = false, unique = true, length = 30)
    private String nombreUsuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Rol rol = Rol.JUGADOR;

    @OneToMany(mappedBy = "autor")
    private List<Coleccion> colecciones = new ArrayList<>();
}
```

### Relaciones mapeadas

**Crea (1:N).** `Coleccion` es la dueña de la relación porque tiene la clave ajena. `Usuario` tiene el lado inverso.

```java
// Coleccion
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "autor_id")
private Usuario autor;

// Usuario
@OneToMany(mappedBy = "autor")
private List<Coleccion> colecciones;
```

**Realiza y Sobre (1:N).** `Intento` tiene las dos claves ajenas y son obligatorias.

```java
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "usuario_id", nullable = false)
private Usuario usuario;

@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "puzzle_id", nullable = false)
private Puzzle puzzle;
```

**Clasifica (N:M sin atributos).** Se mapea con `@ManyToMany` y Hibernate gestiona la tabla `puzzle_tema` sin clase propia.

```java
// Puzzle
@ManyToMany
@JoinTable(name = "puzzle_tema",
        joinColumns = @JoinColumn(name = "puzzle_id"),
        inverseJoinColumns = @JoinColumn(name = "tema_id"))
private Set<Tema> temas;

// Tema
@ManyToMany(mappedBy = "temas")
private Set<Puzzle> puzzles;
```

**Contiene y Consigue (N:M con atributos).** `@ManyToMany` no puede guardar columnas extra como `orden` o `conseguido_en`, así que la tabla intermedia es una entidad con clave compuesta y dos `@ManyToOne`. `@MapsId` hace que cada parte de la clave sea la clave ajena.

```java
// ColeccionPuzzle
@EmbeddedId
private ColeccionPuzzleId id = new ColeccionPuzzleId();

@ManyToOne(fetch = FetchType.LAZY)
@MapsId("coleccionId")
@JoinColumn(name = "coleccion_id")
private Coleccion coleccion;

@ManyToOne(fetch = FetchType.LAZY)
@MapsId("puzzleId")
@JoinColumn(name = "puzzle_id")
private Puzzle puzzle;

private int orden;
private String nota;

// Coleccion
@OneToMany(mappedBy = "coleccion", cascade = CascadeType.ALL, orphanRemoval = true)
private List<ColeccionPuzzle> puzzles;
```

`UsuarioLogro` sigue la misma estructura con `usuario`, `logro` y `conseguidoEn`.

Todas las `@ManyToOne` son `LAZY` para no cargar datos que no se usan. Los controladores devuelven DTO y nunca entidades, así no hay bucles al pasar las relaciones a JSON.

### Acceso a datos

Cada entidad tiene su repositorio de Spring Data JPA en el paquete `repository`. Se usan métodos derivados del nombre (`findByEmail`, `findByAutorId`) y consultas JPQL con `@Query` para la búsqueda con filtros, el orden y la media de rating de cada colección.

### CRUD completo de cuatro entidades

Desde la web se puede crear, leer, actualizar y borrar en cuatro entidades, que son Usuario, Coleccion, Puzzle y Logro. Cada operación llama a un endpoint del backend, que valida los datos y comprueba los permisos antes de tocar la base de datos. Además la tabla `coleccion_puzzle` tiene su propio CRUD (apartado 7).

**Usuario.** Cada usuario solo puede ver y cambiar su propia cuenta.

| Operación | Método y ruta | Qué hace | Códigos |
|---|---|---|---|
| Crear | `POST /api/auth/registro` | Crea la cuenta y devuelve el token | 201, 400, 409 |
| Leer | `GET /api/usuarios/me` | Devuelve el perfil del usuario que ha iniciado sesión | 200, 401 |
| Actualizar | `PUT /api/usuarios/me` | Cambia el nombre de usuario, el correo o el nivel preferido | 200, 400, 401, 409 |
| Actualizar | `PUT /api/usuarios/me/contrasena` | Cambia la contraseña comprobando antes la actual | 204, 400, 401 |
| Borrar | `DELETE /api/usuarios/me` | Borra la cuenta con sus colecciones, intentos y logros | 204, 401 |

**Coleccion.** Solo el autor puede editar o borrar su colección.

| Operación | Método y ruta | Qué hace | Códigos |
|---|---|---|---|
| Crear | `POST /api/colecciones` | Crea una colección pública o privada | 201, 400, 401 |
| Leer | `GET /api/colecciones` y `GET /api/colecciones/{id}` | Busca colecciones públicas con filtros y devuelve una | 200, 403, 404 |
| Leer | `GET /api/colecciones/mias` | Lista las colecciones del usuario | 200, 401 |
| Actualizar | `PUT /api/colecciones/{id}` | Cambia el nombre, la descripción o si es pública | 200, 400, 401, 403, 404 |
| Borrar | `DELETE /api/colecciones/{id}` | Borra la colección y su lista de puzzles | 204, 401, 403, 404 |

**Puzzle.** Los puzzles los crea y los gestiona el administrador.

| Operación | Método y ruta | Qué hace | Códigos |
|---|---|---|---|
| Crear | `POST /api/colecciones/importar` | Importa un PGN ya convertido y crea sus puzzles en una colección oficial | 201, 400, 401, 403 |
| Leer | `GET /api/puzzles` y `GET /api/puzzles/{id}` | Busca puzzles por tema y rating y devuelve uno | 200, 400, 404 |
| Actualizar | `PUT /api/puzzles/{id}` | Cambia el rating (de 400 a 3000) y la fuente | 200, 400, 401, 403, 404 |
| Borrar | `DELETE /api/puzzles/{id}` | Borra el puzzle y lo quita de las colecciones | 204, 401, 403, 404 |

**Logro.** Cualquier usuario con sesión ve el catálogo, pero solo el administrador lo cambia. Desde la web se hace en la pantalla de administración de logros.

| Operación | Método y ruta | Qué hace | Códigos |
|---|---|---|---|
| Crear | `POST /api/logros` | Crea un logro con código, nombre, descripción, tipo, umbral y experiencia | 201, 400, 401, 403, 409 |
| Leer | `GET /api/logros` y `GET /api/logros/{id}` | Lista el catálogo ordenado por tipo y umbral y devuelve uno | 200, 401, 404 |
| Actualizar | `PUT /api/logros/{id}` | Cambia cualquier dato del logro | 200, 400, 401, 403, 404, 409 |
| Borrar | `DELETE /api/logros/{id}` | Borra el logro y se lo quita a quien lo tenía | 204, 401, 403, 404 |

El código del logro lleva de 3 a 30 mayúsculas, números o guiones bajos y no se puede repetir. El umbral va de 1 a 100000 y la experiencia de 0 a 10000.

### Cambios a la vez

Cuando se edita una colección o su lista de puzzles, el servicio la lee con `@Lock(LockModeType.PESSIMISTIC_WRITE)`, que en SQL es un `SELECT ... FOR UPDATE`. Si llegan dos peticiones a la vez sobre la misma colección, la segunda espera a que termine la primera en vez de fallar. Esto hace falta en MariaDB 11.8 y posteriores, que por defecto rechazan una transacción si la fila cambió después de leerla.

## 5. Manual de instalación

**[Manual de instalación (PDF)](docs/Manual_de_instalacion.pdf)**

Explica paso a paso, con una captura de cada pantalla, cómo instalar Java 21, MariaDB, Git, Node.js, IntelliJ y Android Studio. Después explica cómo descargar los tres repositorios, crear la base de datos, configurar y arrancar el backend desde la terminal o desde IntelliJ, comprobar que funciona, pasar las pruebas y arrancar la web y la app Android en el emulador o en un móvil.

Para el backend hace falta Java 21, MariaDB 10.11 o posterior (o Docker) y Git. La web necesita además Node.js 22.12 o posterior y la app Android necesita Android Studio.

La configuración se cambia con variables de entorno sin tocar el código.

| Variable | Valor por defecto |
|---|---|
| `DB_URL` | `jdbc:mariadb://localhost:3306/escaque` |
| `DB_USUARIO` | `escaque` |
| `DB_CONTRASENA` | `escaque` |
| `JWT_SECRETO` | uno de ejemplo, cambiarlo en producción |
| `ADMIN_EMAIL` | `admin@escaque.local` |
| `ADMIN_CONTRASENA` | `admin1234` |

## 6. Manual de usuario

**[Manual de usuario (PDF)](docs/Manual_de_usuario.pdf)**

Explica, con capturas de la web, cómo crear una cuenta e iniciar sesión, explorar y filtrar colecciones, resolver puzzles, crear colecciones propias, añadir, quitar y cambiar el orden de sus puzzles, importar un PGN en el navegador, jugar contra la máquina, consultar el perfil, cambiar los ajustes y borrar la cuenta. Está pensado para el jugador, así que no incluye las opciones del administrador.

## 7. PGV, endpoints sobre relaciones N:M

Las relaciones N:M Contiene y Clasifica tienen CRUD completo con validación. Si algo falla se devuelve un JSON con el mensaje y, si es un campo, el error de cada campo.

**Colección y puzzle** (`coleccion_puzzle`). Solo el autor de la colección puede modificarla.

| Método y ruta | Qué hace | Códigos |
|---|---|---|
| `GET /api/colecciones/{id}/puzzles` | Lista los puzzles de la colección en orden | 200, 404 |
| `POST /api/colecciones/{id}/puzzles` | Añade un puzzle con `puzzleId` y, si se quiere, `orden` y `nota` | 201, 400, 401, 403, 404, 409 |
| `PUT /api/colecciones/{id}/puzzles/{puzzleId}` | Cambia el orden y la nota | 200, 400, 401, 403, 404 |
| `DELETE /api/colecciones/{id}/puzzles/{puzzleId}` | Quita el puzzle de la colección | 204, 401, 403, 404 |

**Puzzle y tema** (`puzzle_tema`). Solo el administrador puede modificarla.

| Método y ruta | Qué hace | Códigos |
|---|---|---|
| `GET /api/puzzles/{id}/temas` | Lista los temas del puzzle | 200, 404 |
| `POST /api/puzzles/{id}/temas` | Añade un tema con `temaId` | 201, 400, 401, 403, 404, 409 |
| `PUT /api/puzzles/{id}/temas` | Sustituye todos los temas con `temaIds` | 200, 400, 401, 403, 404 |
| `DELETE /api/puzzles/{id}/temas/{temaId}` | Quita el tema del puzzle | 204, 401, 403, 404 |

## 8. Pruebas

**Pruebas iniciales del SGBD.** [bd/pruebas-sgbd.sql](bd/pruebas-sgbd.sql) prueba la base de datos directamente, sin Java. Comprueba la conexión, la inserción y el borrado, un CRUD sobre `coleccion_puzzle`, cinco sentencias que incumplen restricciones a propósito y el borrado en cascada. Al terminar deja la base como estaba.

```bash
mariadb -u escaque -p escaque --table --force < bd/pruebas-sgbd.sql
```

**Pruebas automáticas.** Son 29, se ejecutan contra la base `escaque_test` y deshacen sus cambios al terminar.

```bash
./mvnw test
```

| Clase | Qué prueba |
|---|---|
| `BaseDatosTest` | Conexión, datos base, CRUD de `coleccion_puzzle`, CHECK del orden y borrado en cascada |
| `ColeccionPuzzleApiTest` | Endpoints de colección y puzzle con sus validaciones |
| `PuzzleTemaApiTest` | Endpoints de puzzle y tema, solo para administradores |
| `PuzzleApiTest` | Editar y borrar un puzzle, con validación, permisos y borrado en cascada |
| `LogroApiTest` | CRUD de logros, con validación, código repetido, permisos y borrado en cascada |
| `OrdenConcurrenteTest` | Dos cambios de orden a la vez en la misma colección, sin errores |
| `ImportacionApiTest` | Importar un PGN como colección, listarla y borrarla |
| `BusquedaColeccionesApiTest` | Filtro por número de puzzles y orden |
| `UsuarioApiTest` | Registro, login, editar, cambiar contraseña y borrar la cuenta |
| `IntentoServiceTest` | Cálculo del rating, la experiencia, la racha y los logros |

## 9. Control de versiones

- `main` guarda las versiones entregadas, cada una con su etiqueta (`v1.0` y `v1.1`).
- `develop` es la rama de integración. Cada tarea se fusiona aquí sin avance rápido.
- Una rama por issue del tablero (`feature/N-nombre`, `test/N-nombre`, `docs/N-nombre`). Los commits llevan `(#N)` y la fusión `Closes #N`.

Las tareas están en el tablero [Escaque AED](https://github.com/users/partybearcode/projects/3) con las columnas Esperando, En proceso, En revisión y Finalizado, la etiqueta del módulo (AED o PGV) y un sprint por semana.
