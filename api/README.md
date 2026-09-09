# API móvil Android

La aplicación Android de propietarios y seguridad consume estos endpoints JSON:

| Acción | Método | Autorización | Uso |
|---|---:|---|---|
| \`health\` | GET | Pública | Comprobar disponibilidad |
| \`login\` | POST | Pública | Iniciar sesión y obtener Bearer token |
| \`logout\` | POST | Bearer | Revocar el token del dispositivo |
| \`me\` | GET | Bearer | Perfil y permisos |
| \`qr\` | GET | \`qr.view\` | Obtener QR temporal del propietario |
| \`motorcycles\` | GET | \`motorcycle.view\` | Consultar motocicletas propias |
| \`history\` | GET | Bearer | Consultar movimientos propios |
| \`points\` | GET | \`access.entry\` | Consultar caseta y salidas activas |
| \`validate_qr\` | POST | \`qr.scan\` | Validar QR desde el teléfono del policía |
| \`entry\` | POST multipart | \`access.entry\` | Registrar entrada con fotos y folio idempotente |
| \`exit\` | POST multipart | \`access.exit\` | Registrar salida con folio idempotente |
| \`inside\` | GET | \`access.view\` | Consultar motocicletas dentro |
| \`incidents\` | POST multipart/JSON | \`incident.manage\` | Reportar una incidencia |

## URL local

\`http://localhost:8080/IS_project_parteAS/api/mobile/?action=health\`

## Inicio de sesión

Enviar JSON a \`?action=login\`:

\`\`\`json
{
  "email": "usuario@ipn.mx",
  "password": "********",
  "device_identifier": "id-unico-del-dispositivo",
  "app_version": "1.0.0"
}
\`\`\`

Para las siguientes llamadas enviar:

\`Authorization: Bearer <access_token>\`

Los tokens duran 30 días, se almacenan únicamente como hash y se revocan por dispositivo al volver a iniciar sesión.

## Flujo de seguridad

1. La app del propietario obtiene el QR temporal con \`qr\`.
2. La app del policía escanea y envía el token a \`validate_qr\`.
3. El policía confirma entrada con \`entry\`, fotos y \`idempotency_key\`.
4. Para salir, vuelve a validar el QR y usa \`exit\`.
5. Los errores de validación no crean movimientos y se pueden reportar con \`incidents\`.

La API reutiliza las reglas de negocio de \`App/Services\`, por lo que web y Android comparten validación de QR, permisos, puntos de acceso, sesiones e idempotencia. En producción deben agregarse HTTPS, rate limiting, almacenamiento seguro del token y control de versiones.

