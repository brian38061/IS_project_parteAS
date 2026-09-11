<?php
declare(strict_types=1);

namespace App\Services;

use App\Core\Database;
use App\Models\User;
use RuntimeException;

final class MobileTokenService
{
    private const TOKEN_TTL_DAYS = 30;

    public static function issue(array $user, string $deviceIdentifier, ?string $appVersion = null): array
    {
        $deviceIdentifier = trim($deviceIdentifier);
        if ($deviceIdentifier === '' || strlen($deviceIdentifier) > 180) {
            throw new RuntimeException('El identificador del dispositivo es obligatorio.');
        }

        $db = Database::connection();
        $db->beginTransaction();
        try {
            $stmt = $db->prepare('UPDATE api_tokens SET revoked_at=NOW() WHERE user_id=? AND device_identifier=? AND revoked_at IS NULL');
            $stmt->execute([(int) $user['id'], $deviceIdentifier]);

            $token = bin2hex(random_bytes(32));
            $expiresAt = (new \DateTimeImmutable())->modify('+' . self::TOKEN_TTL_DAYS . ' days')->format('Y-m-d H:i:s');
            $stmt = $db->prepare('INSERT INTO api_tokens (user_id,device_identifier,token_hash,expires_at) VALUES (?,?,?,?)');
            $stmt->execute([(int) $user['id'], $deviceIdentifier, hash('sha256', $token), $expiresAt]);
            $tokenId = (int) $db->lastInsertId();
            $db->commit();

            AuditService::log('MOBILE_TOKEN_ISSUED', 'SUCCESS', 'api_tokens', $tokenId, [
                'device_identifier' => substr($deviceIdentifier, 0, 80),
                'app_version' => $appVersion ? substr($appVersion, 0, 30) : null,
            ], $user);

            return [
                'access_token' => $token,
                'token_type' => 'Bearer',
                'expires_in' => self::TOKEN_TTL_DAYS * 86400,
            ];
        } catch (\Throwable $exception) {
            if ($db->inTransaction()) {
                $db->rollBack();
            }
            throw $exception;
        }
    }

    public static function authenticate(?string $authorization): ?array
    {
        if (!$authorization || !preg_match('/^Bearer\s+([A-Za-z0-9]{32,128})$/i', trim($authorization), $matches)) {
            return null;
        }

        $stmt = Database::connection()->prepare(
            'SELECT t.id AS api_token_id,t.expires_at AS token_expires_at,u.*,ut.name AS user_type,au.name AS unit_name
             FROM api_tokens t
             JOIN users u ON u.id=t.user_id
             JOIN user_types ut ON ut.id=u.user_type_id
             JOIN academic_units au ON au.id=u.academic_unit_id
             WHERE t.token_hash=? AND t.revoked_at IS NULL AND t.expires_at>NOW() AND u.status="ACTIVE" AND au.status="ACTIVE" AND au.code="ESCOM"
             LIMIT 1'
        );
        $stmt->execute([hash('sha256', $matches[1])]);
        $user = $stmt->fetch();
        if (!$user) {
            return null;
        }

        Database::connection()->prepare('UPDATE api_tokens SET last_used_at=NOW() WHERE id=?')->execute([(int) $user['api_token_id']]);
        $user['permissions'] = (new User())->permissions((int) $user['id']);
        $user['is_superadmin'] = (new User())->isSuperadmin((int) $user['id']);
        return $user;
    }

    public static function revoke(?string $authorization): void
    {
        if (!$authorization || !preg_match('/^Bearer\s+([A-Za-z0-9]{32,128})$/i', trim($authorization), $matches)) {
            return;
        }
        $stmt = Database::connection()->prepare('UPDATE api_tokens SET revoked_at=NOW() WHERE token_hash=? AND revoked_at IS NULL');
        $stmt->execute([hash('sha256', $matches[1])]);
    }
}
