<?php
$currentUser = auth_user();
$flashes = consume_flash();
$module = $module ?? null;
$requestPath = parse_url($_SERVER['REQUEST_URI'] ?? '/', PHP_URL_PATH) ?: '/';
$requestPage = trim((string)($_GET['page'] ?? ''), '/');
$basePath = rtrim(str_replace('\\', '/', dirname($_SERVER['SCRIPT_NAME'] ?? '/index.php')), '/');
if ($basePath && $basePath !== '/' && str_starts_with($requestPath, $basePath)) { $requestPath = substr($requestPath, strlen($basePath)) ?: '/'; }
$isActive = static function (string $path) use ($requestPath, $requestPage): bool { $normalized=trim($path,'/'); return $requestPath === $path || ($path !== '/' && str_starts_with($requestPath, rtrim($path, '/') . '/')) || ($requestPage !== '' && ($requestPage === $normalized || str_starts_with($requestPage, $normalized . '/'))); };
$motorcyclesActive = $isActive('/motorcycles') || $isActive('/me/motorcycles') || $isActive('/admin/motorcycles');
$movementsActive = $isActive('/admin/accesses');
$insideActive = $isActive('/admin/inside');
$personalAccessActive = $isActive('/me/qr') || $isActive('/me/history');
$isWebAdministrator = can('reports.view') || can('user.manage') || can('configuration.manage') || can('audit.view');
$moduleAssetVersion = [
    'auth' => '20260830-auth-ui-3',
    'dashboard' => '20260909-dashboard-filters-2',
    'security' => '20260830-security-ui-3',
    'accesses' => '20260909-accesses-filters-1',
    'inside' => '20260830-inside-ui-2',
    'qr' => '20260909-qr-center-1',
    'motorcycles' => '20260909-motorcycles-create-modal-1',
    'users' => '20260909-users-modal-4',
    'incidents' => '20260909-incidents-filters-1',
    'history' => '20260830-history-ui-2',
][$module ?? ''] ?? '';
?>
<!doctype html>
<html lang="es">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title><?= e($title ?? 'Sistema') ?> · <?= e('Control Motocicletas IPN') ?></title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css">
    <link rel="stylesheet" href="<?= e(asset('css/app.css')) ?>">
    <link rel="stylesheet" href="<?= e(asset('css/layout/layout.css')) ?>">
    <link rel="stylesheet" href="<?= e(asset('css/theme.css')) ?>">
    <link rel="stylesheet" href="<?= e(asset('css/fieldservice-adapter.css')) ?>?v=20260909-tooltip-fix-1">
    <link rel="stylesheet" href="<?= e(asset('css/forms/forms.css')) ?>">
    <?php if ($module): ?><link rel="stylesheet" href="<?= e(asset('css/'.$module.'/'.$module.'.css')) ?><?= $moduleAssetVersion ? '?v=' . e($moduleAssetVersion) : '' ?>"><?php endif; ?>
