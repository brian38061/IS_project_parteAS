<?php
declare(strict_types=1);

namespace App\Services;

use App\Core\Database;

final class QrService
{
    public static function currentForUser(int $userId): ?array
    {
        $stmt = Database::connection()->prepare('SELECT * FROM qr_credentials WHERE user_id=? AND status="ACTIVE" AND (expires_at IS NULL OR expires_at>NOW()) ORDER BY issued_at DESC LIMIT 1');
        $stmt->execute([$userId]);
        return $stmt->fetch() ?: null;
    }

    public static function issueForUser(int $userId): string
    {
        $current = self::currentForUser($userId);
        $plain = (string) ($_SESSION['qr_plain_' . $userId] ?? '');
        $renewBefore = time() + 45;
        if ($current && $plain !== '' && (!$current['expires_at'] || strtotime((string) $current['expires_at']) > $renewBefore)) {
            return $plain;
        }
        if ($current) {
            $stmt = Database::connection()->prepare('UPDATE qr_credentials SET status="REVOKED",revoked_at=NOW(),revoked_by=? WHERE id=?');
            $stmt->execute([$_SESSION['user']['id'] ?? null, $current['id']]);
        }

        $unitStmt = Database::connection()->prepare('SELECT academic_unit_id FROM users WHERE id=? LIMIT 1');
        $unitStmt->execute([$userId]);
        $unitId = (int) $unitStmt->fetchColumn();
        $ttl = SettingsService::integer($unitId, 'qr_ttl_seconds', (int) app_config('business.qr_ttl_seconds', 300));
        $ttl = max(60, min(3600, $ttl));
        $token = bin2hex(random_bytes(32));
        $sql = 'INSERT INTO qr_credentials (user_id,token_hash,status,issued_at,expires_at) VALUES (?,?,"ACTIVE",NOW(),DATE_ADD(NOW(), INTERVAL ' . $ttl . ' SECOND))';
        $stmt = Database::connection()->prepare($sql);
        $stmt->execute([$userId, hash('sha256', $token)]);
        $_SESSION['qr_plain_' . $userId] = $token;
        AuditService::log('QR_ISSUED', 'SUCCESS', 'qr_credentials', (int) Database::connection()->lastInsertId(), ['ttl_seconds' => $ttl]);
        return $token;
    }

    public static function ensureForUser(int $userId): ?string
    {
        $user = Database::connection()->prepare('SELECT status FROM users WHERE id=?');
        $user->execute([$userId]);
        if ($user->fetchColumn() !== 'ACTIVE') {
            return null;
        }
        $motorcycles = Database::connection()->prepare('SELECT COUNT(*) FROM user_motorcycles um JOIN motorcycles m ON m.id=um.motorcycle_id WHERE um.user_id=? AND um.status="ACTIVE" AND m.status="ACTIVE"');
        $motorcycles->execute([$userId]);
        if ((int) $motorcycles->fetchColumn() < 1) {
            return null;
        }
        return self::issueForUser($userId);
    }

    public static function revokeForUser(int $userId, ?int $revokedBy = null): void
    {
        $stmt = Database::connection()->prepare('UPDATE qr_credentials SET status="REVOKED",revoked_at=NOW(),revoked_by=? WHERE user_id=? AND status="ACTIVE"');
        $stmt->execute([$revokedBy, $userId]);
        unset($_SESSION['qr_plain_' . $userId]);
    }

    public static function validate(string $token): ?array
    {
        $token = trim($token);
        if ($token === '') {
            return null;
        }
        $hash = hash('sha256', $token);
        $stmt = Database::connection()->prepare('SELECT q.id AS qr_id,q.user_id,q.status AS qr_status,q.expires_at,u.status AS user_status,u.first_name,u.last_name,u.user_type_id,ut.name AS user_type,u.academic_unit_id,au.name AS unit_name,u.profile_photo_path FROM qr_credentials q JOIN users u ON u.id=q.user_id JOIN user_types ut ON ut.id=u.user_type_id JOIN academic_units au ON au.id=u.academic_unit_id WHERE q.token_hash=? AND au.status="ACTIVE" AND au.code="ESCOM" LIMIT 1');
        $stmt->execute([$hash]);
        $qr = $stmt->fetch();
        if (!$qr || $qr['qr_status'] !== 'ACTIVE' || ($qr['expires_at'] && strtotime((string) $qr['expires_at']) <= time()) || $qr['user_status'] !== 'ACTIVE') {
            return null;
        }
        $stmt = Database::connection()->prepare('SELECT m.*,um.status AS relation_status FROM motorcycles m JOIN user_motorcycles um ON um.motorcycle_id=m.id WHERE um.user_id=? AND um.status="ACTIVE" AND m.status="ACTIVE" ORDER BY m.id');
        $stmt->execute([$qr['user_id']]);
        $qr['motorcycles'] = $stmt->fetchAll();
        $stmt = Database::connection()->prepare('SELECT a.*,m.plate,m.brand,m.model FROM access_sessions a JOIN motorcycles m ON m.id=a.motorcycle_id WHERE a.user_id=? AND a.status="OPEN" ORDER BY a.entry_at DESC LIMIT 1');
        $stmt->execute([$qr['user_id']]);
        $qr['active_access'] = $stmt->fetch() ?: null;
        return $qr;
    }
}
