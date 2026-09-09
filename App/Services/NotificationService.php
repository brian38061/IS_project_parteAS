<?php
declare(strict_types=1);

namespace App\Services;

use App\Core\Database;

final class NotificationService
{
    public static function forUser(int $userId, string $type, string $title, string $body, string $channel = 'INTERNAL'): void
    {
        $channel = in_array($channel, ['INTERNAL', 'PUSH', 'EMAIL'], true) ? $channel : 'INTERNAL';
        $stmt = Database::connection()->prepare('INSERT INTO notifications (user_id,type,title,body,channel,status) VALUES (?,?,?,?,?,"PENDING")');
        $stmt->execute([$userId, $type, $title, $body, $channel]);
    }

    public static function forRole(string $roleName, int $unitId, string $type, string $title, string $body): void
    {
        $stmt = Database::connection()->prepare('SELECT DISTINCT ur.user_id FROM user_roles ur JOIN roles r ON r.id=ur.role_id JOIN users u ON u.id=ur.user_id WHERE r.name=? AND u.academic_unit_id=? AND u.status="ACTIVE"');
        $stmt->execute([$roleName, $unitId]);
        foreach ($stmt->fetchAll(\PDO::FETCH_COLUMN) as $userId) {
            self::forUser((int) $userId, $type, $title, $body);
        }
    }
}
