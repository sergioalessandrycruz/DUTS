# Registro de cambios (CHANGELOG)

Todas las versiones de Sandry Pay, con las funcionalidades nuevas y los errores corregidos
en cada una (mantenimiento regular).

## [1.0.0] - Fase 6: mantenimiento y documentación
### Agregado
- Exportación a **Excel (.xlsx)** con título, encabezado verde, cuadrícula con bordes,
  montos numéricos (negativos en rojo), filtros y encabezado fijo. Disponible en
  *Mi billetera* (estudiante) y *Gestionar DUTS* (administrador).
- Registro de errores: cualquier error inesperado se guarda en `datos/errores.log`
  y se muestra un mensaje amable al usuario.
- Manual de usuario (`MANUAL_USUARIO.md`), diagrama de clases en el README y este CHANGELOG.

### Corregido
- La exportación CSV se veía en una o dos columnas en Excel según la configuración
  regional; se reemplazó por un archivo .xlsx real.
- En Windows, el antivirus podía bloquear por unos milisegundos los archivos JSON y el
  guardado fallaba con "el archivo está siendo utilizado por otro proceso"; ahora la
  lectura y escritura se reintentan.
- Si dos movimientos tenían exactamente la misma fecha y hora, su orden en el historial
  podía variar; ahora va primero el último registrado.

## [0.5.0] - Fase 5: funcionalidades adicionales
### Agregado
- Gráfica de ingresos y gastos de los últimos 6 meses (Java2D).
- Metas de ahorro con barra de progreso.
- Exportación del historial.
- Ranking de estudiantes por DUTS ganados en eventos.
- Gestión de usuarios (administrador): corregir datos académicos y activar/desactivar cuentas.

### Corregido
- El ranking le decía al primer puesto "participa para subir".
- La tabla del ranking cortaba la última fila; la columna "Estado" de usuarios salía cortada.

## [0.4.0] - Fase 4: eventos
### Agregado
- Eventos UTS, Gana DUTS y Mis eventos (inscribirse y darse de baja).
- Gestionar eventos (CRUD) y entrega de recompensas en DUTS por participación.

### Corregido
- Textos cortados en la lista de inscritos ("Entregada (…") y en el tipo de evento.

## [0.3.0] - Fase 3: billetera
### Agregado
- Mi billetera con historial, filtros, registrar pago, editar nota y comprobante.
- Enviar DUTS con búsqueda del destinatario y confirmación.
- Gestionar DUTS (CRUD completo del administrador).
- Restricción por rol en Mi perfil: el estudiante solo cambia teléfono y contraseña.

### Corregido
- "Envíos recientes" ocultaba los montos; los retiros decían "Bienestar UTS".
- La tabla del administrador era más ancha que la ventana (y luego quedaba aplastada).
- El estudiante podía cambiarse el nombre, el programa y el semestre (detectado por el equipo).

## [0.2.0] - Fase 2: persistencia y primeras vistas
### Agregado
- Persistencia en archivos JSON con Gson (`RepositorioJson<T>`).
- Servicios de autenticación, billetera y eventos; datos de ejemplo.
- Login, Registro, Inicio (estudiante y administrador) y Mi perfil.

### Corregido
- NetBeans no encontraba la clase principal (se agregó `nbactions.xml`).
- "Miembro desde" mostraba la fecha de hoy en los datos de ejemplo.
- Se mostraba "-0,00" cuando no había gastos.
- Las pruebas fallaban en Windows al borrar la carpeta temporal.

## [0.1.0] - Fase 1: modelos
### Agregado
- Modelos POO, interfaces, excepciones, validaciones, hash de contraseñas y pruebas.
