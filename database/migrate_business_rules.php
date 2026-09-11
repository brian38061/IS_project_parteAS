<?php
declare(strict_types=1);

/**
 * Migración idempotente para instalaciones que ya importaron el esquema MVP.
 * Ejecutar desde la raíz: php database/migrate_business_rules.php
 */
require dirname(__DIR__) . '/App/bootstrap.php';

use App\Core\Database;

$db = Database::connection();

try {
    $unitId = $db->query("SELECT id FROM academic_units WHERE code='ESCOM' LIMIT 1")->fetchColumn();
    if (!$unitId) {
        $legacyId = $db->query("SELECT id FROM academic_units WHERE code='ZACATENCO' LIMIT 1")->fetchColumn();
        if ($legacyId) {
            $stmt = $db->prepare("UPDATE academic_units SET name='Escuela Superior de Cómputo (ESCOM)', code='ESCOM' WHERE id=?");
            $stmt->execute([$legacyId]);
            $unitId = $legacyId;
        } else {
            $stmt = $db->prepare("INSERT INTO academic_units (name,code) VALUES (?,?)");
            $stmt->execute(['Escuela Superior de Cómputo (ESCOM)', 'ESCOM']);
            $unitId = (int) $db->lastInsertId();
        }
    } else {
        $stmt = $db->prepare("UPDATE academic_units SET name='Escuela Superior de Cómputo (ESCOM)', status='ACTIVE' WHERE id=?");
        $stmt->execute([$unitId]);
    }

    $types = ['ESTUDIANTE', 'TRABAJADOR', 'PROFESOR', 'PERSONAL_LIMPIEZA', 'EXTERNO', 'DIRECTIVO', 'POLICIA', 'ADMINISTRATIVO'];
    $stmt = $db->prepare('INSERT IGNORE INTO user_types (name) VALUES (?)');
    foreach ($types as $type) {
        $stmt->execute([$type]);
    }

    $db->prepare("UPDATE access_points SET name='Acceso principal', kind='ENTRY', status='ACTIVE' WHERE academic_unit_id=? AND name='Acceso principal'")->execute([$unitId]);
    $stmt = $db->prepare('INSERT INTO access_points (academic_unit_id,name,kind,status) VALUES (?,?,?,\'ACTIVE\') ON DUPLICATE KEY UPDATE kind=VALUES(kind),status=\'ACTIVE\'');
    $stmt->execute([$unitId, 'Acceso principal', 'ENTRY']);
    $stmt->execute([$unitId, 'Salida norte', 'EXIT']);
    $stmt->execute([$unitId, 'Salida sur', 'EXIT']);

    $permissions = [
        ['access.override', 'Autorizar correcciones de acceso'],
        ['reports.export', 'Exportar reportes'],
    ];
    $stmt = $db->prepare('INSERT IGNORE INTO permissions (name,description) VALUES (?,?)');
    foreach ($permissions as $permission) {
        $stmt->execute($permission);
    }

    $securityRole = $db->query("SELECT id FROM roles WHERE name='SEGURIDAD' LIMIT 1")->fetchColumn();
    if ($securityRole) {
        $stmt = $db->prepare("INSERT IGNORE INTO role_permissions (role_id,permission_id) SELECT ?,id FROM permissions WHERE name='access.override'");
        $stmt->execute([$securityRole]);
    }

    $columns = [
        'users' => [
            'profile_photo_path' => 'VARCHAR(255) NULL',
            'identity_document_path' => 'VARCHAR(255) NULL',
            'institutional_document_path' => 'VARCHAR(255) NULL',
            'privacy_accepted_at' => 'DATETIME NULL',
        ],
        'motorcycles' => [
            'vehicle_photo_path' => 'VARCHAR(255) NULL',
            'plate_photo_path' => 'VARCHAR(255) NULL',
            'ownership_document_path' => 'VARCHAR(255) NULL',
        ],
        'access_sessions' => [
            'entry_photo_path' => 'VARCHAR(255) NULL',
            'entry_plate_photo_path' => 'VARCHAR(255) NULL',
            'exit_photo_path' => 'VARCHAR(255) NULL',
        ],
    ];
    foreach ($columns as $table => $tableColumns) {
        foreach ($tableColumns as $column => $definition) {
            $check = $db->prepare('SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=? AND COLUMN_NAME=?');
            $check->execute([$table, $column]);
            if ((int) $check->fetchColumn() === 0) {
                $db->exec("ALTER TABLE `{$table}` ADD COLUMN `{$column}` {$definition}");
            }
        }
    }

    $db->exec("CREATE TABLE IF NOT EXISTS system_settings (
        id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
        academic_unit_id BIGINT UNSIGNED NOT NULL,
        setting_key VARCHAR(100) NOT NULL,
        setting_value VARCHAR(255) NOT NULL,
        updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
        UNIQUE KEY uq_system_setting (academic_unit_id, setting_key),
        FOREIGN KEY (academic_unit_id) REFERENCES academic_units(id) ON DELETE CASCADE
    ) ENGINE=InnoDB");
    $db->exec("CREATE TABLE IF NOT EXISTS incident_evidence (
        id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
        incident_id BIGINT UNSIGNED NOT NULL,
        file_path VARCHAR(255) NOT NULL,
        created_by BIGINT UNSIGNED NOT NULL,
        created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
        FOREIGN KEY (incident_id) REFERENCES incidents(id) ON DELETE CASCADE,
        FOREIGN KEY (created_by) REFERENCES users(id)
    ) ENGINE=InnoDB");
    $db->exec("CREATE TABLE IF NOT EXISTS api_tokens (
        id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
        user_id BIGINT UNSIGNED NOT NULL,
        device_identifier VARCHAR(180) NOT NULL,
        token_hash CHAR(64) NOT NULL,
        expires_at DATETIME NOT NULL,
        revoked_at DATETIME NULL,
        last_used_at DATETIME NULL,
        created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
        UNIQUE KEY uq_api_token_hash (token_hash),
        KEY idx_api_token_user (user_id, revoked_at, expires_at),
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
    ) ENGINE=InnoDB");
    $settings = [
        ['access_capacity', '0'],
        ['qr_ttl_seconds', '300'],
        ['geofence_radius_meters', '100'],
    ];
    $stmt = $db->prepare('INSERT INTO system_settings (academic_unit_id,setting_key,setting_value) VALUES (?,?,?) ON DUPLICATE KEY UPDATE setting_value=VALUES(setting_value)');
    foreach ($settings as [$key, $value]) {
        $stmt->execute([$unitId, $key, $value]);
    }

    $db->exec("DELETE rp FROM role_permissions rp JOIN roles r ON r.id=rp.role_id JOIN permissions p ON p.id=rp.permission_id WHERE r.name='ADMINISTRADOR' AND p.name IN ('user.manage','motorcycle.manage')");
    $adminRole = $db->query("SELECT id FROM roles WHERE name='ADMINISTRADOR' LIMIT 1")->fetchColumn();
    if ($adminRole) {
        $stmt = $db->prepare("INSERT IGNORE INTO role_permissions (role_id,permission_id) SELECT ?,id FROM permissions WHERE name IN ('reports.export')");
        $stmt->execute([$adminRole]);
    }

    if ($db->inTransaction()) {
        $db->commit();
    }
    echo "Migración ESCOM y reglas de negocio aplicada correctamente.\n";
} catch (Throwable $exception) {
    if ($db->inTransaction()) {
        $db->rollBack();
    }
    fwrite(STDERR, 'Migración fallida: ' . $exception->getMessage() . PHP_EOL);
    exit(1);
}
