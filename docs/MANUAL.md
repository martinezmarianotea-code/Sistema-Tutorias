# Manual de usuario

**Sistema de Gestión y Control de Tutorías** · Escuela Secundaria General Salina Cruz No. 3

---

## Instalación en una computadora nueva

**Requisito:** Windows 10 u 11 de 64 bits. **No hay que instalar nada más**: el paquete ya
incluye Java y MySQL.

1. **Descomprima** el archivo `SistemaTutorias-1.0.zip` (clic derecho › *Extraer todo…*) en una
    carpeta como `C:\SistemaTutorias`, el Escritorio o *Documentos*. No abra el programa desde
    dentro del .zip.
2. Abra **SistemaTutorias.exe**. Si Windows muestra «Windows protegió su PC», presione
    *Más información › Ejecutar de todas formas* (aparece con programas nuevos que no son de
    una tienda de aplicaciones).
3. La primera vez el programa tarda unos segundos: prepara la base de datos con **datos de
    ejemplo**. Las siguientes veces abre en pocos segundos.
4. Inicie sesión con una de las cuentas iniciales y, en uso real, **cambie las contraseñas**
    (menú inferior izquierdo):

| Rol | Usuario | Contraseña |
|---|---|---|
| Servicios Escolares | `admin` | `admin123` |
| Coordinador de Tutorías | `coordinador` | `coord123` |
| Director | `director` | `director123` |
| Tutores | `lgarcia`, `mlopez`, `jramirez`, `acruz` | `tutor123` |

> La información se guarda en la carpeta **datos**, junto al programa. Para respaldarla, cierre
> el sistema y copie esa carpeta. Al cerrar el programa, la base de datos se apaga sola.

---

## 1. Ingreso al sistema

![Inicio de sesión](capturas/01_login.png)

1. Abra **SistemaTutorias.exe**.
2. Escriba su **usuario** y **contraseña** y presione *Iniciar sesión* (o la tecla Enter).
3. Si los datos son incorrectos, aparece un mensaje en rojo y no se permite el ingreso.
4. Al entrar, el menú de la izquierda muestra **solo los módulos de su rol**.

En la parte inferior del menú están **Cambiar contraseña** y **Cerrar sesión**.

> *Configurar conexión a la base de datos* solo se usa si se prefiere un MySQL instalado
> en la computadora en lugar del incluido.

### Funciones comunes en todas las pantallas

- **Buscar:** escriba en el cuadro de búsqueda y la tabla se filtra sola.
- **Ordenar:** haga clic en el título de una columna.
- **Modificar:** seleccione un renglón y presione *Modificar*, o haga doble clic sobre él.
- Los campos marcados con <span style="color:#B42318">*</span> son obligatorios. Si falta un
  dato o tiene un formato incorrecto, el formulario lo indica y no se cierra.

---

## 2. Servicios Escolares

### Estudiantes
![Estudiantes](capturas/03_estudiantes.png)

- **Registrar estudiante:** número de control (clave única), nombre, apellidos, semestre, grupo
  y teléfono (10 dígitos).
- **Modificar:** se cambian todos los datos excepto el número de control.

### Tutores
- **Registrar tutor:** nombre, apellidos, teléfono, correo (no puede repetirse) y especialidad.
  El ID se asigna automáticamente.
- Para que el tutor pueda entrar al sistema, créele una cuenta en **Usuarios**.

### Usuarios
![Usuarios](capturas/09_usuarios.png)

- **Nueva cuenta:** nombre de usuario, rol y contraseña. Si el rol es *Tutor*, elija el
  **tutor vinculado** (solo aparecen los tutores que aún no tienen cuenta).
- **Restablecer contraseña:** asigna una contraseña nueva cuando alguien la olvida.
- **Activar / Desactivar:** una cuenta inactiva no puede iniciar sesión. Por seguridad, no puede
  desactivar su propia cuenta y siempre debe quedar una cuenta activa de Servicios Escolares.

---

## 3. Coordinador de Tutorías

### Asignaciones
![Asignaciones](capturas/04_asignaciones.png)