</head>
<body data-module="<?= e($module ?? 'base') ?>">
<?php if ($currentUser): ?>
<div class="app-shell">
    <div class="sidebar-backdrop" data-sidebar-close></div>
    <aside class="sidebar" id="main-sidebar">
        <div class="sidebar-header">
            <a class="brand" href="<?= e(url('/dashboard')) ?>" title="Control IPN"><span class="brand-mark"><img src="<?= e(asset('img/logo')) ?>" alt="Logo Control IPN" onerror="this.hidden=true;this.nextElementSibling.hidden=false"><i class="fa-solid fa-motorcycle" aria-hidden="true" hidden></i></span><span class="brand-copy">Control IPN<small>Motocicletas · ESCOM</small></span></a>
        </div>
        <div class="side-section">
            <a class="nav-link <?= $isActive('/dashboard') ? 'active' : '' ?>" href="<?= e(url('/dashboard')) ?>" title="Dashboard"><i class="fa-solid fa-layer-group nav-icon"></i><span>Dashboard</span></a>

            <?php if (can('qr.scan') || can('access.view')): ?>
                <div class="sidebar-section-label" role="presentation"><span>Operación</span></div>
                <?php if (can('qr.scan') && !$isWebAdministrator): ?><a class="nav-link <?= $isActive('/security/scan') ? 'active' : '' ?>" href="<?= e(url('/security/scan')) ?>" title="Lector QR"><i class="fa-solid fa-qrcode nav-icon"></i><span>Lector QR</span></a><?php endif; ?>
                <?php if (can('access.view')): ?>
                    <a class="nav-link <?= $movementsActive ? 'active' : '' ?>" href="<?= e(url('/admin/accesses')) ?>" title="Movimientos"><i class="fa-solid fa-right-left nav-icon"></i><span>Movimientos</span></a>
                    <a class="nav-link <?= $insideActive ? 'active' : '' ?>" href="<?= e(url('/admin/inside')) ?>" title="Dentro ahora"><i class="fa-solid fa-warehouse nav-icon"></i><span>Dentro ahora</span></a>
                <?php endif; ?>
            <?php endif; ?>

            <?php if (can('qr.view') && !$isWebAdministrator): ?>
                <div class="sidebar-section-label" role="presentation"><span>Mi espacio</span></div>
                <a class="nav-link <?= $personalAccessActive ? 'active' : '' ?>" href="<?= e(url('/me/qr')) ?>" title="Mi acceso"><i class="fa-solid fa-id-card nav-icon"></i><span>Mi acceso</span></a>
                <?php if (can('motorcycle.view') && !can('motorcycle.manage')): ?><a class="nav-link <?= $motorcyclesActive ? 'active' : '' ?>" href="<?= e(url('/motorcycles')) ?>" title="Motocicletas"><i class="fa-solid fa-motorcycle nav-icon"></i><span>Motocicletas</span></a><?php endif; ?>
            <?php endif; ?>

            <?php if (can('user.view') || can('incident.view') || can('motorcycle.manage') || (can('motorcycle.view') && !can('qr.view'))): ?>
                <div class="sidebar-section-label" role="presentation"><span>Gestión</span></div>
                <?php if (can('user.view')): ?><a class="nav-link <?= $isActive('/admin/users') ? 'active' : '' ?>" href="<?= e(url('/admin/users')) ?>" title="Personas"><i class="fa-solid fa-users nav-icon"></i><span>Personas</span></a><?php endif; ?>
                <?php if (can('motorcycle.view') && (can('motorcycle.manage') || !can('qr.view'))): ?><a class="nav-link <?= $motorcyclesActive ? 'active' : '' ?>" href="<?= e(url('/motorcycles')) ?>" title="Motocicletas"><i class="fa-solid fa-motorcycle nav-icon"></i><span>Motocicletas</span></a><?php endif; ?>
                <?php if (can('incident.view')): ?><a class="nav-link <?= $isActive('/admin/incidents') ? 'active' : '' ?>" href="<?= e(url('/admin/incidents')) ?>" title="Incidencias"><i class="fa-solid fa-triangle-exclamation nav-icon"></i><span>Incidencias</span></a><?php endif; ?>
            <?php endif; ?>
        </div>
    </aside>
    <main class="main <?= $module === 'dashboard' ? 'dashboard-main' : '' ?>">
        <header class="topbar"><div class="topbar-title"><button class="menu-toggle" type="button" data-sidebar-open aria-label="Abrir menú"><i class="fa-solid fa-bars"></i></button><button class="sidebar-collapse topbar-icon-btn sidebar-toggle-btn" type="button" data-sidebar-collapse aria-label="Comprimir menú lateral" aria-expanded="true" title="Comprimir menú lateral"><i class="fa-solid fa-bars-staggered"></i></button><div><span class="eyebrow">ESCOM · IPN</span><h1><?= e($title ?? 'Dashboard') ?></h1></div></div><div class="user-menu"><div class="avatar"><i class="fa-solid fa-user"></i></div><div class="user-chip"><strong><?= e($currentUser['first_name'] . ' ' . $currentUser['last_name']) ?></strong><small><?= e(status_label($currentUser['status'])) ?></small></div><form class="inline-form" method="post" action="<?= e(url('/logout')) ?>"><?= csrf_field() ?><button class="btn btn-ghost btn-sm" type="submit"><i class="fa-solid fa-arrow-right-from-bracket"></i><span>Salir</span></button></form></div></header>
        <section class="content <?= $module === 'dashboard' ? 'dashboard-content' : '' ?>">
            <?php foreach ($flashes as $flash): ?><div class="alert alert-<?= e($flash['type'] === 'error' ? 'error' : $flash['type']) ?>"><i class="fa-solid <?= $flash['type'] === 'error' ? 'fa-circle-xmark' : 'fa-circle-check' ?>"></i><?= e($flash['message']) ?></div><?php endforeach; ?>
            <?= $content ?>
        </section>
    </main>
</div>
<?php else: ?><?= $content ?><?php endif; ?>
<script src="<?= e(asset('js/app.js')) ?>"></script>
<script src="<?= e(asset('js/forms/forms.js')) ?>?v=20260909-form-wizard-1"></script>
<?php if ($module): ?><script src="<?= e(asset('js/'.$module.'/'.$module.'.js')) ?><?= $moduleAssetVersion ? '?v=' . e($moduleAssetVersion) : '' ?>"></script><?php endif; ?>
</body>
</html>
