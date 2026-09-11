<?php
declare(strict_types=1);

require dirname(__DIR__) . '/App/bootstrap.php';

use App\Core\Database;

$db = Database::connection();
$email = 'admin@ipn.local';
$password = 'Admin123!';
$unit = $db->query("SELECT id FROM academic_units WHERE code='ESCOM' LIMIT 1")->fetchColumn();
$type = $db->query("SELECT id FROM user_types WHERE name = 'TRABAJADOR'")->fetchColumn();

$db->beginTransaction();
try {
    $stmt = $db->prepare('SELECT id FROM users WHERE email = ?');
    $stmt->execute([$email]);
    $userId = $stmt->fetchColumn();
    if (!$userId) {
        $stmt = $db->prepare('INSERT INTO users (academic_unit_id,user_type_id,institutional_id,first_name,last_name,email,password_hash,status,approved_at) VALUES (?,?,?,?,?,?,?,"ACTIVE",NOW())');
        $stmt->execute([$unit, $type, 'ADMIN-001', 'Administrador', 'del sistema', $email, password_hash($password, PASSWORD_DEFAULT)]);
        $userId = (int) $db->lastInsertId();
    }
    $stmt = $db->prepare('SELECT id FROM roles WHERE name = "SUPERADMINISTRADOR"');
    $roleId = $stmt->execute() ? $stmt->fetchColumn() : null;
    $stmt = $db->prepare('INSERT IGNORE INTO user_roles (user_id, role_id, academic_unit_id) VALUES (?,?,?)');
    $stmt->execute([$userId, $roleId, $unit]);
    $db->commit();
    echo "Administrador listo: {$email}\nContraseña inicial: {$password}\nCámbiala antes de usar producción.\n";
} catch (Throwable $e) {
    $db->rollBack();
    throw $e;
}
