<?php
declare(strict_types=1);

namespace App\Controllers;

use App\Core\Auth;
use App\Core\Controller;
use App\Models\User;
use App\Services\AuditService;
use App\Services\QrService;
use App\Services\NotificationService;
use App\Services\UploadService;
use Throwable;

class UserController extends Controller
{
    public function index(): void
    {
        Auth::requirePermission('user.view');
        $model = new User();
        $users = $model->listAll((int) Auth::user()['academic_unit_id']);
        $summary = [
            'total' => count($users),
            'active' => count(array_filter($users, fn (array $u): bool => $u['status'] === 'ACTIVE')),
            'pending' => count(array_filter($users, fn (array $u): bool => $u['status'] === 'PENDING_REVIEW')),
            'suspended' => count(array_filter($users, fn (array $u): bool => $u['status'] === 'SUSPENDED')),
        ];
        $openCreateModal = !empty($_SESSION['_open_user_create']);
        unset($_SESSION['_open_user_create']);
        $this->render('admin/users', [
            'title' => 'Usuarios',
            'users' => $users,
            'summary' => $summary,
            'types' => $model->managementTypes(),
            'roles' => $model->managementRoles(),
            'openCreateModal' => $openCreateModal,
        ]);
    }

    public function create(): void
    {
        Auth::requirePermission('user.manage');
        $_SESSION['_open_user_create'] = true;
        $this->redirect('/admin/users');
    }

    public function store(): void
    {
        Auth::requirePermission('user.manage');
        verify_csrf();

        $model = new User();
        $operator = Auth::user();
        $typeId = (int) ($_POST['user_type_id'] ?? 0);
        $type = $model->type($typeId);
        $typeName = (string) ($type['name'] ?? '');
        $email = strtolower(trim((string) ($_POST['email'] ?? '')));
        $roleName = strtoupper(trim((string) ($_POST['role_name'] ?? '')));
        $status = strtoupper(trim((string) ($_POST['status'] ?? 'PENDING_REVIEW')));
        $passwordConfirmation = (string) ($_POST['password_confirmation'] ?? '');
        $data = [
            'academic_unit_id' => $model->unitIdByCode('ESCOM'),
            'user_type_id' => $typeId,
            'institutional_id' => trim((string) ($_POST['institutional_id'] ?? '')),
            'first_name' => trim((string) ($_POST['first_name'] ?? '')),
            'last_name' => trim((string) ($_POST['last_name'] ?? '')),
            'email' => $email,
            'phone' => trim((string) ($_POST['phone'] ?? '')),
            'password' => (string) ($_POST['password'] ?? ''),
            'role_name' => $roleName,
            'status' => $status,
        ];
        $oldValues = $_POST;
        unset($oldValues['password'], $oldValues['password_confirmation'], $oldValues['_csrf']);
        $allowedTypes = ['ESTUDIANTE', 'TRABAJADOR', 'PROFESOR', 'PERSONAL_LIMPIEZA', 'EXTERNO', 'DIRECTIVO', 'POLICIA', 'ADMINISTRATIVO'];
        $allowedRoles = ['PROPIETARIO', 'SEGURIDAD', 'ADMINISTRADOR', 'SUPERADMINISTRADOR'];
        $valid = in_array($typeName, $allowedTypes, true)
            && in_array($roleName, $allowedRoles, true)
            && in_array($status, ['PENDING_REVIEW', 'ACTIVE'], true)
            && $data['academic_unit_id'] !== null
            && $data['institutional_id'] !== ''
            && $data['first_name'] !== ''
            && $data['last_name'] !== ''
            && filter_var($email, FILTER_VALIDATE_EMAIL)
            && strlen($data['password']) >= 8
            && hash_equals($data['password'], $passwordConfirmation);

        if ($valid && !user_type_allows_personal_email($typeName) && !is_institutional_email($email)) {
            $valid = false;
            flash('error', 'Para este tipo de usuario debes utilizar un correo institucional del IPN.');
        }
        if ($valid && $roleName === 'SUPERADMINISTRADOR' && !(new User())->isSuperadmin((int) $operator['id'])) {
            $valid = false;
            flash('error', 'Solo un superadministrador puede crear otra cuenta global.');
        }

        if ($valid) {
            try {
                $identityDocument = UploadService::document($_FILES['identity_document'] ?? null, 'users/identity');
                $institutionalDocument = UploadService::document($_FILES['institutional_document'] ?? null, 'users/institutional');
                if (!$identityDocument) {
                    throw new \RuntimeException('Debes adjuntar una imagen o PDF de la INE.');
                }
                if ($typeName === 'ESTUDIANTE' && !$institutionalDocument) {
                    throw new \RuntimeException('Los estudiantes deben adjuntar su credencial escolar.');
                }
                $data['profile_photo_path'] = UploadService::image($_FILES['profile_photo'] ?? null, 'users/photos');
                $data['identity_document_path'] = $identityDocument;
                $data['institutional_document_path'] = $institutionalDocument;
            } catch (Throwable $e) {
                $valid = false;
                flash('error', $e->getMessage());
            }
        }

        if (!$valid && empty($_SESSION['_flash'])) {
            flash('error', 'Completa los campos obligatorios, revisa el correo y confirma una contraseña de al menos 8 caracteres.');
        }
        if (!$valid) {
            $_SESSION['_open_user_create'] = true;
            remember_old($oldValues);
            $this->redirect('/admin/users');
        }

        try {
            $id = $model->createManaged($data + ['approved_by' => (int) $operator['id']]);
            AuditService::log('USER_CREATED_BY_ADMIN', 'SUCCESS', 'users', $id, ['user_type' => $typeName, 'role' => $roleName, 'status' => $status, 'unit' => 'ESCOM']);
            unset($_SESSION['_old']);
            flash('success', 'Usuario creado correctamente.');
            $this->redirect('/admin/users');
        } catch (Throwable $e) {
            $_SESSION['_open_user_create'] = true;
            remember_old($oldValues);
            flash('error', 'No fue posible crear el usuario. Verifica que el correo o identificador no estén registrados.');
            $this->redirect('/admin/users');
        }
    }

    public function changeStatus(string $id): void
    {
        Auth::requirePermission('user.manage');
        verify_csrf();
        $status = (string) ($_POST['status'] ?? '');
        try {
            $userId = (int) $id;
            $operatorId = (int) Auth::user()['id'];
            (new User())->changeStatus($userId, $status, $operatorId);
            if ($status !== 'ACTIVE') {
                QrService::revokeForUser($userId, $operatorId);
            }
            try {
                $label = status_label($status);
                NotificationService::forUser($userId, 'ACCOUNT_STATUS_CHANGED', $status === 'ACTIVE' ? 'Cuenta aprobada' : 'Estado de cuenta actualizado', 'Tu cuenta para ESCOM ahora está en estado: ' . $label . '.');
            } catch (Throwable) {
                // La notificación no debe revertir un cambio de estado ya confirmado.
            }
            AuditService::log('USER_STATUS_CHANGED', 'SUCCESS', 'users', $userId, ['status' => $status]);
            flash('success', 'Estado de usuario actualizado.');
        } catch (Throwable $e) {
            flash('error', $e->getMessage());
        }
        $this->redirect('/admin/users');
    }
}
