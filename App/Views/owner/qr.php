<?php
$module = 'qr';
$historyRows = $historyRows ?? [];
$historyView = (bool) ($historyView ?? false);
$qrExpiryTimestamp = $expiresAt ? strtotime((string) $expiresAt) : null;
?>
<div class="grid grid-2 qr-layout">
    <section class="card qr-box qr-card">
        <div class="qr-card-heading"><span class="qr-card-icon"><i class="fa-solid fa-qrcode" aria-hidden="true"></i></span><div><span class="kicker">Mi acceso · ESCOM</span><h2>Credencial digital</h2></div></div>
        <?php if (!$token): ?>
            <div class="qr-empty"><div class="empty-illustration"><i class="fa-solid fa-hourglass-half" aria-hidden="true"></i></div><h3>QR pendiente</h3><p class="muted">Estará disponible cuando tu cuenta y al menos una motocicleta hayan sido aprobadas.</p><a class="btn btn-secondary" href="<?= e(url('/motorcycles')) ?>"><i class="fa-solid fa-motorcycle" aria-hidden="true"></i> Ver mis motocicletas</a></div>
        <?php else: ?>
            <div class="qr-owner-line"><span class="qr-avatar"><i class="fa-solid fa-user" aria-hidden="true"></i></span><span><strong><?= e(auth_user()['first_name'] . ' ' . auth_user()['last_name']) ?></strong><small><?= e(auth_user()['institutional_id'] ?? 'Usuario autorizado') ?></small></span><span class="badge success"><i class="fa-solid fa-circle-check" aria-hidden="true"></i> Activo</span></div>
            <div class="qr-stage"><div id="qrcode" data-qr-token="<?= e($token) ?>" data-qr-expires="<?= e((string) $qrExpiryTimestamp) ?>" aria-label="Código QR de acceso"></div></div>
            <div class="qr-validity"><i class="fa-solid fa-rotate" aria-hidden="true"></i><span>Credencial temporal · se renueva automáticamente</span><strong data-qr-countdown>Vigente</strong></div>
            <p class="qr-instruction"><i class="fa-solid fa-hand-point-up" aria-hidden="true"></i> Presenta esta pantalla directamente en el acceso. No se aceptan capturas guardadas.</p>
        <?php endif; ?>
    </section>

    <aside class="card qr-security">
        <div class="kicker">Validación de acceso</div>
        <h2>Qué revisará seguridad</h2>
        <ul class="qr-checklist">
            <li><i class="fa-solid fa-user-check" aria-hidden="true"></i><span><strong>Tu identidad</strong><small>Nombre, fotografía y estado de cuenta.</small></span></li>
            <li><i class="fa-solid fa-motorcycle" aria-hidden="true"></i><span><strong>Tu motocicleta</strong><small>Placa, marca, modelo, color y autorización vigente.</small></span></li>
            <li><i class="fa-solid fa-right-left" aria-hidden="true"></i><span><strong>Tu movimiento</strong><small>Entrada o salida, punto, fecha y hora del servidor.</small></span></li>
        </ul>
        <div class="qr-security-note"><i class="fa-solid fa-lock" aria-hidden="true"></i><span>El QR no contiene datos personales visibles.</span></div>
    </aside>

    <section class="card qr-activity">
        <div class="qr-activity-heading">
            <div><span class="kicker">Actividad</span><h2><?= $historyView ? 'Todos mis movimientos' : 'Mis movimientos recientes' ?></h2></div>
            <?php if ($historyView): ?>
                <a class="btn btn-secondary btn-sm" href="<?= e(url('/me/qr')) ?>"><i class="fa-solid fa-qrcode" aria-hidden="true"></i> Ver mi QR</a>
            <?php else: ?>
                <a class="btn btn-secondary btn-sm" href="<?= e(url('/me/qr')) . '&view=history' ?>"><i class="fa-solid fa-clock-rotate-left" aria-hidden="true"></i> Historial completo</a>
            <?php endif; ?>
        </div>
        <div class="qr-activity-scroll">
            <table class="table qr-activity-table">
                <caption class="sr-only">Movimientos recientes de la cuenta</caption>
                <thead><tr><th scope="col">Motocicleta</th><th scope="col">Entrada</th><th scope="col">Salida</th><th scope="col">Estado</th></tr></thead>
                <tbody>
                    <?php if (!$historyRows): ?>
                        <tr><td colspan="4" class="qr-activity-empty"><i class="fa-solid fa-clock-rotate-left" aria-hidden="true"></i><strong>Aún no tienes movimientos</strong><small>Cuando registres una entrada, aparecerá aquí.</small></td></tr>
                    <?php endif; ?>
                    <?php foreach ($historyRows as $row): ?>
                        <tr>
                            <td><strong><?= e($row['plate']) ?></strong><small><?= e($row['brand'] . ' ' . $row['model']) ?></small></td>
                            <td><strong><?= e(format_datetime($row['entry_at'])) ?></strong><small><?= e($row['entry_point']) ?></small></td>
                            <td><strong><?= e(format_datetime($row['exit_at'])) ?></strong><small><?= e($row['exit_point'] ?? '') ?></small></td>
                            <td><span class="badge <?= e(status_class($row['status'])) ?>"><?= e(status_label($row['status'])) ?></span></td>
                        </tr>
                    <?php endforeach; ?>
                </tbody>
            </table>
        </div>
    </section>
</div>
<script src="https://cdn.jsdelivr.net/npm/qrcode@1.5.3/build/qrcode.min.js"></script>
