<?php
declare(strict_types=1);

namespace App\Controllers;

use App\Core\Auth;
use App\Core\Controller;
use App\Core\Database;

class EvidenceController extends Controller
{
    public function show(string $entity, string $id, string $kind): never
    {
        $entity = strtolower($entity);
        $kind = strtolower($kind);
        $permission = $entity === 'users' ? 'user.view' : ($entity === 'motorcycles' ? 'motorcycle.view' : 'incident.view');
        Auth::requirePermission($permission);

        $allowed = [
            'users' => ['identity' => 'identity_document_path', 'institutional' => 'institutional_document_path', 'profile' => 'profile_photo_path'],
            'motorcycles' => ['vehicle' => 'vehicle_photo_path', 'plate' => 'plate_photo_path', 'ownership' => 'ownership_document_path'],
        ];
        if (!isset($allowed[$entity][$kind])) {
            http_response_code(404);
            exit('Evidencia no encontrada.');
        }
        $column = $allowed[$entity][$kind];
        $table = $entity;
        $stmt = Database::connection()->prepare("SELECT {$column} AS file_path FROM {$table} WHERE id=? AND academic_unit_id=? LIMIT 1");
        if ($entity === 'motorcycles') {
            $stmt = Database::connection()->prepare("SELECT m.{$column} AS file_path FROM motorcycles m JOIN user_motorcycles um ON um.motorcycle_id=m.id JOIN users u ON u.id=um.user_id WHERE m.id=? AND u.academic_unit_id=? LIMIT 1");
        }
        $stmt->execute([(int) $id, (int) Auth::user()['academic_unit_id']]);
        $relativePath = $stmt->fetchColumn();
        $privateRoot = realpath(BASE_PATH . '/storage/private');
        $file = $relativePath ? realpath(BASE_PATH . '/' . ltrim((string) $relativePath, '/\\')) : false;
        if (!$privateRoot || !$file || !str_starts_with($file, $privateRoot . DIRECTORY_SEPARATOR) || !is_file($file)) {
            http_response_code(404);
            exit('Evidencia no disponible.');
        }
        $finfo = new \finfo(FILEINFO_MIME_TYPE);
        $mime = (string) $finfo->file($file);
        if (!in_array($mime, ['image/jpeg', 'image/png', 'image/webp', 'application/pdf'], true)) {
            http_response_code(415);
            exit('Formato de evidencia no permitido.');
        }
        header('Content-Type: ' . $mime);
        header('Content-Disposition: inline; filename="evidencia-' . (int) $id . '"');
        header('X-Content-Type-Options: nosniff');
        readfile($file);
        exit;
    }
}
