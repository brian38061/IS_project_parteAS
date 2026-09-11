<?php
$module = 'motorcycles';
$formSteps = [
    1 => ['label' => 'Datos básicos', 'description' => 'Propietario', 'icon' => 'fa-user'],
    2 => ['label' => 'Motocicleta', 'description' => 'Características', 'icon' => 'fa-motorcycle'],
    3 => ['label' => 'Evidencias', 'description' => 'Fotos y documentos', 'icon' => 'fa-camera'],
    4 => ['label' => 'Revisión', 'description' => 'Confirmar solicitud', 'icon' => 'fa-clipboard-check'],
];
$currentStep = 1;
$owner = auth_user();
$availableOwners = $availableOwners ?? [];
$modalContext = $modalContext ?? false;
?>
<?php if (!$modalContext): ?>
<div class="form-page-shell">
    <div class="section-head page-intro">
        <div><span class="kicker">Nueva autorización · ESCOM</span><h2>Registrar motocicleta</h2><p class="muted">Captura los datos y evidencias para que seguridad pueda identificarla.</p></div>
    </div>
<?php endif; ?>

    <form class="card form-card form-wizard-form<?= $modalContext ? ' motorcycle-create-modal-form' : '' ?>" method="post" action="<?= e(url('/motorcycles')) ?>" enctype="multipart/form-data" data-form-wizard novalidate>
        <?= csrf_field() ?>
        <?php require BASE_PATH . '/views/partials/form-stepper.php'; ?>

        <section class="form-wizard-panel" id="form-step-panel-1" data-form-step="1" role="tabpanel" aria-labelledby="form-step-1">
            <div class="form-wizard-panel-heading">
                <h3 data-step-heading>1. Datos básicos</h3>
                <p>Confirma la identidad del propietario que solicita la autorización.</p>
            </div>
            <div class="form-wizard-context">
                <i class="fa-solid fa-user-shield" aria-hidden="true"></i>
                <span><strong><?= e(($owner['first_name'] ?? '') . ' ' . ($owner['last_name'] ?? '')) ?></strong><small><?= e($owner['email'] ?? 'Cuenta institucional') ?> · <?= e($owner['institutional_id'] ?? 'Propietario registrado') ?></small></span>
            </div>
            <?php if ($availableOwners): ?>
                <?php $selectedOwnerId = (int) old('owner_user_id', (string) ($owner['id'] ?? 0)); ?>
                <div class="form-group motorcycle-owner-selector">
                    <label for="motorcycle_owner_user">Propietario de la motocicleta <span class="required-mark">*</span></label>
                    <select class="form-control" id="motorcycle_owner_user" name="owner_user_id" required>
                        <?php foreach ($availableOwners as $availableOwner): ?>
                            <option value="<?= e((string) $availableOwner['id']) ?>" <?= (int) $availableOwner['id'] === $selectedOwnerId ? 'selected' : '' ?>><?= e(trim(($availableOwner['first_name'] ?? '') . ' ' . ($availableOwner['last_name'] ?? ''))) ?> · <?= e($availableOwner['email'] ?? '') ?></option>
                        <?php endforeach; ?>
                    </select>
                    <div class="form-help">La unidad quedará asociada a la cuenta seleccionada y su estado será revisado antes de autorizar el acceso.</div>
                </div>
            <?php endif; ?>
            <p class="muted">La motocicleta quedará asociada a <?= $availableOwners ? 'la cuenta seleccionada' : 'esta cuenta' ?> y será revisada por el superadministrador antes de habilitar su acceso.</p>
            <div class="form-wizard-footer">
                <span class="muted">Paso 1 de 4</span>
                <div class="form-wizard-actions"><button class="btn btn-primary" type="button" data-step-next>Continuar <i class="fa-solid fa-arrow-right" aria-hidden="true"></i></button></div>
            </div>
        </section>

        <section class="form-wizard-panel" id="form-step-panel-2" data-form-step="2" role="tabpanel" aria-labelledby="form-step-2" hidden>
            <div class="form-wizard-panel-heading">
                <h3 data-step-heading>2. Datos de la motocicleta</h3>
                <p>Captura las características que permitirán identificar la unidad en el acceso.</p>
            </div>
            <div class="form-grid">
                <div class="form-group"><label for="plate">Placa</label><input class="form-control" id="plate" name="plate" value="<?= old('plate') ?>" required placeholder="Ej. ABC-123" data-review-source="plate"><div class="form-help">Se guardará normalizada para evitar placas duplicadas.</div></div>
                <div class="form-group"><label for="color">Color</label><input class="form-control" id="color" name="color" value="<?= old('color') ?>" required placeholder="Ej. Negro" data-review-source="color"></div>
                <div class="form-group"><label for="brand">Marca</label><input class="form-control" id="brand" name="brand" value="<?= old('brand') ?>" required placeholder="Ej. Honda" data-review-source="brand"></div>
                <div class="form-group"><label for="model">Modelo</label><input class="form-control" id="model" name="model" value="<?= old('model') ?>" required placeholder="Ej. CB190R" data-review-source="model"></div>
                <div class="form-group"><label for="model_year">Año <span class="muted">(opcional)</span></label><input class="form-control" id="model_year" name="model_year" value="<?= old('model_year') ?>" type="number" min="1950" max="<?= e((string) ((int) date('Y') + 1)) ?>" placeholder="2024" data-review-source="model_year"></div>
                <div class="form-group"><label for="distinguishing_features">Características identificadoras</label><input class="form-control" id="distinguishing_features" name="distinguishing_features" value="<?= old('distinguishing_features') ?>" placeholder="Accesorios, calcomanías..." data-review-source="distinguishing_features"></div>
            </div>
            <div class="form-wizard-footer">
                <span class="muted">Paso 2 de 4</span>
                <div class="form-wizard-actions"><button class="btn btn-secondary" type="button" data-step-prev><i class="fa-solid fa-arrow-left" aria-hidden="true"></i> Atrás</button><button class="btn btn-primary" type="button" data-step-next>Continuar <i class="fa-solid fa-arrow-right" aria-hidden="true"></i></button></div>
            </div>
        </section>

        <section class="form-wizard-panel" id="form-step-panel-3" data-form-step="3" role="tabpanel" aria-labelledby="form-step-3" hidden>
            <div class="form-wizard-panel-heading">
                <h3 data-step-heading>3. Evidencias de la unidad</h3>
                <p>Adjunta fotografías legibles para que seguridad compare la motocicleta al ingresar.</p>
            </div>
            <div class="form-grid">
                <div class="form-group"><label for="vehicle_photo">Fotografía de la motocicleta <span class="required-mark">*</span></label><input class="form-control" id="vehicle_photo" name="vehicle_photo" type="file" accept="image/jpeg,image/png,image/webp" required><div class="form-help">Vista completa de la unidad · JPG, PNG o WEBP · máximo 5 MB.</div></div>
                <div class="form-group"><label for="plate_photo">Fotografía de la placa <span class="required-mark">*</span></label><input class="form-control" id="plate_photo" name="plate_photo" type="file" accept="image/jpeg,image/png,image/webp" required><div class="form-help">La placa debe ser legible y coincidir con el dato capturado.</div></div>
                <div class="form-group"><label for="ownership_document">Tarjeta de circulación o documento de propiedad <span class="muted">(opcional)</span></label><input class="form-control" id="ownership_document" name="ownership_document" type="file" accept="image/jpeg,image/png,image/webp,application/pdf"><div class="form-help">JPG, PNG, WEBP o PDF · máximo 5 MB.</div></div>
            </div>
            <div class="form-wizard-context">
                <i class="fa-solid fa-shield-halved" aria-hidden="true"></i>
                <span><strong>La fotografía será evidencia de control</strong><small>Se conserva protegida y no se publica en el QR.</small></span>
            </div>
            <div class="form-wizard-footer">
                <span class="muted">Paso 3 de 4</span>
                <div class="form-wizard-actions"><button class="btn btn-secondary" type="button" data-step-prev><i class="fa-solid fa-arrow-left" aria-hidden="true"></i> Atrás</button><button class="btn btn-primary" type="button" data-step-next>Revisar datos <i class="fa-solid fa-arrow-right" aria-hidden="true"></i></button></div>
            </div>
        </section>

        <section class="form-wizard-panel" id="form-step-panel-4" data-form-step="4" role="tabpanel" aria-labelledby="form-step-4" hidden>
            <div class="form-wizard-panel-heading">
                <h3 data-step-heading>4. Revisión de la solicitud</h3>
                <p>Verifica los datos antes de enviarlos a revisión administrativa.</p>
            </div>
            <div class="form-wizard-review">
                <div class="form-wizard-review-item"><small>Placa</small><strong data-review-target="plate">Sin capturar</strong></div>
                <div class="form-wizard-review-item"><small>Color</small><strong data-review-target="color">Sin capturar</strong></div>
                <div class="form-wizard-review-item"><small>Marca</small><strong data-review-target="brand">Sin capturar</strong></div>
                <div class="form-wizard-review-item"><small>Modelo</small><strong data-review-target="model">Sin capturar</strong></div>
                <div class="form-wizard-review-item"><small>Año</small><strong data-review-target="model_year">No indicado</strong></div>
                <div class="form-wizard-review-item"><small>Características</small><strong data-review-target="distinguishing_features">No indicadas</strong></div>
            </div>
            <div class="form-wizard-context">
                <i class="fa-solid fa-circle-info" aria-hidden="true"></i>
                <span><strong>La autorización no es inmediata</strong><small>Después de enviar, el superadministrador revisará los datos y evidencias antes de habilitar la motocicleta.</small></span>
            </div>
            <div class="form-wizard-footer">
                <span class="muted">Paso 4 de 4</span>
                <div class="form-wizard-actions"><button class="btn btn-secondary" type="button" data-step-prev><i class="fa-solid fa-arrow-left" aria-hidden="true"></i> Editar</button><button class="btn btn-primary" type="submit"><i class="fa-solid fa-paper-plane" aria-hidden="true"></i> Enviar a revisión</button></div>
            </div>
        </section>
    </form>
<?php if (!$modalContext): ?>
</div>
<?php endif; ?>
