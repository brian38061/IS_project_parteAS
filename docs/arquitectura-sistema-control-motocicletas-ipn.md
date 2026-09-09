# Arquitectura del Sistema de Control y Registro de Entrada/Salida de Motocicletas del IPN

**Ámbito inicial:** Escuela Superior de Cómputo (ESCOM).  
**Versión:** propuesta arquitectónica inicial.  
**Estado:** diseño funcional y técnico; no incluye código de aplicación.

## Criterio de lectura

Los elementos descritos como **Requisito confirmado** provienen del prompt base. Los que aparecen como **Requerimiento pendiente de definición** requieren validación con el IPN, seguridad y responsables operativos. Las decisiones marcadas como **Recomendación arquitectónica** son propuestas para cerrar esos vacíos sin presentarlas como hechos institucionales.

## 1. Resumen ejecutivo del sistema

Se propone una plataforma central para registrar, validar y auditar el movimiento de motocicletas autorizadas dentro de una unidad académica. El núcleo del sistema será una **sesión de acceso**: una entrada abre una estancia y una salida válida la cierra. Cada operación relacionará usuario, motocicleta, sede, punto de acceso, personal de seguridad, fecha/hora de servidor y resultado.

La solución estará formada por:

- aplicación Android para propietarios y personal de seguridad, con experiencias separadas por rol;
- panel web administrativo y operativo;
- API REST segura;
- backend como monolito modular;
- base de datos relacional;
- bitácora de negocio, auditoría técnica y módulo de incidencias;
- notificaciones desacopladas para permitir agregar canales posteriormente.

**Recomendación arquitectónica:** iniciar con un monolito modular, una base de datos relacional y despliegue sencillo. Esta estructura permite entregar el proyecto académico con complejidad controlada y separar componentes más adelante si el volumen, la disponibilidad o las integraciones lo justifican.

## 2. Alcance funcional

### Incluido en el alcance inicial

1. Registro y autenticación de estudiantes y trabajadores.
2. Validación o aprobación de cuentas.
3. Registro de una o varias motocicletas por usuario, sujeto a autorización.
4. Emisión, consulta, revocación y validación de credenciales QR.
5. Registro de entradas y salidas desde puntos físicos.
6. Consulta de motocicletas actualmente dentro.
7. Historial individual y general con permisos.
8. Gestión de incidencias, alertas y auditoría.
9. Dashboard operativo y reportes filtrables/exportables.
10. Administración de usuarios, motocicletas, roles, sedes, puntos y parámetros.

### Fuera de alcance o diferido

- integración con sistemas institucionales del IPN no proporcionados;
- control automático de barreras, torniquetes o cámaras;
- reconocimiento automático de placas o rostro;
- pagos, multas o gestión vehicular externa;
- modo offline que autorice accesos sin validación reciente del servidor.

**Requerimiento pendiente de definición:** reglas exactas de autorización, documentos probatorios, límites de motocicletas, horarios, accesos permitidos, retención de datos, responsables de aprobación y procedimiento de contingencia física.

## 3. Actores

| Actor | Responsabilidades y alcance |
|---|---|
| Estudiante | Registrar cuenta y motocicleta, presentar QR y consultar únicamente sus accesos. |
| Trabajador | Funciones del estudiante, con datos institucionales de trabajador configurables. |
| Personal de seguridad | Escanear QR, validar identidad/motocicleta, registrar entrada/salida e incidencias. |
| Administrador | Gestionar usuarios, motocicletas, accesos, incidencias, reportes y configuración delegada. |
| Superadministrador | Administrar roles, permisos, sedes, parámetros globales y controles de seguridad. |
| Auditor/consulta | Consultar trazabilidad y reportes autorizados, sin modificar operación. |
| Sistema | Aplicar reglas, generar eventos, alertas, auditoría y notificaciones. |

**Recomendación arquitectónica:** modelar permisos independientes de roles. Así, una unidad puede tener un rol operativo limitado y otra uno con funciones adicionales sin duplicar lógica.

## 4. Arquitectura general

### Capas

1. **Clientes:** app Android del propietario, app Android en modo seguridad y panel web.
2. **Entrada:** HTTPS, autenticación, rate limiting y validación de solicitudes.
3. **Aplicación:** casos de uso transaccionales para registro, QR y control de accesos.
4. **Dominio:** reglas de autorización, estados, concurrencia e idempotencia.
5. **Persistencia:** base relacional, almacenamiento de archivos y cola/outbox de eventos.
6. **Operación:** logs, métricas, respaldos, auditoría y monitoreo.

### Decisión sobre la experiencia de seguridad

**Recomendación:** una sola app Android con módulos y navegación condicionados por permisos, pero con un modo de seguridad visualmente especializado. Esto reduce duplicación de autenticación, despliegue y mantenimiento. El usuario propietario no verá el lector ni las acciones de seguridad. Si posteriormente el IPN exige distribución, el mismo backend podrá soportar una app de seguridad separada sin cambiar el dominio.

