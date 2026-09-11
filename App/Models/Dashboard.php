<?php
declare(strict_types=1);

namespace App\Models;

final class Dashboard extends BaseModel
{
    public function operational(?int $unitId = null, int $days = 1): array
    {
        $db = $this->db();
        $days = max(1, min(30, $days));
        $start = (new \DateTimeImmutable('today'))->modify('-' . ($days - 1) . ' days')->format('Y-m-d 00:00:00');
        $end = (new \DateTimeImmutable('tomorrow'))->format('Y-m-d 00:00:00');
        $metrics = [];

        $count = static function (string $sql, array $params) use ($db): int {
            $stmt = $db->prepare($sql);
            $stmt->execute($params);
            return (int) $stmt->fetchColumn();
        };
        $unitCondition = $unitId !== null ? ' AND academic_unit_id=?' : '';
        $unitParams = $unitId !== null ? [$unitId] : [];

        $metrics['entries_today'] = $count(
            'SELECT COUNT(*) FROM access_sessions WHERE entry_at >= ? AND entry_at < ?' . $unitCondition,
            array_merge([$start, $end], $unitParams)
        );
        $metrics['exits_today'] = $count(
            'SELECT COUNT(*) FROM access_sessions WHERE exit_at IS NOT NULL AND exit_at >= ? AND exit_at < ?' . $unitCondition,
            array_merge([$start, $end], $unitParams)
        );
        $metrics['inside'] = $count('SELECT COUNT(*) FROM access_sessions WHERE status="OPEN"' . $unitCondition, $unitParams);
        $metrics['active_users'] = $count('SELECT COUNT(*) FROM users WHERE status="ACTIVE"' . $unitCondition, $unitParams);
        $metrics['pending_users'] = $count('SELECT COUNT(*) FROM users WHERE status="PENDING_REVIEW"' . $unitCondition, $unitParams);
        $metrics['active_motorcycles'] = $count(
            'SELECT COUNT(DISTINCT m.id) FROM motorcycles m JOIN user_motorcycles um ON um.motorcycle_id=m.id JOIN users u ON u.id=um.user_id WHERE m.status="ACTIVE"' . ($unitId !== null ? ' AND u.academic_unit_id=?' : ''),
            $unitParams
        );
        $metrics['pending_motorcycles'] = $count(
            'SELECT COUNT(DISTINCT m.id) FROM motorcycles m JOIN user_motorcycles um ON um.motorcycle_id=m.id JOIN users u ON u.id=um.user_id WHERE m.status="PENDING"' . ($unitId !== null ? ' AND u.academic_unit_id=?' : ''),
            $unitParams
        );
        $metrics['open_incidents'] = $count('SELECT COUNT(*) FROM incidents WHERE status IN ("OPEN","IN_REVIEW")' . $unitCondition, $unitParams);

        return $metrics;
    }

    public function personal(int $userId): array
    {
        $db = $this->db();
        $stmt = $db->prepare('SELECT COUNT(*) FROM user_motorcycles um JOIN motorcycles m ON m.id=um.motorcycle_id WHERE um.user_id=? AND um.status="ACTIVE" AND m.status="ACTIVE"');
        $stmt->execute([$userId]);
        $motorcycles = (int) $stmt->fetchColumn();
        $stmt = $db->prepare('SELECT COUNT(*) FROM access_sessions WHERE user_id=? AND entry_at >= DATE_SUB(NOW(), INTERVAL 30 DAY)');
        $stmt->execute([$userId]);
        $accesses = (int) $stmt->fetchColumn();
        return ['motorcycles' => $motorcycles, 'accesses_30d' => $accesses];
    }

    public function movement(int $days = 7, ?int $unitId = null): array
    {
        $days = max(1, min(31, $days));
        $byDay = [];
        $sql = 'SELECT DATE(entry_at) AS day, COUNT(*) AS entries, SUM(exit_at IS NOT NULL AND DATE(exit_at)=DATE(entry_at)) AS exits FROM access_sessions WHERE entry_at >= DATE_SUB(CURRENT_DATE, INTERVAL ' . ($days - 1) . ' DAY)';
        $params = [];
        if ($unitId !== null) {
            $sql .= ' AND academic_unit_id=?';
            $params[] = $unitId;
        }
        $sql .= ' GROUP BY DATE(entry_at) ORDER BY day';
        $stmt = $this->db()->prepare($sql);
        $stmt->execute($params);
        foreach ($stmt->fetchAll() as $row) {
            $byDay[$row['day']] = ['entries' => (int) $row['entries'], 'exits' => (int) $row['exits']];
        }

        $points = [];
        $today = new \DateTimeImmutable('today');
        for ($offset = $days - 1; $offset >= 0; $offset--) {
            $date = $today->modify('-' . $offset . ' days');
            $key = $date->format('Y-m-d');
            $points[] = ['label' => $date->format('d/m'), 'entries' => $byDay[$key]['entries'] ?? 0, 'exits' => $byDay[$key]['exits'] ?? 0];
        }
        return $points;
    }

    public function recent(int $limit = 8, ?int $unitId = null, ?int $days = null): array
    {
        $limit = max(1, min(20, $limit));
        $sql = 'SELECT a.id,a.status,a.entry_at,a.exit_at,m.plate,m.brand,m.model,CONCAT(u.first_name," ",u.last_name) AS user_name FROM access_sessions a JOIN users u ON u.id=a.user_id JOIN motorcycles m ON m.id=a.motorcycle_id';
        $conditions = [];
        $params = [];
        if ($days !== null) {
            $days = max(1, min(30, $days));
            $start = (new \DateTimeImmutable('today'))->modify('-' . ($days - 1) . ' days')->format('Y-m-d 00:00:00');
            $conditions[] = 'a.entry_at >= ?';
            $params[] = $start;
        }
        if ($unitId !== null) {
            $conditions[] = 'a.academic_unit_id=?';
            $params[] = $unitId;
        }
        if ($conditions) {
            $sql .= ' WHERE ' . implode(' AND ', $conditions);
        }
        $sql .= ' ORDER BY a.entry_at DESC LIMIT ' . $limit;
        $stmt = $this->db()->prepare($sql);
        $stmt->execute($params);
        return $stmt->fetchAll();
    }
}
