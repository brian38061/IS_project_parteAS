<?php
declare(strict_types=1);

namespace App\Core;

abstract class Controller
{
    protected function render(string $view, array $data = []): void
    {
        $data['module'] = $data['module'] ?? match (true) {
            str_starts_with($view, 'dashboard/') => 'dashboard',
            str_starts_with($view, 'security/') => 'security',
            str_contains($view, 'accesses') => 'accesses',
            str_contains($view, 'inside') => 'inside',
            str_contains($view, '/qr') => 'qr',
            str_contains($view, 'motorcycle') => 'motorcycles',
            str_contains($view, 'history') => 'history',
            str_contains($view, 'users') => 'users',
            str_contains($view, 'incidents') => 'incidents',
            str_starts_with($view, 'auth/') => 'auth',
            default => null,
        };
        extract($data, EXTR_SKIP);
        $viewFile = BASE_PATH . '/views/' . $view . '.php';
        if (!is_file($viewFile)) {
            http_response_code(500);
            echo 'Vista no encontrada.';
            return;
        }

        ob_start();
        require $viewFile;
        $content = ob_get_clean();
        require BASE_PATH . '/views/layout.php';
    }

    protected function redirect(string $path): never
    {
        redirect($path);
    }
}
