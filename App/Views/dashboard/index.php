<?php
$module = 'dashboard';
$dashboardPeriod = in_array((string) ($dashboardPeriod ?? '7'), ['1', '7', '30'], true) ? (string) $dashboardPeriod : '7';
$dashboardStatus = in_array((string) ($dashboardStatus ?? 'ALL'), ['ALL', 'OPEN', 'CLOSED', 'INCIDENT'], true) ? (string) $dashboardStatus : 'ALL';
$dashboardSearch = trim((string) ($dashboardSearch ?? ''));
$dashboardPeriodLabels = ['1' => 'Hoy', '7' => 'Últimos 7 días', '30' => 'Últimos 30 días'];
$dashboardStatusLabels = ['ALL' => 'Todos', 'OPEN' => 'Dentro', 'CLOSED' => 'Cerrados', 'INCIDENT' => 'Incidencias'];
$dashboardPeriodLabel = $dashboardPeriodLabels[$dashboardPeriod];
$dashboardEntriesLabel = $dashboardPeriod === '1' ? 'Entradas hoy' : 'Entradas · ' . $dashboardPeriodLabel;
$dashboardExitsLabel = $dashboardPeriod === '1' ? 'Salidas hoy' : 'Salidas · ' . $dashboardPeriodLabel;
$kpis = $operational ? [
    ['icon'=>'fa-arrow-right-to-bracket','label'=>$dashboardEntriesLabel,'value'=>$stats['entries_today'],'tone'=>'blue','helper'=>'Registros de ingreso'],
    ['icon'=>'fa-arrow-right-from-bracket','label'=>$dashboardExitsLabel,'value'=>$stats['exits_today'],'tone'=>'green','helper'=>'Sesiones cerradas'],
    ['icon'=>'fa-warehouse','label'=>'Dentro ahora','value'=>$stats['inside'],'tone'=>'violet','helper'=>'Estancias abiertas'],
    ['icon'=>'fa-triangle-exclamation','label'=>'Incidencias abiertas','value'=>$stats['open_incidents'],'tone'=>'amber','helper'=>'Requieren seguimiento'],
] : [
    ['icon'=>'fa-motorcycle','label'=>'Motocicletas activas','value'=>$stats['motorcycles'],'tone'=>'blue','helper'=>'Autorizaciones vigentes'],
    ['icon'=>'fa-clock-rotate-left','label'=>'Accesos últimos 30 días','value'=>$stats['accesses_30d'],'tone'=>'violet','helper'=>'Tu actividad reciente'],
    ['icon'=>'fa-circle-check','label'=>'Estado de cuenta','value'=>'Activo','tone'=>'green','helper'=>'Puedes presentar tu QR'],
    ['icon'=>'fa-qrcode','label'=>'Credencial QR','value'=>can('qr.view')?'Lista':'Pendiente','tone'=>'amber','helper'=>'Disponible en Mi acceso'],
];
$maxMovement = 1;
foreach ($movement as $point) { $maxMovement = max($maxMovement, (int)$point['entries'], (int)$point['exits']); }
$todayTotal = max(1, (int)($stats['entries_today'] ?? 0) + (int)($stats['exits_today'] ?? 0));
$entryRate = (int)round(((int)($stats['entries_today'] ?? 0) / $todayTotal) * 100);
?>
<div class="dashboard-screen">
    <?php $moduleKpis = $kpis; require BASE_PATH . '/views/partials/kpi-strip.php'; ?>

    <?php if ($operational): ?>
        <form class="dashboard-filterbar" method="get" action="<?= e(url('/dashboard')) ?>" data-dashboard-filters aria-label="Filtros del dashboard">
            <input type="hidden" name="page" value="dashboard">
            <div class="dashboard-filter-main">
                <label class="dashboard-search">
                    <i class="fa-solid fa-magnifying-glass" aria-hidden="true"></i>
                    <span class="sr-only">Buscar actividad</span>
                    <input type="search" name="q" value="<?= e($dashboardSearch) ?>" data-dashboard-search placeholder="Buscar por usuario o placa" aria-label="Buscar por usuario o placa en la actividad reciente" autocomplete="off">
                    <kbd>/</kbd>
                </label>
                <div class="dashboard-filter-controls">
                    <div class="dashboard-filter-dropdown" data-filter-dropdown>
                        <button class="dashboard-filter-trigger" type="button" data-filter-trigger aria-expanded="false">
                            <span class="dashboard-filter-trigger-label">Periodo</span>
                            <strong data-filter-value><?= e($dashboardPeriodLabel) ?></strong>
                            <i class="fa-solid fa-chevron-down" aria-hidden="true"></i>
                        </button>
                        <div class="dashboard-filter-menu" data-filter-menu hidden>
                            <?php foreach ($dashboardPeriodLabels as $periodValue => $periodLabel): ?>
                                <label class="dashboard-filter-option">
                                    <input type="radio" name="period" value="<?= e((string) $periodValue) ?>" data-dashboard-period-option <?= $dashboardPeriod === (string) $periodValue ? 'checked' : '' ?>>
                                    <span class="dashboard-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                                    <span><?= e($periodLabel) ?></span>
                                </label>
                            <?php endforeach; ?>
                        </div>
                    </div>
                    <div class="dashboard-filter-dropdown" data-filter-dropdown>
                        <button class="dashboard-filter-trigger" type="button" data-filter-trigger aria-expanded="false">
                            <span class="dashboard-filter-trigger-label">Actividad</span>
                            <strong data-filter-value><?= e($dashboardStatusLabels[$dashboardStatus]) ?></strong>
                            <i class="fa-solid fa-chevron-down" aria-hidden="true"></i>
                        </button>
                        <div class="dashboard-filter-menu" data-filter-menu hidden>
                            <?php foreach ($dashboardStatusLabels as $statusValue => $statusLabel): ?>
                                <label class="dashboard-filter-option">
                                    <input type="radio" name="status" value="<?= e($statusValue) ?>" data-dashboard-status-option <?= $dashboardStatus === $statusValue ? 'checked' : '' ?>>
                                    <span class="dashboard-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                                    <span><?= e($statusLabel) ?></span>
                                </label>
                            <?php endforeach; ?>
                        </div>
                    </div>
                    <div class="dashboard-filter-actions">
                        <button class="btn btn-primary btn-sm" type="submit"><i class="fa-solid fa-filter" aria-hidden="true"></i> Aplicar</button>
                        <button class="btn btn-secondary btn-sm" type="button" data-dashboard-clear><i class="fa-solid fa-eraser" aria-hidden="true"></i> Limpiar</button>
                    </div>
                </div>
            </div>
        </form>

        <div class="dashboard-columns">
            <section class="card panel-card movement-panel">
                <div class="panel-heading">
                    <div><h2>Entradas y salidas</h2></div>
                    <span class="legend"><i class="legend-entry"></i>Entradas <i class="legend-exit"></i>Salidas</span>
                </div>
                <?php if (!$movement): ?>
                    <div class="chart-empty"><i class="fa-solid fa-chart-column" aria-hidden="true"></i><span>Aún no hay movimientos para mostrar.</span></div>
                <?php else: ?>
                    <div class="bar-chart" role="img" aria-label="Gráfica de entradas y salidas de los últimos 7 días">
                        <?php foreach ($movement as $point): ?>
                            <div class="bar-group">
                                <div class="bars">
                                    <i class="bar entry" style="height:<?= e((int)round($point['entries'] / $maxMovement * 100)) ?>%" title="<?= e($point['entries']) ?> entradas"></i>
                                    <i class="bar exit" style="height:<?= e((int)round($point['exits'] / $maxMovement * 100)) ?>%" title="<?= e($point['exits']) ?> salidas"></i>
                                    <?php if ((int)$point['entries'] === 0 && (int)$point['exits'] === 0): ?><span class="bar-zero" title="Sin movimientos"></span><?php endif; ?>
                                </div>
                                <small><?= e($point['label']) ?></small>
                            </div>
                        <?php endforeach; ?>
                    </div>
                <?php endif; ?>
            </section>

            <section class="card panel-card daily-summary">
                <div class="panel-heading"><div><h2>Flujo registrado</h2></div><i class="fa-solid fa-chart-pie panel-heading-icon" aria-hidden="true"></i></div>
                <div class="donut-wrap">
                    <div class="donut-chart" style="--entry-rate: <?= e($entryRate) ?>%" role="img" aria-label="<?= e($stats['entries_today']) ?> entradas y <?= e($stats['exits_today']) ?> salidas">
                        <strong><?= e($todayTotal === 1 && ($stats['entries_today'] + $stats['exits_today']) === 0 ? 0 : $todayTotal) ?></strong><small>movimientos</small>
                    </div>
                    <div class="donut-legend"><div><i class="legend-entry"></i><span>Entradas</span><strong><?= e($stats['entries_today']) ?></strong></div><div><i class="legend-exit"></i><span>Salidas</span><strong><?= e($stats['exits_today']) ?></strong></div></div>
                </div>
                <div class="summary-foot"><i class="fa-solid fa-circle-info" aria-hidden="true"></i><?= e($stats['inside']) ?> motocicletas permanecen dentro</div>
            </section>
        </div>

        <div class="dashboard-bottom">
            <section class="card panel-card recent-panel">
                <div class="panel-heading"><div><h2>Actividad reciente</h2></div><a href="<?= e(url('/admin/accesses')) ?>">Ver todo <i class="fa-solid fa-arrow-up-right-from-square" aria-hidden="true"></i></a></div>
                <div class="table-wrap"><table class="table dashboard-table"><thead><tr><th>Usuario</th><th>Moto</th><th>Entrada</th><th>Estado</th></tr></thead><tbody>
                    <?php if (!$recent): ?><tr class="dashboard-base-empty"><td colspan="4" class="empty">No hay movimientos recientes.</td></tr><?php endif; ?>
                    <?php foreach ($recent as $row): ?><tr data-dashboard-row data-dashboard-status="<?= e($row['status']) ?>"><td><strong><?= e($row['user_name']) ?></strong></td><td><?= e($row['plate']) ?></td><td><?= e(format_datetime($row['entry_at'])) ?></td><td><span class="badge <?= e(status_class($row['status'])) ?>"><?= e(status_label($row['status'])) ?></span></td></tr><?php endforeach; ?>
                    <tr class="dashboard-filter-empty" hidden><td colspan="4" class="empty"><i class="fa-solid fa-filter-circle-xmark" aria-hidden="true"></i> No hay actividad que coincida con los filtros.</td></tr>
                </tbody></table></div>
            </section>
            <section class="card panel-card attention-card">
                <div class="panel-heading"><div><h2>Prioridades</h2></div><a href="<?= e(url('/admin/inside')) ?>">Ver dentro</a></div>
                <div class="attention-list compact-attention"><div><span class="attention-dot blue"></span><p><strong><?= e($stats['active_users']) ?></strong> usuarios activos<small>cuentas habilitadas</small></p></div><div><span class="attention-dot amber"></span><p><strong><?= e($stats['pending_users']) ?></strong> usuarios pendientes<small>revisión administrativa</small></p></div><div><span class="attention-dot violet"></span><p><strong><?= e($stats['pending_motorcycles']) ?></strong> motos por aprobar<small>requieren autorización</small></p></div></div>
            </section>
        </div>
    <?php elseif ($active): ?>
        <section class="current-access card"><div class="current-icon"><i class="fa-solid fa-warehouse" aria-hidden="true"></i></div><div><span class="kicker">Estancia activa</span><h2>Estás dentro de las instalaciones</h2><p><?= e($active['plate']) ?> · <?= e($active['brand'].' '.$active['model']) ?> · Entrada <?= e(format_datetime($active['entry_at'])) ?></p></div><a class="btn btn-secondary" href="<?= e(url('/me/qr')) . '&view=history' ?>">Ver actividad</a></section>
    <?php else: ?>
        <section class="quick-actions"><div class="section-head"><div><span class="kicker">Acciones rápidas</span><h2>Todo listo para tu próximo acceso</h2></div></div><div class="quick-grid"><a class="quick-link card" href="<?= e(url('/me/qr')) ?>"><span class="quick-icon blue"><i class="fa-solid fa-qrcode" aria-hidden="true"></i></span><span><strong>Mostrar mi QR</strong><small>Presenta tu credencial en el acceso</small></span><b><i class="fa-solid fa-arrow-right" aria-hidden="true"></i></b></a><a class="quick-link card" href="<?= e(url('/motorcycles')) ?>"><span class="quick-icon violet"><i class="fa-solid fa-motorcycle" aria-hidden="true"></i></span><span><strong>Mis motocicletas</strong><small>Consulta y registra autorizaciones</small></span><b><i class="fa-solid fa-arrow-right" aria-hidden="true"></i></b></a></div></section>
    <?php endif; ?>
</div>
