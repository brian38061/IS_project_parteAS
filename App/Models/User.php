<?php
declare(strict_types=1);

namespace App\Models;

use RuntimeException;

class User extends BaseModel
{
    public function findByEmail(string $email): ?array
    {
        $stmt = $this->db()->prepare('SELECT u.*, t.name AS user_type, au.name AS unit_name, au.code AS unit_code FROM users u JOIN user_types t ON t.id=u.user_type_id JOIN academic_units au ON au.id=u.academic_unit_id WHERE u.email=? LIMIT 1');
        $stmt->execute([strtolower(trim($email))]);
        return $stmt->fetch() ?: null;
    }

    public function find(int $id): ?array
    {
        $stmt = $this->db()->prepare('SELECT u.*, t.name AS user_type, au.name AS unit_name, au.code AS unit_code FROM users u JOIN user_types t ON t.id=u.user_type_id JOIN academic_units au ON au.id=u.academic_unit_id WHERE u.id=?');
        $stmt->execute([$id]);
        return $stmt->fetch() ?: null;
    }

    public function permissions(int $id): array
    {
        $stmt = $this->db()->prepare('SELECT DISTINCT p.name FROM permissions p JOIN role_permissions rp ON rp.permission_id=p.id JOIN user_roles ur ON ur.role_id=rp.role_id WHERE ur.user_id=?');
        $stmt->execute([$id]);
        return $stmt->fetchAll(\PDO::FETCH_COLUMN);
    }

    public function isSuperadmin(int $id): bool
    {
        $stmt = $this->db()->prepare('SELECT COUNT(*) FROM user_roles ur JOIN roles r ON r.id=ur.role_id WHERE ur.user_id=? AND r.name="SUPERADMINISTRADOR"');
        $stmt->execute([$id]);
        return (bool) $stmt->fetchColumn();
    }

    public function type(int $id): ?array
    {
        $stmt = $this->db()->prepare('SELECT * FROM user_types WHERE id=? LIMIT 1');
        $stmt->execute([$id]);
        return $stmt->fetch() ?: null;
    }

    public function registrationTypes(): array
    {
        return $this->db()->query("SELECT * FROM user_types WHERE name IN ('ESTUDIANTE','TRABAJADOR','PROFESOR','PERSONAL_LIMPIEZA','EXTERNO','DIRECTIVO') ORDER BY FIELD(name,'ESTUDIANTE','PROFESOR','TRABAJADOR','PERSONAL_LIMPIEZA','DIRECTIVO','EXTERNO')")->fetchAll();
    }

    public function managementTypes(): array
    {
        return $this->db()->query("SELECT * FROM user_types ORDER BY FIELD(name,'ESTUDIANTE','PROFESOR','TRABAJADOR','PERSONAL_LIMPIEZA','POLICIA','ADMINISTRATIVO','DIRECTIVO','EXTERNO')")->fetchAll();
    }

    public function managementRoles(): array
    {
        return $this->db()->query("SELECT * FROM roles ORDER BY FIELD(name,'PROPIETARIO','SEGURIDAD','ADMINISTRADOR','SUPERADMINISTRADOR')")->fetchAll();
    }

    public function unitIdByCode(string $code): ?int
    {
        $stmt = $this->db()->prepare('SELECT id FROM academic_units WHERE code=? AND status="ACTIVE" LIMIT 1');
        $stmt->execute([strtoupper($code)]);
        $id = $stmt->fetchColumn();
        return $id === false ? null : (int) $id;
    }

    public function create(array $data): int
    {
        $type = $this->type((int) $data['user_type_id']);
        if (!$type || !in_array($type['name'], ['ESTUDIANTE','TRABAJADOR','PROFESOR','PERSONAL_LIMPIEZA','EXTERNO','DIRECTIVO'], true)) {
            throw new RuntimeException('El tipo de usuario no está habilitado para registro público.');
        }

        $db = $this->db();
        $db->beginTransaction();
        try {
            $stmt = $db->prepare('INSERT INTO users (academic_unit_id,user_type_id,institutional_id,first_name,last_name,email,phone,profile_photo_path,identity_document_path,institutional_document_path,privacy_accepted_at,password_hash,status) VALUES (?,?,?,?,?,?,?,?,?,?,NOW(),?,"PENDING_REVIEW")');
            $stmt->execute([
                $data['academic_unit_id'],
                $data['user_type_id'],
                strtoupper($data['institutional_id']),
                $data['first_name'],
                $data['last_name'],
                strtolower($data['email']),
                $data['phone'] ?: null,
                $data['profile_photo_path'] ?: null,
                $data['identity_document_path'] ?: null,
                $data['institutional_document_path'] ?: null,
                password_hash($data['password'], PASSWORD_DEFAULT),
            ]);
            $id = (int) $db->lastInsertId();
            $role = $db->query('SELECT id FROM roles WHERE name="PROPIETARIO" LIMIT 1')->fetchColumn();
            if (!$role) {
                throw new RuntimeException('No existe el rol de propietario.');
            }
            $stmt = $db->prepare('INSERT INTO user_roles (user_id,role_id,academic_unit_id) VALUES (?,?,?)');
            $stmt->execute([$id, $role, $data['academic_unit_id']]);
            $db->commit();
            return $id;
        } catch (\Throwable $e) {
            if ($db->inTransaction()) {
                $db->rollBack();
            }
            throw $e;
        }
    }

