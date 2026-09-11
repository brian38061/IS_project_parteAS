<?php
declare(strict_types=1);

use App\Core\Auth;

function e(mixed $value): string
{
    return htmlspecialchars((string) ($value ?? ''), ENT_QUOTES, 'UTF-8');
}

function url(string $path = ''): string
{
    static $base = null;
    if ($base === null) {
        $config = require BASE_PATH . '/App/Config/config.php';
        $base = rtrim((string) $config['app']['url'], '/');
    }
    $path = ltrim($path, '/');
    if ($path === '' || $path === 'index.php') {
        return $base . '/index.php';
    }
    $assetPrefixes = ['assets/', 'css/', 'js/', 'img/', 'uploads/'];
    foreach ($assetPrefixes as $prefix) {
        if (str_starts_with($path, $prefix)) {
            return $base . '/' . $path;
        }
    }
    return $base . '/index.php?page=' . rawurlencode($path);
}

function asset(string $path): string
{
    static $base = null;
    if ($base === null) {
        $config = require BASE_PATH . '/App/Config/config.php';
        $base = rtrim((string) $config['app']['url'], '/');
    }
    return $base . '/' . ltrim($path, '/');
}

function app_config(string $path, mixed $default = null): mixed
{
    static $config;
    $config ??= require BASE_PATH . '/App/Config/config.php';
    $value = $config;
    foreach (explode('.', $path) as $segment) {
        if (!is_array($value) || !array_key_exists($segment, $value)) {
            return $default;
        }
        $value = $value[$segment];
    }
    return $value;
}

function is_institutional_email(string $email): bool
{
    $domain = strtolower((string) substr(strrchr(trim($email), '@') ?: '', 1));
    $allowed = app_config('business.institutional_email_domains', []);
    foreach ($allowed as $allowedDomain) {
        $allowedDomain = strtolower((string) $allowedDomain);
        if ($domain === $allowedDomain || str_ends_with($domain, '.' . $allowedDomain)) {
            return true;
        }
    }
    return false;
}

function user_type_allows_personal_email(string $type): bool
{
    return in_array($type, ['EXTERNO', 'PERSONAL_LIMPIEZA', 'POLICIA'], true);
}

function redirect(string $path): never
{
    header('Location: ' . (str_starts_with($path, 'http') ? $path : url($path)));
    exit;
}

function csrf_token(): string
{
    if (empty($_SESSION['_csrf'])) {
        $_SESSION['_csrf'] = bin2hex(random_bytes(32));
    }
    return $_SESSION['_csrf'];
}

function csrf_field(): string
{
    return '<input type="hidden" name="_csrf" value="' . e(csrf_token()) . '">';
}

function verify_csrf(): void
{
    if (!hash_equals((string) ($_SESSION['_csrf'] ?? ''), (string) ($_POST['_csrf'] ?? ''))) {
        http_response_code(419);
        exit('La sesión del formulario expiró. Recarga la página e inténtalo nuevamente.');
    }
}

function flash(string $type, string $message): void
{
    $_SESSION['_flash'][] = compact('type', 'message');
}

function consume_flash(): array
{
    $messages = $_SESSION['_flash'] ?? [];
    unset($_SESSION['_flash']);
    return $messages;
}

function old(string $key, string $default = ''): string
{
    return e($_SESSION['_old'][$key] ?? $default);
}

function remember_old(array $values): void
{
    $_SESSION['_old'] = $values;
}

function auth_user(): ?array
{
    return Auth::user();
}

function can(string $permission): bool
{
    return Auth::can($permission);
}

function status_label(string $status): string
{
    return match ($status) {
        'ACTIVE' => 'Activo',
        'PENDING_REVIEW' => 'Pendiente de revisión',
        'SUSPENDED' => 'Suspendido',
        'REJECTED' => 'Rechazado',
        'INACTIVE' => 'Inactivo',
        'OPEN' => 'Dentro',
        'CLOSED' => 'Cerrado',
        'INCIDENT' => 'Incidencia',
        'RESOLVED' => 'Resuelto',
        'IN_REVIEW' => 'En revisión',
        default => ucwords(strtolower(str_replace('_', ' ', $status))),
    };
}

function status_class(string $status): string
{
    return match ($status) {
        'ACTIVE', 'CLOSED', 'RESOLVED' => 'success',
        'PENDING_REVIEW', 'IN_REVIEW', 'INCIDENT' => 'warning',
        'SUSPENDED', 'REJECTED', 'INACTIVE' => 'danger',
        default => 'neutral',
    };
}

function format_datetime(?string $value): string
{
    if (!$value) {
        return '—';
    }
    return date('d/m/Y H:i', strtotime($value));
}
