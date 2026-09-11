<?php
declare(strict_types=1);

namespace App\Controllers;

use App\Core\Auth;
use App\Core\Controller;
use App\Models\AccessSession;
use App\Models\Dashboard;
use App\Models\Incident;
use App\Models\Motorcycle;

class DashboardController extends Controller
{
    public function index(): void
    {
        Auth::requireAuth(); $user = Auth::user(); $access = new AccessSession(); $active = $access->activeForUser((int)$user['id']);
        $isOperational = can('access.view') || can('qr.scan');
        $unitId = (int) $user['academic_unit_id'];
        $dashboard = new Dashboard();
        $dashboardPeriod = (string) ($_GET['period'] ?? '7');
        if (!in_array($dashboardPeriod, ['1', '7', '30'], true)) {
            $dashboardPeriod = '7';
        }
        $dashboardStatus = strtoupper(trim((string) ($_GET['status'] ?? 'ALL')));
        if (!in_array($dashboardStatus, ['ALL', 'OPEN', 'CLOSED', 'INCIDENT'], true)) {
            $dashboardStatus = 'ALL';
        }
        $dashboardSearch = trim((string) ($_GET['q'] ?? ''));
        $periodDays = (int) $dashboardPeriod;

        $this->render('dashboard/index', [
            'title' => 'Dashboard',
            'active' => $active,
            'stats' => $isOperational ? $dashboard->operational($unitId, $periodDays) : $dashboard->personal((int) $user['id']),
            'operational' => $isOperational,
            'movement' => $isOperational ? $dashboard->movement($periodDays, $unitId) : [],
            'recent' => $isOperational ? $dashboard->recent(8, $unitId, $periodDays) : [],
            'dashboardPeriod' => $dashboardPeriod,
            'dashboardStatus' => $dashboardStatus,
            'dashboardSearch' => $dashboardSearch,
            'motorcycles' => (new Motorcycle())->forUser((int) $user['id']),
        ]);
    }
}
