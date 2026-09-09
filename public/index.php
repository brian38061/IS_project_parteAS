<?php
declare(strict_types=1);

require dirname(__DIR__) . '/App/bootstrap.php';

use App\Controllers\AccessController;
use App\Controllers\AuthController;
use App\Controllers\DashboardController;
use App\Controllers\IncidentController;
use App\Controllers\MotorcycleController;
use App\Controllers\QrController;
use App\Controllers\UserController;
use App\Core\Router;

$router = new Router();

$router->get('/', [DashboardController::class, 'index']);
$router->get('/login', [AuthController::class, 'showLogin']);
$router->post('/login', [AuthController::class, 'login']);
$router->get('/register', [AuthController::class, 'showRegister']);
$router->post('/register', [AuthController::class, 'register']);
$router->post('/logout', [AuthController::class, 'logout']);

$router->get('/dashboard', [DashboardController::class, 'index']);
$router->get('/me/qr', [QrController::class, 'show']);
$router->get('/motorcycles', [MotorcycleController::class, 'index']);
$router->get('/motorcycles/create', [MotorcycleController::class, 'create']);
$router->post('/motorcycles', [MotorcycleController::class, 'store']);
$router->post('/motorcycles/{id}/approve', [MotorcycleController::class, 'approve']);
$router->get('/me/motorcycles', [MotorcycleController::class, 'mine']);
$router->get('/me/motorcycles/create', [MotorcycleController::class, 'create']);
$router->post('/me/motorcycles', [MotorcycleController::class, 'store']);
$router->get('/me/history', [AccessController::class, 'history']);

$router->get('/security/scan', [AccessController::class, 'scan']);
$router->post('/security/scan', [AccessController::class, 'scanResult']);
$router->post('/security/entry', [AccessController::class, 'entry']);
$router->post('/security/exit', [AccessController::class, 'exit']);

$router->get('/admin/users', [UserController::class, 'index']);
$router->post('/admin/users/{id}/status', [UserController::class, 'changeStatus']);
$router->get('/admin/motorcycles', [MotorcycleController::class, 'adminIndex']);
$router->post('/admin/motorcycles/{id}/approve', [MotorcycleController::class, 'approve']);
$router->get('/admin/accesses', [AccessController::class, 'adminIndex']);
$router->get('/admin/inside', [AccessController::class, 'inside']);
$router->get('/admin/incidents', [IncidentController::class, 'index']);
$router->post('/admin/incidents', [IncidentController::class, 'store']);
$router->post('/admin/incidents/{id}/resolve', [IncidentController::class, 'resolve']);

try {
    $requestUri = parse_url($_SERVER['REQUEST_URI'] ?? '/', PHP_URL_PATH) ?: '/';
    $basePath = rtrim(str_replace('\\', '/', dirname($_SERVER['SCRIPT_NAME'] ?? '/index.php')), '/');
    if ($basePath !== '' && $basePath !== '/' && str_starts_with($requestUri, $basePath)) {
        $requestUri = substr($requestUri, strlen($basePath)) ?: '/';
    }
    $router->dispatch($_SERVER['REQUEST_METHOD'] ?? 'GET', $requestUri);
} catch (Throwable $exception) {
    error_log($exception->getMessage());
    http_response_code($exception->getCode() >= 400 ? $exception->getCode() : 500);
    if (getenv('APP_DEBUG') === 'true') {
        echo '<pre>' . e($exception->getMessage()) . '</pre>';
    } else {
        echo 'Ocurrió un error inesperado. Revisa la configuración y los logs del servidor.';
    }
}
