<?php
declare(strict_types=1);

namespace App\Models;

use RuntimeException;

class Incident extends BaseModel
{
    public function all(?int $unitId = null): array
    {
        $sql = 'SELECT i.*, CONCAT(u.first_name," ",u.last_name) AS reported_name, m.plate FROM incidents i JOIN users u ON u.id=i.reported_by LEFT JOIN motorcycles m ON m.id=i.motorcycle_id';
        $params = [];
        if ($unitId !== null) {
            $sql .= ' WHERE i.academic_unit_id=?';
            $params[] = $unitId;
        }
        $sql .= ' ORDER BY i.created_at DESC LIMIT 200';
        $stmt = $this->db()->prepare($sql);
        $stmt->execute($params);
        return $stmt->fetchAll();
    }

    public function create(array $data): int
    {
        $db = $this->db();
        $db->beginTransaction();
        try {
            $stmt = $db->prepare('INSERT INTO incidents (academic_unit_id,access_session_id,user_id,motorcycle_id,reported_by,type,severity,description) VALUES (?,?,?,?,?,?,?,?)');
            $stmt->execute([$data['academic_unit_id'], $data['access_session_id'] ?: null, $data['user_id'] ?: null, $data['motorcycle_id'] ?: null, $data['reported_by'], $data['type'], $data['severity'], $data['description']]);
            $id = (int) $db->lastInsertId();
            foreach ($data['evidence_paths'] ?? [] as $path) {
                $stmt = $db->prepare('INSERT INTO incident_evidence (incident_id,file_path,created_by) VALUES (?,?,?)');
                $stmt->execute([$id, $path, $data['reported_by']]);
            }
            $db->commit();
            return $id;
        } catch (\Throwable $e) {
            if ($db->inTransaction()) {
                $db->rollBack();
            }
            throw $e;
        }
    }

    public function resolve(int $id, int $userId, string $resolution, ?int $unitId = null): void
    {
        $resolution = trim($resolution);
        if ($resolution === '') {
            throw new RuntimeException('La resolución es obligatoria.');
        }
        $sql = 'UPDATE incidents SET status="RESOLVED",resolution=?,resolved_by=?,resolved_at=NOW() WHERE id=? AND status IN ("OPEN","IN_REVIEW")';
        $params = [$resolution, $userId, $id];
        if ($unitId !== null) {
            $sql .= ' AND academic_unit_id=?';
            $params[] = $unitId;
        }
        $stmt = $this->db()->prepare($sql);
        $stmt->execute($params);
        if ($stmt->rowCount() !== 1) {
            throw new RuntimeException('La incidencia no existe o ya fue cerrada.');
        }
    }

    public function openCount(?int $unitId = null): int
    {
        $sql = 'SELECT COUNT(*) FROM incidents WHERE status IN ("OPEN","IN_REVIEW")';
        $params = [];
        if ($unitId !== null) {
            $sql .= ' AND academic_unit_id=?';
            $params[] = $unitId;
        }
        $stmt = $this->db()->prepare($sql);
        $stmt->execute($params);
        return (int) $stmt->fetchColumn();
    }
}
