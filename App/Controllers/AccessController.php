<?php
declare(strict_types=1);

namespace App\Controllers;

use App\Core\Auth;
use App\Core\Controller;
use App\Core\Database;
use App\Models\AccessSession;
use App\Services\AccessService;
use App\Services\AuditService;
use App\Services\QrService;
use App\Services\UploadService;
use Throwable;

class AccessController extends Controller
{
    public function scan(): void
    {
        Auth::requirePermission('qr.scan');
        $this->render('security/scan', ['title' => 'Lector de QR', 'result' => null] + $this->points());
    }

    public function scanResult(): void
    {
        Auth::requirePermission('qr.scan');
        verify_csrf();
        $token = trim((string) ($_POST['token'] ?? ''));
        $result = $token ? QrService::validate($token) : null;
        if (!$result) {
            AuditService::log('QR_SCAN', 'DENIED', null, null, ['reason' => 'invalid']);
            flash('error', 'QR inválido, vencido o cuenta no activa.');
        }
        $this->render('security/scan', ['title' => 'Lector de QR', 'result' => $result, 'token' => $token] + $this->points());
    }

    public function entry(): void
    {
        Auth::requirePermission('access.entry');
        verify_csrf();
        $token = trim((string) ($_POST['token'] ?? ''));
        $qr = QrService::validate($token);
        $motorcycleId = (int) ($_POST['motorcycle_id'] ?? 0);
        $pointId = (int) ($_POST['point_id'] ?? 0);
        $key = trim((string) ($_POST['idempotency_key'] ?? bin2hex(random_bytes(16))));
        if (!$qr) {
            flash('error', 'El QR ya no es válido. Vuelve a escanearlo.');
            $this->redirect('/security/scan');
        }
        try {
            $entryPhoto = UploadService::image($_FILES['entry_photo'] ?? null, 'access/entry');
            $entryPlatePhoto = UploadService::image($_FILES['entry_plate_photo'] ?? null, 'access/plates');
            if (!$entryPhoto || !$entryPlatePhoto) {
                throw new \RuntimeException('Para registrar la entrada adjunta una foto de la motocicleta y otra de la placa.');
            }
            $id = AccessService::open($qr, $motorcycleId, (int) Auth::user()['id'], $pointId, $key, [
                'entry_photo_path' => $entryPhoto,
                'entry_plate_photo_path' => $entryPlatePhoto,
            ]);
            flash('success', 'Entrada registrada correctamente. Folio #' . $id);
        } catch (Throwable $e) {
            AuditService::log('ACCESS_ENTRY', 'FAILURE', null, null, ['reason' => $e->getMessage()]);
            $type = str_starts_with($e->getMessage(), 'Advertencia') ? 'warning' : 'error';
            flash($type, $e->getMessage());
        }
        $this->redirect('/security/scan');
    }

    public function exit(): void
    {
        Auth::requirePermission('access.exit');
        verify_csrf();
        $accessId = (int) ($_POST['access_id'] ?? 0);
        $pointId = (int) ($_POST['point_id'] ?? 0);
        $key = trim((string) ($_POST['idempotency_key'] ?? bin2hex(random_bytes(16))));
        $qr = QrService::validate((string) ($_POST['token'] ?? ''));
        if (!$qr || !($qr['active_access'] && (int) $qr['active_access']['id'] === $accessId)) {
            flash('error', 'La sesión activa no corresponde al QR presentado.');
            $this->redirect('/security/scan');
        }
        try {
            $exitPhoto = UploadService::image($_FILES['exit_photo'] ?? null, 'access/exit');
            AccessService::close($accessId, (int) Auth::user()['id'], $pointId, $key, (int) $qr['user_id'], $exitPhoto);
            flash('success', 'Salida registrada correctamente.');
        } catch (Throwable $e) {
            AuditService::log('ACCESS_EXIT', 'FAILURE', 'access_sessions', $accessId, ['reason' => $e->getMessage()]);
            flash('error', $e->getMessage());
        }
        $this->redirect('/security/scan');
    }

    public function history(): void
    {
        Auth::requireAuth();
        header('Location: ' . url('/me/qr') . '&view=history');
        exit;
    }

    public function adminIndex(): void
    {
        Auth::requirePermission('access.view');
        $this->renderAccessControl((string) ($_GET['tab'] ?? 'history'));
    }

    public function inside(): void
    {
        Auth::requirePermission('access.view');
        $this->renderAccessControl('inside');
    }

    private function renderAccessControl(string $activeTab): void
    {
        $activeTab = $activeTab === 'inside' ? 'inside' : 'history';
        $access = new AccessSession();
        $unitId = (int) Auth::user()['academic_unit_id'];
        $history = $access->history(null, $unitId);
        $inside = $access->allOpen($unitId);
        $this->render('admin/accesses', [
            'title' => $activeTab === 'inside' ? 'Dentro ahora' : 'Movimientos',
            'rows' => $history,
            'insideRows' => $inside,
            'activeTab' => $activeTab,
            'summary' => [
                'today' => $access->countToday('OPEN', $unitId) + $access->countToday('CLOSED', $unitId),
                'inside' => count($inside),
                'closed' => $access->countToday('CLOSED', $unitId),
            ],
        ]);
    }

    private function points(): array
    {
        $unitId = (int) (Auth::user()['academic_unit_id'] ?? 0);
        $stmt = Database::connection()->prepare('SELECT * FROM access_points WHERE academic_unit_id=? AND status="ACTIVE" ORDER BY name');
        $stmt->execute([$unitId]);
        $all = $stmt->fetchAll();
        $entryPoints = array_values(array_filter($all, static fn (array $point): bool => in_array(strtoupper((string) $point['kind']), ['ENTRY', 'BOTH', 'CASETA'], true)));
        $exitPoints = array_values(array_filter($all, static fn (array $point): bool => in_array(strtoupper((string) $point['kind']), ['EXIT', 'BOTH', 'CASETA'], true)));
        return ['entryPoints' => $entryPoints ?: $all, 'exitPoints' => $exitPoints ?: $all];
    }
}
