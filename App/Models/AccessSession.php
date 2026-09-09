<?php
declare(strict_types=1);

namespace App\Models;

class AccessSession extends BaseModel
{
    public function activeForUser(int $userId): ?array
    {
        $stmt = $this->db()->prepare('SELECT a.*,m.plate,m.brand,m.model,m.color,p.name AS entry_point FROM access_sessions a JOIN motorcycles m ON m.id=a.motorcycle_id JOIN access_points p ON p.id=a.entry_point_id WHERE a.user_id=? AND a.status="OPEN" ORDER BY a.entry_at DESC LIMIT 1');
        $stmt->execute([$userId]);
        return $stmt->fetch() ?: null;
    }

    public function allOpen(?int $unitId = null): array
    {
        $sql = 'SELECT a.*, CONCAT(u.first_name," ",u.last_name) AS user_name,m.plate,m.brand,m.model,p.name AS entry_point FROM access_sessions a JOIN users u ON u.id=a.user_id JOIN motorcycles m ON m.id=a.motorcycle_id JOIN access_points p ON p.id=a.entry_point_id WHERE a.status="OPEN"';
        $params = [];
        if ($unitId !== null) {
            $sql .= ' AND a.academic_unit_id=?';
            $params[] = $unitId;
        }
        $sql .= ' ORDER BY a.entry_at ASC';
        $stmt = $this->db()->prepare($sql);
        $stmt->execute($params);
        return $stmt->fetchAll();
    }

    public function history(?int $userId = null, ?int $unitId = null): array
    {
        $sql = 'SELECT a.*, CONCAT(u.first_name," ",u.last_name) AS user_name,m.plate,m.brand,m.model,ep.name AS entry_point,xp.name AS exit_point FROM access_sessions a JOIN users u ON u.id=a.user_id JOIN motorcycles m ON m.id=a.motorcycle_id JOIN access_points ep ON ep.id=a.entry_point_id LEFT JOIN access_points xp ON xp.id=a.exit_point_id WHERE 1=1';
        $params = [];
        if ($userId !== null) {
            $sql .= ' AND a.user_id=?';
            $params[] = $userId;
        }
        if ($unitId !== null) {
            $sql .= ' AND a.academic_unit_id=?';
            $params[] = $unitId;
        }
        $sql .= ' ORDER BY a.entry_at DESC LIMIT 200';
        $stmt = $this->db()->prepare($sql);
        $stmt->execute($params);
        return $stmt->fetchAll();
    }

    public function find(int $id): ?array
    {
        $stmt = $this->db()->prepare('SELECT a.*, CONCAT(u.first_name," ",u.last_name) AS user_name,m.plate,m.brand,m.model FROM access_sessions a JOIN users u ON u.id=a.user_id JOIN motorcycles m ON m.id=a.motorcycle_id WHERE a.id=?');
        $stmt->execute([$id]);
        return $stmt->fetch() ?: null;
    }

    public function countToday(string $status, ?int $unitId = null): int
    {
        $sql = 'SELECT COUNT(*) FROM access_sessions WHERE status=? AND DATE(entry_at)=CURRENT_DATE';
        $params = [$status];
        if ($unitId !== null) {
            $sql .= ' AND academic_unit_id=?';
            $params[] = $unitId;
        }
        $stmt = $this->db()->prepare($sql);
        $stmt->execute($params);
        return (int) $stmt->fetchColumn();
    }
}
