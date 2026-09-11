<?php
$module = 'motorcycles';
$viewMode = $viewMode ?? 'owner';
$isManager = $viewMode === 'admin';
$availableOwners = $availableOwners ?? [];
$motorcycleTotal = count($motorcycles);
$activeCount = $isManager
    ? (int) ($summary['active'] ?? 0)
    : count(array_filter($motorcycles, fn ($m) => $m['status'] === 'ACTIVE'));
$pendingCount = $isManager
    ? (int) ($summary['pending'] ?? 0)
    : count(array_filter($motorcycles, fn ($m) => $m['status'] === 'PENDING'));
$suspendedCount = $isManager
    ? (int) ($summary['suspended'] ?? 0)
    : count(array_filter($motorcycles, fn ($m) => $m['status'] === 'SUSPENDED'));
$ownerOptions = [];
$motorcycleTypeOptions = [];
foreach ($motorcycles as $motorcycle) {
    $type = trim((string) ($motorcycle['brand'] ?? ''));
    if ($type !== '') {
        $motorcycleTypeOptions[$type] = $type;
    }
}
natcasesort($motorcycleTypeOptions);
if ($isManager) {
    foreach ($motorcycles as $motorcycle) {
        $owner = trim((string) ($motorcycle['owners'] ?? ''));
        if ($owner !== '') {
            $ownerOptions[$owner] = $owner;
        }
    }
    natcasesort($ownerOptions);
}

$moduleKpis = [
    ['icon' => 'fa-motorcycle', 'label' => $isManager ? 'Total' : 'Registradas', 'value' => $motorcycleTotal, 'tone' => 'blue'],
    ['icon' => 'fa-circle-check', 'label' => 'Activas', 'value' => $activeCount, 'tone' => 'green'],
    ['icon' => 'fa-clock', 'label' => 'En revisión', 'value' => $pendingCount, 'tone' => 'amber'],
    ['icon' => 'fa-ban', 'label' => 'Suspendidas', 'value' => $suspendedCount, 'tone' => 'red'],
];
require BASE_PATH . '/views/partials/kpi-strip.php';
?>

