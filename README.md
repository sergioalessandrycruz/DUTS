# Sandry Pay

Plataforma financiera digital para estudiantes de las **UTS** (Universitaria Tecnológica de Santander)
basada en **Dinero Digital UTS (DUTS)**: saldo, envíos entre estudiantes, promedios de gasto e ingreso,
y eventos de la universidad donde se pueden ganar DUTS.

**Versión:** 1.0.0 · Ver [CHANGELOG.md](CHANGELOG.md) · Ver [MANUAL_USUARIO.md](MANUAL_USUARIO.md)

## Tecnologías
- Java 21
- Maven (se abre directamente en Apache NetBeans)
- Swing + FlatLaf (interfaz gráfica moderna)
- Gson (persistencia en archivos JSON)
- Apache POI (exportación a Excel)
- JUnit 5 (pruebas automáticas)

## Estructura
```
src/main/java/co/edu/uts/sandrypay
├── App.java      Punto de entrada
├── modelo        Clases del dominio (Usuario, Estudiante, Administrador, Cuenta,
│                 Transaccion, Deposito, Retiro, Transferencia, RecompensaEvento,
│                 Evento, EventoGeneral, EventoConDUTS, MetaAhorro, Periodo...)
├── interfaces    Contratos (Identificable, Autenticable, Repositorio<T>,
│                 ProveedorCuentas, Reportable)
├── persistencia  RepositorioJson<T>, GsonFactory, AdaptadorPolimorfico, ExportadorExcel
├── servicio      Sistema, AutenticacionService, BilleteraService,
│                 EventoService, RankingService, DatosIniciales
├── vista         Tema (colores UTS suavizados) y ventanas
│   ├── acceso      Login y Registro
│   ├── principal   Ventana principal, Inicio, Mi billetera, Enviar DUTS,
│   │               Gestionar DUTS (CRUD), Eventos UTS, Gana DUTS, Mis eventos,
│   │               Gestionar eventos (CRUD), Usuarios, Ranking, Perfil, Comprobante
│   └── componentes Tarjeta, Avatar, Logo, BotonMenu, Formulario, Tabla, Insignia, GraficaBarras
├── excepciones   Errores propios del sistema
└── util          Seguridad (hash), validaciones, formatos, ids y registro de errores
```

## Diagrama de clases (modelo)
```mermaid
classDiagram
    class Identificable {
        <<interface>>
        +getId() String
    }
    class Autenticable {
        <<interface>>
        +verificarContrasena(String) boolean
        +cambiarContrasena(String)
    }
    class Repositorio~T~ {
        <<interface>>
        +guardar(T)
        +buscarPorId(String) Optional~T~
        +listar() List~T~
        +actualizar(T)
        +eliminar(String) boolean
    }
    class Usuario {
        <<abstract>>
        -nombres, apellidos, correo, documento
        +getRol()* Rol
        +getOpcionesMenu()* List
        +puedeEditarDatosPersonales()* boolean
    }
    class Estudiante {
        -codigoEstudiantil, programa, semestre
        -numeroCuenta
        -metaAhorro: MetaAhorro
    }
    class Administrador {
        -cargo
    }
    class Cuenta {
        -numero, saldo
        +depositar(BigDecimal)
        +retirar(BigDecimal)
    }
    class Transaccion {
        <<abstract>>
        -monto, fecha, descripcion
        +aplicar(ProveedorCuentas)*
        +revertir(ProveedorCuentas)*
        +efectoSobre(String)* BigDecimal
    }
    class Deposito
    class Retiro
    class Transferencia {
        -numeroCuentaDestino
    }
    class RecompensaEvento {
        -eventoId
    }
    class Evento {
        <<abstract>>
        -nombre, lugar, fechaHora, cupoMaximo
        -inscritos: List
        +inscribir(String)
        +darDeBaja(String)
        +otorgaDUTS()* boolean
    }
    class EventoGeneral
    class EventoConDUTS {
        -recompensa, requisito
        -recompensados: List
    }
    class RepositorioJson~T~

    Identificable <|.. Usuario
    Autenticable <|.. Usuario
    Usuario <|-- Estudiante
    Usuario <|-- Administrador
    Identificable <|.. Cuenta
    Identificable <|.. Transaccion
    Transaccion <|-- Deposito
    Transaccion <|-- Retiro
    Transaccion <|-- Transferencia
    Deposito <|-- RecompensaEvento
    Identificable <|.. Evento
    Evento <|-- EventoGeneral
    Evento <|-- EventoConDUTS
    Repositorio <|.. RepositorioJson
    Estudiante --> Cuenta : numeroCuenta
    Estudiante --> MetaAhorro
```

## Conceptos de POO aplicados
| Concepto | Dónde |
|---|---|
| Abstracción | `Usuario`, `Transaccion`, `Evento`, `PanelBase` son clases abstractas |
| Herencia | `Estudiante`/`Administrador` → `Usuario`; `RecompensaEvento` → `Deposito` → `Transaccion`; paneles → `PanelBase` |
| Polimorfismo | `aplicar()`, `efectoSobre()`, `getOpcionesMenu()` (menú distinto por rol), `puedeEditarDatosPersonales()`, `darDeBaja()` de `EventoConDUTS`, `refrescar()` de cada panel |
| Interfaces | `Repositorio<T>` (CRUD), `Identificable`, `Autenticable`, `ProveedorCuentas`, `Reportable` |
| Encapsulamiento | Atributos privados con setters que validan; el saldo solo cambia con `depositar()`/`retirar()` |
| Persistencia | `RepositorioJson<T>` guarda en `datos/*.json` y conserva el tipo real de cada objeto |
| Ingreso de información | `Validador` y formularios con validación (correo, documento, montos, contraseñas) |

## Funcionalidades
**Requeridas:** aplicación gráfica, login, registro, perfil, DUTS (CRUD), saldo actual,
promedios por semana/mes/semestre/año, enviar DUTS, ver eventos UTS, eventos con DUTS
("¿dónde puedo obtener DUTS?"), registrarse y darse de baja en eventos, eventos (CRUD),
mantenimiento (ver CHANGELOG y registro de errores).

**Adicionales:**
1. Historial de movimientos con búsqueda y filtros por periodo y tipo
2. Comprobante de cada movimiento
3. Registrar pagos hechos con DUTS
4. Bono de bienvenida de 20 DUTS al registrarse
5. Contraseñas cifradas (SHA-256 con sal) y cambio de contraseña
6. Restricción de datos por rol (el estudiante no cambia su nombre ni datos académicos)
7. Cupos limitados en eventos con barra de ocupación
8. Buscador y filtro de eventos por categoría
9. Entrega de recompensas en DUTS por participación confirmada
10. Gráfica de ingresos y gastos de los últimos 6 meses
11. Exportar movimientos a Excel con formato (estudiante y administrador)
12. Metas de ahorro con barra de progreso
13. Ranking de estudiantes por DUTS ganados en eventos
14. Gestión de usuarios: corregir datos académicos y activar/desactivar cuentas
15. Registro automático de errores en `datos/errores.log`

## Cómo ejecutar
1. Abrir la carpeta del proyecto en NetBeans (**File → Open Project**). La primera vez
   NetBeans descarga las librerías (necesita internet).
2. Clic derecho en el proyecto → **Run**.
3. Pruebas: clic derecho → **Test** (41 pruebas automáticas).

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
- [x] Fase 5: funcionalidades adicionales (gráfica, metas, ranking, usuarios)
- [x] Fase 6: exportación a Excel, mantenimiento (correcciones y registro de errores) y documentación
