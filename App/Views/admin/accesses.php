<?php
$module = 'accesses';
$activeTab = ($activeTab ?? 'history') === 'inside' ? 'inside' : 'history';
$insideRows = $insideRows ?? [];
$visibleRows = $activeTab === 'inside' ? $insideRows : $rows;
$pointOptions = [];
foreach ($visibleRows as $accessRow) {
    foreach (['entry_point', 'exit_point'] as $pointKey) {
        $point = trim((string) ($accessRow[$pointKey] ?? ''));
        if ($point !== '') {
            $pointOptions[$point] = $point;
        }
    }
}
natcasesort($pointOptions);
$statusOptions = $activeTab === 'inside'
    ? ['OPEN' => 'Dentro']
    : ['OPEN' => 'Abiertos', 'CLOSED' => 'Cerrados', 'INCIDENT' => 'Incidencias'];
$moduleKpis = [
    ['icon' => 'fa-right-left', 'label' => 'Movimientos hoy', 'value' => $summary['today'], 'tone' => 'blue'],
    ['icon' => 'fa-arrow-right-from-bracket', 'label' => 'Salidas hoy', 'value' => $summary['closed'], 'tone' => 'green'],
    ['icon' => 'fa-warehouse', 'label' => 'Dentro ahora', 'value' => $summary['inside'], 'tone' => 'violet'],
    ['icon' => 'fa-list-check', 'label' => 'Registros visibles', 'value' => count($visibleRows), 'tone' => 'amber'],
];
require BASE_PATH . '/views/partials/kpi-strip.php';
?>

