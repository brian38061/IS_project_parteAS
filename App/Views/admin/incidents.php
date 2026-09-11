<?php
$module = 'incidents';
$moduleKpis = [
    ['icon' => 'fa-list', 'label' => 'Total', 'value' => $summary['total'], 'tone' => 'blue'],
    ['icon' => 'fa-triangle-exclamation', 'label' => 'Abiertas', 'value' => $summary['open'], 'tone' => 'amber'],
    ['icon' => 'fa-bolt', 'label' => 'Críticas', 'value' => $summary['critical'], 'tone' => 'red'],
    ['icon' => 'fa-circle-check', 'label' => 'Resueltas', 'value' => $summary['resolved'], 'tone' => 'green'],
];
$incidentTypeLabels = [
    'REPORTE_SEGURIDAD' => 'Reporte de seguridad',
    'INTENTO_ROBO' => 'Intento de robo',
    'QR_INVALIDO' => 'QR inválido',
    'QR_REVOCADO' => 'QR revocado',
    'SALIDA_SIN_ENTRADA' => 'Salida sin entrada',
    'ENTRADA_SIN_SALIDA' => 'Entrada sin salida',
    'MOTOCICLETA_NO_REGISTRADA' => 'Motocicleta no registrada',
    'INCONSISTENCIA_MOTOCICLETA' => 'Inconsistencia de motocicleta',
    'CREDENCIAL_INVALIDA' => 'Credencial inválida',
    'REPORTE_LIBRE' => 'Reporte libre',
];
$incidentStatusLabels = [
    'ALL' => 'Todos',
    'OPEN' => 'Abiertas',
    'IN_REVIEW' => 'En revisión',
    'RESOLVED' => 'Resueltas',
    'CANCELLED' => 'Canceladas',
];
require BASE_PATH . '/views/partials/kpi-strip.php';
?>