## 5. Diagrama de arquitectura de alto nivel

```text
[App propietario]       [App seguridad]       [Panel web]
        \                    |                    /
         \                   |                   /
                  [API HTTPS / Backend]
                           |
       +-------------------+-------------------+
       |                   |                   |
 [Auth y RBAC]     [Accesos y QR]      [Reportes/Auditoría]
       |                   |                   |
       +-------------[Base relacional]---------+
                           |
             [Outbox / notificaciones / archivos]
                           |
              [Logs, métricas, respaldos y alertas]
```

No se permite conexión directa de ningún cliente a la base de datos. El catálogo se inicializa únicamente con ESCOM; la expansión a Zacatenco queda preparada, pero fuera del alcance actual.

## 6. Arquitectura del backend

El backend será un monolito modular con límites internos claros. Cada módulo expondrá casos de uso, validaciones, repositorios y eventos; no deberá modificar tablas de otro módulo sin pasar por una interfaz o servicio de dominio.

### Módulos

- **Auth:** registro, login, sesiones, recuperación futura y revocación.
- **Users:** perfil, estado, tipo institucional y aprobación.
- **Motorcycles:** alta, cambios controlados, estado y relación con usuario.
- **QR:** emisión, rotación, revocación y validación.
- **Access Control:** sesiones de acceso, entradas, salidas y puntos.
- **Incidents:** clasificación, seguimiento y resolución.
- **Alerts:** severidad, reglas y destinatarios.
- **Notifications:** entrega por canales desacoplados.
- **Reports:** consultas paginadas, agregados y exportaciones.
- **Audit:** eventos administrativos y de seguridad inmutables.
- **Configuration:** sedes, horarios, parámetros y catálogos.
- **Devices:** dispositivos autorizados y última actividad, si se activa.

### Flujo interno de una operación crítica

Controller/API → autorización → caso de uso → transacción de dominio → persistencia → auditoría/evento → respuesta segura. La interfaz nunca decide por sí sola si una entrada o salida es válida.

## 7. Arquitectura del panel administrativo

El panel será una aplicación web responsive orientada a operación, con sidebar, topbar, breadcrumbs, filtros persistentes, tablas paginadas, modales de confirmación y mensajes comprensibles.

Módulos visuales agrupados para que el portal funcione como centro de control:

- **Dashboard:** indicadores operativos y estado general.
- **Operación:** lector QR, **Movimientos** y **Dentro ahora**, como páginas independientes con filtros y KPIs consistentes.
- **Mi espacio:** **Mi acceso**, que concentra QR temporal y actividad propia; Motocicletas queda aquí para propietarios.
- **Gestión:** Personas, Motocicletas e Incidencias para perfiles administrativos.
- **Capas administrativas:** reportes, auditoría, alertas y configuración se conservan como capacidades del backend y pueden exponerse en una segunda iteración sin inflar la navegación diaria.

Las vistas `/admin/accesses` (**Movimientos**) y `/admin/inside` (**Dentro ahora**) se presentan como páginas independientes y comparten el mismo patrón de filtros y KPIs. La ruta `/me/history` sigue resolviéndose para compatibilidad, pero permanece integrada en `me/qr?view=history`.

El panel debe ocultar acciones sin permiso, pero la API debe volver a validar rol, permiso, ámbito de sede y propiedad. Las consultas de alto volumen usarán filtros y paginación del servidor.

## 8. Arquitectura detallada de la app móvil

### Experiencia del propietario

Inicio → estado actual y botón grande **Mi acceso** → QR y actividad propia → motocicletas → perfil/notificaciones.

La pantalla inicial debe mostrar si está fuera o dentro, la hora de entrada cuando corresponda y la motocicleta activa. El QR no debe estar oculto detrás de varios menús.

### Contrato compartido con Android

La app Android no accede directamente a MySQL. Consume `api/mobile/index.php?action=...` sobre HTTPS, usando sesión Bearer por dispositivo. El mismo backend valida permisos, sede ESCOM, estado de la cuenta, motocicleta autorizada, punto activo, evidencias e idempotencia que utiliza el portal web.

### Experiencia de seguridad

Inicio → lector QR → resultado compacto → confirmar entrada/salida → resultado. Debe mostrar nombre, tipo de usuario, motocicleta, placa, estado y motivo de bloqueo cuando aplique; no debe mostrar datos personales innecesarios.

### Principios de interfaz

- operación normal en “escanear → verificar → confirmar”;
- indicadores con icono, texto y color, sin depender solo del color;
- estados de carga, sin conexión, sesión expirada, permiso denegado y operación duplicada;
- confirmación explícita para movimientos;
- protección contra capturas del QR cuando el sistema operativo lo permita, sin considerarlo control suficiente;
- mínimo almacenamiento local de información sensible.

## 9. Flujo de registro del usuario