    public function createManaged(array $data): int
    {
        $type = $this->type((int) $data['user_type_id']);
        $allowedTypes = ['ESTUDIANTE', 'TRABAJADOR', 'PROFESOR', 'PERSONAL_LIMPIEZA', 'EXTERNO', 'DIRECTIVO', 'POLICIA', 'ADMINISTRATIVO'];
        $allowedRoles = ['PROPIETARIO', 'SEGURIDAD', 'ADMINISTRADOR', 'SUPERADMINISTRADOR'];
        $status = (string) ($data['status'] ?? 'PENDING_REVIEW');
        $roleName = strtoupper(trim((string) ($data['role_name'] ?? '')));

        if (!$type || !in_array($type['name'], $allowedTypes, true)) {
            throw new RuntimeException('El tipo de usuario no es válido.');
        }
        if (!in_array($roleName, $allowedRoles, true)) {
            throw new RuntimeException('El rol de usuario no es válido.');
        }
        if (!in_array($status, ['PENDING_REVIEW', 'ACTIVE'], true)) {
            throw new RuntimeException('El estado inicial no es válido.');
        }

        $db = $this->db();
        $db->beginTransaction();
        try {
            $stmt = $db->prepare('INSERT INTO users (academic_unit_id,user_type_id,institutional_id,first_name,last_name,email,phone,profile_photo_path,identity_document_path,institutional_document_path,privacy_accepted_at,password_hash,status,approved_at,approved_by) VALUES (?,?,?,?,?,?,?,?,?,?,NOW(),?,?,IF(?="ACTIVE",NOW(),NULL),IF(?="ACTIVE",?,NULL))');
            $stmt->execute([
                $data['academic_unit_id'],
                $data['user_type_id'],
                strtoupper($data['institutional_id']),
                $data['first_name'],
                $data['last_name'],
                strtolower($data['email']),
                $data['phone'] ?: null,
                $data['profile_photo_path'] ?: null,
                $data['identity_document_path'] ?: null,
                $data['institutional_document_path'] ?: null,
                password_hash($data['password'], PASSWORD_DEFAULT),
                $status,
                $status,
                $status,
                $data['approved_by'] ?? null,
            ]);
            $id = (int) $db->lastInsertId();
            $role = $db->prepare('SELECT id FROM roles WHERE name=? LIMIT 1');
            $role->execute([$roleName]);
            $roleId = $role->fetchColumn();
            if (!$roleId) {
                throw new RuntimeException('No existe el rol solicitado.');
            }
            $stmt = $db->prepare('INSERT INTO user_roles (user_id,role_id,academic_unit_id) VALUES (?,?,?)');
            $stmt->execute([$id, $roleId, $data['academic_unit_id']]);
            $db->commit();
            return $id;
        } catch (Throwable $e) {
            if ($db->inTransaction()) {
                $db->rollBack();
            }
            throw $e;
        }
    }

    public function listAll(?int $unitId = null): array
    {
        $sql = 'SELECT u.*, t.name AS user_type, au.name AS unit_name FROM users u JOIN user_types t ON t.id=u.user_type_id JOIN academic_units au ON au.id=u.academic_unit_id';
        $params = [];
        if ($unitId !== null) {
            $sql .= ' WHERE u.academic_unit_id=?';
            $params[] = $unitId;
        }
        $sql .= ' ORDER BY u.created_at DESC';
        $stmt = $this->db()->prepare($sql);
        $stmt->execute($params);
        return $stmt->fetchAll();
    }

    public function changeStatus(int $id, string $status, int $adminId): void
    {
        $allowed = ['ACTIVE','SUSPENDED','REJECTED','PENDING_REVIEW'];
        if (!in_array($status, $allowed, true)) {
            throw new RuntimeException('El estado solicitado no es válido.');
        }
        if ($id === $adminId) {
            throw new RuntimeException('No puedes cambiar el estado de tu propia cuenta.');
        }
        if ($this->isSuperadmin($id)) {
            throw new RuntimeException('La cuenta de superadministrador no puede modificarse desde este módulo.');
        }
        $stmt = $this->db()->prepare('UPDATE users SET status=?, approved_at=IF(?="ACTIVE",NOW(),approved_at), approved_by=IF(?="ACTIVE",?,approved_by) WHERE id=?');
        $stmt->execute([$status, $status, $status, $adminId, $id]);
        if ($stmt->rowCount() === 0) {
            throw new RuntimeException('La cuenta no existe o no pudo actualizarse.');
        }
    }
}
