<?php
declare(strict_types=1);

namespace App\Controllers;

use App\Core\Auth;
use App\Core\Controller;
use App\Models\Motorcycle;
use App\Models\User;
use App\Services\AuditService;
use App\Services\QrService;
use App\Services\NotificationService;
use App\Services\UploadService;
use Throwable;

class MotorcycleController extends Controller
{
    public function index(): void
    {
        Auth::requireAuth();
        $model = new Motorcycle();
        $isManager = Auth::can('motorcycle.manage');
        if ($isManager) {
            $motorcycles = $model->all((int) Auth::user()['academic_unit_id']);
            $availableOwners = array_values(array_filter(
                (new User())->listAll((int) Auth::user()['academic_unit_id']),
                static fn (array $user): bool => $user['status'] === 'ACTIVE'
            ));
            $summary = [
                'total' => count($motorcycles),
                'active' => count(array_filter($motorcycles, fn (array $m): bool => $m['status'] === 'ACTIVE')),
                'pending' => count(array_filter($motorcycles, fn (array $m): bool => $m['status'] === 'PENDING')),
                'suspended' => count(array_filter($motorcycles, fn (array $m): bool => $m['status'] === 'SUSPENDED')),
            ];
        } else {
            $motorcycles = $model->forUser((int) Auth::user()['id']);
            $availableOwners = [];
            $summary = null;
        }
        $this->render('motorcycles/index', [
            'title' => 'Motocicletas',
            'motorcycles' => $motorcycles,
            'summary' => $summary,
            'availableOwners' => $availableOwners,
            'viewMode' => $isManager ? 'admin' : 'owner',
        ]);
    }

    public function mine(): void
    {
        $this->index();
    }

    public function create(): void
    {
        Auth::requireAuth();
        $availableOwners = Auth::can('motorcycle.manage')
            ? array_values(array_filter(
                (new User())->listAll((int) Auth::user()['academic_unit_id']),
                static fn (array $user): bool => $user['status'] === 'ACTIVE'
            ))
            : [];
        $this->render('owner/motorcycle-create', [
            'title' => 'Registrar motocicleta',
            'availableOwners' => $availableOwners,
        ]);
    }

    public function store(): void
    {
        Auth::requireAuth();
        verify_csrf();
        $ownerId = (int) Auth::user()['id'];
        if (Auth::can('motorcycle.manage') && !empty($_POST['owner_user_id'])) {
            $selectedOwnerId = (int) $_POST['owner_user_id'];
            $selectedOwner = (new User())->find($selectedOwnerId);
            if (!$selectedOwner || (int) $selectedOwner['academic_unit_id'] !== (int) Auth::user()['academic_unit_id'] || $selectedOwner['status'] !== 'ACTIVE') {
                remember_old($_POST);
                flash('error', 'Selecciona un propietario activo de la unidad ESCOM.');
                $this->redirect('/motorcycles/create');
            }
            $ownerId = $selectedOwnerId;
        }
        $data = [
            'plate' => trim((string) ($_POST['plate'] ?? '')),
            'brand' => trim((string) ($_POST['brand'] ?? '')),
            'model' => trim((string) ($_POST['model'] ?? '')),
            'color' => trim((string) ($_POST['color'] ?? '')),
            'model_year' => trim((string) ($_POST['model_year'] ?? '')),
            'distinguishing_features' => trim((string) ($_POST['distinguishing_features'] ?? '')),
        ];
        if (!$data['plate'] || !$data['brand'] || !$data['model'] || !$data['color']) {
            remember_old($_POST);
            flash('error', 'Placa, marca, modelo y color son obligatorios.');
            $this->redirect('/motorcycles/create');
        }
        if ($data['model_year'] !== '' && ((int) $data['model_year'] < 1950 || (int) $data['model_year'] > ((int) date('Y') + 1))) {
            remember_old($_POST);
            flash('error', 'El año de la motocicleta no es válido.');
            $this->redirect('/motorcycles/create');
        }
        try {
            $data['vehicle_photo_path'] = UploadService::image($_FILES['vehicle_photo'] ?? null, 'motorcycles/vehicles');
            $data['plate_photo_path'] = UploadService::image($_FILES['plate_photo'] ?? null, 'motorcycles/plates');
            $data['ownership_document_path'] = UploadService::document($_FILES['ownership_document'] ?? null, 'motorcycles/documents');
            if (!$data['vehicle_photo_path'] || !$data['plate_photo_path']) {
                throw new \RuntimeException('Adjunta una fotografía de la motocicleta y otra de su placa.');
            }
            $id = (new Motorcycle())->createForUser($ownerId, $data);
            AuditService::log('MOTORCYCLE_REGISTERED', 'SUCCESS', 'motorcycles', $id);
            flash('success', 'Motocicleta registrada y enviada a revisión.');
            $this->redirect('/motorcycles');
        } catch (Throwable $e) {
            remember_old($_POST);
            flash('error', $e->getMessage() ?: 'No se pudo registrar la motocicleta.');
            $this->redirect('/motorcycles/create');
        }
    }

    public function adminIndex(): void
    {
        Auth::requirePermission('motorcycle.view');
        $this->index();
    }

    public function approve(string $id): void
    {
        $this->changeStatus($id, 'ACTIVE');
    }

    public function changeStatus(string $id, ?string $status = null): void
    {
        Auth::requirePermission('motorcycle.manage');
        verify_csrf();
        $status ??= (string) ($_POST['status'] ?? '');
        try {
            $ownerIds = (new Motorcycle())->changeStatus((int) $id, $status);
            if ($status !== 'ACTIVE') {
                foreach ($ownerIds as $ownerId) {
                    QrService::revokeForUser($ownerId, (int) Auth::user()['id']);
                }
            }
            try {
                foreach ($ownerIds as $ownerId) {
                    NotificationService::forUser((int) $ownerId, 'MOTORCYCLE_STATUS_CHANGED', 'Estado de motocicleta actualizado', 'Tu motocicleta ahora está en estado: ' . status_label($status) . '.');
                }
            } catch (Throwable) {
                // La notificación no debe revertir el cambio de autorización.
            }
            AuditService::log('MOTORCYCLE_STATUS_CHANGED', 'SUCCESS', 'motorcycles', (int) $id, ['status' => $status]);
            flash('success', 'Estado de motocicleta actualizado.');
        } catch (Throwable $e) {
            flash('error', $e->getMessage());
        }
        $this->redirect('/motorcycles');
    }
}
