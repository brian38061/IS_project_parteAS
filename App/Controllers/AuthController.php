<?php
declare(strict_types=1);

namespace App\Controllers;

use App\Core\Auth;
use App\Core\Controller;
use App\Core\Database;
use App\Models\User;
use App\Services\AuditService;
use App\Services\UploadService;
use Throwable;

class AuthController extends Controller
{
    public function showLogin(): void
    {
        if (Auth::check()) {
            $this->redirect('/dashboard');
        }
        $this->render('auth/login', ['title' => 'Iniciar sesión']);
    }

    public function login(): void
    {
        verify_csrf();
        $email = trim((string) ($_POST['email'] ?? ''));
        $password = (string) ($_POST['password'] ?? '');
        $userModel = new User();
        $user = $userModel->findByEmail($email);
        if (!$user || !password_verify($password, $user['password_hash'])) {
            AuditService::log('LOGIN', 'DENIED', null, null, ['email' => substr($email, 0, 120)]);
            flash('error', 'Las credenciales no son válidas.');
            $this->redirect('/login');
        }
        if ($user['status'] !== 'ACTIVE') {
            flash('error', 'Tu cuenta no está activa. Estado: ' . status_label($user['status']));
            $this->redirect('/login');
        }
        if (($user['unit_code'] ?? '') !== 'ESCOM') {
            flash('error', 'El portal está habilitado únicamente para ESCOM.');
            $this->redirect('/login');
        }
        $user['permissions'] = $userModel->permissions((int) $user['id']);
        $user['is_superadmin'] = $userModel->isSuperadmin((int) $user['id']);
        Auth::login($user);
        $stmt = Database::connection()->prepare('UPDATE users SET last_login_at=NOW() WHERE id=?');
        $stmt->execute([$user['id']]);
        AuditService::log('LOGIN');
        $this->redirect('/dashboard');
    }

    public function showRegister(): void
    {
        if (Auth::check()) {
            $this->redirect('/dashboard');
        }
        $this->render('auth/register', ['title' => 'Crear cuenta', 'types' => (new User())->registrationTypes()]);
    }

    public function register(): void
    {
        verify_csrf();
        $userModel = new User();
        $typeId = (int) ($_POST['user_type_id'] ?? 0);
        $type = $userModel->type($typeId);
        $email = strtolower(trim((string) ($_POST['email'] ?? '')));
        $typeName = (string) ($type['name'] ?? '');
        $data = [
            'academic_unit_id' => $userModel->unitIdByCode('ESCOM'),
            'user_type_id' => $typeId,
            'institutional_id' => trim((string) ($_POST['institutional_id'] ?? '')),
            'first_name' => trim((string) ($_POST['first_name'] ?? '')),
            'last_name' => trim((string) ($_POST['last_name'] ?? '')),
            'email' => $email,
            'phone' => trim((string) ($_POST['phone'] ?? '')),
            'password' => (string) ($_POST['password'] ?? ''),
        ];
        $oldValues = $_POST;
        unset($oldValues['password'], $oldValues['_csrf']);
        $allowedTypes = ['ESTUDIANTE', 'TRABAJADOR', 'PROFESOR', 'PERSONAL_LIMPIEZA', 'EXTERNO', 'DIRECTIVO'];
        $valid = in_array($typeName, $allowedTypes, true)
            && $data['academic_unit_id'] !== null
            && $data['institutional_id'] !== ''
            && $data['first_name'] !== ''
            && $data['last_name'] !== ''
            && filter_var($email, FILTER_VALIDATE_EMAIL)
            && strlen($data['password']) >= 8
            && ($_POST['privacy_accepted'] ?? '') === '1';

        if ($valid && !user_type_allows_personal_email($typeName) && !is_institutional_email($email)) {
            $valid = false;
            flash('error', 'Para este tipo de usuario debes utilizar un correo institucional del IPN.');
        }
        if ($valid) {
            try {
                $identityDocument = UploadService::document($_FILES['identity_document'] ?? null, 'users/identity');
                $institutionalDocument = UploadService::document($_FILES['institutional_document'] ?? null, 'users/institutional');
                if (!$identityDocument) {
                    throw new \RuntimeException('Debes adjuntar una imagen o PDF de tu INE.');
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
            flash('error', 'Completa los campos obligatorios, acepta el aviso de privacidad y usa una contraseña de al menos 8 caracteres.');
        }
        if (!$valid) {
            remember_old($oldValues);
            $this->redirect('/register');
        }

        try {
            $id = $userModel->create($data);
            unset($_SESSION['_old']);
            AuditService::log('USER_REGISTERED', 'SUCCESS', 'users', $id, ['user_type' => $typeName, 'unit' => 'ESCOM']);
            flash('success', 'Registro recibido. El superadministrador debe aprobar la cuenta antes de usar el sistema.');
            $this->redirect('/login');
        } catch (Throwable $e) {
            remember_old($oldValues);
            flash('error', 'No fue posible crear la cuenta. Verifica que el correo o identificador no estén registrados.');
            $this->redirect('/register');
        }
    }

    public function logout(): void
    {
        verify_csrf();
        if (Auth::check()) {
            AuditService::log('LOGOUT');
        }
        Auth::logout();
        redirect('/login');
    }
}
