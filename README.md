# Sandry Pay

Plataforma financiera digital para estudiantes de las **UTS** (Universitaria Tecnológica de Santander) basada en **Dinero Digital UTS (DUTS)**.

## Tecnologías
- Java 21
- Maven (se abre directamente en Apache NetBeans)
- Swing (interfaz gráfica)
- JUnit 5 (pruebas)

## Estructura
```
src/main/java/co/edu/uts/sandrypay
├── modelo        Clases del dominio (Usuario, Estudiante, Administrador, Cuenta,
│                 Transaccion, Deposito, Retiro, Transferencia, RecompensaEvento,
│                 Evento, EventoGeneral, EventoConDUTS, Periodo...)
├── interfaces    Contratos (Identificable, Autenticable, Repositorio<T>,
│                 ProveedorCuentas, Reportable)
├── excepciones   Errores propios del sistema
└── util          Seguridad (hash de contraseñas), validaciones e ids
```

## Conceptos de POO aplicados
| Concepto | Dónde |
|---|---|
| Abstracción | `Usuario`, `Transaccion`, `Evento` son clases abstractas |
| Herencia | `Estudiante`/`Administrador` → `Usuario`; `RecompensaEvento` → `Deposito` → `Transaccion` |
| Polimorfismo | `aplicar()`, `efectoSobre()`, `getRol()`, `otorgaDUTS()`, `Periodo.inicioDe()` |
| Interfaces | `Repositorio<T>`, `Identificable`, `Autenticable`, `ProveedorCuentas`, `Reportable` |
| Encapsulamiento | Atributos privados con setters que validan; el saldo solo cambia con `depositar()`/`retirar()` |

## Cómo ejecutar
1. Abrir la carpeta del proyecto en NetBeans (**File → Open Project**).
2. Clic derecho en el proyecto → **Run**.
3. Pruebas: clic derecho → **Test**.

## Avance
- [x] Fase 1: modelos, interfaces, validaciones y pruebas
- [ ] Fase 2: persistencia y servicios
- [ ] Fase 3: interfaz gráfica (login, registro, perfil)
- [ ] Fase 4: billetera DUTS, transferencias y promedios
- [ ] Fase 5: eventos
- [ ] Fase 6: funcionalidades adicionales
- [ ] Fase 7: mantenimiento y documentación