<div class="accesses-page">
    <section class="accesses-filterbar" aria-label="Filtros de accesos">
        <div class="accesses-filter-main">
            <label class="access-search">
                <i class="fa-solid fa-magnifying-glass" aria-hidden="true"></i>
                <span class="sr-only">Buscar registros</span>
                <input type="search" data-access-filter placeholder="<?= $activeTab === 'inside' ? 'Buscar por usuario, placa o punto' : 'Buscar por usuario, placa o folio' ?>" aria-label="Buscar registros de acceso" autocomplete="off">
                <kbd>/</kbd>
            </label>
            <div class="accesses-filter-controls" data-access-filters data-current-view="<?= e($activeTab) ?>">
                <div class="access-filter-dropdown" data-filter-dropdown data-filter-key="point">
                    <button class="access-filter-trigger" type="button" data-filter-trigger aria-expanded="false">
                        <span class="access-filter-trigger-label">Punto</span>
                        <strong data-filter-value>Todos</strong>
                        <i class="fa-solid fa-chevron-down" aria-hidden="true"></i>
                    </button>
                    <div class="access-filter-menu" data-filter-menu hidden>
                        <label class="access-filter-option access-filter-option-all">
                            <input type="checkbox" value="" data-point-option checked>
                            <span class="access-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                            <strong>Todos los puntos</strong>
                        </label>
                        <?php foreach ($pointOptions as $point): ?>
                            <label class="access-filter-option">
                                <input type="checkbox" value="<?= e($point) ?>" data-point-option>
                                <span class="access-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                                <span><?= e($point) ?></span>
                            </label>
                        <?php endforeach; ?>
                        <?php if (!$pointOptions): ?><p class="access-filter-empty-option">No hay puntos disponibles.</p><?php endif; ?>
                    </div>
                </div>
                <div class="access-filter-dropdown" data-filter-dropdown data-filter-key="status">
                    <button class="access-filter-trigger" type="button" data-filter-trigger aria-expanded="false">
                        <span class="access-filter-trigger-label">Estado</span>
                        <strong data-filter-value>Todos</strong>
                        <i class="fa-solid fa-chevron-down" aria-hidden="true"></i>
                    </button>
                    <div class="access-filter-menu" data-filter-menu hidden>
                        <label class="access-filter-option access-filter-option-all">
                            <input type="radio" name="access_status_filter" value="ALL" data-access-status-option checked>
                            <span class="access-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                            <strong>Todos los estados</strong>
                        </label>
                        <?php foreach ($statusOptions as $statusValue => $statusLabel): ?>
                            <label class="access-filter-option">
                                <input type="radio" name="access_status_filter" value="<?= e($statusValue) ?>" data-access-status-option>
                                <span class="access-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                                <span><?= e($statusLabel) ?></span>
                            </label>
                        <?php endforeach; ?>
                    </div>
                </div>
                <div class="accesses-filter-actions">
                    <button class="btn btn-primary btn-sm" type="button" data-access-apply><i class="fa-solid fa-filter" aria-hidden="true"></i> Aplicar</button>
                    <button class="btn btn-secondary btn-sm" type="button" data-access-clear><i class="fa-solid fa-eraser" aria-hidden="true"></i> Limpiar</button>
                </div>
            </div>
        </div>
    </section>

    <section class="card access-table-card">
        <div class="access-table-heading">
            <div>
                <span class="kicker"><?= $activeTab === 'inside' ? 'Ocupación actual' : 'Bitácora operativa' ?></span>
                <h3><?= $activeTab === 'inside' ? 'Motocicletas dentro de ESCOM' : 'Movimientos recientes' ?></h3>
            </div>
            <span class="access-table-state"><i class="fa-solid <?= $activeTab === 'inside' ? 'fa-satellite-dish' : 'fa-circle-check' ?>" aria-hidden="true"></i> <?= $activeTab === 'inside' ? 'Actualización en vivo' : 'Datos sincronizados' ?></span>
        </div>

        <div class="access-table-scroll">
            <?php if ($activeTab === 'inside'): ?>
                <table class="table access-table access-table--inside">
                    <caption class="sr-only">Motocicletas dentro de las instalaciones</caption>
                    <thead>
                        <tr>
                            <th scope="col">Folio</th>
                            <th scope="col">Usuario</th>
                            <th scope="col">Motocicleta</th>
                            <th scope="col">Entrada</th>
                            <th scope="col">Punto</th>
                            <th scope="col">Estado</th>
                        </tr>
                    </thead>
                    <tbody>
                        <?php if (!$insideRows): ?>
                            <tr>
                                <td colspan="6" class="access-empty">
                                    <span class="access-empty-icon"><i class="fa-solid fa-warehouse" aria-hidden="true"></i></span>
                                    <strong>Todo despejado</strong>
                                    <small>No hay motocicletas dentro en este momento.</small>
                                </td>
                            </tr>
                        <?php endif; ?>
                        <?php foreach ($insideRows as $row): ?>
                            <?php $userName = (string) $row['user_name']; ?>
                            <tr data-access-row data-access-status="OPEN" data-access-point="<?= e((string) ($row['entry_point'] ?? '')) ?>">
                                <td><span class="access-id">#<?= e($row['id']) ?></span></td>
                                <td>
                                    <div class="access-user-cell">
                                        <span class="access-user-avatar" aria-hidden="true"><?= e(strtoupper(substr($userName, 0, 1))) ?></span>
                                        <span><strong><?= e($userName) ?></strong><small>Acceso institucional</small></span>
                                    </div>
                                </td>
                                <td>
                                    <div class="access-vehicle-cell">
                                        <strong><?= e($row['plate']) ?></strong>
                                        <small><?= e($row['brand'] . ' ' . $row['model']) ?></small>
                                    </div>
                                </td>
                                <td>
                                    <div class="access-date-cell">
                                        <strong><?= e(format_datetime($row['entry_at'])) ?></strong>
                                        <small><i class="fa-solid fa-hourglass-start" aria-hidden="true"></i> Estancia activa</small>
                                    </div>
                                </td>
                                <td>
                                    <div class="access-date-cell">
                                        <strong><?= e($row['entry_point']) ?></strong>
                                        <small><i class="fa-solid fa-location-dot" aria-hidden="true"></i> Punto de entrada</small>
                                    </div>
                                </td>
                                <td><span class="badge access-status access-status--success"><i class="fa-solid fa-door-open" aria-hidden="true"></i> Dentro</span></td>
                            </tr>
                        <?php endforeach; ?>
                        <tr class="access-filter-empty" hidden>
                            <td colspan="6" class="access-empty access-empty--filter">
                                <span class="access-empty-icon"><i class="fa-solid fa-filter-circle-xmark" aria-hidden="true"></i></span>
                                <strong>Sin coincidencias</strong>
                                <small>Prueba con otro usuario, placa o punto de acceso.</small>
                            </td>
                        </tr>
                    </tbody>
                </table>
            <?php else: ?>
                <table class="table access-table">
                    <caption class="sr-only">Historial general de accesos</caption>
                    <thead>
                        <tr>
                            <th scope="col">Folio</th>
                            <th scope="col">Usuario</th>
                            <th scope="col">Motocicleta</th>
                            <th scope="col">Entrada</th>
                            <th scope="col">Salida</th>
                            <th scope="col">Estado</th>
                        </tr>
                    </thead>
                    <tbody>
                        <?php if (!$rows): ?>
                            <tr>
                                <td colspan="6" class="access-empty">
                                    <span class="access-empty-icon"><i class="fa-solid fa-inbox" aria-hidden="true"></i></span>
                                    <strong>No hay accesos registrados</strong>
                                    <small>Los movimientos aparecerán aquí cuando se registre una entrada.</small>
                                </td>
                            </tr>
                        <?php endif; ?>
                        <?php foreach ($rows as $row): ?>
                            <?php $userName = (string) $row['user_name']; ?>
                            <tr data-access-row data-access-status="<?= e($row['status']) ?>" data-access-point="<?= e(trim((string) ($row['entry_point'] ?? '') . ' ' . (string) ($row['exit_point'] ?? ''))) ?>">
                                <td><span class="access-id">#<?= e($row['id']) ?></span></td>
                                <td>
                                    <div class="access-user-cell">
                                        <span class="access-user-avatar" aria-hidden="true"><?= e(strtoupper(substr($userName, 0, 1))) ?></span>
                                        <span><strong><?= e($userName) ?></strong><small>Acceso institucional</small></span>
                                    </div>
                                </td>
                                <td>
                                    <div class="access-vehicle-cell">
                                        <strong><?= e($row['plate']) ?></strong>
                                        <small><?= e($row['brand'] . ' ' . $row['model']) ?></small>
                                    </div>
                                </td>
                                <td>
                                    <div class="access-date-cell">
                                        <strong><?= e(format_datetime($row['entry_at'])) ?></strong>
                                        <small><i class="fa-solid fa-location-dot" aria-hidden="true"></i> <?= e($row['entry_point']) ?></small>
                                    </div>
                                </td>
                                <td>
                                    <div class="access-date-cell">
                                        <strong><?= e(format_datetime($row['exit_at'])) ?></strong>
                                        <?php if (!empty($row['exit_point'])): ?><small><i class="fa-solid fa-location-dot" aria-hidden="true"></i> <?= e($row['exit_point']) ?></small><?php endif; ?>
                                    </div>
                                </td>
                                <td><span class="badge access-status access-status--<?= e(status_class($row['status'])) ?>"><i class="fa-solid <?= $row['status'] === 'OPEN' ? 'fa-door-open' : 'fa-circle-check' ?>" aria-hidden="true"></i> <?= e(status_label($row['status'])) ?></span></td>
                            </tr>
                        <?php endforeach; ?>
                        <tr class="access-filter-empty" hidden>
                            <td colspan="6" class="access-empty access-empty--filter">
                                <span class="access-empty-icon"><i class="fa-solid fa-filter-circle-xmark" aria-hidden="true"></i></span>
                                <strong>Sin coincidencias</strong>
                                <small>Prueba con otro usuario, placa o folio.</small>
                            </td>
                        </tr>
                    </tbody>
                </table>
            <?php endif; ?>
        </div>

        <footer class="access-table-footer">
            <span><i class="fa-solid <?= $activeTab === 'inside' ? 'fa-arrows-rotate' : 'fa-clock-rotate-left' ?>" aria-hidden="true"></i> <?= $activeTab === 'inside' ? 'Consulta de estancias abiertas' : 'Ordenados del más reciente al más antiguo' ?></span>
        </footer>
    </section>
</div>