1. Seleccionar estudiante o trabajador.
2. Capturar datos personales mínimos.
3. Capturar identificador institucional configurable.
4. Capturar correo, teléfono y credenciales.
5. Aceptar aviso de privacidad y condiciones.
6. Verificar correo o segundo factor si se habilita.
7. Crear cuenta en estado `PENDING_REVIEW` o `ACTIVE`, según la política aprobada.
8. Registrar evento de auditoría.
9. Notificar resultado.

**Requerimiento pendiente de definición:** campos obligatorios, documentos, verificación de correo, validación institucional y quién aprueba.

**Recomendación arquitectónica:** soportar desde el inicio los estados `PENDING_REVIEW`, `ACTIVE`, `SUSPENDED`, `REJECTED` y `DELETED/ANONYMIZED`. No activar QR operativo hasta que la cuenta y al menos una motocicleta estén autorizadas.

## 10. Flujo de registro de motocicleta

1. Usuario autenticado solicita alta.
2. Captura placa, marca, modelo, color, año opcional y características.
3. Adjunta fotografía solo si la política lo requiere.
4. El backend valida formato, duplicidad y propiedad.
5. La motocicleta queda pendiente o activa según las reglas.
6. Se registra auditoría y se notifica el resultado.

Los cambios de placa y otros identificadores críticos deben generar historial y, preferentemente, requerir revisión administrativa. La relación debe permitir múltiples usuarios autorizados en el futuro, aunque el alcance inicial puede limitarla a un propietario.

## 11. Sistema de generación y validación de QR

### Contenido

El QR contendrá únicamente un identificador opaco aleatorio, no nombre, correo, placa ni datos institucionales. El servidor conservará una representación protegida/hash del secreto, su estado, fechas y usuario asociado.

### Ciclo de vida

`ISSUED → ACTIVE → ROTATED/REVOKED → EXPIRED`.

Revocar inmediatamente el QR al suspender una cuenta, eliminar la autorización o detectar compromiso. La emisión, revocación y consulta se auditan.

### Estático frente a dinámico

**Recomendación inicial:** QR estático seguro, combinado con validación online obligatoria, expiración de sesión del guardia, control de dispositivo, rate limiting y confirmación de motocicleta. Es adecuado para un proyecto académico y evita que una rotación frecuente falle por conectividad.

**Evolución recomendada:** QR dinámico con token de corta vigencia para escenarios de mayor riesgo. No debe introducirse como sustituto de la verificación de servidor.

La captura de pantalla es un riesgo conocido del QR estático. Mitigaciones: mostrar estado en tiempo real, invalidar cuentas suspendidas, registrar dispositivo/guardia, limitar intentos, detectar patrones anómalos y exigir coincidencia física de motocicleta.

## 12. Flujo completo de entrada

1. Guardia inicia sesión y selecciona sede/punto.
2. Escanea QR.
3. API valida formato, credencial, cuenta, sede, rol y motocicletas autorizadas.
4. API obtiene estado actual y determina si existe sesión abierta.
5. Si hay varias motocicletas, el guardia selecciona o confirma la correcta.
6. Se muestra resumen mínimo.
7. Guardia confirma.
8. El backend abre una sesión de acceso dentro de una transacción.
9. Se registra auditoría, bitácora y métricas.
10. La app muestra folio y estado final.

La fecha/hora de entrada, usuario operador, sede y punto se asignan en servidor. Una entrada no puede abrirse si la motocicleta ya tiene una sesión activa o si la cuenta/autorización no está vigente.

## 13. Flujo completo de salida

1. Guardia inicia o mantiene una sesión autorizada.
2. Escanea el QR.
3. API valida credencial y cuenta.
4. Busca la sesión abierta de esa motocicleta/usuario.
5. Muestra motocicleta, placa parcialmente protegida si corresponde, hora de entrada y punto.
6. Guardia valida físicamente y confirma.
7. El backend cierra la sesión en una transacción.
8. Registra fecha/hora de salida, punto, operador, auditoría y bitácora.
9. La app muestra el cierre.

Si no existe una sesión abierta, la salida se rechaza y se crea una incidencia según la política. Una salida nunca se crea como movimiento independiente sin relación con una entrada válida.

## 14. Modelo de estados

### Cuenta

`PENDING_REVIEW → ACTIVE → SUSPENDED → ACTIVE` y `REJECTED/ANONYMIZED` como estados terminales o controlados.

### Motocicleta

`PENDING → ACTIVE → SUSPENDED/INACTIVE`.

### QR

`ISSUED → ACTIVE → REVOKED/EXPIRED`.

### Sesión de acceso

`OPEN → CLOSED`.

`OPEN → INCIDENT` cuando exista una anomalía que requiera seguimiento; la sesión no debe reinterpretarse para ocultar el hecho original. `BLOCKED` corresponde al intento rechazado, no a una sesión de acceso creada.

### Reglas esenciales

