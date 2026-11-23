# Control de Motos ESCOM — App Android

App móvil del sistema de control de acceso de motocicletas al estacionamiento de ESCOM Zacatenco (IPN).
Un solo proyecto Android con dos flavors: `guard` (guardia de caseta) y `user` (alumno o docente propietario de la moto).
Backend aparte: proyecto Spring Boot `controlmotos-backend` (otra carpeta, otro CLAUDE.md).

## Stack
- Kotlin + Jetpack Compose (Material 3), un solo módulo `app`.
- Paquete base: `com.brian.is_project_v100`.
- Retrofit + Gson contra el backend. Para archivos (multipart) se usa OkHttp 4.12.
- Sin Hilt, sin Navigation Compose, sin base de datos local.

## Estructura de carpetas
- `app/src/main/` → código compartido por los dos flavors: `data/` (RetrofitInstance, AuthApi), `ui/theme/`, `ui/user/ColoresUser.kt` (paleta de AMBAS apps), `ui/components/` (`ScreenTopBar`, `CheckpointBadge`, `BotonesApp.kt` con botones y diálogo), `feature/auth/` (login y cambio de contraseña DEL GUARDIA).
- `app/src/guard/` → todo lo del guardia: `MainActivity.kt` y sus pantallas (checkpoint, menu, scanner, verification, incident). Es el flavor del guardia: funciona, ya tiene el mismo aspecto que el user (comparte paleta y componentes de `app/src/main/`), pero el escaneo todavía es simulado.
- `app/src/user/` → todo lo del alumno/docente (el flavor en el que se trabaja ahora):
  - `MainActivity.kt`
  - `data/` → `UserAuthApi.kt` (login, registro, recuperación), `UserMotoApi.kt`, `UserPerfilApi.kt`, `UserQrApi.kt`, `UserHistorialApi.kt`, `SesionUser.kt`
  - `ui/user/` → `BarraNavegacionUser.kt` (la paleta `ColoresUser.kt` está en `app/src/main/`, mismo paquete)
  - `feature/user/login/`, `feature/user/registro/`, `feature/user/moto/` (registrar moto), `feature/user/mimoto/`, `feature/user/perfil/`, `feature/user/miqr/`, `feature/user/historial/`, `feature/user/recuperar/` (pasos 1 y 2)
- `docs/mockups/` → mockups aprobados de cada pantalla (HTML). Son la referencia visual.
- `docs/PLAN_DE_PRUEBAS.txt` → recorrido de pruebas funcionales en el celular (las de QA formales quedan para después).

## Reglas que siempre aplican
1. NO modificar `app/src/guard/` ni `app/src/main/.../feature/auth/` (módulo del guardia, ya funciona) salvo que se pida de forma explícita.
2. Si se toca algo en `app/src/main/`, compilar y probar los DOS flavors, porque lo usan ambos.
3. NO hacer commit ni push. Al terminar, listar qué archivos se crearon o modificaron.
4. Compilar siempre al terminar: `gradlew.bat assembleUserDebug` y `gradlew.bat assembleGuardDebug`.
5. No actualizar versiones de Gradle, AGP ni dependencias por iniciativa propia. Si una dependencia nueva es necesaria, decirlo antes.
6. Textos de interfaz y mensajes de error en español, claros para un usuario no técnico (nunca mostrar nombres de excepciones).
7. Nunca poner secretos, contraseñas reales ni claves en el código.

