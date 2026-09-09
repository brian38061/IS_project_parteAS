<?php
declare(strict_types=1);

namespace App\Services;

use App\Core\Database;

final class SettingsService
{
    public static function integer(int $unitId, string $key, int $fallback): int
    {
        try {
            $stmt = Database::connection()->prepare('SELECT setting_value FROM system_settings WHERE academic_unit_id=? AND setting_key=? LIMIT 1');
            $stmt->execute([$unitId, $key]);
            $value = $stmt->fetchColumn();
            return $value === false ? $fallback : (int) $value;
        } catch (\Throwable) {
            return $fallback;
        }
    }
}
