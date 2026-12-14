# DevShark Android 1.3

Una sola aplicación para propietario y guardia. Usa https://devshark.com.mx/.
El servidor decide el rol. El propietario envía datos y documentos para
aprobación administrativa, sin códigos de correo ni padrón previo.

Guía Android: [docs/ANDROID_DEVSHARK.md](docs/ANDROID_DEVSHARK.md).
El PHP incluido debajo corresponde al backend anterior de referencia; el
backend activo se mantiene en ProyectoWebIS.

---

# Control de Motocicletas IPN — MVP MVC

Aplicación web PHP MVC para XAMPP y MySQL. El MVP implementa autenticación, roles, usuarios, motocicletas, credenciales QR, entradas/salidas, incidencias, dashboard y auditoría.

## Requisitos

- XAMPP con Apache, PHP 8.1+ y MySQL/MariaDB.
- Extensiones PHP `pdo_mysql`, `mbstring` y `openssl` habilitadas.
- No requiere framework ni `composer install` para ejecutar este MVP.

## Instalación local

1. Copia el proyecto en `C:\xampp\htdocs\IS_project_parteAS`.
2. Inicia Apache y MySQL desde XAMPP.
3. En phpMyAdmin importa [`database/schema.sql`](database/schema.sql).
4. Si ya tenías una base creada con la versión anterior, ejecuta la migración:

   `php database/migrate_business_rules.php`

5. Desde una terminal ubicada en el proyecto ejecuta:

   `php database/seed.php`

   Esto crea el administrador inicial `admin@ipn.local` con contraseña temporal `Admin123!`.
6. Abre `http://localhost:8080/IS_project_parteAS/` en esta configuración XAMPP. Si Apache usa otro puerto, reemplázalo en la URL.

La configuración XAMPP detectada usa el puerto `3307`. Si tu instalación usa `3306` o una contraseña para `root`, establece las variables del entorno equivalentes a las de [`.env.example`](.env.example) o ajusta `App/Config/config.php` para tu entorno local.

## Flujo de prueba

1. Inicia sesión como administrador.
2. Registra una cuenta desde `/register`.
3. Aprueba la cuenta en **Usuarios** como superadministrador.
4. Entra con la cuenta aprobada y registra una motocicleta.
5. Aprueba la motocicleta en **Motocicletas**.
6. Consulta **Mi acceso**; ahí se concentran la credencial QR temporal y los movimientos recientes. La credencial se renueva automáticamente y no puede imprimirse desde el sistema.
7. Como personal de seguridad, abre **Lector QR**, pega el contenido del QR y confirma entrada adjuntando foto de la moto y de la placa; para la salida selecciona uno de los dos puntos autorizados y adjunta la evidencia disponible.

La pantalla de seguridad acepta el texto del QR para validar el backend. La integración de cámara móvil usará el mismo endpoint.

El portal mantiene una navegación operativa clara: **Movimientos** y **Dentro ahora** son páginas independientes con la misma barra de filtros; **Mi acceso** reúne el QR y la actividad personal. La ruta `/me/history` permanece disponible para compatibilidad y se mantiene integrada en **Mi acceso**.

El perímetro GPS de las dos salidas queda parametrizado en `system_settings` para la futura aplicación móvil; la web no cierra una salida automáticamente por ubicación.

## Estructura

- `index.php`: front controller raíz con rutas estilo `?page=...`, como `fieldservice`.
- `config`, `includes`, `controllers`, `models`, `views`: estructura MVC principal.
- `css/<modulo>/<modulo>.css`: estilos por módulo del sidebar.
- `js/<modulo>/<modulo>.js`: comportamiento por módulo del sidebar.
- `usuarios`: puntos de entrada por tipo de usuario.
- `api/mobile`: API JSON funcional para Android, con login por dispositivo, QR, motocicletas, movimientos, validación, entradas, salidas, incidencias y puntos de acceso.
- `App`: implementación interna compatible; la estructura raíz es la entrada recomendada.
- `database`: esquema y seed del administrador.
- `docs`: arquitectura funcional y técnica.

## Notas de seguridad

El QR almacena un identificador aleatorio y el backend conserva solamente su hash. Todas las operaciones críticas requieren sesión, permisos, CSRF y transacciones. Para producción todavía deben agregarse HTTPS real, gestión de secretos, respaldos probados, monitoreo, MFA, política de privacidad y revisión institucional.