## Patrón de código (copiarlo en toda pantalla nueva)
Cada pantalla son tres archivos en `feature/user/<nombre>/`:
- `XxxUiState.kt` → data class con todo el estado (campos, isLoading, errorMessage, bandera de éxito/navegación).
- `XxxViewModel.kt` → `ViewModel` (o `AndroidViewModel` si necesita contexto) con `MutableStateFlow<XxxUiState>`, validación local primero, llamada a la API en `viewModelScope.launch`, `try/catch` con `Log.e(...)` y mensaje amigable, y `when (response.code())` para traducir errores HTTP.
- `XxxScreen.kt` → composable que recibe callbacks de navegación (`onXxx`), observa el estado con `collectAsState()`, y usa un `LaunchedEffect` + `onNavegacionHecha()` para navegar una sola vez.
Las APIs se crean con `RetrofitInstance.retrofit.create(XxxApi::class.java)`.
Los ViewModels viven lo que dura la Activity (sobreviven a la navegación y al cambio de cuenta): las pantallas que muestran datos del servidor los cargan en `LaunchedEffect(Unit) { viewModel.cargar() }`, NO en `init`.
Fechas: `minSdk` 24 no tiene `java.time`; usar `SimpleDateFormat` con zona `America/Mexico_City`.

## Navegación
No hay Navigation Compose. En `MainActivity` hay una variable `pantallaActual` (String) y un `when` que muestra la pantalla. Las pantallas reciben callbacks que cambian `pantallaActual`.
Pantallas del flavor user: `"login"`, `"registro"`, `"registroMoto"`, `"miMoto"`, `"perfil"`, `"miQr"`, `"historial"`, `"recuperarCorreo"`, `"recuperarCodigo"` (el correo pasa entre los dos pasos en `correoRecuperacion`).
Perfil se abre con el ícono de perfil (arriba a la derecha) y regresa a la pantalla de origen guardada en `pantallaAntesDePerfil`. El botón "Cerrar sesión" está dentro de Perfil.
Al iniciar sesión se navega según `estadoMoto`: SIN_MOTO → `registroMoto`; APROBADA → `miQr`; PENDIENTE o RECHAZADA → `miMoto`.

## Diseño (ambos flavors)
- Las dos apps (user y guard) comparten el mismo aspecto: misma paleta, tema claro forzado, encabezados blancos de 64 dp, tarjetas blancas con borde y botones azul pastel. Colores en `app/src/main/.../ui/user/ColoresUser.kt`: acento AzulPastel `#5FADC7`, AzulProfundo `#256C85` para elementos activos y bordes, fondo `#F2F7F9`.
- El texto sobre azul pastel va en `TextoSobreAzul` (azul marino oscuro), NUNCA blanco (no hay contraste).
- Las dos apps fuerzan tema claro: `IS_Project_v100Theme(darkTheme = false, dynamicColor = false)` en cada `MainActivity`.
- Pantallas nuevas del guardia: usar `ScreenTopBar(onBack, titulo)`, `CheckpointBadge`, `BotonPrimarioApp` / `BotonSecundarioApp` / `DialogoApp` y `coloresCampoUser()`; nada de colores de `MaterialTheme.colorScheme`.
- Los mockups de `docs/mockups/` usan guinda como acento porque son anteriores al cambio de color: se sigue su estructura, espaciados y textos, pero con los colores de `ColoresUser.kt`. Conversión: 1px del mockup = 1.dp.
- Un solo componente reutilizable de barra inferior (`BarraNavegacionUser`) con 3 pestañas: Mi QR, Mi moto, Historial. Solo se muestra cuando la moto está APROBADA.

## Conexión con el backend
- `BASE_URL` en `RetrofitInstance.kt` es `http://localhost:8080/`. Funciona porque en el celular físico se usa un túnel USB: `adb reverse tcp:8080 tcp:8080` (hay que repetirlo si se desconecta el cable).
- Ruta de adb en esta máquina: `C:\Users\Brian\AppData\Local\Android\Sdk\platform-tools\adb.exe`.
- En emulador `localhost` NO sirve, sería `10.0.2.2`. Se está probando en celular físico.
- El manifest ya tiene permiso INTERNET y `usesCleartextTraffic="true"` (HTTP en desarrollo).

## Sesión del usuario
`SesionUser` (object en memoria): `token`, `nombre`, `correo`, `estadoMoto`, `encabezadoAuth` ("Bearer <token>"), `iniciar(...)`, `cerrar()`.
Se llena al iniciar sesión o registrarse. Si la app se cierra del todo, hay que iniciar sesión de nuevo (todavía no se guarda en disco).

