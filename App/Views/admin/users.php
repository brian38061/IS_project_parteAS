<?php
$module = 'users';
$userTypeOptions = [];
foreach ($users as $user) {
    $type = trim((string) ($user['user_type'] ?? ''));
    if ($type !== '') {
        $userTypeOptions[$type] = ucfirst(strtolower(str_replace('_', ' ', $type)));
    }
}
natcasesort($userTypeOptions);
$moduleKpis = [
    ['icon' => 'fa-users', 'label' => 'Total', 'value' => $summary['total'], 'tone' => 'blue'],
    ['icon' => 'fa-user-check', 'label' => 'Activos', 'value' => $summary['active'], 'tone' => 'green'],
    ['icon' => 'fa-user-clock', 'label' => 'Pendientes', 'value' => $summary['pending'], 'tone' => 'amber'],
    ['icon' => 'fa-user-slash', 'label' => 'Suspendidos', 'value' => $summary['suspended'], 'tone' => 'red'],
];
require BASE_PATH . '/views/partials/kpi-strip.php';
?>

<div class="users-page">
    <section class="users-filterbar" aria-label="Filtros de usuarios">
        <div class="users-filter-main">
            <label class="users-search">
                <i class="fa-solid fa-magnifying-glass" aria-hidden="true"></i>
                <span class="sr-only">Buscar usuarios</span>
                <input type="search" data-users-filter placeholder="Buscar por nombre, correo o identificador" aria-label="Buscar por nombre, correo o identificador" autocomplete="off">
                <kbd>/</kbd>
            </label>
            <div class="users-filter-controls" data-users-filters>
                <div class="user-filter-dropdown" data-filter-dropdown data-filter-key="type">
                    <button class="user-filter-trigger" type="button" data-filter-trigger aria-expanded="false">
                        <span class="user-filter-trigger-label">Tipo</span>
                        <strong data-filter-value>Todos</strong>
                        <i class="fa-solid fa-chevron-down" aria-hidden="true"></i>
                    </button>
                    <div class="user-filter-menu" data-filter-menu hidden>
                        <label class="user-filter-option user-filter-option-all">
                            <input type="checkbox" value="" data-type-option checked>
                            <span class="user-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                            <strong>Todos los tipos</strong>
                        </label>
                        <?php foreach ($userTypeOptions as $type => $label): ?>
                            <label class="user-filter-option">
                                <input type="checkbox" value="<?= e($type) ?>" data-type-option>
                                <span class="user-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                                <span><?= e($label) ?></span>
                            </label>
                        <?php endforeach; ?>
                        <?php if (!$userTypeOptions): ?><p class="user-filter-empty-option">No hay tipos disponibles.</p><?php endif; ?>
                    </div>
                </div>
                <div class="user-filter-dropdown" data-filter-dropdown data-filter-key="status">
                    <button class="user-filter-trigger" type="button" data-filter-trigger aria-expanded="false">
                        <span class="user-filter-trigger-label">Estado</span>
                        <strong data-filter-value>Todos</strong>
                        <i class="fa-solid fa-chevron-down" aria-hidden="true"></i>
                    </button>
                    <div class="user-filter-menu" data-filter-menu hidden>
                        <label class="user-filter-option user-filter-option-all">
                            <input type="radio" name="user_status_filter" value="ALL" data-user-status-option checked>
                            <span class="user-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                            <strong>Todos los estados</strong>
                        </label>
                        <label class="user-filter-option">
                            <input type="radio" name="user_status_filter" value="ACTIVE" data-user-status-option>
                            <span class="user-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                            <span>Activos</span>
                        </label>
                        <label class="user-filter-option">
                            <input type="radio" name="user_status_filter" value="PENDING_REVIEW" data-user-status-option>
                            <span class="user-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                            <span>Pendientes</span>
                        </label>
                        <label class="user-filter-option">
                            <input type="radio" name="user_status_filter" value="SUSPENDED" data-user-status-option>
                            <span class="user-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                            <span>Suspendidos</span>
                        </label>
                        <label class="user-filter-option">
                            <input type="radio" name="user_status_filter" value="REJECTED" data-user-status-option>
                            <span class="user-checkbox" aria-hidden="true"><i class="fa-solid fa-check"></i></span>
                            <span>Rechazados</span>
                        </label>
                    </div>
                </div>
                <div class="users-filter-actions">
                    <button class="btn btn-primary btn-sm" type="button" data-users-apply><i class="fa-solid fa-filter" aria-hidden="true"></i> Aplicar</button>
                    <button class="btn btn-secondary btn-sm" type="button" data-users-clear><i class="fa-solid fa-eraser" aria-hidden="true"></i> Limpiar</button>
                    <?php if (can('user.manage')): ?>
                        <button class="btn btn-secondary btn-sm users-create-action" type="button" data-users-create-open><i class="fa-solid fa-user-plus" aria-hidden="true"></i> Crear usuario</button>
                    <?php endif; ?>
                </div>
            </div>
        </div>
    </section>

    <section class="card users-table-card">
        <div class="users-table-heading">
            <div>
                <span class="kicker">Directorio institucional</span>
                <h3>Gestión de cuentas</h3>
            </div>
            <span class="users-table-state"><i class="fa-solid fa-database" aria-hidden="true"></i> <?= e((string) count($users)) ?> registros</span>
        </div>

        <div class="users-table-scroll">
            <table class="table users-table">
                <caption class="sr-only">Listado de usuarios del sistema</caption>
                <thead>
                    <tr>
                        <th scope="col">Usuario</th>
                        <th scope="col">Tipo</th>
                        <th scope="col">Identificador</th>
                        <th scope="col">Correo institucional</th>
                        <th scope="col">Estado</th>
                        <th scope="col">Acción</th>
                    </tr>
                </thead>
                <tbody>
                    <?php if (!$users): ?>
                        <tr class="users-empty-state">
                            <td colspan="6" class="users-empty">
                                <span class="users-empty-icon"><i class="fa-solid fa-users-slash" aria-hidden="true"></i></span>
                                <strong>No hay usuarios registrados</strong>
                                <small>Las cuentas nuevas aparecerán aquí después del registro.</small>
                            </td>
                        </tr>
                    <?php endif; ?>
                    <?php foreach ($users as $u): ?>
                        <?php
                        $userName = $u['first_name'] . ' ' . $u['last_name'];
                        $initial = strtoupper(substr((string) $u['first_name'], 0, 1));
                        $userType = ucfirst(strtolower(str_replace('_', ' ', (string) $u['user_type'])));
                        $typeIcon = match ($u['user_type']) {
                            'SUPERADMINISTRADOR', 'ADMINISTRADOR' => 'fa-user-shield',
                            'SEGURIDAD', 'POLICIA' => 'fa-shield-halved',
                            'DIRECTIVO' => 'fa-user-tie',
                            'PROFESOR' => 'fa-chalkboard-user',
                            'PERSONAL_LIMPIEZA' => 'fa-broom',
                            'EXTERNO' => 'fa-user-clock',
                            default => 'fa-user',
                        };
                        $statusIcon = match ($u['status']) {
                            'ACTIVE' => 'fa-circle-check',
                            'PENDING_REVIEW' => 'fa-clock',
                            'SUSPENDED', 'REJECTED' => 'fa-ban',
                            default => 'fa-circle-question',
                        };
                        ?>
                        <tr data-user-row data-user-status="<?= e($u['status']) ?>" data-user-type="<?= e($u['user_type']) ?>">
                            <td data-label="Usuario">
                                <div class="user-cell">
                                    <span class="user-avatar" aria-hidden="true"><?= e($initial) ?></span>
                                    <span>
                                        <strong><?= e($userName) ?></strong>
                                        <small><?= e($u['unit_name']) ?></small>
                                        <small class="user-evidence-links"><i class="fa-solid fa-paperclip" aria-hidden="true"></i>
                                            <?php if (!empty($u['identity_document_path'])): ?><a href="<?= e(url('/admin/users/' . $u['id'] . '/evidence/identity')) ?>" target="_blank" rel="noopener">INE</a><?php endif; ?>
                                            <?php if (!empty($u['institutional_document_path'])): ?><a href="<?= e(url('/admin/users/' . $u['id'] . '/evidence/institutional')) ?>" target="_blank" rel="noopener">Credencial</a><?php endif; ?>
                                            <?php if (empty($u['identity_document_path']) && empty($u['institutional_document_path'])): ?>Sin evidencias<?php endif; ?>
                                        </small>
                                    </span>
                                </div>
                            </td>
                            <td data-label="Tipo"><span class="user-type"><i class="fa-solid <?= e($typeIcon) ?>" aria-hidden="true"></i> <?= e($userType) ?></span></td>
                            <td data-label="Identificador"><span class="user-identifier"><?= e($u['institutional_id']) ?></span></td>
                            <td data-label="Correo"><span class="user-email"><i class="fa-solid fa-envelope" aria-hidden="true"></i> <?= e($u['email']) ?></span></td>
                            <td data-label="Estado"><span class="badge user-status user-status--<?= e(status_class($u['status'])) ?>"><i class="fa-solid <?= e($statusIcon) ?>" aria-hidden="true"></i> <?= e(status_label($u['status'])) ?></span></td>
                            <td data-label="Acción">
                                <?php if (can('user.manage')): ?>
                                    <form class="user-status-form" method="post" action="<?= e(url('/admin/users/' . $u['id'] . '/status')) ?>">
                                        <?= csrf_field() ?>
                                        <label class="sr-only" for="user-status-<?= e($u['id']) ?>">Cambiar estado de <?= e($userName) ?></label>
                                        <select class="form-control" id="user-status-<?= e($u['id']) ?>" name="status" data-status-select>
                                            <option value="">Cambiar estado</option>
                                            <option value="ACTIVE">Aprobar cuenta</option>
                                            <option value="SUSPENDED">Suspender cuenta</option>
                                            <option value="REJECTED">Rechazar cuenta</option>
                                        </select>
                                    </form>
                                <?php else: ?>
                                    <span class="user-no-action">Solo lectura</span>
                                <?php endif; ?>
                            </td>
                        </tr>
                    <?php endforeach; ?>
                    <tr class="users-filter-empty" hidden>
                        <td colspan="6" class="users-empty users-empty--filter">
                            <span class="users-empty-icon"><i class="fa-solid fa-filter-circle-xmark" aria-hidden="true"></i></span>
                            <strong>Sin coincidencias</strong>
                            <small>Prueba con otro nombre, correo, tipo o estado.</small>
                        </td>
                    </tr>
                </tbody>
            </table>
        </div>

        <footer class="users-table-footer">
            <span><i class="fa-solid fa-user-shield" aria-hidden="true"></i> Los cambios de estado quedan registrados en la auditoría.</span>
            <span>Vista administrativa · <?= can('user.manage') ? 'gestión habilitada' : 'solo lectura' ?></span>
        </footer>
    </section>
</div>

<?php if (can('user.manage')): ?>
    <div class="users-create-modal" data-users-modal <?= $openCreateModal ? '' : 'hidden' ?> role="presentation">
        <section class="users-create-modal-dialog" role="dialog" aria-modal="true" aria-labelledby="users-create-modal-title">
            <header class="users-create-modal-header">
                <div>
                    <span class="kicker">Administración de cuentas</span>
                    <h2 id="users-create-modal-title">Crear usuario</h2>
                </div>
                <button class="users-create-modal-close" type="button" data-users-modal-close aria-label="Cerrar formulario"><i class="fa-solid fa-xmark" aria-hidden="true"></i></button>
            </header>
            <div class="users-create-modal-body">
                <?php require BASE_PATH . '/App/Views/admin/user-create-modal.php'; ?>
            </div>
        </section>
    </div>
<?php endif; ?>
