<?php
declare(strict_types=1);

require dirname(__DIR__, 2) . '/App/bootstrap.php';

use App\Core\Database;
use App\Models\AccessSession;
use App\Models\Incident;
use App\Models\Motorcycle;
use App\Models\User;
use App\Services\AccessService;
use App\Services\AuditService;
use App\Services\MobileTokenService;
use App\Services\QrService;
use App\Services\UploadService;

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');
header('Access-Control-Allow-Headers: Authorization, Content-Type');
header('Access-Control-Allow-Methods: GET, POST, OPTIONS');

if (($_SERVER['REQUEST_METHOD'] ?? 'GET') === 'OPTIONS') {
    http_response_code(204);
    exit;
}

function mobile_json(array $payload, int $status = 200): never
{
    http_response_code($status);
    echo json_encode($payload, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit;
}

function mobile_method(string $method): void
{
    if (strtoupper((string) ($_SERVER['REQUEST_METHOD'] ?? 'GET')) !== strtoupper($method)) {
        mobile_json(['ok' => false, 'message' => 'Método no permitido.'], 405);
    }
}

function mobile_input(): array
{
    $raw = file_get_contents('php://input');
    if ($raw !== false && trim($raw) !== '') {
        $decoded = json_decode($raw, true);
        if (is_array($decoded)) {
            return $decoded;
        }
    }
    return is_array($_POST) ? $_POST : [];
}

function mobile_authorization(): ?string
{
    $authorization = $_SERVER['HTTP_AUTHORIZATION'] ?? $_SERVER['REDIRECT_HTTP_AUTHORIZATION'] ?? null;
    if (!$authorization && function_exists('getallheaders')) {
        foreach (getallheaders() as $name => $value) {
            if (strcasecmp((string) $name, 'Authorization') === 0) {
                $authorization = (string) $value;
                break;
            }
        }
    }
    return $authorization ? trim((string) $authorization) : null;
}

function mobile_user(): array
{
    $user = MobileTokenService::authenticate(mobile_authorization());
    if (!$user) {
        mobile_json(['ok' => false, 'message' => 'Token ausente, vencido o revocado.'], 401);
    }
    return $user;
}

function mobile_permission(array $user, string $permission): void
{
    if (($user['is_superadmin'] ?? false) === true || in_array($permission, $user['permissions'] ?? [], true)) {
        return;
    }
    mobile_json(['ok' => false, 'message' => 'No tienes permiso para realizar esta operación.'], 403);
}

function mobile_user_payload(array $user): array
{
    return [
        'id' => (int) $user['id'],
        'first_name' => $user['first_name'],
        'last_name' => $user['last_name'],
        'email' => $user['email'],
        'institutional_id' => $user['institutional_id'],
        'user_type' => $user['user_type'] ?? null,
        'unit' => $user['unit_name'] ?? 'ESCOM',
        'status' => $user['status'],
        'profile_photo_available' => !empty($user['profile_photo_path']),
    ];
}

function mobile_motorcycle_payload(array $motorcycle): array
{
    return [
        'id' => (int) $motorcycle['id'],
        'plate' => $motorcycle['plate'],
        'brand' => $motorcycle['brand'],
        'model' => $motorcycle['model'],
        'color' => $motorcycle['color'],
        'model_year' => $motorcycle['model_year'] !== null ? (int) $motorcycle['model_year'] : null,
        'status' => $motorcycle['status'],
    ];
}

function mobile_access_payload(array $access): array
{
    return [
        'id' => (int) $access['id'],
        'status' => $access['status'],
        'plate' => $access['plate'] ?? null,
        'brand' => $access['brand'] ?? null,
        'model' => $access['model'] ?? null,
        'entry_at' => $access['entry_at'] ?? null,
        'exit_at' => $access['exit_at'] ?? null,
        'entry_point' => $access['entry_point'] ?? null,
        'exit_point' => $access['exit_point'] ?? null,
    ];
}

function mobile_points(int $unitId): array
{
    $stmt = Database::connection()->prepare('SELECT id,name,kind FROM access_points WHERE academic_unit_id=? AND status="ACTIVE" ORDER BY name');
    $stmt->execute([$unitId]);
    return array_map(static fn (array $point): array => [
        'id' => (int) $point['id'],
        'name' => $point['name'],
        'kind' => $point['kind'],
    ], $stmt->fetchAll());
}

$action = trim((string) ($_GET['action'] ?? 'health'), '/');

try {
    switch ($action) {
        case 'health':
            mobile_method('GET');
            mobile_json(['ok' => true, 'service' => 'control-motocicletas-ipn', 'scope' => 'ESCOM']);
            break;

        case 'login':
            mobile_method('POST');
            $input = mobile_input();
            $email = strtolower(trim((string) ($input['email'] ?? '')));
            $password = (string) ($input['password'] ?? '');
            $device = trim((string) ($input['device_identifier'] ?? ''));
            $appVersion = trim((string) ($input['app_version'] ?? ''));
            $userModel = new User();
            $user = $userModel->findByEmail($email);
            if (!$user || !password_verify($password, $user['password_hash'])) {
                AuditService::log('MOBILE_LOGIN', 'DENIED', null, null, ['email' => substr($email, 0, 120)]);
                mobile_json(['ok' => false, 'message' => 'Las credenciales no son válidas.'], 401);
            }
            if ($user['status'] !== 'ACTIVE') {
                mobile_json(['ok' => false, 'message' => 'La cuenta todavía no está activa.', 'status' => $user['status']], 403);
            }
            if (($user['unit_code'] ?? '') !== 'ESCOM') {
                mobile_json(['ok' => false, 'message' => 'La aplicación está habilitada únicamente para ESCOM.'], 403);
            }
            $user['permissions'] = $userModel->permissions((int) $user['id']);
            $user['is_superadmin'] = $userModel->isSuperadmin((int) $user['id']);
            $token = MobileTokenService::issue($user, $device, $appVersion);
            mobile_json(['ok' => true, 'data' => ['user' => mobile_user_payload($user), 'session' => $token]]);
            break;

        case 'logout':
            mobile_method('POST');
            $user = mobile_user();
            MobileTokenService::revoke(mobile_authorization());
            AuditService::log('MOBILE_LOGOUT', 'SUCCESS', null, null, [], $user);
            mobile_json(['ok' => true]);
            break;

        case 'me':
            mobile_method('GET');
            $user = mobile_user();
            mobile_json(['ok' => true, 'data' => ['user' => mobile_user_payload($user), 'permissions' => $user['permissions'] ?? []]]);
            break;

        case 'qr':
            mobile_method('GET');
            $user = mobile_user();
            mobile_permission($user, 'qr.view');
            $token = QrService::ensureForUser((int) $user['id']);
            $credential = $token ? QrService::currentForUser((int) $user['id']) : null;
            mobile_json(['ok' => true, 'data' => [
                'token' => $token,
                'expires_at' => $credential['expires_at'] ?? null,
                'motorcycles' => array_map('mobile_motorcycle_payload', (new Motorcycle())->activeForUser((int) $user['id'])),
            ]]);
            break;

        case 'motorcycles':
            mobile_method('GET');
            $user = mobile_user();
            mobile_permission($user, 'motorcycle.view');
            mobile_json(['ok' => true, 'data' => array_map('mobile_motorcycle_payload', (new Motorcycle())->forUser((int) $user['id']))]);
            break;

        case 'history':
            mobile_method('GET');
            $user = mobile_user();
            $rows = (new AccessSession())->history((int) $user['id'], (int) $user['academic_unit_id']);
            mobile_json(['ok' => true, 'data' => array_map('mobile_access_payload', $rows)]);
            break;

        case 'points':
            mobile_method('GET');
            $user = mobile_user();
            mobile_permission($user, 'access.entry');
            mobile_json(['ok' => true, 'data' => mobile_points((int) $user['academic_unit_id'])]);
            break;

        case 'validate_qr':
            mobile_method('POST');
            $user = mobile_user();
            mobile_permission($user, 'qr.scan');
            $input = mobile_input();
            $result = QrService::validate(trim((string) ($input['token'] ?? '')));
            if (!$result) {
                AuditService::log('MOBILE_QR_SCAN', 'DENIED', null, null, ['reason' => 'invalid'], $user);
                mobile_json(['ok' => false, 'message' => 'QR inválido, vencido o cuenta no activa.'], 422);
            }
            mobile_json(['ok' => true, 'data' => [
                'user' => [
                    'id' => (int) $result['user_id'],
                    'name' => trim($result['first_name'] . ' ' . $result['last_name']),
                    'user_type' => $result['user_type'],
                    'unit' => $result['unit_name'],
                    'profile_photo_available' => !empty($result['profile_photo_path']),
                ],
                'motorcycles' => array_map('mobile_motorcycle_payload', $result['motorcycles']),
                'active_access' => $result['active_access'] ? mobile_access_payload($result['active_access']) : null,
            ]]);
            break;

        case 'entry':
            mobile_method('POST');
            $user = mobile_user();
            mobile_permission($user, 'access.entry');
            $input = mobile_input();
            $qr = QrService::validate(trim((string) ($input['token'] ?? '')));
            if (!$qr) {
                mobile_json(['ok' => false, 'message' => 'El QR ya no es válido.'], 422);
            }
            $entryPhoto = UploadService::image($_FILES['entry_photo'] ?? null, 'access/entry');
            $entryPlatePhoto = UploadService::image($_FILES['entry_plate_photo'] ?? null, 'access/plates');
            $id = AccessService::open(
                $qr,
                (int) ($input['motorcycle_id'] ?? 0),
                (int) $user['id'],
                (int) ($input['point_id'] ?? 0),
                trim((string) ($input['idempotency_key'] ?? '')),
                ['entry_photo_path' => $entryPhoto, 'entry_plate_photo_path' => $entryPlatePhoto]
            );
            mobile_json(['ok' => true, 'data' => ['access_id' => $id, 'status' => 'OPEN']], 201);
            break;

        case 'exit':
            mobile_method('POST');
            $user = mobile_user();
            mobile_permission($user, 'access.exit');
            $input = mobile_input();
            $qr = QrService::validate(trim((string) ($input['token'] ?? '')));
            $accessId = (int) ($input['access_id'] ?? 0);
            if (!$qr || !$qr['active_access'] || (int) $qr['active_access']['id'] !== $accessId) {
                mobile_json(['ok' => false, 'message' => 'La sesión activa no corresponde al QR presentado.'], 422);
            }
            $exitPhoto = UploadService::image($_FILES['exit_photo'] ?? null, 'access/exit');
            AccessService::close(
                $accessId,
                (int) $user['id'],
                (int) ($input['point_id'] ?? 0),
                trim((string) ($input['idempotency_key'] ?? '')),
                (int) $qr['user_id'],
                $exitPhoto
            );
            mobile_json(['ok' => true, 'data' => ['access_id' => $accessId, 'status' => 'CLOSED']]);
            break;

        case 'incidents':
            mobile_method('POST');
            $user = mobile_user();
            mobile_permission($user, 'incident.manage');
            $input = mobile_input();
            $description = trim((string) ($input['description'] ?? ''));
            if ($description === '') {
                mobile_json(['ok' => false, 'message' => 'La descripción es obligatoria.'], 422);
            }
            $type = (string) ($input['type'] ?? 'REPORTE_SEGURIDAD');
            $severity = (string) ($input['severity'] ?? 'WARNING');
            $evidencePaths = [];
            $files = $_FILES['evidence'] ?? null;
            if (is_array($files) && is_array($files['name'] ?? null)) {
                foreach (array_slice($files['name'], 0, 3, true) as $index => $_name) {
                    $path = UploadService::image([
                        'name' => $files['name'][$index] ?? '',
                        'type' => $files['type'][$index] ?? '',
                        'tmp_name' => $files['tmp_name'][$index] ?? '',
                        'error' => $files['error'][$index] ?? UPLOAD_ERR_NO_FILE,
                        'size' => $files['size'][$index] ?? 0,
                    ], 'incidents');
                    if ($path) {
                        $evidencePaths[] = $path;
                    }
                }
            }
            $id = (new Incident())->create([
                'academic_unit_id' => $user['academic_unit_id'],
                'access_session_id' => ($input['access_session_id'] ?? '') !== '' ? (int) $input['access_session_id'] : null,
                'user_id' => ($input['user_id'] ?? '') !== '' ? (int) $input['user_id'] : null,
                'motorcycle_id' => ($input['motorcycle_id'] ?? '') !== '' ? (int) $input['motorcycle_id'] : null,
                'reported_by' => $user['id'],
                'type' => $type,
                'severity' => $severity,
                'description' => $description,
                'evidence_paths' => $evidencePaths,
            ]);
            mobile_json(['ok' => true, 'data' => ['incident_id' => $id, 'status' => 'OPEN']], 201);
            break;

        case 'inside':
            mobile_method('GET');
            $user = mobile_user();
            mobile_permission($user, 'access.view');
            $rows = (new AccessSession())->allOpen((int) $user['academic_unit_id']);
            mobile_json(['ok' => true, 'data' => array_map('mobile_access_payload', $rows)]);
            break;

        default:
            mobile_json(['ok' => false, 'message' => 'Acción no encontrada.'], 404);
    }
} catch (\RuntimeException $exception) {
    mobile_json(['ok' => false, 'message' => $exception->getMessage()], 422);
} catch (\Throwable $exception) {
    error_log('Mobile API: ' . $exception->getMessage());
    mobile_json(['ok' => false, 'message' => 'No fue posible completar la operación.'], 500);
}
