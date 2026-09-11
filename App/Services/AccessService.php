<?php
declare(strict_types=1);

namespace App\Services;

use App\Core\Database;
use RuntimeException;

final class AccessService
{
    public static function open(array $qr, int $motorcycleId, int $operatorId, int $pointId, string $idempotency, array $evidence = []): int
    {
        if ($motorcycleId < 1 || $pointId < 1 || $idempotency === '') {
            throw new RuntimeException('La entrada requiere motocicleta, punto y folio de operación.');
        }
        if (empty($evidence['entry_photo_path']) || empty($evidence['entry_plate_photo_path'])) {
            throw new RuntimeException('La entrada requiere evidencia de la motocicleta y de la placa.');
        }
        $db = Database::connection();
        $db->beginTransaction();
        try {
            self::assertPoint($db, $pointId, (int) $qr['academic_unit_id'], 'ENTRY');
            $stmt = $db->prepare('SELECT id FROM access_sessions WHERE entered_by=? AND entry_idempotency_key=?');
            $stmt->execute([$operatorId, $idempotency]);
            if ($id = $stmt->fetchColumn()) {
                $db->commit();
                return (int) $id;
            }

            $stmt = $db->prepare('SELECT COUNT(*) FROM access_sessions WHERE user_id=? AND status="OPEN" FOR UPDATE');
            $stmt->execute([$qr['user_id']]);
            if ((int) $stmt->fetchColumn() > 0) {
                throw new RuntimeException('Advertencia: este usuario ya tiene una estancia activa. Verifica si debe registrar su salida.');
            }
            $stmt = $db->prepare('SELECT COUNT(*) FROM access_sessions WHERE motorcycle_id=? AND status="OPEN" FOR UPDATE');
            $stmt->execute([$motorcycleId]);
            if ((int) $stmt->fetchColumn() > 0) {
                throw new RuntimeException('Advertencia: la motocicleta ya tiene una entrada activa.');
            }
            $stmt = $db->prepare('SELECT COUNT(*) FROM user_motorcycles um JOIN motorcycles m ON m.id=um.motorcycle_id WHERE um.user_id=? AND um.motorcycle_id=? AND um.status="ACTIVE" AND m.status="ACTIVE"');
            $stmt->execute([$qr['user_id'], $motorcycleId]);
            if ((int) $stmt->fetchColumn() !== 1) {
                throw new RuntimeException('La motocicleta no está autorizada para este usuario.');
            }

            $stmt = $db->prepare('INSERT INTO access_sessions (academic_unit_id,user_id,motorcycle_id,entry_point_id,entered_by,status,entry_at,entry_idempotency_key,entry_photo_path,entry_plate_photo_path) VALUES (?,?,?,?,?,"OPEN",NOW(),?,?,?)');
            $stmt->execute([
                $qr['academic_unit_id'],
                $qr['user_id'],
                $motorcycleId,
                $pointId,
                $operatorId,
                $idempotency,
                $evidence['entry_photo_path'] ?? null,
                $evidence['entry_plate_photo_path'] ?? null,
            ]);
            $id = (int) $db->lastInsertId();
            $db->commit();
            AuditService::log('ACCESS_ENTRY', 'SUCCESS', 'access_sessions', $id, ['motorcycle_id' => $motorcycleId, 'point_id' => $pointId, 'evidence' => (bool) ($evidence['entry_photo_path'] ?? null)]);
            try {
                NotificationService::forUser((int) $qr['user_id'], 'ACCESS_ENTRY', 'Entrada registrada', 'Tu entrada a ESCOM quedó registrada con el folio #' . $id . '.');
            } catch (\Throwable) {
                // La notificación no debe revertir una entrada confirmada.
            }
            return $id;
        } catch (\Throwable $e) {
            if ($db->inTransaction()) {
                $db->rollBack();
            }
            throw $e;
        }
    }

    public static function close(int $accessId, int $operatorId, int $pointId, string $idempotency, ?int $expectedUserId = null, ?string $exitPhotoPath = null): void
    {
        if ($accessId < 1 || $pointId < 1 || $idempotency === '') {
            throw new RuntimeException('La salida requiere una sesión, punto y folio de operación.');
        }
        $db = Database::connection();
        $db->beginTransaction();
        try {
            $stmt = $db->prepare('SELECT id,status,user_id,academic_unit_id FROM access_sessions WHERE id=? FOR UPDATE');
            $stmt->execute([$accessId]);
            $access = $stmt->fetch();
            if (!$access) {
                throw new RuntimeException('La entrada no existe.');
            }
            if ($expectedUserId !== null && (int) $access['user_id'] !== $expectedUserId) {
                throw new RuntimeException('La sesión activa no corresponde al QR presentado.');
            }
            if ($access['status'] !== 'OPEN') {
                $db->commit();
                return;
            }
            self::assertPoint($db, $pointId, (int) $access['academic_unit_id'], 'EXIT');
            $stmt = $db->prepare('SELECT id FROM access_sessions WHERE exited_by=? AND exit_idempotency_key=?');
            $stmt->execute([$operatorId, $idempotency]);
            if ($stmt->fetchColumn()) {
                $db->commit();
                return;
            }
            $stmt = $db->prepare('UPDATE access_sessions SET status="CLOSED",exit_point_id=?,exited_by=?,exit_at=NOW(),exit_idempotency_key=?,exit_photo_path=? WHERE id=? AND status="OPEN"');
            $stmt->execute([$pointId, $operatorId, $idempotency, $exitPhotoPath, $accessId]);
            if ($stmt->rowCount() !== 1) {
                throw new RuntimeException('La salida no pudo registrarse porque la sesión cambió de estado.');
            }
            $db->commit();
            AuditService::log('ACCESS_EXIT', 'SUCCESS', 'access_sessions', $accessId, ['point_id' => $pointId]);
            try {
                NotificationService::forUser((int) $access['user_id'], 'ACCESS_EXIT', 'Salida registrada', 'Tu salida de ESCOM quedó registrada correctamente.');
            } catch (\Throwable) {
                // La notificación no debe revertir una salida confirmada.
            }
        } catch (\Throwable $e) {
            if ($db->inTransaction()) {
                $db->rollBack();
            }
            throw $e;
        }
    }

    private static function assertPoint(\PDO $db, int $pointId, ?int $unitId, string $direction): void
    {
        $sql = 'SELECT id,academic_unit_id,kind FROM access_points WHERE id=? AND status="ACTIVE"';
        $stmt = $db->prepare($sql);
        $stmt->execute([$pointId]);
        $point = $stmt->fetch();
        if (!$point) {
            throw new RuntimeException('El punto de acceso no está activo.');
        }
        if ($unitId !== null && (int) $point['academic_unit_id'] !== $unitId) {
            throw new RuntimeException('El punto no pertenece a la sede de la credencial.');
        }
        $kind = strtoupper((string) $point['kind']);
        $allowed = $direction === 'ENTRY' ? ['ENTRY', 'BOTH', 'CASETA'] : ['EXIT', 'BOTH', 'CASETA'];
        if (!in_array($kind, $allowed, true)) {
            throw new RuntimeException($direction === 'ENTRY' ? 'Selecciona un punto de entrada.' : 'Selecciona un punto de salida.');
        }
    }
}
