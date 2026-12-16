# Sistema de Gestión y Control de Tutorías

![Java 17+](https://img.shields.io/badge/Java-17%2B-orange) ![MySQL 8 / MariaDB](https://img.shields.io/badge/MySQL%208%20%7C%20MariaDB-4479A1) ![Pruebas: 61](https://img.shields.io/badge/pruebas-61%20correctas-2ea44f) ![Licencia MIT](https://img.shields.io/badge/licencia-MIT-blue)

**Escuela Secundaria General Salina Cruz No. 3**

Aplicación de escritorio en **Java (Swing) + MySQL** para administrar estudiantes, tutores,
asignaciones, sesiones de tutoría, seguimientos, historial e informes, con acceso por roles.

![Inicio](docs/capturas/02_inicio_coordinador.png)

---

## Contenido

1. [Funcionalidad](#funcionalidad)
2. [Requisitos](#requisitos)
3. [Base de datos: MySQL incluido](#base-de-datos-mysql-incluido)
4. [Abrir y ejecutar en NetBeans](#abrir-y-ejecutar-en-netbeans)
5. [Arquitectura del código](#arquitectura-del-código)
6. [Base de datos](#base-de-datos)
7. [Seguridad](#seguridad)
8. [Pruebas](#pruebas)
9. [Generar el ejecutable (.exe)](#generar-el-ejecutable-exe)
10. [Documentación adicional](#documentación-adicional)

---

## Funcionalidad

| Módulo | Qué hace | Roles |
|---|---|---|
| 1. Inicio de sesión | Valida usuario y contraseña contra la tabla `usuario` y abre el menú del rol | Todos |
| 2. Estudiantes | Registrar, consultar, buscar y modificar estudiantes | Servicios Escolares (edita); Coordinador y Director (consultan); Tutor (ve los suyos) |
| 3. Tutores | Registrar, consultar, buscar y modificar tutores | Servicios Escolares (edita); Coordinador y Director (consultan) |
| 4. Asignaciones | Asignar tutor a estudiante, modificar y cambiar estado | Coordinador (edita); Director y Tutor (consultan) |
| 5. Sesiones | Programar sesiones, registrarlas como realizadas, cancelarlas | Tutor (las suyas); Coordinador y Director (consultan) |
| 6. Seguimiento | Observaciones, acuerdos, avances y si requiere atención | Tutor (los suyos); Coordinador y Director (consultan) |
| 7. Historial | Todo el historial de un estudiante ordenado por fecha, exportable a PDF | Coordinador, Director y Tutor (sus estudiantes) |
| 8. Informes | Indicadores, actividad por tutor, sesiones por periodo y estudiantes con atención; PDF | Coordinador y Director |
| Usuarios | Alta de cuentas, roles, restablecer contraseña, activar/desactivar | Servicios Escolares |

Reglas de negocio implementadas (además de las de la especificación):

- No se registra una asignación si el estudiante o el tutor no existen.
- Un estudiante solo puede tener **una asignación activa** a la vez.
- Solo se programan sesiones sobre asignaciones activas; un tutor no puede empalmar dos sesiones a la misma hora.
- Una sesión *pendiente* debe ser de hoy en adelante; una *realizada*, de hoy o antes.
- El seguimiento solo se registra en sesiones realizadas.
- Al finalizar o desactivar una asignación se pueden cancelar sus sesiones pendientes en la misma operación (transacción).
- Si una asignación ya tiene sesiones, no se puede cambiar su estudiante ni su tutor (se protege el historial).
- No se borran registros: se cambia su estado, para conservar el historial.
- Siempre queda al menos una cuenta activa de Servicios Escolares, y nadie puede desactivarse a sí mismo.

## Requisitos

**Para usar el sistema (paquete `SistemaTutorias-1.0.zip`):** solo Windows 10/11 de 64 bits.
El paquete incluye Java 21 (`jre/`) y **MySQL 8.4** (`mysql/`). No se instala nada.

**Para desarrollar:**
- **JDK 17 o superior** (el código se compila para Java 17; probado en ejecución con Java 21 y 27).
- **NetBeans 17+** (incluye Maven) o Maven 3.8+.

## Base de datos: MySQL incluido

Al abrir el programa desde el paquete, `config/ServidorIntegrado.java`:

1. Busca la carpeta `mysql\` junto al programa (o en la carpeta de arriba, cuando se ejecuta desde
   `codigo-fuente` en NetBeans).
2. La primera vez prepara la carpeta `datos\` (`mysqld --initialize-insecure`) y crea la base
   `tutorias` con `database/tutorias.sql` y `database/datos_prueba.sql`, que van dentro del programa
   (`config/InstaladorBD.java`).
3. Enciende MySQL en `127.0.0.1:3399` (solo accesible desde esa computadora) mientras se muestra
   la pantalla de inicio.
4. Al cerrar el programa lo apaga con `SHUTDOWN`. Si hubo un apagón, la siguiente vez MySQL se
   recupera solo.
5. Impide abrir el programa dos veces sobre los mismos datos.

Para ver las tablas con MySQL Workbench mientras el sistema está abierto: servidor `127.0.0.1`,
puerto `3399`, usuario `root`, sin contraseña.

**Usar otro MySQL (opcional):** en el login, *Configurar conexión a la base de datos*. Ahí se
escriben los datos del servidor y se puede **crear la base de datos** con un botón. La elección
se guarda en `config.properties`. Fuera de Windows (por ejemplo, al desarrollar en Linux o macOS)
siempre se usa esta opción. También se pueden ejecutar los scripts a mano:

```bash
mysql -u root -p < database/tutorias.sql        # crea la BD, tablas y cuentas iniciales
mysql -u root -p < database/datos_prueba.sql    # opcional: datos de ejemplo
```

| Rol | Usuario | Contraseña |
|---|---|---|
| Servicios Escolares | `admin` | `admin123` |
| Coordinador de Tutorías | `coordinador` | `coord123` |
| Director | `director` | `director123` |
| Tutores (con datos de ejemplo) | `lgarcia`, `mlopez`, `jramirez`, `acruz` | `tutor123` |

## Abrir y ejecutar en NetBeans

1. Cierre `SistemaTutorias.exe` si está abierto: el programa no se puede abrir dos veces sobre
   los mismos datos.
2. *File › Open Project…* y elegir la carpeta **`codigo-fuente`** del paquete (NetBeans la
   reconoce como proyecto Maven).
3. Clic derecho en el proyecto › *Build with Dependencies* (la primera vez descarga las librerías;
   requiere internet).
4. *Run* (F6). Enciende el mismo MySQL incluido y abre el inicio de sesión con los mismos datos
   que el `.exe`.

Desde consola: `mvn compile exec:java` o `mvn package && java -jar target/SistemaTutorias.jar`.

## Arquitectura del código

Arquitectura en capas. Cada capa solo conoce a la de abajo:

```
Vista (Swing)  →  Servicio (reglas y permisos)  →  DAO (SQL / JDBC)  →  MySQL
```

```
src/main/java/mx/edu/tutorias
├── App.java                 Punto de entrada: tema visual, bitácora y ventana de login
├── config/                  Conexión (ConfigBD, ConexionBD), MySQL incluido (ServidorIntegrado)
│                            y creación de la base de datos (InstaladorBD)
├── modelo/                  Una clase por tabla + enumeraciones de rol y estados
├── dao/                     Todo el SQL del sistema (PreparedStatement, sin concatenar datos)
├── servicio/                Reglas de negocio, validaciones y matriz de permisos por rol
├── seguridad/               Hash de contraseñas y usuario en sesión
├── reportes/                Generación de PDF (OpenPDF)
├── util/                    Formatos de fecha y hora en español
└── vista/
    ├── LoginFrame.java      Módulo 1: inicio de sesión
    ├── VentanaPrincipal.java Menú principal según el rol
    ├── paneles/             Un panel por módulo (Estudiantes, Tutores, Asignaciones…)
    ├── dialogos/            Formularios de captura (registrar / modificar)
    └── componentes/         Piezas reutilizables: tablas, formularios, botones, tema
```

Puntos para explicar en la defensa:

- **`servicio/Permisos.java`** es la matriz de permisos: una sola fuente de verdad. La vista la usa
  para mostrar u ocultar botones y los servicios la vuelven a verificar antes de cada operación
  (`Permisos.requerir(...)`). Así no basta con "esconder un botón".
- **`servicio/Validador.java`** concentra las validaciones (obligatorios, teléfono de 10 dígitos,
  correo, longitudes…), que cumplen la regla de "no permitir registros incompletos".
- **`dao/`**: cada DAO usa `try-with-resources` (la conexión siempre se cierra) y
  `PreparedStatement` (evita inyección SQL). `DatosException` traduce los errores de MySQL a
  mensajes claros.
- **`vista/componentes/ModeloTabla.java`**: un modelo de tabla genérico. Cada tabla se declara
  con sus columnas en pocas líneas.
- **`vista/componentes/DialogoFormulario.java`**: base de todos los formularios. Si algo no es
  válido, el mensaje aparece dentro del formulario sin perder lo capturado.

## Base de datos

Diseño fiel al diagrama E-R, con llaves foráneas reales (InnoDB):

```
estudiante (num_control PK) ─1:N─ asignacion (id_asignacion PK, num_control FK, id_tutor FK)
tutor (id_tutor PK)        ─1:N─┘        │
                                         └─1:N─ sesion (id_sesion PK, id_asignacion FK)
                                                   └─1:N─ seguimiento (id_seguimiento PK, id_sesion FK)
usuario (id_usuario PK, id_tutor FK opcional) ── vincula la cuenta de un tutor con sus datos
```

Estados (`ENUM`): asignación `ACTIVA/INACTIVA/FINALIZADA`, sesión `PENDIENTE/REALIZADA/CANCELADA`,
usuario `ACTIVO/INACTIVO`.

## Seguridad

- Las contraseñas **no se guardan en texto plano**: se guarda `SHA-256(salt + contraseña)` con un
  *salt* aleatorio por usuario (`seguridad/Contrasenas.java`). La comparación es en tiempo constante.
- Todas las consultas usan parámetros (`?`), nunca concatenan datos del usuario.
- Los permisos se validan en la capa de servicio, no solo en la interfaz.
- Los errores inesperados se registran en `tutorias.log` para dar soporte.
- El MySQL incluido escucha solo en `127.0.0.1`: no es accesible desde otras computadoras de la red.

## Pruebas

```bash
mvn test                                    # pruebas unitarias
mvn test -Dprueba.host=localhost -Dprueba.puerto=3306 \
         -Dprueba.usuario=root -Dprueba.contrasena=xxxx   # + pruebas de integración
```

Las pruebas de integración (`ReglasNegocioTest`) crean una base aparte, **`tutorias_test`**, con
los scripts reales del proyecto. Verifican las reglas de cada módulo contra MySQL. Si no hay
servidor disponible, se omiten solas.

Estado actual: **61 pruebas, todas correctas**, en MySQL 8.0, MySQL 8.4, MariaDB 10.4 (la de XAMPP) y MariaDB 13.

## Generar el ejecutable (.exe)

El `.exe` se genera con Launch4j (perfil Maven `exe`). El paquete completo incluye Java 21,
MySQL 8.4 y el código fuente, así que la computadora de la escuela **no necesita instalar nada**.

**En Linux o macOS:**

```bash
./scripts/empaquetar.sh
# → dist/SistemaTutorias/   (SistemaTutorias.exe + jre/ + mysql/ + codigo-fuente/ + manual)
# → dist/SistemaTutorias-1.0.zip
```

**En Windows (NetBeans):**

1. Clic derecho en el proyecto › *Run Maven › Goals…* y escribir `-Pexe clean package`.
2. Se genera `target\SistemaTutorias.exe`.
3. Reemplace con él el `SistemaTutorias.exe` del paquete (las carpetas `jre` y `mysql` no cambian).

## Documentación adicional

- [`docs/Manual_de_Usuario.pdf`](docs/Manual_de_Usuario.pdf): manual de usuario (se genera desde
  [`docs/MANUAL.md`](docs/MANUAL.md) con `python3 scripts/manual_pdf.py`).
- [`docs/DISENO.md`](docs/DISENO.md): documento de diseño y decisiones técnicas.
- [`docs/LEEME.txt`](docs/LEEME.txt): instrucciones que acompañan al ejecutable.

## Licencias de terceros

MySQL Community Server (GPL v2, `mysql/LICENSE.txt`), Eclipse Temurin (GPL v2 con *Classpath
Exception*), FlatLaf (Apache 2.0), MySQL Connector/J (GPL v2 con *Universal FOSS Exception*) y
OpenPDF (LGPL/MPL).

## Licencia

Código bajo licencia [MIT](LICENSE). Los datos de `database/datos_prueba.sql` y las capturas son ficticios.

## English summary

Desktop application (**Java Swing + MySQL/MariaDB**) to manage school tutoring: students, tutors, assignments, sessions, follow-ups, per-student history and PDF reports, with role-based access (school services, coordinator, principal, tutor). Passwords are stored as salted SHA-256, business rules are enforced in the service layer, and 61 unit and integration tests cover every module. Build with `mvn package`; run the integration tests against any MySQL 8 / MariaDB server with `mvn test -Dprueba.host=… -Dprueba.puerto=… -Dprueba.usuario=… -Dprueba.contrasena=…`. All demo data is fictional.

