# Diseño — Sistema de Gestión y Control de Tutorías

Escuela Secundaria General Salina Cruz No. 3

## 1. Propósito

Aplicación de escritorio para administrar estudiantes, tutores, asignaciones,
sesiones de tutoría y seguimientos, con acceso por roles. Es un proyecto
académico que se abrirá en NetBeans, se defenderá ante un profesor y se
entregará también como ejecutable `.exe` para Windows.

**Objetivos**
- Cumplir al 100 % la especificación (`ReporteTutorias.docx`) y el diagrama E-R.
- Código ordenado en capas, fácil de leer y explicar.
- Interfaz sencilla, moderna y consistente.
- Ejecutable para Windows que no exija instalar Java.

**Fuera de alcance**
- Cuentas para estudiantes (la especificación lo excluye en esta versión).
- Versión web o en servidor.
- Borrado físico de registros: se usa *cambio de estado* para conservar el historial.

## 2. Enfoques considerados

| Enfoque | Ventajas | Desventajas |
|---|---|---|
| **A. Maven + Swing escrito a mano + FlatLaf** (elegido) | Código limpio en capas, aspecto moderno, NetBeans lo abre directo, `.exe` generable con Launch4j | Las ventanas se editan en código, no arrastrando |
| B. Proyecto Ant con el diseñador visual de NetBeans | Familiar en ISC | Código generado extenso y bloqueado, difícil de defender |
| C. JavaFX | Más moderno | Más configuración y empaquetado más complejo |

## 3. Tecnología

- Java 17 (compatible con JDK 17, 21 o superior).
- Maven; NetBeans abre el proyecto sin configuración extra.
- Swing + FlatLaf (tema claro moderno).
- MySQL 8 (compatible también con MariaDB) mediante MySQL Connector/J y JDBC con `PreparedStatement`.
- OpenPDF para exportar reportes a PDF.
- JUnit 5 para las pruebas.
- Launch4j (plugin de Maven) para generar `SistemaTutorias.exe`, con un JRE incluido.

## 4. Arquitectura

```
mx.edu.tutorias
├── App                    punto de entrada
├── config                 lectura de config.properties y conexión JDBC
├── modelo                 entidades (una por tabla) y enumeraciones de estado/rol
├── dao                    acceso a datos: SQL únicamente aquí
├── servicio               reglas de negocio, validaciones y permisos
├── seguridad              hash de contraseñas y usuario en sesión
├── reportes               generación de PDF
├── util                   formatos de fecha y hora en español
└── vista                  ventanas y paneles Swing
    ├── paneles            un panel por módulo
    ├── dialogos           formularios de captura
    └── componentes        utilidades de interfaz reutilizables
```

Flujo: **Vista → Servicio → DAO → MySQL**. La vista nunca escribe SQL; el
servicio valida y aplica las reglas; el DAO solo consulta y guarda.

## 5. Base de datos

Tablas según el E-R: `estudiante`, `tutor`, `asignacion`, `sesion`,
`seguimiento` y `usuario`, con llaves foráneas reales (InnoDB) y `ON DELETE RESTRICT`.

Decisiones tomadas por el desarrollador:
- `usuario.id_tutor` es una FK opcional, como recomienda la especificación.
- Las contraseñas se guardan como hash SHA-256 con *salt*, nunca en texto plano.
- Estados mediante `ENUM`:
  - asignación: ACTIVA / INACTIVA / FINALIZADA
  - sesión: PENDIENTE / REALIZADA / CANCELADA
  - usuario: ACTIVO / INACTIVO
- Se conserva el nombre `semestre` del E-R (en secundaria equivale al grado).
- `seguimiento.fecha_registro` se llena automáticamente para ordenar el historial.
- Los scripts empiezan con `SET NAMES utf8mb4` para que los acentos se guarden bien con
  cualquier cliente de MySQL.
- Al conectarse, el programa fija la zona horaria de la sesión con la diferencia horaria de la
  computadora (por ejemplo `-06:00`). Así las fechas son correctas aunque el servidor esté en otra
  zona, y funciona en Windows, donde MySQL nombra su zona «Central Standard Time (Mexico)» y el
  conector no reconoce ese nombre.
- El paquete para Windows incluye MySQL 8.4 (`config/ServidorIntegrado.java`), que se enciende y
  apaga junto con el programa: la escuela no necesita instalar ni configurar nada.

## 6. Roles y permisos

| Módulo | Servicios Escolares | Coordinador | Tutor | Director |
|---|---|---|---|---|
| Estudiantes | Registrar / modificar | Consultar | Solo sus asignados | Consultar |
| Tutores | Registrar / modificar | Consultar | — | Consultar |
| Asignaciones | — | Total | Consultar las suyas | Consultar |
| Sesiones | — | Consultar | Total (las suyas) | Consultar |
| Seguimiento | — | Consultar | Total (los suyos) | Consultar |
| Historial | — | Sí | Sus estudiantes | Sí |
| Reportes | — | Sí | — | Sí |
| Usuarios | Administrar | — | — | — |

El módulo **Usuarios** es un agregado del desarrollador: la especificación pide
acceso con usuario y contraseña, pero no dice quién crea las cuentas. Todo
usuario puede cambiar su propia contraseña.

## 7. Reglas de negocio

Todas las de la especificación, más:
- Un estudiante solo puede tener **una asignación ACTIVA** a la vez.
- Solo se pueden programar sesiones sobre asignaciones ACTIVAS.
- El seguimiento solo se registra en sesiones REALIZADAS.
- Un tutor solo ve y modifica sus propias asignaciones, sesiones y seguimientos.
- Validación de formato: correo, teléfono (10 dígitos) y campos obligatorios.

## 8. Entregables

1. Proyecto Maven listo para NetBeans.
2. `database/tutorias.sql`: crea la base de datos, las tablas y los usuarios iniciales.
3. `database/datos_prueba.sql`: datos de ejemplo para la demostración.
4. `dist/SistemaTutorias/`: `SistemaTutorias.exe`, `jre/` y `config.properties`, también en `.zip`.
5. `README.md` y `docs/MANUAL.md` con instalación y guía de uso.
6. Pruebas automatizadas: 61 pruebas (unitarias y de integración) que pasan en MySQL 8.0, 8.4 y MariaDB 10.4/13.
