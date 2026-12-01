# Manual de usuario — Sandry Pay

Sandry Pay es la billetera de **Dinero Digital UTS (DUTS)**: permite consultar el saldo, enviar DUTS
a otros estudiantes y ganar DUTS participando en eventos de la universidad.

## 1. Ingresar
1. Abre la aplicación (en NetBeans: clic derecho en el proyecto → **Run**).
2. Escribe tu correo institucional y tu contraseña y pulsa **Ingresar** (o Enter).
3. Si no tienes cuenta, pulsa **Crea tu cuenta**.

Cuentas de prueba:

| Rol | Correo | Contraseña |
|---|---|---|
| Estudiante | laura@uts.edu.co | laura123 |
| Administrador | admin@uts.edu.co | admin123 |

## 2. Registrarse
Completa nombres, apellidos, documento, teléfono, correo, código estudiantil, programa, semestre y
contraseña (mínimo 6 caracteres). Al crear la cuenta recibes **20 DUTS de bienvenida** y un número de
cuenta (por ejemplo `SP-1004`).

## 3. Estudiante
| Sección | Qué puedes hacer |
|---|---|
| **Inicio** | Ver tu saldo actual, lo que recibiste y gastaste este mes, tu meta de ahorro, tus promedios por semana, mes, semestre y año, la gráfica de los últimos 6 meses y tus últimos movimientos. |
| **Mi billetera** | Ver todo tu historial, buscar y filtrar por periodo o tipo, registrar un pago, editar la nota de un movimiento, ver su comprobante (doble clic) y **exportarlo a Excel**. |
| **Enviar DUTS** | Buscar a un compañero por correo, código o número de cuenta, escribir el monto y confirmar. Recibes un comprobante. |
| **Eventos UTS** | Ver los próximos eventos, inscribirte o darte de baja. |
| **Gana DUTS** | Ver solo los eventos que dan DUTS y su requisito. Cuando Bienestar confirma tu participación, los DUTS llegan a tu billetera. |
| **Mis eventos** | Ver los eventos en los que estás inscrito y el estado de tus recompensas. |
| **Ranking** | Ver tu puesto entre los estudiantes que más DUTS han ganado en eventos. |
| **Mi perfil** | Ver tus datos, cambiar tu teléfono y tu contraseña. El nombre, programa y semestre los corrige el administrador. |

## 4. Administrador
| Sección | Qué puedes hacer |
|---|---|
| **Inicio** | Indicadores generales y próximos eventos. |
| **Eventos UTS** | Ver los eventos como los ven los estudiantes. |
| **Gestionar eventos** | Crear, editar y eliminar eventos. Doble clic en un evento para ver sus inscritos y **dar los DUTS** a quienes participaron. |
| **Gestionar DUTS** | Cargar o descontar DUTS a un estudiante, editar o eliminar movimientos (los saldos se ajustan solos) y exportar a Excel. |
| **Usuarios** | Corregir los datos académicos de un estudiante y activar o desactivar cuentas. |
| **Ranking** | Ver la clasificación de estudiantes. |

## 5. Datos y errores
- Toda la información se guarda en la carpeta `datos/` del proyecto (archivos JSON).
- Para empezar desde cero con los datos de ejemplo, cierra la aplicación y borra la carpeta `datos/`.
- Si ocurre un error inesperado, el detalle queda en `datos/errores.log` para que el equipo lo revise.
