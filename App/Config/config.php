<?php
declare(strict_types=1);

$env = static function (string $key, mixed $default = null): mixed {
    $value = getenv($key);
    return $value === false ? $default : $value;
};

return [
    'app' => [
        'name' => (string) $env('APP_NAME', 'Control Motocicletas IPN'),
        'url' => rtrim((string) $env('APP_URL', '/IS_project_parteAS'), '/'),
        'timezone' => (string) $env('APP_TIMEZONE', 'America/Mexico_City'),
    ],
    'database' => [
        'host' => (string) $env('DB_HOST', '127.0.0.1'),
        'port' => (string) $env('DB_PORT', '3307'),
        'database' => (string) $env('DB_DATABASE', 'ipn_motocicletas'),
        'username' => (string) $env('DB_USERNAME', 'root'),
        'password' => (string) $env('DB_PASSWORD', ''),
    ],
    'business' => [
        'institutional_email_domains' => ['ipn.mx', 'alumno.ipn.mx', 'escom.ipn.mx'],
        'max_motorcycles_per_user' => 2,
        'qr_ttl_seconds' => 300,
        'geofence_radius_meters' => 100,
    ],
];
