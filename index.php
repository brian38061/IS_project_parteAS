<?php
declare(strict_types=1);

require __DIR__ . '/App/bootstrap.php';
require __DIR__ . '/includes/helpers.php';

use App\Core\Auth;

$routes = [
    'dashboard' => [DashboardController::class, 'index'],
    'login' => [AuthController::class, 'showLogin'],
    'do_login' => [AuthController::class, 'login'],
    'register' => [AuthController::class, 'showRegister'],
    'do_register' => [AuthController::class, 'register'],
    'logout' => [AuthController::class, 'logout'],
    'me/qr' => [QrController::class, 'show'],
    'motorcycles' => [MotorcycleController::class, 'index'],
    'me/motorcycles' => [MotorcycleController::class, 'mine'],
    'me/motorcycles/create' => [MotorcycleController::class, 'create'],
    'me/motorcycles/store' => [MotorcycleController::class, 'store'],
    'motorcycles/create' => [MotorcycleController::class, 'create'],
    'motorcycles/store' => [MotorcycleController::class, 'store'],
    'motorcycles/approve' => [MotorcycleController::class, 'approve'],
    'me/history' => [AccessController::class, 'history'],
    'security/scan' => [AccessController::class, 'scan'],
    'security/scan-result' => [AccessController::class, 'scanResult'],
    'security/entry' => [AccessController::class, 'entry'],
    'security/exit' => [AccessController::class, 'exit'],
    'admin/users' => [UserController::class, 'index'],
    'admin/users/create' => [UserController::class, 'create'],
    'admin/users/store' => [UserController::class, 'store'],
    'admin/users/status' => [UserController::class, 'changeStatus'],
    'admin/motorcycles' => [MotorcycleController::class, 'adminIndex'],
    'admin/motorcycles/approve' => [MotorcycleController::class, 'approve'],
    'admin/accesses' => [AccessController::class, 'adminIndex'],
    'admin/inside' => [AccessController::class, 'inside'],
    'admin/incidents' => [IncidentController::class, 'index'],
    'admin/incidents/store' => [IncidentController::class, 'store'],
    'admin/incidents/resolve' => [IncidentController::class, 'resolve'],
];

foreach (glob(__DIR__ . '/controllers/*.php') ?: [] as $controllerFile) { require_once $controllerFile; }

$page = trim((string)($_GET['page'] ?? (Auth::check() ? 'dashboard' : 'login')), '/');
$method = strtoupper($_SERVER['REQUEST_METHOD'] ?? 'GET');
$public = ['login', 'do_login', 'register', 'do_register'];
if (!Auth::check() && !in_array($page, $public, true)) { redirect('/login'); }

$handler = $routes[$page] ?? null;
$postRoutes = ['login'=>'do_login','do_login'=>'do_login','register'=>'do_register','do_register'=>'do_register','motorcycles'=>'motorcycles/store','me/motorcycles'=>'motorcycles/store','security/scan'=>'security/scan-result','admin/incidents'=>'admin/incidents/store','admin/users/create'=>'admin/users/store','admin/users/store'=>'admin/users/store'];
if ($method === 'POST' && isset($postRoutes[$page])) { $handler = $routes[$postRoutes[$page]] ?? null; }
try {
    if ($handler) {
        [$class, $action] = $handler;
        (new $class())->{$action}();
    } elseif (preg_match('#^admin/users/(\d+)/status$#', $page, $m)) {
        (new UserController())->changeStatus($m[1]);
    } elseif (preg_match('#^admin/(users|motorcycles)/(\d+)/evidence/(identity|institutional|profile|vehicle|plate|ownership)$#', $page, $m)) {
        (new EvidenceController())->show($m[1], $m[2], $m[3]);
    } elseif (preg_match('#^(?:motorcycles|admin/motorcycles)/(\d+)/approve$#', $page, $m)) {
        (new MotorcycleController())->approve($m[1]);
    } elseif (preg_match('#^(?:motorcycles|admin/motorcycles)/(\d+)/status$#', $page, $m)) {
        (new MotorcycleController())->changeStatus($m[1]);
    } elseif (preg_match('#^admin/incidents/(\d+)/resolve$#', $page, $m)) {
        (new IncidentController())->resolve($m[1]);
    } else {
        http_response_code(404);
        require __DIR__ . '/views/404.php';
    }
} catch (Throwable $exception) {
    error_log($exception->getMessage());
    http_response_code(500);
    if (getenv('APP_DEBUG') === 'true') { echo '<pre>' . e($exception->getMessage()) . '</pre>'; }
    else { echo 'Ocurrió un error inesperado. Revisa la configuración y los logs de Apache.'; }
}