<div class="incidents-page">
    <div class="incidents-filterbar incidents-filterbar--standalone" aria-label="Filtros de incidencias">
        <div class="incidents-filter-main">
            <label class="incidents-search">
                <i class="fa-solid fa-magnifying-glass" aria-hidden="true"></i>
                <span class="sr-only">Buscar incidencias</span>
                <input type="search" data-incident-filter placeholder="Buscar tipo, descripción o estado" aria-label="Buscar tipo, descripción o estado" autocomplete="off">
                <kbd>/</kbd>
            </label>
            <div class="incidents-filter-controls" data-incidents-filters>
                <div class="incident-filter-dropdown" data-filter-dropdown data-filter-key="type">
                    <button class="incident-filter-trigger" type="button" data-filter-trigger aria-expanded="false">
                        <span class="incident-filter-trigger-label">Tipo</span>
                        <strong data-filter-value>Todos</strong>
                        <i class="fa-solid fa-chevron-down" aria-hidden="true"></i>
                    </button>
                    <div class="incident-filter-menu" data-filter-menu hidden>
                        <label class="incident-filter-option incident-filter-option-all">
                            <input type="checkbox" value="" data-incident-type-option checked>
                            <span class="incident-filter-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                            <strong>Todos los tipos</strong>
                        </label>
                        <?php foreach ($incidentTypeLabels as $typeValue => $typeLabel): ?>
                            <label class="incident-filter-option">
                                <input type="checkbox" value="<?= e($typeValue) ?>" data-incident-type-option>
                                <span class="incident-filter-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                                <span><?= e($typeLabel) ?></span>
                            </label>
                        <?php endforeach; ?>
                    </div>
                </div>
                <div class="incident-filter-dropdown" data-filter-dropdown data-filter-key="status">
                    <button class="incident-filter-trigger" type="button" data-filter-trigger aria-expanded="false">
                        <span class="incident-filter-trigger-label">Estado</span>
                        <strong data-filter-value>Todos</strong>
                        <i class="fa-solid fa-chevron-down" aria-hidden="true"></i>
                    </button>
                    <div class="incident-filter-menu" data-filter-menu hidden>
                        <?php foreach ($incidentStatusLabels as $statusValue => $statusLabel): ?>
                            <label class="incident-filter-option<?= $statusValue === 'ALL' ? ' incident-filter-option-all' : '' ?>">
                                <input type="radio" name="incident_status_filter" value="<?= e($statusValue) ?>" data-incident-status-option<?= $statusValue === 'ALL' ? ' checked' : '' ?>>
                                <span class="incident-filter-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                                <?php if ($statusValue === 'ALL'): ?><strong><?= e($statusLabel) ?></strong><?php else: ?><span><?= e($statusLabel) ?></span><?php endif; ?>
                            </label>
                        <?php endforeach; ?>
                    </div>
                </div>
                <div class="incidents-filter-actions">
                    <button class="btn btn-primary btn-sm" type="button" data-incidents-apply><i class="fa-solid fa-filter" aria-hidden="true"></i> Aplicar</button>
                    <button class="btn btn-secondary btn-sm" type="button" data-incidents-clear><i class="fa-solid fa-eraser" aria-hidden="true"></i> Limpiar</button>
                </div>
            </div>
        </div>
        <span class="incidents-filter-count" aria-live="polite"><strong data-filter-count><?= e((string) count($incidents)) ?></strong> visibles</span>
    </div>

    <section class="card incidents-list-card incidents-list-card--full">
            <div class="incidents-list-heading">
                <div>
                    <span class="kicker">Reportes desde la aplicación móvil</span>
                    <h3>Incidencias reportadas</h3>
                </div>
                <span class="incidents-list-state"><i class="fa-solid fa-database" aria-hidden="true"></i> <?= e((string) count($incidents)) ?> registros</span>
            </div>

            <div class="table-wrap incidents-table-scroll">
                <table class="table incidents-table">
                    <caption class="sr-only">Incidencias recientes del sistema</caption>
                    <thead>
                        <tr>
                            <th scope="col">Incidencia</th>
                            <th scope="col">Reportó</th>
                            <th scope="col">Detalle</th>
                            <th scope="col">Estado</th>
                            <th scope="col">Acción</th>
                        </tr>
                    </thead>
                    <tbody>
                        <?php if (!$incidents): ?>
                            <tr class="incidents-empty-state">
                                <td colspan="5" class="incidents-empty">
                                    <span class="incidents-empty-icon"><i class="fa-solid fa-clipboard-check" aria-hidden="true"></i></span>
                                    <strong>No hay incidencias registradas</strong>
                                    <small>Los reportes nuevos aparecerán aquí para su seguimiento.</small>
                                </td>
                            </tr>
                        <?php endif; ?>
                        <?php foreach ($incidents as $i): ?>
                            <?php
                            $typeLabel = $incidentTypeLabels[$i['type']] ?? ucwords(strtolower(str_replace('_', ' ', (string) $i['type'])));
                            $severityIcon = $i['severity'] === 'CRITICAL' ? 'fa-bolt' : ($i['severity'] === 'WARNING' ? 'fa-triangle-exclamation' : 'fa-circle-info');
                            $severityLabel = $i['severity'] === 'CRITICAL' ? 'Crítica' : ($i['severity'] === 'WARNING' ? 'Preventiva' : 'Informativa');
                            ?>
                            <tr class="incident-row incident-row--<?= e(strtolower($i['severity'])) ?>" data-table-row data-incident-type="<?= e((string) $i['type']) ?>" data-incident-status="<?= e((string) $i['status']) ?>">
                                <td>
                                    <div class="incident-type-cell">
                                        <span class="incident-type-icon"><i class="fa-solid <?= e($severityIcon) ?>" aria-hidden="true"></i></span>
                                        <span><strong><?= e($typeLabel) ?></strong><small><?= e($severityLabel) ?></small></span>
                                    </div>
                                </td>
                                <td><span class="incident-reporter"><i class="fa-solid fa-user" aria-hidden="true"></i> <?= e($i['reported_name'] ?? '—') ?></span></td>
                                <td><span class="incident-description"><?= e(mb_strimwidth((string) $i['description'], 0, 58, '…')) ?></span></td>
                                <td><span class="badge incident-status incident-status--<?= e(status_class($i['status'])) ?>"><i class="fa-solid <?= $i['status'] === 'RESOLVED' ? 'fa-circle-check' : 'fa-clock' ?>" aria-hidden="true"></i> <?= e(status_label($i['status'])) ?></span></td>
                                <td>
                                    <?php if ($i['status'] !== 'RESOLVED' && can('incident.manage')): ?>
                                        <form method="post" action="<?= e(url('/admin/incidents/' . $i['id'] . '/resolve')) ?>" data-confirm="¿Confirmas marcar esta incidencia como resuelta?">
                                            <?= csrf_field() ?>
                                            <button class="btn btn-success btn-sm" type="submit"><i class="fa-solid fa-check" aria-hidden="true"></i> Resolver</button>
                                        </form>
                                    <?php else: ?>
                                        <span class="incident-no-action"><?= $i['status'] === 'RESOLVED' ? 'Completada' : 'Solo lectura' ?></span>
                                    <?php endif; ?>
                                </td>
                            </tr>
                        <?php endforeach; ?>
                        <tr class="incidents-filter-empty" hidden>
                            <td colspan="5" class="incidents-empty incidents-empty--filter">
                                <span class="incidents-empty-icon"><i class="fa-solid fa-filter-circle-xmark" aria-hidden="true"></i></span>
                                <strong>Sin coincidencias</strong>
                                <small>Prueba con otro tipo, descripción o estado.</small>
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <footer class="incidents-list-footer">
                <span><i class="fa-solid fa-clock-rotate-left" aria-hidden="true"></i> Ordenadas de la más reciente a la más antigua</span>
                <span><?= can('incident.manage') ? 'Gestión habilitada' : 'Vista administrativa · solo lectura' ?></span>
            </footer>
    </section>
</div>
