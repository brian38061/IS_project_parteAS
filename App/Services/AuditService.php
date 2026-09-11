<?php
declare(strict_types=1);

namespace App\Services;

use App\Core\Database;

class AuditService
{
    public static function log(string $action, string $result = 'SUCCESS', ?string $entityType = null, ?int $entityId = null, array $metadata = [], ?array $actor = null): void
    {
        $user = $actor ?? ($_SESSION['user'] ?? null);
        $stmt = Database::connection()->prepare('INSERT INTO audit_logs (actor_user_id,academic_unit_id,action,entity_type,entity_id,result,metadata,ip_address) VALUES (?,?,?,?,?,?,?,?)');
        $stmt->execute([$user['id'] ?? null,$user['academic_unit_id'] ?? null,$action,$entityType,$entityId,$result,$metadata ? json_encode($metadata, JSON_UNESCAPED_UNICODE) : null,$_SERVER['REMOTE_ADDR'] ?? null]);
    }
}