`NO_DENTRO + entrada válida = DENTRO`; `DENTRO + salida válida = NO_DENTRO`. Estados imposibles deben rechazarse en backend y base de datos cuando sea viable.

## 15. Manejo de incidencias

Tipos iniciales: QR inválido, QR revocado/bloqueado, cuenta suspendida, motocicleta no registrada, salida sin entrada, inconsistencia de motocicleta, intento repetido, entrada sin salida y reporte libre de seguridad.

Cada incidencia tendrá tipo, severidad, descripción, usuario/motocicleta opcionales, operador, sede, punto, fecha de apertura, estado (`OPEN`, `IN_REVIEW`, `RESOLVED`, `CANCELLED`), responsable, resolución y fecha de cierre.

Una incidencia no debe eliminar el evento original. Las correcciones se harán mediante eventos compensatorios, con motivo y autorización.

## 16. Alertas y notificaciones

### Severidad

- **Informativa:** operación registrada, aprobación, salida exitosa.
- **Preventiva:** intentos repetidos, QR próximo a expirar, estancia inusualmente larga.
- **Crítica:** QR revocado repetidamente, cuenta suspendida intentando entrar, patrón de fraude o fallo operativo.

### Diseño

El backend publicará eventos internos en una outbox transaccional. Un procesador de notificaciones decidirá destinatario, canal, reintentos y deduplicación. Canales iniciales: bandeja interna y notificación móvil; correo queda preparado pero no se asume habilitado.

## 17. Reportes y dashboard

### Dashboard operativo

Entradas del día, salidas del día, motocicletas dentro, incidencias abiertas, usuarios/motocicletas activas, actividad reciente y distribución por hora/punto. Las métricas en tiempo casi real se distinguirán de reportes históricos mediante hora de última actualización.

### Reportes

Entradas, salidas, accesos por usuario/motocicleta/tipo, dentro de instalaciones, incidencias, puntos de acceso y histórico completo. Todos deben soportar rango de fechas, sede, punto, estado, búsqueda y paginación.

Exportación recomendada: CSV/Excel para análisis; PDF solo para reportes resumidos o formales. Las exportaciones deben respetar permisos, registrar auditoría y limitar rangos grandes o ejecutarse en segundo plano.

## 18. Modelo de roles y permisos

RBAC con permisos atómicos y alcance por sede. Ejemplos:

`user.view`, `user.manage`, `motorcycle.view`, `motorcycle.manage`, `qr.view`, `qr.revoke`, `qr.scan`, `access.entry`, `access.exit`, `incident.view`, `incident.manage`, `reports.view`, `reports.export`, `audit.view`, `configuration.manage`, `role.manage`.

Además del rol, cada autorización debe evaluar: cuenta activa, sede permitida, relación con el registro, dispositivo autorizado cuando aplique y estado de la operación.

## 19. Arquitectura de seguridad

- HTTPS obligatorio y secretos fuera del repositorio.
- Contraseñas con hash adaptativo seguro; nunca texto plano.
- Tokens de corta duración, renovación controlada y revocación.
- Rate limiting, bloqueo progresivo y registro de intentos anómalos.
- Validación server-side, consultas parametrizadas y protección XSS/CSRF en web.
- CORS restrictivo y políticas de contenido apropiadas.
- Validación de archivos por tipo, tamaño, extensión y almacenamiento fuera del área ejecutable.
- Mínimo privilegio y separación de funciones.
- Cifrado en tránsito y protección de respaldos.
- Minimización y retención documentada de datos personales.
- No incluir credenciales, tokens completos ni información sensible en logs.
- Pruebas contra IDOR, manipulación de parámetros, inyección y escalamiento de privilegios.

La seguridad física sigue dependiendo del procedimiento del guardia: el QR es una credencial de identificación, no prueba única de posesión de la motocicleta.

## 20. Modelo conceptual de base de datos

La entidad central recomendada es `access_sessions`, en vez de separar entradas y salidas como entidades independientes. Contiene la entrada y, cuando ocurre, la salida relacionada. Esto simplifica la regla “una salida cierra una entrada” y la consulta de activos.

Entidades conceptuales:

`academic_units`, `users`, `user_types`, `roles`, `permissions`, `user_roles`, `motorcycles`, `user_motorcycles`, `qr_credentials`, `access_points`, `access_sessions`, `incidents`, `alerts`, `notifications`, `audit_logs`, `auth_sessions`, `devices`, `outbox_events` y catálogos configurables.

Las tablas deben usar identificadores internos no predecibles para exposición externa, campos de estado controlados, timestamps de servidor y `created_at/updated_at`. Las fechas de negocio se conservarán con zona horaria normalizada y presentación local configurada por sede.

## 21. Diagrama entidad-relación