## Contrato del backend para el flavor user
Base: `/api/v1/user`. Los de moto llevan header `Authorization: Bearer <token>`.
- `POST /auth/login` {correo, password} → 200 {token, nombre, estadoMoto} | 400 | 401 | 403 (cuenta no vigente)
- `POST /auth/registro` {nombre, boleta, correo, password} → 201 {token, nombre, estadoMoto} | 400 | 403 (inscripción no vigente) | 409 (ya existe) | 422 (correo y boleta no coinciden con el padrón)
- `POST /moto` multipart: placa, marca, modelo, color (texto) + foto (image/*) + tarjeta (image/* o PDF) → 201 {estadoMoto:"PENDIENTE"} | 400 | 401 | 403 (ya tiene moto) | 409 (placa duplicada) | 413
- `GET /moto` → 200 {placa, marca, modelo, color, estado, motivoRechazo?} | 401 | 404
- `GET /perfil` 🔒 → 200 {nombre, correo, vigente, moto: {placa, marca, modelo, estado} | null} | 401 | 403. Solo lectura.
- `GET /historial` 🔒 → 200 [{tipo: ENTRADA|SALIDA, caseta, fechaHora, placa}] (más reciente primero, todo, sin paginación; [] si no hay; incluye motos dadas de baja) | 401 | 403
- `GET /qr` 🔒 → 200 {token, expiraEn, segundosVigencia: 30, nombre, correo, placa} | 401 | 403 | 409 (sin moto o no APROBADA). Se codifica `token` tal cual; cada token dura 30 s y sirve una sola vez.
- `POST /auth/recuperar` {correo} → 200 {} siempre (aunque no exista) | 400 (no es correo institucional) | 429 (otro código antes de 45 s). Código de 6 dígitos, vence en 10 min; en el prototipo se imprime en la consola del servidor.
- `POST /auth/recuperar/confirmar` {correo, codigo, passwordNueva} → 200 {} | 400 (mín. 8 caracteres y sin la boleta) | 401 (código incorrecto o vencido) | 429 (5 intentos fallidos). Cierra las sesiones abiertas de la cuenta.
- Flavor guard: `POST /api/v1/guard/acceso` {token, caseta} → 200 {tipo, caseta, fechaHora, nombre, correo, placa, marca, modelo, color} | 400 | 401 | 403 | 409 (QR ya usado) | 422 (QR inválido o vencido). El servidor decide ENTRADA/SALIDA.
- Errores siempre como {"error": "..."}. Fechas ISO-8601 con zona de Ciudad de México.
- Cuentas de prueba (contraseña de demo `123456`): `alumno@alumno.ipn.mx` y `docente@ipn.mx` (APROBADA, con historial), `nuevo@alumno.ipn.mx` (sin moto, historial de moto dada de baja), `revision@alumno.ipn.mx` (PENDIENTE), `rechazada@alumno.ipn.mx` (RECHAZADA). Guardia: `12345` / `12345` (siempre pide cambiar la contraseña, para mostrar ese flujo) y `67890` / `guardia2026` (entra directo a elegir el estacionamiento y luego al menú).
- `DELETE /moto` → 204 | 401 | 404
`estadoMoto` ∈ SIN_MOTO, PENDIENTE, APROBADA, RECHAZADA.

## Decisiones de producto ya tomadas (no cambiar sin consultar)
- Flavor user: el login es con CORREO INSTITUCIONAL (`@alumno.ipn.mx` o `@ipn.mx`). Flavor guard: login con NÚMERO DE EMPLEADO. El backend debe validar el tipo de cuenta, no confiar en qué APK se usó.
- Cada usuario tiene UNA sola motocicleta activa. Para cambiarla, primero da de baja la actual.
- Correo, boleta o número de empleado y tarjeta de circulación deben ser datos VIGENTES (no solo con formato válido). La vigencia se revalida del lado del servidor, no solo al registrarse.
- La tarjeta de circulación no se valida automáticamente: un administrador (panel web, aún no existe) la revisa. La moto nace en PENDIENTE y el QR se activa solo cuando pasa a APROBADA.
- El QR es rotativo y con la captura de pantalla bloqueada. **[SOLUCIÓN TEMPORAL]** Token firmado por el servidor que dura 30 s; la app pide uno nuevo al vencer; la caseta acepta unos segundos de margen por desfase de reloj y un token usado no se reutiliza. Debajo del QR se muestran nombre, correo y placa (no boleta).
- **[SOLUCIÓN TEMPORAL]** El usuario se identifica solo por correo institucional, sin distinguir alumno, docente o administrativo (todos son miembros del IPN; los externos no tienen acceso). Perfil no muestra "Alumno" ni boleta. Pendiente: el registro y la regla de contraseña ("sin tu boleta") todavía usan boleta; se ajustarán después.
- **[SOLUCIÓN TEMPORAL]** El historial muestra todos los registros, sin paginación ni límite de días.
- La baja de la moto conserva el historial.
- Las horas de entrada/salida las registra el servidor, no el celular.
- Solo hay dos estacionamientos/casetas: "Caseta Eje Central" y "Caseta Wilfrido Massieu" (los mismos que elige el guardia antes del menú). El historial muestra tipo, caseta, placa, día y hora.
- Mi QR usa `com.google.zxing:core:3.5.3` (solo `userImplementation`) para dibujar el código; el QR rota mientras la pantalla está visible y se pausa en segundo plano.

## Mapa de pantallas del flavor user
Hecho (programado y compila; el recorrido de pruebas está en `docs/PLAN_DE_PRUEBAS.txt`):
- [x] Login (`feature/user/login`), con enlace "¿Olvidaste tu contraseña?"
- [x] Crear cuenta, paso 1 de 2 (`feature/user/registro`)
- [x] Registrar motocicleta, paso 2 de 2, con foto y tarjeta de circulación (`feature/user/moto`)
- [x] Mi motocicleta (`feature/user/mimoto`). Mockup: `docs/mockups/MiMoto.dc.html`.
- [x] Perfil (`feature/user/perfil`). Mockup: `docs/mockups/Perfil.dc.html`.
- [x] Mi QR (`feature/user/miqr`): QR rotativo de 30 s, captura bloqueada (FLAG_SECURE), nombre, correo y placa. Mockup: `docs/mockups/MiQR.dc.html`.
- [x] Historial (`feature/user/historial`): filtros Todo/Entradas/Salidas, agrupado por día, caseta, placa y hora. Mockup: `docs/mockups/MiHistorial.dc.html`.
- [x] Recuperar contraseña (`feature/user/recuperar`): paso 1 correo, paso 2 código + nueva contraseña con reenvío a los 45 s. Mockups: `RecuperarCorreo.dc.html` y `RecuperarCodigo.dc.html`.

Pendiente:
- [ ] Probar todo en el celular contra el backend (`docs/PLAN_DE_PRUEBAS.txt`).
- [ ] Conectar la app del guardia: cámara real para escanear y `POST /api/v1/guard/acceso` con la caseta elegida. Hoy el escaneo es simulado, así que no se crean eventos nuevos en el historial.
- [ ] Sesión del guardia: el backend le da siempre `fake-jwt-demo` y la app no guarda la sesión, así que pide login cada vez que se abre. Plan acordado: tokens reales con vencimiento en el backend + guardar token y nombre en `SharedPreferences` (en ambas apps), borrarlos al cerrar sesión o al recibir 401.
- [ ] El cambio de contraseña del guardia no se guarda en el backend (la cuenta 12345 lo pide siempre, a propósito para la demo; 67890 entra sin pedirlo).
- [ ] El login del guardia muestra el nombre técnico de la excepción si falla la conexión (`LoginViewModel`); cambiarlo por "No se pudo conectar al servidor" (regla 6).

Al terminar una pantalla, actualizar esta lista (marcarla [x]).
