<?php
declare(strict_types=1);

namespace App\Controllers;

use App\Core\Auth;
use App\Core\Controller;
use App\Models\AccessSession;
use App\Services\QrService;

class QrController extends Controller
{
    public function show(): void
    {
        Auth::requirePermission('qr.view');
        $user = Auth::user();
        $userId = (int) $user['id'];
        $token = QrService::ensureForUser($userId);
        $credential = $token ? QrService::currentForUser($userId) : null;
        $history = (new AccessSession())->history($userId, (int) $user['academic_unit_id']);
        $historyView = ($_GET['view'] ?? '') === 'history';
        $this->render('owner/qr', [
            'title' => 'Mi acceso',
            'token' => $token,
            'expiresAt' => $credential['expires_at'] ?? null,
            'historyRows' => $historyView ? $history : array_slice($history, 0, 8),
            'historyView' => $historyView,
        ]);
    }
}