```text
[academic_units] 1──N [access_points]
        │ 1──N
      [users] N──M [roles] N──M [permissions]
        │ 1──N                 │
        │                      └──[audit_logs]
        ├──N [user_motorcycles] N──1 [motorcycles]
        ├──N [qr_credentials]
        ├──N [auth_sessions]
        ├──N [devices]
        ├──N [access_sessions] N──1 [access_points] (entrada)
        │                         └──1 [access_points] (salida, opcional)
        ├──N [incidents] N──1 [motorcycles] (opcional)
        ├──N [alerts]
        └──N [notifications]

[access_sessions] 1──N [incidents]
[outbox_events] ──> [notifications]
```

## 22. Entidades principales y responsabilidad

| Entidad | Responsabilidad |
|---|---|
| academic_units | Sede/unidad y configuración territorial. |
| users | Identidad, estado, tipo y datos mínimos del usuario. |
| user_types | Catálogo estudiante/trabajador y futuros tipos. |
| roles/permissions | Autorización administrativa y operativa. |
| motorcycles | Datos identificadores y estado de la motocicleta. |
| user_motorcycles | Propiedad/autorización y vigencia de la relación. |
| qr_credentials | Credencial opaca, hash, estado, rotación y revocación. |
| access_points | Caseta, estacionamiento u otro punto físico. |
| access_sessions | Entrada, estancia activa, salida y operador. |
| incidents | Anomalías y resolución. |
| alerts | Eventos que requieren atención según severidad. |
| notifications | Entregas por canal y estado de envío. |
| audit_logs | Quién hizo qué, cuándo, sobre qué y con qué resultado. |
| auth_sessions | Sesiones/tokens revocables. |
| devices | Dispositivo autorizado, versión y actividad. |
| outbox_events | Eventos transaccionales pendientes de procesamiento. |

## 23. Relaciones entre tablas

- Una unidad tiene muchos usuarios, puntos y configuraciones.
- Un usuario puede tener varias motocicletas mediante `user_motorcycles`.
- Un usuario puede tener una o más credenciales históricas, pero solo las vigentes permitidas.
- Una sesión de acceso pertenece a una motocicleta, usuario, unidad y operador.
- Una sesión puede tener un punto de entrada y un punto de salida distintos.
- Una salida se representa en la misma sesión y nunca como fila huérfana.
- Incidencias y auditoría referencian la entidad afectada cuando exista, conservando también un resumen inmutable.
- Roles y permisos son muchos a muchos.

## 24. Índices recomendados

Índices compuestos o individuales para:

- hash/identificador de QR;
- correo e identificador institucional normalizados;
- placa normalizada;
- `access_sessions` por unidad, estado y fecha de entrada;
- sesiones abiertas por motocicleta y por usuario;
- entradas/salidas por rango temporal y punto;
- incidencias por estado, severidad, unidad y fecha;
- auditoría por entidad, actor y fecha;
- notificaciones por destinatario y estado.

La base debe validar unicidad solo en el alcance correcto: por ejemplo, placa vigente dentro de la política definida, no necesariamente para cada registro histórico.

## 25. Restricciones de integridad

- Claves foráneas con reglas de borrado controladas.
- Estados definidos por catálogo o restricción, nunca valores libres.
- QR y credenciales con unicidad de hash.
- Correo/identificador institucional normalizados y únicos cuando la política lo confirme.
- Una sola sesión abierta por motocicleta, respaldada por índice único parcial/funcional o estrategia transaccional equivalente.
- `exit_at` y `exit_point_id` obligatorios solo cuando la sesión esté cerrada.
- Salida posterior a entrada y perteneciente a la misma sesión.
- Motocicleta, usuario y autorización activos al abrir una entrada.
- Transacciones para entrada, salida, incidente y auditoría.
- Historial lógico: no borrar movimientos operativos; usar revocación, inactivación o anonimización controlada.

## 26. Diseño conceptual de API REST

La API será versionada, orientada a recursos y con respuestas uniformes. Cada operación devolverá un identificador de correlación. Errores expondrán código funcional, mensaje para usuario y detalles de validación sin revelar internals.

Reglas: JSON sobre HTTPS, paginación server-side, filtros allowlist, ordenamiento permitido explícitamente, límites de tamaño, validación de content type y contratos documentados. Los endpoints de escritura crítica aceptarán una clave de idempotencia.

## 27. Endpoints principales

La primera integración móvil ya está disponible en `api/mobile/index.php?action=...`. El endpoint usa JSON para consultas y JSON o multipart para operaciones con evidencias.

| Acción | Método | Permiso o propósito |
|---|---|---|
| `health` | GET | Estado público del servicio y alcance ESCOM. |
| `login` | POST | Correo, contraseña, `device_identifier` y versión de app; entrega Bearer token por 30 días. |
| `logout` | POST | Revoca el token del dispositivo. |
| `me` | GET | Perfil y permisos efectivos. |
| `qr` | GET | Credencial QR temporal y motocicletas activas. |
| `motorcycles` | GET | Motocicletas asociadas al propietario. |
| `history` | GET | Historial propio de accesos. |
| `points` | GET | Puntos activos de ESCOM. |
| `validate_qr` | POST | Validación para seguridad y estado de la estancia. |
| `entry` | POST multipart | Abre una entrada con motocicleta, punto, folio idempotente y fotos de moto/placa. |
| `exit` | POST multipart | Cierra una estancia con punto, folio idempotente y evidencia opcional. |
| `incidents` | POST multipart/JSON | Reporta una incidencia con evidencias opcionales. |
| `inside` | GET | Lista de motocicletas dentro para personal autorizado. |