1. Presione **Nueva asignación**.
2. En *Estudiante*, presione **Buscar…** y elija uno. Solo aparecen los estudiantes que **no**
    tienen un tutor activo.
3. Elija el **tutor responsable** y la **fecha de asignación**, y guarde.
4. Desde ese momento, el tutor ve al estudiante en *Mis estudiantes*.

- **Cambiar estado:** *Activa* (en atención), *Inactiva* (suspendida) o *Finalizada* (concluida).
  Si la asignación tiene sesiones pendientes, el sistema ofrece cancelarlas.
- **Modificar:** si la asignación aún no tiene sesiones, puede cambiar el estudiante o el tutor.
  Si ya las tiene, finalícela y registre una nueva, así el historial queda intacto.
- El filtro de estado (arriba) muestra *Activas* por omisión.

### Supervisión
- **Sesiones** y **Seguimiento:** consulta de todo lo que registran los tutores. Use
  *Ver detalle* para leer un seguimiento completo.
- **Historial** e **Informes:** vea las secciones 5 y 6.

---

## 4. Tutor

### Mis estudiantes / Mis asignaciones
Lista de los estudiantes que el Coordinador le asignó.

### Mis sesiones
![Sesiones](capturas/05_sesiones_tutor.png)

- **Programar sesión:** elija al estudiante, la fecha, la hora y el tema.
  - Estado *Pendiente*: sesión futura (hoy o después).
  - Estado *Realizada*: para registrar una sesión que ya ocurrió (hoy o antes).
- **Marcar realizada:** cuando la sesión se lleva a cabo. El sistema le ofrece registrar el
  seguimiento en ese momento.
- **Cancelar:** solo para sesiones pendientes.
- No puede tener dos sesiones a la misma fecha y hora.

### Seguimiento
![Registrar seguimiento](capturas/06_registrar_seguimiento.png)

1. Presione **Registrar seguimiento** y elija una **sesión realizada**.
2. Escriba las **observaciones**, los **acuerdos** y los **avances**.
3. Marque **«El estudiante requiere atención adicional»** si es necesario.
4. Guarde. Los seguimientos se conservan para el historial.

Con la casilla *Solo los que requieren atención* se ven rápidamente los casos prioritarios.

---

## 5. Historial de tutorías
(Tutor, Coordinador y Director)

![Historial](capturas/07_historial.png)

1. Escriba el **número de control** y presione *Consultar*, o use *Elegir de la lista…*.
    También puede llegar desde *Estudiantes* o *Asignaciones* con el botón **Ver historial**.
2. Arriba aparecen los datos del estudiante, su tutor actual y si requiere atención.
3. Pestañas:
    - **Seguimiento:** todos los seguimientos, del más reciente al más antiguo. Al seleccionar
        uno, abajo se muestran las observaciones, los acuerdos y los avances completos.
    - **Sesiones:** todas las sesiones con su estado.
    - **Asignaciones:** los tutores que ha tenido.
4. **Exportar PDF:** genera el expediente del estudiante.

Un tutor solo puede consultar el historial de sus estudiantes.

---

## 6. Informes
(Coordinador y Director)

![Informes](capturas/08_informes.png)

1. Elija el **periodo**: todo el registro, este mes, últimos 30 días, ciclo escolar actual
    (agosto a julio) o personalizado.
2. Opcionalmente, filtre las sesiones por estado.
3. Revise los indicadores y las pestañas:
    - **Actividad por tutor:** estudiantes asignados y sesiones realizadas, pendientes y canceladas.
    - **Sesiones del periodo.**
    - **Requieren atención:** estudiantes cuyo seguimiento más reciente indica que necesitan
        atención adicional.
4. **Exportar PDF:** genera el informe completo, listo para imprimir.

### Ejemplo de informe exportado a PDF

![Informe en PDF](capturas/10_informe_pdf.png)

---

## 7. Director

El Director **consulta** toda la información (estudiantes, tutores, asignaciones, sesiones,
seguimientos, historial e informes), pero no la modifica.
