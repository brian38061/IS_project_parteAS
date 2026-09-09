<?php
$module = 'history';
$openCount = count(array_filter($rows, static fn (array $row): bool => $row['status'] === 'OPEN'));
$closedCount = count(array_filter($rows, static fn (array $row): bool => $row['status'] === 'CLOSED'));
$lastAccess = $rows ? date('d/m H:i', strtotime((string) $rows[0]['entry_at'])) : '—';
$moduleKpis = [
    ['icon' => 'fa-clock-rotate-left', 'label' => 'Movimientos', 'value' => count($rows), 'tone' => 'blue'],
    ['icon' => 'fa-warehouse', 'label' => 'Activo ahora', 'value' => $openCount, 'tone' => 'green'],
    ['icon' => 'fa-arrow-right-from-bracket', 'label' => 'Salidas', 'value' => $closedCount, 'tone' => 'violet'],
    ['icon' => 'fa-calendar-day', 'label' => 'Último acceso', 'value' => $lastAccess, 'tone' => 'amber'],
];
require BASE_PATH . '/views/partials/kpi-strip.php';
?>

<div class="history-page">
    <header class="history-page-header">
        <div class="history-heading">
            <span class="kicker"><i class="fa-solid fa-clock-rotate-left" aria-hidden="true"></i> Trazabilidad personal</span>
            <h2>Mi historial de accesos</h2>
            <p>Consulta tus entradas, salidas y estancias más recientes.</p>
        </div>
        <span class="history-header-status"><i class="fa-solid fa-user-check" aria-hidden="true"></i> Cuenta personal</span>
    </header>

    <section class="history-filterbar" aria-label="Filtros del historial">
        <div class="history-filter-main">
            <label class="history-search">
                <i class="fa-solid fa-magnifying-glass" aria-hidden="true"></i>
                <span class="sr-only">Buscar en historial</span>
                <input type="search" data-history-filter data-table-filter placeholder="Buscar por placa, folio, fecha o punto" aria-label="Buscar por placa, folio, fecha o punto" autocomplete="off">
                <kbd>/</kbd>
            </label>
            <div class="history-filter-chips" role="group" aria-label="Filtrar por estado">
                <button class="history-filter-chip is-active" type="button" data-history-status="ALL" aria-pressed="true">Todos</button>
                <button class="history-filter-chip" type="button" data-history-status="OPEN" aria-pressed="false"><i class="fa-solid fa-door-open" aria-hidden="true"></i> Dentro</button>
                <button class="history-filter-chip" type="button" data-history-status="CLOSED" aria-pressed="false"><i class="fa-solid fa-circle-check" aria-hidden="true"></i> Cerrados</button>
            </div>
        </div>
        <div class="history-filter-summary" aria-live="polite">
            <span class="history-filter-dot" aria-hidden="true"></span>
            <strong data-history-count><?= e((string) count($rows)) ?></strong>
            <span>movimientos</span>
        </div>
    </section>

    <section class="card history-table-card">
        <div class="history-table-heading">
            <div>
                <span class="kicker">Registro personal</span>
                <h3>Movimientos recientes</h3>
            </div>
            <span class="history-table-state"><i class="fa-solid fa-lock" aria-hidden="true"></i> Solo tú puedes consultar este historial</span>
        </div>

        <div class="history-table-scroll">
            <table class="table history-table">
                <caption class="sr-only">Historial personal de accesos</caption>
                <thead>
                    <tr>
                        <th scope="col">Folio</th>
                        <th scope="col">Motocicleta</th>
                        <th scope="col">Entrada</th>
                        <th scope="col">Salida</th>
                        <th scope="col">Punto de entrada</th>
                        <th scope="col">Estado</th>
                    </tr>
                </thead>
                <tbody>
                    <?php if (!$rows): ?>
                        <tr class="history-empty-state">
                            <td colspan="6" class="history-empty">
                                <span class="history-empty-icon"><i class="fa-solid fa-clock-rotate-left" aria-hidden="true"></i></span>
                                <strong>Aún no tienes movimientos</strong>
                                <small>Cuando registres una entrada, aparecerá aquí tu historial.</small>
                            </td>
                        </tr>
                    <?php endif; ?>
                    <?php foreach ($rows as $row): ?>
                        <tr data-history-row data-history-status="<?= e($row['status']) ?>" data-table-row>
                            <td><span class="history-id">#<?= e($row['id']) ?></span></td>
                            <td>
                                <div class="history-vehicle-cell">
                                    <span class="history-vehicle-icon"><i class="fa-solid fa-motorcycle" aria-hidden="true"></i></span>
                                    <span>
                                        <strong><?= e($row['plate']) ?></strong>
                                        <small><?= e($row['brand'] . ' ' . $row['model']) ?></small>
                                    </span>
                                </div>
                            </td>
                            <td>
                                <div class="history-date-cell">
                                    <strong><?= e(format_datetime($row['entry_at'])) ?></strong>
                                    <small><i class="fa-solid fa-arrow-right-to-bracket" aria-hidden="true"></i> Registro de entrada</small>
                                </div>
                            </td>
                            <td>
                                <div class="history-date-cell">
                                    <strong><?= e(format_datetime($row['exit_at'])) ?></strong>
                                    <?php if (!empty($row['exit_at'])): ?><small><i class="fa-solid fa-arrow-right-from-bracket" aria-hidden="true"></i> Registro de salida</small><?php endif; ?>
                                </div>
                            </td>
                            <td><span class="history-point"><i class="fa-solid fa-location-dot" aria-hidden="true"></i> <?= e($row['entry_point']) ?></span></td>
                            <td><span class="badge history-status history-status--<?= e(status_class($row['status'])) ?>"><i class="fa-solid <?= $row['status'] === 'OPEN' ? 'fa-door-open' : 'fa-circle-check' ?>" aria-hidden="true"></i> <?= e(status_label($row['status'])) ?></span></td>
                        </tr>
                    <?php endforeach; ?>
                    <tr class="history-filter-empty" hidden>
                        <td colspan="6" class="history-empty history-empty--filter">
                            <span class="history-empty-icon"><i class="fa-solid fa-filter-circle-xmark" aria-hidden="true"></i></span>
                            <strong>Sin coincidencias</strong>
                            <small>Prueba con otro folio, placa, fecha o estado.</small>
                        </td>
                    </tr>
                </tbody>
            </table>
        </div>

        <footer class="history-table-footer">
            <span><i class="fa-solid fa-shield-halved" aria-hidden="true"></i> Tu historial es visible únicamente para tu cuenta.</span>
            <span>Ordenado del más reciente al más antiguo</span>
        </footer>
    </section>
</div>