Todas las acciones protegidas requieren `Authorization: Bearer <token>`. La API no expone conexión directa a MySQL y vuelve a validar permisos, cuenta activa, alcance ESCOM y reglas de acceso.

## 28. Autenticación de API

La implementación actual usa un access token aleatorio, almacenado únicamente como hash en `api_tokens`, revocable por dispositivo y con expiración de 30 días. Android debe guardarlo en almacenamiento seguro y enviarlo como Bearer token. Cada request protegido valida expiración, revocación, usuario, rol, permiso, sede ESCOM y estado de la entidad.

El logout revoca la sesión. Cambio de contraseña, suspensión y sospecha de compromiso deben poder revocar sesiones y QR. La recuperación de contraseña y MFA quedan como capacidades preparadas.

## 29. Arquitectura interna de Android

Capas recomendadas:

- **UI:** Jetpack Compose, navegación y estados de pantalla.
- **ViewModel/presentación:** estado observable y eventos de usuario.
- **Dominio:** casos de uso como `ScanQr`, `RegisterEntry`, `RegisterExit`, `LoadHistory`.
- **Datos:** cliente HTTP, repositorios, almacenamiento seguro y caché limitada.
- **Infraestructura:** cámara/lector QR, conectividad, notificaciones y registro técnico.

El modo se determina por permisos del backend. La app no debe incrustar reglas de autorización ni secretos del sistema. Las operaciones de seguridad requieren reautenticación o sesión operativa vigente según riesgo.

## 30. Manejo de conectividad

La app mostrará estado de conexión, timestamp de última sincronización y acciones disponibles. Usará timeouts, reintentos con backoff y claves de idempotencia. El caché servirá para mejorar UX, no para decidir accesos.

Se distinguirán errores de red, servidor, sesión, validación y permiso. Ningún mensaje mostrará SQL, stack trace, tokens o rutas internas.

## 31. Estrategia ante pérdida de Internet

**Recomendación inicial:** no autorizar nuevas entradas/salidas en modo offline. Permitir mostrar al propietario el último QR y una pantalla de contingencia, pero el guardia deberá seguir el procedimiento físico definido y capturar la incidencia para regularización posterior.

**Requerimiento pendiente de definición:** si el IPN necesita continuidad operativa sin red.

Si se aprueba un modo offline en el futuro, deberá limitarse a dispositivos previamente autorizados, ventanas de vigencia, listas firmadas y operaciones auditables; no debe convertirse en una copia local modificable de la base.

## 32. Concurrencia

Entrada y salida se ejecutarán en transacción. Al abrir una entrada, el backend bloqueará o verificará atómicamente la motocicleta/sesión y aplicará la restricción de una sesión abierta. Al cerrar, bloqueará la sesión abierta y comprobará que siga abierta.

Ante dos guardias simultáneos, solo una transacción debe confirmar; la otra recibirá resultado funcional de duplicidad o estado ya cambiado. Los tiempos de espera y reintentos deben ser acotados.

## 33. Idempotencia

Toda escritura crítica recibe `Idempotency-Key` asociada al operador, dispositivo y operación. El backend conserva el resultado por una ventana definida y devuelve el mismo resultado ante reintento seguro.

**Requerimiento pendiente de definición:** duración de la ventana y política de almacenamiento.

La idempotencia complementa, pero no sustituye, las restricciones de base de datos y las transacciones.

## 34. Auditoría y trazabilidad

Se auditarán login/logout, altas/cambios/suspensiones, emisión/revocación de QR, altas/cambios de motocicleta, entradas, salidas, incidencias, exportaciones, cambios de permisos y configuración.

Cada evento conservará actor, fecha de servidor, unidad, dispositivo/IP cuando sea permitido, acción, entidad, identificador, resultado, correlación y cambios antes/después mínimos. La auditoría debe ser append-only para usuarios operativos y accesible solo a permisos autorizados.

## 35. Estrategia de logs

Separar:

- **Logs técnicos:** errores de API, rendimiento, base de datos, autenticación fallida y sincronización.
- **Bitácora de negocio:** resultado de escaneo, entrada, salida e incidencia.
- **Auditoría:** acciones administrativas y cambios de seguridad.

Usar niveles, correlación, redacción de datos sensibles y retención definida. Nunca guardar contraseña, token completo, QR en claro, fotografías innecesarias ni payloads personales completos por defecto.

## 36. Respaldos

