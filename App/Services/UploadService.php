<?php
declare(strict_types=1);

namespace App\Services;

use RuntimeException;

final class UploadService
{
    private const DOCUMENT_MIMES = [
        'image/jpeg' => 'jpg',
        'image/png' => 'png',
        'image/webp' => 'webp',
        'application/pdf' => 'pdf',
    ];

    private const IMAGE_MIMES = [
        'image/jpeg' => 'jpg',
        'image/png' => 'png',
        'image/webp' => 'webp',
    ];

    public static function document(?array $file, string $folder): ?string
    {
        return self::store($file, $folder, self::DOCUMENT_MIMES);
    }

    public static function image(?array $file, string $folder): ?string
    {
        return self::store($file, $folder, self::IMAGE_MIMES);
    }

    private static function store(?array $file, string $folder, array $allowedMimes): ?string
    {
        if (!$file || (int) ($file['error'] ?? UPLOAD_ERR_NO_FILE) === UPLOAD_ERR_NO_FILE) {
            return null;
        }
        if ((int) ($file['error'] ?? UPLOAD_ERR_OK) !== UPLOAD_ERR_OK) {
            throw new RuntimeException('El archivo no pudo cargarse correctamente.');
        }
        if ((int) ($file['size'] ?? 0) > 5 * 1024 * 1024) {
            throw new RuntimeException('Cada archivo debe pesar como máximo 5 MB.');
        }
        $temporaryPath = (string) ($file['tmp_name'] ?? '');
        if ($temporaryPath === '' || !is_uploaded_file($temporaryPath)) {
            throw new RuntimeException('El archivo recibido no es válido.');
        }
        $finfo = new \finfo(FILEINFO_MIME_TYPE);
        $mime = (string) $finfo->file($temporaryPath);
        if (!isset($allowedMimes[$mime])) {
            throw new RuntimeException('Formato no permitido. Usa JPG, PNG, WEBP o PDF.');
        }

        $folder = trim(str_replace('..', '', $folder), '/\\');
        $directory = BASE_PATH . '/storage/private/' . $folder;
        if (!is_dir($directory) && !mkdir($directory, 0750, true) && !is_dir($directory)) {
            throw new RuntimeException('No se pudo preparar el almacenamiento seguro.');
        }
        $filename = bin2hex(random_bytes(18)) . '.' . $allowedMimes[$mime];
        $destination = $directory . DIRECTORY_SEPARATOR . $filename;
        if (!move_uploaded_file($temporaryPath, $destination)) {
            throw new RuntimeException('No se pudo guardar el archivo de evidencia.');
        }
        return 'storage/private/' . $folder . '/' . $filename;
    }
}
