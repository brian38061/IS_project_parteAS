<?php
declare(strict_types=1);

namespace App\Models;

use RuntimeException;

class Motorcycle extends BaseModel
{
    public function forUser(int $userId): array
    {
        $stmt = $this->db()->prepare('SELECT m.*, um.status AS relation_status FROM motorcycles m JOIN user_motorcycles um ON um.motorcycle_id=m.id WHERE um.user_id=? ORDER BY m.created_at DESC');
        $stmt->execute([$userId]);
        return $stmt->fetchAll();
    }

    public function createForUser(int $userId, array $data): int
    {
        $db = $this->db();
        $db->beginTransaction();
        try {
            $stmt = $db->prepare('SELECT COUNT(*) FROM user_motorcycles WHERE user_id=? AND status IN ("PENDING","ACTIVE")');
            $stmt->execute([$userId]);
            $maximum = (int) app_config('business.max_motorcycles_per_user', 2);
            if ((int) $stmt->fetchColumn() >= $maximum) {
                throw new RuntimeException('Cada usuario puede tener hasta ' . $maximum . ' motocicletas en revisión o activas.');
            }

            $plate = strtoupper(trim((string) $data['plate']));
            $normalizedPlate = preg_replace('/[^A-Z0-9]/', '', $plate) ?: '';
            if ($normalizedPlate === '') {
                throw new RuntimeException('La placa no tiene un formato válido.');
            }
            $stmt = $db->prepare('INSERT INTO motorcycles (plate,plate_normalized,brand,model,color,model_year,distinguishing_features,vehicle_photo_path,plate_photo_path,ownership_document_path,status) VALUES (?,?,?,?,?,?,?,?,?,? ,"PENDING")');
            $stmt->execute([
                $plate,
                $normalizedPlate,
                trim((string) $data['brand']),
                trim((string) $data['model']),
                trim((string) $data['color']),
                $data['model_year'] ?: null,
                $data['distinguishing_features'] ?: null,
                $data['vehicle_photo_path'] ?: null,
                $data['plate_photo_path'] ?: null,
                $data['ownership_document_path'] ?: null,
            ]);
            $id = (int) $db->lastInsertId();
            $stmt = $db->prepare('INSERT INTO user_motorcycles (user_id,motorcycle_id,status,relationship_type) VALUES (?, ?, "PENDING", "OWNER")');
            $stmt->execute([$userId, $id]);
            $db->commit();
            return $id;
        } catch (\Throwable $e) {
            if ($db->inTransaction()) {
                $db->rollBack();
            }
            throw $e;
        }
    }

    public function all(?int $unitId = null): array
    {
        $sql = 'SELECT m.*, GROUP_CONCAT(CONCAT(u.first_name," ",u.last_name) SEPARATOR ", ") AS owners FROM motorcycles m LEFT JOIN user_motorcycles um ON um.motorcycle_id=m.id LEFT JOIN users u ON u.id=um.user_id';
        $params = [];
        if ($unitId !== null) {
            $sql .= ' WHERE u.academic_unit_id=? OR u.id IS NULL';
            $params[] = $unitId;
        }
        $sql .= ' GROUP BY m.id ORDER BY m.created_at DESC';
        $stmt = $this->db()->prepare($sql);
        $stmt->execute($params);
        return $stmt->fetchAll();
    }

    public function approve(int $id): array
    {
        return $this->changeStatus($id, 'ACTIVE');
    }

    public function changeStatus(int $id, string $status): array
    {
        if (!in_array($status, ['ACTIVE', 'SUSPENDED', 'INACTIVE'], true)) {
            throw new RuntimeException('El estado de la motocicleta no es válido.');
        }
        $db = $this->db();
        $db->beginTransaction();
        try {
            $stmt = $db->prepare('SELECT id FROM motorcycles WHERE id=? FOR UPDATE');
            $stmt->execute([$id]);
            if (!$stmt->fetchColumn()) {
                throw new RuntimeException('La motocicleta no existe.');
            }
            $stmt = $db->prepare('SELECT user_id FROM user_motorcycles WHERE motorcycle_id=?');
            $stmt->execute([$id]);
            $ownerIds = array_map('intval', $stmt->fetchAll(\PDO::FETCH_COLUMN));
            $stmt = $db->prepare('UPDATE motorcycles SET status=? WHERE id=?');
            $stmt->execute([$status, $id]);
            $relationStatus = $status === 'ACTIVE' ? 'ACTIVE' : 'INACTIVE';
            $stmt = $db->prepare('UPDATE user_motorcycles SET status=? WHERE motorcycle_id=?');
            $stmt->execute([$relationStatus, $id]);
            $db->commit();
            return $ownerIds;
        } catch (\Throwable $e) {
            if ($db->inTransaction()) {
                $db->rollBack();
            }
            throw $e;
        }
    }

    public function activeForUser(int $userId): array
    {
        $stmt = $this->db()->prepare('SELECT m.* FROM motorcycles m JOIN user_motorcycles um ON um.motorcycle_id=m.id WHERE um.user_id=? AND um.status="ACTIVE" AND m.status="ACTIVE"');
        $stmt->execute([$userId]);
        return $stmt->fetchAll();
    }
}