**Recomendación inicial:** respaldo automático diario completo y respaldos incrementales/binlog conforme a la capacidad disponible; conservar copias cifradas separadas del servidor principal. La auditoría debe respaldarse con la misma prioridad que los datos operativos.

Definir RPO/RTO, retención, responsable, restauración y prueba periódica. Un respaldo no se considera válido hasta comprobar que puede restaurarse en un entorno aislado.

**Requerimiento pendiente de definición:** objetivos RPO/RTO, retención legal y ubicación aprobada.

## 37. Escalabilidad hacia otras unidades del IPN

Desde el primer diseño, cada usuario, motocicleta, acceso, incidencia y configuración debe tener `academic_unit_id` cuando aplique. Los roles pueden tener alcance global o por sede. Los puntos y horarios deben ser configurables.

No codificar Zacatenco como constante de negocio. La expansión futura puede usar una base compartida con aislamiento lógico; si los requisitos de volumen o gobierno lo exigen, se evaluará separación física posteriormente.

## 38. Estrategia de pruebas

- **Funcionales:** registro, aprobación, login, QR, motocicleta, entrada, salida, historial, incidencias y reportes.
- **API/integración:** app↔API, panel↔API, backend↔base, notificaciones y archivos.
- **Seguridad:** fuerza bruta, SQL Injection, XSS, CSRF, IDOR, escalamiento, QR manipulado/revocado y exposición de datos.
- **Concurrencia:** dos entradas, dos salidas y entrada/salida simultánea.
- **Rendimiento:** validación QR, escritura de acceso, dashboard, búsqueda y exportación.
- **Usabilidad:** flujo de guardia con pocos pasos, contraste, mensajes y accesibilidad.
- **Recuperación:** restauración de respaldo, servidor no disponible, expiración y reintentos.

## 39. Casos de prueba críticos

1. Entrada normal: crea una sesión abierta.
2. Salida normal: cierra la misma sesión.
3. Doble entrada: la segunda es rechazada sin duplicar.
4. Salida sin entrada: se rechaza y genera incidencia según política.
5. QR inexistente: respuesta controlada y auditoría.
6. QR manipulado: no revela datos y no crea acceso.
7. Usuario suspendido: bloquea entrada y alerta.
8. Motocicleta suspendida: bloquea operación.
9. Dos lecturas simultáneas: solo una confirma.
10. Pérdida de conexión durante registro: reintento idempotente.
11. Varias motocicletas: obliga selección/confirmación correcta.
12. Consulta de otro usuario: denegada por autorización.
13. Usuario sin permiso: no puede registrar entrada aunque conozca el endpoint.
14. Administrador sin permiso: función no visible y rechazada por API.

## 40. Propuesta de stack tecnológico

### Selección recomendada

- **Backend:** PHP con Laravel, por compatibilidad con el entorno XAMPP del proyecto, estructura modular, autenticación, validación y ecosistema académico accesible.
- **Base de datos:** MariaDB/MySQL inicialmente; PostgreSQL es una alternativa válida si el equipo prioriza restricciones avanzadas y despliegue independiente de XAMPP.
- **Android:** Kotlin, Jetpack Compose, arquitectura por capas, almacenamiento seguro y lector QR mediante una biblioteca mantenida.
- **Panel web:** Vue 3 con TypeScript o Blade/Livewire si se busca reducir JavaScript. Para un panel con filtros y tablas interactivos, se recomienda Vue.
- **Archivos:** almacenamiento privado local en desarrollo y objeto compatible con S3 en producción.
- **Cola:** proceso de cola del framework para notificaciones/exportaciones; inicialmente puede ejecutarse en el mismo servidor.
- **Pruebas/API:** PHPUnit/Pest, pruebas de integración y herramienta de contrato HTTP.

### Alternativas

Node.js/TypeScript ofrece un stack uniforme, pero agrega decisiones de framework y operación. Java/Spring es robusto, pero puede ser excesivo para el alcance académico. PostgreSQL es técnicamente excelente, pero MariaDB/MySQL reduce fricción con XAMPP. La elección definitiva debe considerar experiencia del equipo y restricciones de infraestructura.

**Requerimiento pendiente de definición:** lenguajes obligatorios del curso, versión de Android mínima, hosting y conocimientos del equipo.

## 41. Arquitectura de despliegue

### Desarrollo

App Android/emulador y navegador → servidor local Apache/Nginx → backend → MariaDB/MySQL local. No se deben subir secretos reales al repositorio.

### Producción recomendada

Internet/red institucional → firewall/WAF → proxy HTTPS → aplicación web/API → base de datos privada. El almacenamiento y trabajador de cola se mantienen fuera de acceso público. Logs, métricas, respaldos y alertas se centralizan.

La primera versión puede desplegarse en una VM administrada; separar API, trabajador y base solo cuando las necesidades lo justifiquen. La base no debe exponerse directamente a Internet.

## 42. Riesgos del proyecto

