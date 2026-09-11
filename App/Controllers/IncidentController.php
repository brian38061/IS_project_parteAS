<?php
declare(strict_types=1);

namespace App\Controllers;

use App\Core\Auth;
use App\Core\Controller;
use App\Models\Incident;
use App\Services\AuditService;
use App\Services\NotificationService;
use App\Services\UploadService;
use Throwable;

class IncidentController extends Controller
{
    private const TYPES = [
        'REPORTE_SEGURIDAD',
        'INTENTO_ROBO',
        'QR_INVALIDO',
        'QR_REVOCADO',
        'SALIDA_SIN_ENTRADA',
        'ENTRADA_SIN_SALIDA',
        'MOTOCICLETA_NO_REGISTRADA',
        'INCONSISTENCIA_MOTOCICLETA',
        'CREDENCIAL_INVALIDA',
        'REPORTE_LIBRE',
    ];

    public function index(): void
    {
        Auth::requirePermission('incident.view');
        $incidents = (new Incident())->all((int) Auth::user()['academic_unit_id']);
        $this->render('admin/incidents', [
            'title' => 'Incidencias',
            'incidents' => $incidents,
            'summary' => [
                'total' => count($incidents),
                'open' => count(array_filter($incidents, fn (array $i): bool => in_array($i['status'], ['OPEN', 'IN_REVIEW'], true))),
                'critical' => count(array_filter($incidents, fn (array $i): bool => $i['severity'] === 'CRITICAL')),
                'resolved' => count(array_filter($incidents, fn (array $i): bool => $i['status'] === 'RESOLVED')),
            ],
        ]);
    }

    public function store(): void
    {
        Auth::requirePermission('incident.manage');
        verify_csrf();
        $user = Auth::user();
        $type = (string) ($_POST['type'] ?? 'REPORTE_SEGURIDAD');
        $severity = (string) ($_POST['severity'] ?? 'WARNING');
        $description = trim((string) ($_POST['description'] ?? ''));
        if (!in_array($type, self::TYPES, true)) {
            flash('error', 'El tipo de incidencia no es válido.');
            $this->redirect('/admin/incidents');
        }
        if (!in_array($severity, ['INFO', 'WARNING', 'CRITICAL'], true)) {
            flash('error', 'La prioridad de la incidencia no es válida.');
            $this->redirect('/admin/incidents');
        }
        if ($description === '') {
            flash('error', 'La descripción es obligatoria.');
            $this->redirect('/admin/incidents');
        }
        try {
            $evidencePaths = [];
            $files = $_FILES['evidence'] ?? null;
            if (is_array($files) && is_array($files['name'] ?? null)) {
                $totalFiles = min(count($files['name']), 3);
                for ($index = 0; $index < $totalFiles; $index++) {
                    $path = UploadService::image([
                        'name' => $files['name'][$index] ?? '',
                        'type' => $files['type'][$index] ?? '',
                        'tmp_name' => $files['tmp_name'][$index] ?? '',
                        'error' => $files['error'][$index] ?? UPLOAD_ERR_NO_FILE,
                        'size' => $files['size'][$index] ?? 0,
                    ], 'incidents');
                    if ($path) {
                        $evidencePaths[] = $path;
                    }
                }
            }
            $data = [
                'academic_unit_id' => $user['academic_unit_id'],
                'access_session_id' => ($_POST['access_session_id'] ?? '') !== '' ? (int) $_POST['access_session_id'] : null,
                'user_id' => ($_POST['user_id'] ?? '') !== '' ? (int) $_POST['user_id'] : null,
                'motorcycle_id' => ($_POST['motorcycle_id'] ?? '') !== '' ? (int) $_POST['motorcycle_id'] : null,
                'reported_by' => $user['id'],
                'type' => $type,
                'severity' => $severity,
                'description' => $description,
                'evidence_paths' => $evidencePaths,
            ];
            $id = (new Incident())->create($data);
            AuditService::log('INCIDENT_CREATED', 'SUCCESS', 'incidents', $id, ['type' => $type, 'severity' => $severity, 'evidence_count' => count($evidencePaths)]);
            try {
                $title = $severity === 'CRITICAL' ? 'Incidencia crítica' : 'Nueva incidencia';
                NotificationService::forRole('SUPERADMINISTRADOR', (int) $user['academic_unit_id'], 'INCIDENT_CREATED', $title, 'Se registró una incidencia de tipo: ' . str_replace('_', ' ', $type) . '.');
                NotificationService::forRole('ADMINISTRADOR', (int) $user['academic_unit_id'], 'INCIDENT_CREATED', $title, 'Se registró una incidencia de tipo: ' . str_replace('_', ' ', $type) . '.');
            } catch (Throwable) {
                // La notificación no debe revertir un reporte ya guardado.
            }
            flash('success', 'Incidencia creada.');
        } catch (Throwable $e) {
            flash('error', $e->getMessage() ?: 'No se pudo registrar la incidencia.');
        }
        $this->redirect('/admin/incidents');
    }

    public function resolve(string $id): void
    {
        Auth::requirePermission('incident.manage');
        verify_csrf();
        try {
            (new Incident())->resolve((int) $id, (int) Auth::user()['id'], trim((string) ($_POST['resolution'] ?? '')), (int) Auth::user()['academic_unit_id']);
            AuditService::log('INCIDENT_RESOLVED', 'SUCCESS', 'incidents', (int) $id);
            flash('success', 'Incidencia resuelta.');
        } catch (Throwable $e) {
            flash('error', $e->getMessage());
        }
        $this->redirect('/admin/incidents');
    }
}
