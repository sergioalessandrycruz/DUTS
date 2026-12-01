# Sandry Pay

Plataforma financiera digital para estudiantes de las **UTS** (Universitaria Tecnológica de Santander) basada en **Dinero Digital UTS (DUTS)**.

## Tecnologías
- Java 21
- Maven (se abre directamente en Apache NetBeans)
- Swing + FlatLaf (interfaz gráfica moderna)
- Gson (persistencia en archivos JSON)
- JUnit 5 (pruebas)

## Estructura
```
src/main/java/co/edu/uts/sandrypay
├── App.java      Punto de entrada
├── modelo        Clases del dominio (Usuario, Estudiante, Administrador, Cuenta,
│                 Transaccion, Deposito, Retiro, Transferencia, RecompensaEvento,
│                 Evento, EventoGeneral, EventoConDUTS, Periodo...)
├── interfaces    Contratos (Identificable, Autenticable, Repositorio<T>,
│                 ProveedorCuentas, Reportable)
├── persistencia  RepositorioJson<T>, GsonFactory, AdaptadorPolimorfico
├── servicio      Sistema, AutenticacionService, BilleteraService,
│                 EventoService, DatosIniciales
├── vista         Tema (colores UTS suavizados) y ventanas
│   ├── acceso      Login y Registro
│   ├── principal   Ventana principal, Inicio, Mi billetera, Enviar DUTS,
│   │               Gestionar DUTS (CRUD), Eventos UTS, Gana DUTS, Mis eventos,
│   │               Gestionar eventos (CRUD), Perfil, Comprobante
│   └── componentes Tarjeta, Avatar, Logo, BotonMenu, Formulario, Tabla
├── excepciones   Errores propios del sistema
└── util          Seguridad (hash), validaciones, formatos e ids
```

## Conceptos de POO aplicados
| Concepto | Dónde |
|---|---|
| Abstracción | `Usuario`, `Transaccion`, `Evento`, `PanelBase` son clases abstractas |
| Herencia | `Estudiante`/`Administrador` → `Usuario`; `RecompensaEvento` → `Deposito` → `Transaccion`; paneles → `PanelBase` |
| Polimorfismo | `aplicar()`, `efectoSobre()`, `getOpcionesMenu()` (menú distinto por rol), `refrescar()` de cada panel |
| Interfaces | `Repositorio<T>` (CRUD), `Identificable`, `Autenticable`, `ProveedorCuentas`, `Reportable` |
| Encapsulamiento | Atributos privados con setters que validan; el saldo solo cambia con `depositar()`/`retirar()` |
| Persistencia | `RepositorioJson<T>` guarda en `datos/*.json` y conserva el tipo real de cada objeto |

## Cómo ejecutar
1. Abrir la carpeta del proyecto en NetBeans (**File → Open Project**).
2. Clic derecho en el proyecto → **Run**.
3. Pruebas: clic derecho → **Test**.

La primera vez se crean datos de ejemplo en la carpeta `datos/`. Cuentas de prueba:

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@uts.edu.co | admin123 |
| Estudiante | laura@uts.edu.co | laura123 |
| Estudiante | andres@uts.edu.co | andres123 |
| Estudiante | maria@uts.edu.co | maria123 |

Para empezar con datos limpios, borrar la carpeta `datos/`.

## Avance
- [x] Fase 1: modelos, interfaces, validaciones y pruebas
- [x] Fase 2: persistencia JSON, servicios, login, registro, inicio y perfil
- [x] Fase 3: billetera DUTS (CRUD), enviar DUTS e historial
- [x] Fase 4: eventos (ver, inscribirse, darse de baja, CRUD, recompensas en DUTS)
- [ ] Fase 5: funcionalidades adicionales
- [ ] Fase 6: mantenimiento y documentación