| Riesgo | Mitigación |
|---|---|
| QR copiado | Validación online, revocación, control de operador/dispositivo y verificación física. |
| Reglas institucionales ambiguas | Taller de requerimientos y catálogos configurables. |
| Pérdida de red | Procedimiento de contingencia y no autorizar offline por defecto. |
| Doble operación | Transacciones, restricción de sesión abierta e idempotencia. |
| Exceso de datos personales | Minimización, roles, retención y privacidad visual. |
| Cambios de placa no controlados | Revisión, historial y auditoría. |
| Exportaciones masivas | Permiso separado, límites y auditoría. |
| Dependencia de una persona | Documentación, pruebas automatizadas y módulos desacoplados. |
| Crecimiento a otras sedes | `academic_unit_id`, configuración por sede y permisos con ámbito. |
| Sobrecarga del alcance | Entregar primero registro, QR, entrada/salida, auditoría e incidencias. |

## 43. Recomendaciones para llevarlo a producción

Antes de operar con personas reales se requiere: aprobación institucional, aviso de privacidad, clasificación de datos, responsable de seguridad, HTTPS y dominio institucional, infraestructura con monitoreo, respaldos probados, procedimiento de incidentes, control de dispositivos, capacitación, soporte y pruebas de penetración.

También deben definirse RPO/RTO, retención, segregación de ambientes, revisión de dependencias, rotación de secretos, gestión de vulnerabilidades y un proceso formal para suspender o revocar cuentas y QR.

No debe presentarse como integración institucional hasta que exista autorización y una API oficial documentada.

## 44. Diagrama del flujo completo del sistema

```text
[Registro usuario]
        ↓
[Revisión / aprobación]
        ↓
[Registro y autorización de motocicleta]
        ↓
[QR activo]
        ↓
[Usuario presenta QR]
        ↓
[Guardia escanea]
        ↓
[API valida QR + cuenta + motocicleta + sede + permiso]
        ├── inválido ──> [Rechazo + bitácora + posible incidencia/alerta]
        ↓ válido
[Confirmación visual y física]
        ├── entrada ──> [Transacción abre access_session]
        └── salida ───> [Transacción cierra access_session abierta]
                              ↓
                [Auditoría + métricas + notificación]
                              ↓
                 [Historial / dashboard / reportes]
```

## 45. Estructura recomendada del proyecto y módulos

```text
project/
├─ backend/
│  ├─ app/
│  │  ├─ Modules/Auth/
│  │  ├─ Modules/Users/
│  │  ├─ Modules/Motorcycles/
│  │  ├─ Modules/QR/
│  │  ├─ Modules/AccessControl/
│  │  ├─ Modules/Incidents/
│  │  ├─ Modules/Alerts/
│  │  ├─ Modules/Notifications/
│  │  ├─ Modules/Reports/
│  │  ├─ Modules/Audit/
│  │  ├─ Modules/Configuration/
│  │  └─ Modules/Devices/
│  ├─ routes/
│  ├─ database/
│  ├─ tests/
│  └─ docs/
├─ admin-web/
│  ├─ src/modules/
│  │  ├─ dashboard/
│  │  ├─ users/
│  │  ├─ motorcycles/
│  │  ├─ access/
│  │  ├─ incidents/
│  │  ├─ reports/
│  │  ├─ audit/
│  │  └─ configuration/
│  └─ tests/
├─ mobile-android/
│  └─ app/src/main/.../
│     ├─ core/
│     ├─ auth/
│     ├─ owner/
│     ├─ security/
│     ├─ motorcycles/
│     ├─ access-history/
│     └─ notifications/
├─ docs/
│  ├─ arquitectura-sistema-control-motocicletas-ipn.md
│  ├─ requerimientos.md
│  ├─ api.md
│  ├─ pruebas.md
│  ├─ manual-usuario.md
│  └─ despliegue.md
└─ .env.example
```

### Prioridad de implementación por fases

**Fase 1:** usuarios, autenticación, motocicletas, QR, entradas/salidas, historial, roles básicos y auditoría.  
**Fase 2:** incidencias, alertas, dashboard, reportes y exportaciones.  
**Fase 3:** dispositivos, notificaciones avanzadas, modo multi-sede y endurecimiento de producción.  
**Fase 4:** integraciones institucionales o modo offline únicamente con requisitos y controles aprobados.

## Decisiones que deben cerrarse antes de programar

1. Campos y documentos de estudiantes/trabajadores.
2. Criterios y responsables de aprobación.
3. Número máximo de motocicletas y usuarios autorizados por motocicleta.
4. Puntos, horarios y sedes del piloto.
5. Política de QR estático/dinámico y renovación.
6. Procedimiento de salida sin entrada y otras incidencias.
7. Política de contingencia sin Internet.
8. Retención, privacidad, RPO/RTO y responsables operativos.
9. Stack obligatorio, versión Android mínima y entorno de despliegue.

Esta propuesta deja esos elementos configurables y no asume APIs, sistemas ni autorizaciones institucionales que no hayan sido proporcionados.