<div class="motorcycles-page">
    <section class="motorcycles-filterbar" aria-label="Filtros de motocicletas">
        <div class="motorcycles-filter-main">
            <label class="motorcycles-search">
                <i class="fa-solid fa-magnifying-glass" aria-hidden="true"></i>
                <span class="sr-only">Buscar motocicletas</span>
                <input type="search" data-motorcycle-filter placeholder="Buscar por placa, marca, modelo<?= $isManager ? ' o propietario' : '' ?>" aria-label="Buscar por placa, marca, modelo o propietario" autocomplete="off">
                <kbd>/</kbd>
            </label>
            <div class="motorcycles-filter-controls" data-motorcycle-filters>
                <?php if ($isManager): ?>
                    <div class="motorcycle-filter-dropdown" data-filter-dropdown data-filter-key="owner">
                        <button class="motorcycle-filter-trigger" type="button" data-filter-trigger aria-expanded="false">
                            <span class="motorcycle-filter-trigger-label">Propietario</span>
                            <strong data-filter-value>Todos</strong>
                            <i class="fa-solid fa-chevron-down" aria-hidden="true"></i>
                        </button>
                        <div class="motorcycle-filter-menu" data-filter-menu hidden>
                            <label class="motorcycle-filter-option motorcycle-filter-option-all">
                                <input type="checkbox" value="" data-owner-option checked>
                                <span class="motorcycle-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                                <strong>Todos los propietarios</strong>
                            </label>
                            <?php foreach ($ownerOptions as $owner): ?>
                                <label class="motorcycle-filter-option">
                                    <input type="checkbox" value="<?= e($owner) ?>" data-owner-option>
                                    <span class="motorcycle-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                                    <span><?= e($owner) ?></span>
                                </label>
                            <?php endforeach; ?>
                            <?php if (!$ownerOptions): ?><p class="motorcycle-filter-empty-option">No hay propietarios disponibles.</p><?php endif; ?>
                        </div>
                    </div>
                <?php endif; ?>
                <div class="motorcycle-filter-dropdown" data-filter-dropdown data-filter-key="type">
                    <button class="motorcycle-filter-trigger" type="button" data-filter-trigger aria-expanded="false">
                        <span class="motorcycle-filter-trigger-label">Tipo</span>
                        <strong data-filter-value>Todos</strong>
                        <i class="fa-solid fa-chevron-down" aria-hidden="true"></i>
                    </button>
                    <div class="motorcycle-filter-menu" data-filter-menu hidden>
                        <label class="motorcycle-filter-option motorcycle-filter-option-all">
                            <input type="checkbox" value="" data-type-option checked>
                            <span class="motorcycle-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                            <strong>Todos los tipos</strong>
                        </label>
                        <?php foreach ($motorcycleTypeOptions as $type): ?>
                            <label class="motorcycle-filter-option">
                                <input type="checkbox" value="<?= e($type) ?>" data-type-option>
                                <span class="motorcycle-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                                <span><?= e($type) ?></span>
                            </label>
                        <?php endforeach; ?>
                        <?php if (!$motorcycleTypeOptions): ?><p class="motorcycle-filter-empty-option">No hay tipos disponibles.</p><?php endif; ?>
                    </div>
                </div>
                <div class="motorcycle-filter-dropdown" data-filter-dropdown data-filter-key="status">
                    <button class="motorcycle-filter-trigger" type="button" data-filter-trigger aria-expanded="false">
                        <span class="motorcycle-filter-trigger-label">Estado</span>
                        <strong data-filter-value>Todos</strong>
                        <i class="fa-solid fa-chevron-down" aria-hidden="true"></i>
                    </button>
                    <div class="motorcycle-filter-menu" data-filter-menu hidden>
                        <label class="motorcycle-filter-option motorcycle-filter-option-all">
                            <input type="radio" name="motorcycle_status_filter" value="ALL" data-status-option checked>
                            <span class="motorcycle-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                            <strong>Todos los estados</strong>
                        </label>
                        <label class="motorcycle-filter-option">
                            <input type="radio" name="motorcycle_status_filter" value="ACTIVE" data-status-option>
                            <span class="motorcycle-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                            <span>Activas</span>
                        </label>
                        <label class="motorcycle-filter-option">
                            <input type="radio" name="motorcycle_status_filter" value="PENDING" data-status-option>
                            <span class="motorcycle-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                            <span>En revisión</span>
                        </label>
                        <label class="motorcycle-filter-option">
                            <input type="radio" name="motorcycle_status_filter" value="SUSPENDED" data-status-option>
                            <span class="motorcycle-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                            <span>Suspendidas</span>
                        </label>
                    </div>
                </div>
                <div class="motorcycles-filter-actions">
                    <button class="btn btn-secondary btn-sm motorcycles-create-action" type="button" data-motorcycle-create-open><i class="fa-solid fa-plus" aria-hidden="true"></i> Agregar moto</button>
                    <button class="btn btn-primary btn-sm" type="button" data-motorcycle-apply><i class="fa-solid fa-filter" aria-hidden="true"></i> Aplicar</button>
                    <button class="btn btn-secondary btn-sm" type="button" data-motorcycle-clear><i class="fa-solid fa-eraser" aria-hidden="true"></i> Limpiar</button>
                </div>
            </div>
        </div>
    </section>

    <?php if ($isManager): ?>
        <section class="card motorcycles-table-card">
            <div class="motorcycles-list-heading">
                <div>
                    <span class="kicker">Directorio de unidades</span>
                    <h3>Gestión de motocicletas</h3>
                </div>
                <span class="motorcycles-list-state"><i class="fa-solid fa-database" aria-hidden="true"></i> <?= e((string) $motorcycleTotal) ?> registros</span>
            </div>

            <div class="motorcycles-table-scroll">
                <table class="table motorcycles-table">
                            <caption class="sr-only">Listado de motocicletas del sistema</caption>
                    <thead>
                        <tr>
                            <th scope="col">Motocicleta</th>
                            <th scope="col">Propietario(s)</th>
                            <th scope="col">Estado</th>
                            <th scope="col">Acción</th>
                        </tr>
                    </thead>
                    <tbody>
                        <?php if (!$motorcycles): ?>
                            <tr class="motorcycles-empty-state">
                                <td colspan="4" class="motorcycles-empty">
                                    <span class="motorcycles-empty-icon"><i class="fa-solid fa-motorcycle" aria-hidden="true"></i></span>
                                    <strong>No hay motocicletas registradas</strong>
                                    <small>Las unidades nuevas aparecerán aquí después de su registro.</small>
                                </td>
                            </tr>
                        <?php endif; ?>
                        <?php foreach ($motorcycles as $m): ?>
                            <?php
                            $statusTone = match ($m['status']) {
                                'ACTIVE' => 'success',
                                'PENDING' => 'warning',
                                'SUSPENDED' => 'danger',
                                default => 'neutral',
                            };
                            $statusIcon = match ($m['status']) {
                                'ACTIVE' => 'fa-circle-check',
                                'SUSPENDED' => 'fa-ban',
                                default => 'fa-clock',
                            };
                            $statusLabel = [
                                'ACTIVE' => 'Activa',
                                'PENDING' => 'En revisión',
                                'SUSPENDED' => 'Suspendida',
                            ][$m['status']] ?? status_label($m['status']);
                            $vehicleName = trim($m['brand'] . ' ' . $m['model']);
                            ?>
                            <tr data-motorcycle-row data-motorcycle-status-row="<?= e($m['status']) ?>" data-motorcycle-owner="<?= e((string) ($m['owners'] ?? '')) ?>" data-motorcycle-type="<?= e((string) ($m['brand'] ?? '')) ?>">
                                <td>
                                    <div class="motorcycle-vehicle-cell">
                                        <span class="motorcycle-icon" aria-hidden="true"><i class="fa-solid fa-motorcycle"></i></span>
                                        <span>
                                            <strong><?= e($m['plate']) ?></strong>
                                            <small><?= e($vehicleName . ' · ' . $m['color']) ?></small>
                                            <small class="motorcycle-evidence-links"><i class="fa-solid fa-camera" aria-hidden="true"></i>
                                                <?php if (!empty($m['vehicle_photo_path'])): ?><a href="<?= e(url('/admin/motorcycles/' . $m['id'] . '/evidence/vehicle')) ?>" target="_blank" rel="noopener">Moto</a><?php endif; ?>
                                                <?php if (!empty($m['plate_photo_path'])): ?><a href="<?= e(url('/admin/motorcycles/' . $m['id'] . '/evidence/plate')) ?>" target="_blank" rel="noopener">Placa</a><?php endif; ?>
                                                <?php if (!empty($m['ownership_document_path'])): ?><a href="<?= e(url('/admin/motorcycles/' . $m['id'] . '/evidence/ownership')) ?>" target="_blank" rel="noopener">Propiedad</a><?php endif; ?>
                                                <?php if (empty($m['vehicle_photo_path']) && empty($m['plate_photo_path']) && empty($m['ownership_document_path'])): ?>Sin evidencias<?php endif; ?>
                                            </small>
                                        </span>
                                    </div>
                                </td>
                                <td><span class="motorcycle-owner-cell"><i class="fa-solid fa-user" aria-hidden="true"></i> <?= e($m['owners'] ?: 'Sin propietario') ?></span></td>
                                <td><span class="badge motorcycle-status motorcycle-status--<?= e($statusTone) ?>"><i class="fa-solid <?= e($statusIcon) ?>" aria-hidden="true"></i> <?= e($statusLabel) ?></span></td>
                                <td>
                                    <?php if ($m['status'] === 'PENDING' && can('motorcycle.manage')): ?>
                                        <form method="post" action="<?= e(url('/motorcycles/' . $m['id'] . '/approve')) ?>">
                                            <?= csrf_field() ?>
                                            <button class="btn btn-success btn-sm motorcycle-approve" type="submit"><i class="fa-solid fa-check" aria-hidden="true"></i> Aprobar</button>
                                        </form>
                                    <?php elseif (can('motorcycle.manage')): ?>
                                        <form class="motorcycle-status-form" method="post" action="<?= e(url('/motorcycles/' . $m['id'] . '/status')) ?>">
                                            <?= csrf_field() ?>
                                            <label class="sr-only" for="motorcycle-status-<?= e($m['id']) ?>">Cambiar estado de <?= e($m['plate']) ?></label>
                                            <select class="form-control" id="motorcycle-status-<?= e($m['id']) ?>" name="status" data-motorcycle-status-select>
                                                <option value="">Cambiar estado</option>
                                                <?php if ($m['status'] !== 'ACTIVE'): ?><option value="ACTIVE">Activar</option><?php endif; ?>
                                                <?php if ($m['status'] !== 'SUSPENDED'): ?><option value="SUSPENDED">Suspender</option><?php endif; ?>
                                                <?php if ($m['status'] !== 'INACTIVE'): ?><option value="INACTIVE">Marcar inactiva</option><?php endif; ?>
                                            </select>
                                        </form>
                                    <?php else: ?>
                                        <span class="motorcycle-no-action">Sin acción</span>
                                    <?php endif; ?>
                                </td>
                            </tr>
                        <?php endforeach; ?>
                        <tr class="motorcycles-filter-empty" hidden>
                            <td colspan="4" class="motorcycles-empty motorcycles-empty--filter">
                                <span class="motorcycles-empty-icon"><i class="fa-solid fa-filter-circle-xmark" aria-hidden="true"></i></span>
                                <strong>Sin coincidencias</strong>
                                <small>Prueba con otra placa, marca o estado.</small>
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <footer class="motorcycles-list-footer">
                <span><i class="fa-solid fa-circle-info" aria-hidden="true"></i> Las autorizaciones se reflejan en el control de acceso.</span>
                <span>Vista administrativa · <?= can('motorcycle.manage') ? 'gestión habilitada' : 'solo lectura' ?></span>
            </footer>
        </section>
    <?php else: ?>
        <section class="card motorcycles-list-card">
            <div class="motorcycles-list-heading">
                <div>
                    <span class="kicker">Mis unidades</span>
                    <h3>Motocicletas vinculadas</h3>
                </div>
                <span class="motorcycles-list-state"><i class="fa-solid fa-link" aria-hidden="true"></i> <?= e((string) $motorcycleTotal) ?> registradas</span>
            </div>

            <div class="motorcycles-grid-scroll">
                <?php if (!$motorcycles): ?>
                    <div class="motorcycles-empty motorcycles-empty--owner">
                        <span class="motorcycles-empty-icon"><i class="fa-solid fa-motorcycle" aria-hidden="true"></i></span>
                        <strong>Aún no tienes motocicletas</strong>
                        <small>Registra una unidad para iniciar el proceso de autorización.</small>
                        <a class="btn btn-primary btn-sm" href="<?= e(url('/motorcycles/create')) ?>"><i class="fa-solid fa-plus" aria-hidden="true"></i> Registrar ahora</a>
                    </div>
                <?php endif; ?>
                <div class="vehicle-grid motorcycles-grid">
                    <?php foreach ($motorcycles as $m): ?>
                        <?php
                        $statusTone = match ($m['status']) {
                            'ACTIVE' => 'success',
                            'PENDING' => 'warning',
                            'SUSPENDED' => 'danger',
                            default => 'neutral',
                        };
                        $statusIcon = match ($m['status']) {
                            'ACTIVE' => 'fa-circle-check',
                            'SUSPENDED' => 'fa-ban',
                            default => 'fa-clock',
                        };
                        $statusLabel = [
                            'ACTIVE' => 'Activa',
                            'PENDING' => 'En revisión',
                            'SUSPENDED' => 'Suspendida',
                        ][$m['status']] ?? status_label($m['status']);
                        ?>
                        <article class="card vehicle-card" data-motorcycle-row data-motorcycle-status-row="<?= e($m['status']) ?>" data-motorcycle-type="<?= e((string) ($m['brand'] ?? '')) ?>">
                            <div class="vehicle-card-top">
                                <span class="motorcycle-icon" aria-hidden="true"><i class="fa-solid fa-motorcycle"></i></span>
                                <span class="plate"><?= e($m['plate']) ?></span>
                            </div>
                            <div class="vehicle-card-title">
                                <h3><?= e($m['brand'] . ' ' . $m['model']) ?></h3>
                                <span class="badge motorcycle-status motorcycle-status--<?= e($statusTone) ?>"><i class="fa-solid <?= e($statusIcon) ?>" aria-hidden="true"></i> <?= e($statusLabel) ?></span>
                            </div>
                            <div class="vehicle-meta">
                                <div><small><i class="fa-solid fa-palette" aria-hidden="true"></i> Color</small><strong><?= e($m['color']) ?></strong></div>
                                <div><small><i class="fa-regular fa-calendar" aria-hidden="true"></i> Año</small><strong><?= e($m['model_year'] ?: '—') ?></strong></div>
                            </div>
                        </article>
                    <?php endforeach; ?>
                </div>
                <div class="motorcycles-filter-empty motorcycles-empty motorcycles-empty--filter" hidden>
                    <span class="motorcycles-empty-icon"><i class="fa-solid fa-filter-circle-xmark" aria-hidden="true"></i></span>
                    <strong>Sin coincidencias</strong>
                    <small>Prueba con otra placa, marca, modelo o estado.</small>
                </div>
            </div>

            <footer class="motorcycles-list-footer">
                <span><i class="fa-solid fa-lock" aria-hidden="true"></i> Solo se muestran unidades vinculadas a tu cuenta.</span>
            </footer>
        </section>
    <?php endif; ?>
</div>

<div class="motorcycles-create-modal" data-motorcycles-modal hidden role="presentation">
    <section class="motorcycles-create-modal-dialog" role="dialog" aria-modal="true" aria-labelledby="motorcycles-create-modal-title">
        <header class="motorcycles-create-modal-header">
            <div>
                <span class="kicker">Nueva autorización · ESCOM</span>
                <h2 id="motorcycles-create-modal-title">Agregar motocicleta</h2>
            </div>
            <button class="motorcycles-create-modal-close" type="button" data-motorcycles-modal-close aria-label="Cerrar formulario">
                <i class="fa-solid fa-xmark" aria-hidden="true"></i>
            </button>
        </header>
        <div class="motorcycles-create-modal-body">
            <?php $modalContext = true; require BASE_PATH . '/App/Views/owner/motorcycle-create.php'; unset($modalContext); ?>
        </div>
    </section>
</div>
