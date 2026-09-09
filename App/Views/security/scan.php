<?php
$module = 'security';
$moduleKpis = [
    ['icon' => 'fa-wifi', 'label' => 'Conexión', 'value' => 'Online', 'tone' => 'green'],
    ['icon' => 'fa-route', 'label' => 'Flujo', 'value' => '3 pasos', 'tone' => 'blue'],
    ['icon' => 'fa-shield-halved', 'label' => 'Validación', 'value' => 'Servidor', 'tone' => 'violet'],
];
$formSteps = [
    1 => ['label' => 'Escanear QR', 'description' => 'Leer credencial', 'icon' => 'fa-qrcode'],
    2 => ['label' => 'Verificar', 'description' => 'Revisar identidad', 'icon' => 'fa-user-check'],
    3 => ['label' => 'Confirmar', 'description' => 'Registrar movimiento', 'icon' => 'fa-right-left'],
];
$currentStep = $result ? (($result['active_access'] || $result['motorcycles']) ? 3 : 2) : 1;
$interactiveStepper = false;
require BASE_PATH . '/views/partials/kpi-strip.php';
?>

<div class="security-page">
    <div class="security-stepper-wrap">
        <?php require BASE_PATH . '/views/partials/form-stepper.php'; ?>
    </div>

    <div class="grid grid-2 security-workspace">
        <section class="card security-card security-scan-card">
            <div class="security-card-heading">
                <span class="security-icon security-icon-primary"><i class="fa-solid fa-qrcode" aria-hidden="true"></i></span>
                <div>
                    <span class="kicker">Paso 1</span>
                    <h2>Escanear QR</h2>
                </div>
            </div>
            <p class="security-card-description">En el panel web pega el contenido leído por la cámara; la app móvil utilizará el escáner directamente.</p>
            <form class="scan-form" method="post" action="<?= e(url('/security/scan')) ?>">
                <?= csrf_field() ?>
                <div class="form-group">
                    <label for="token">Contenido del QR</label>
                    <input class="form-control" id="token" name="token" value="<?= e($token ?? '') ?>" placeholder="Ej. token de la credencial" required autofocus>
                </div>
                <button class="btn btn-primary" type="submit"><i class="fa-solid fa-magnifying-glass" aria-hidden="true"></i> Validar QR</button>
            </form>
            <div class="security-hint">
                <i class="fa-solid fa-lightbulb" aria-hidden="true"></i>
                <span><strong>Consejo</strong><small>Confirma que la placa coincida antes de registrar el acceso.</small></span>
            </div>
        </section>

        <aside class="card security-card security-check-card">
            <div class="security-card-heading">
                <span class="security-icon security-icon-accent"><i class="fa-solid fa-user-check" aria-hidden="true"></i></span>
                <div>
                    <span class="kicker">Paso 2</span>
                    <h2>Verificar identidad</h2>
                </div>
            </div>
            <p class="security-card-description">Revisa los datos mínimos antes de permitir el movimiento.</p>
            <ol class="security-checklist">
                <li><span>01</span><div><strong>Cuenta institucional</strong><small>Confirma nombre y unidad académica.</small></div></li>
                <li><span>02</span><div><strong>Motocicleta y evidencia</strong><small>Verifica placa, marca, modelo y captura las fotos requeridas.</small></div></li>
                <li><span>03</span><div><strong>Sesión de acceso</strong><small>Registra entrada o salida según corresponda.</small></div></li>
            </ol>
            <div class="security-server-state"><i class="fa-solid fa-server" aria-hidden="true"></i><span>Validación en servidor</span></div>
        </aside>
    </div>

    <?php if ($result): ?>
        <section class="card scan-result security-result">
            <div class="security-result-heading">
                <div>
                    <span class="kicker">Paso 3 · Resultado</span>
                    <h2>Credencial válida</h2>
                    <p><strong><?= e($result['first_name'].' '.$result['last_name']) ?></strong><span> · <?= e(ucfirst(strtolower($result['user_type']))) ?></span></p>
                    <small>Sede: <?= e($result['unit_name']) ?></small>
                </div>
                <span class="badge success"><i class="fa-solid fa-circle-check" aria-hidden="true"></i> Verificada</span>
            </div>

            <?php if ($result['active_access']): ?>
                <div class="alert alert-info"><i class="fa-solid fa-warehouse" aria-hidden="true"></i> Tiene una estancia activa desde <?= e(format_datetime($result['active_access']['entry_at'])) ?> con <?= e($result['active_access']['plate']) ?>.</div>
                <form class="security-action" method="post" action="<?= e(url('/security/exit')) ?>" enctype="multipart/form-data">
                    <?= csrf_field() ?>
                    <input type="hidden" name="token" value="<?= e($token) ?>">
                    <input type="hidden" name="access_id" value="<?= e($result['active_access']['id']) ?>">
                    <input type="hidden" name="idempotency_key" value="<?= e(bin2hex(random_bytes(16))) ?>">
                    <div class="form-grid">
                        <div class="form-group"><label for="exit_point_id">Punto de salida</label><select class="form-control" id="exit_point_id" name="point_id" required><?php foreach ($exitPoints as $point): ?><option value="<?= e($point['id']) ?>"><?= e($point['name']) ?></option><?php endforeach; ?></select></div>
                        <div class="form-group"><label for="exit_photo">Foto de salida <span class="muted">(opcional)</span></label><input class="form-control" id="exit_photo" name="exit_photo" type="file" accept="image/jpeg,image/png,image/webp"><small class="form-help">Puedes conservar evidencia adicional del retiro.</small></div>
                    </div>
                    <button class="btn btn-success" type="submit"><i class="fa-solid fa-arrow-right-from-bracket" aria-hidden="true"></i> Confirmar salida</button>
                </form>
            <?php elseif ($result['motorcycles']): ?>
                <p class="security-result-prompt"><strong>Selecciona la motocicleta que está ingresando.</strong></p>
                <form class="security-action" method="post" action="<?= e(url('/security/entry')) ?>" enctype="multipart/form-data">
                    <?= csrf_field() ?>
                    <input type="hidden" name="token" value="<?= e($token) ?>">
                    <input type="hidden" name="idempotency_key" value="<?= e(bin2hex(random_bytes(16))) ?>">
                    <div class="form-grid">
                        <div class="form-group"><label for="motorcycle_id">Motocicleta</label><select class="form-control" id="motorcycle_id" name="motorcycle_id" required><?php foreach ($result['motorcycles'] as $m): ?><option value="<?= e($m['id']) ?>"><?= e($m['plate'].' · '.$m['brand'].' '.$m['model'].' · '.$m['color']) ?></option><?php endforeach; ?></select></div>
                        <div class="form-group"><label for="entry_point_id">Punto de entrada</label><select class="form-control" id="entry_point_id" name="point_id" required><?php foreach ($entryPoints as $point): ?><option value="<?= e($point['id']) ?>"><?= e($point['name']) ?></option><?php endforeach; ?></select></div>
                        <div class="form-group"><label for="entry_photo">Foto de la motocicleta <span class="required-mark">*</span></label><input class="form-control" id="entry_photo" name="entry_photo" type="file" accept="image/jpeg,image/png,image/webp" required><small class="form-help">Vista completa · máximo 5 MB.</small></div>
                        <div class="form-group"><label for="entry_plate_photo">Foto de la placa <span class="required-mark">*</span></label><input class="form-control" id="entry_plate_photo" name="entry_plate_photo" type="file" accept="image/jpeg,image/png,image/webp" required><small class="form-help">La placa debe coincidir con la autorización.</small></div>
                    </div>
                    <button class="btn btn-success" type="submit"><i class="fa-solid fa-right-left" aria-hidden="true"></i> Confirmar entrada</button>
                </form>
            <?php else: ?>
                <div class="alert alert-error"><i class="fa-solid fa-circle-xmark" aria-hidden="true"></i> La cuenta no tiene motocicletas activas.</div>
            <?php endif; ?>
        </section>
    <?php endif; ?>
</div>
