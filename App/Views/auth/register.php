<?php
$formSteps = [
    1 => ['label' => 'Identidad', 'description' => 'Tipo e identificador', 'icon' => 'fa-id-card'],
    2 => ['label' => 'Datos personales', 'description' => 'Nombre y contacto', 'icon' => 'fa-user'],
    3 => ['label' => 'Evidencias', 'description' => 'INE y credenciales', 'icon' => 'fa-file-shield'],
    4 => ['label' => 'Seguridad', 'description' => 'Contraseña y envío', 'icon' => 'fa-lock'],
];
$currentStep = 1;
$oldType = (string) ($_SESSION['_old']['user_type_id'] ?? '');
?>
<div class="login-page register-page">
    <div class="login-box register-box">
        <img class="lp-logo-right" src="<?= e(asset('img/logo')) ?>" alt="Logo Control IPN" onerror="this.hidden=true">
        <div class="kicker">Registro de usuario · ESCOM</div>
        <h1>Crear cuenta</h1>
        <p class="lp-tagline">Solicita tu acceso para presentar tu QR y registrar tus motocicletas.</p>

        <form method="post" action="<?= e(url('/register')) ?>" enctype="multipart/form-data" data-form-wizard novalidate>
            <?= csrf_field() ?>
            <?php require BASE_PATH . '/views/partials/form-stepper.php'; ?>

            <section class="form-wizard-panel" id="form-step-panel-1" data-form-step="1" role="tabpanel" aria-labelledby="form-step-1">
                <div class="form-wizard-panel-heading">
                    <h3 data-step-heading>1. Identidad institucional</h3>
                    <p>Selecciona tu perfil y captura el identificador con el que perteneces a ESCOM.</p>
                </div>
                <div class="form-grid">
                    <div class="form-group">
                        <label for="user_type_id">Tipo de usuario</label>
                        <select class="form-control" id="user_type_id" name="user_type_id" data-registration-type required>
                            <option value="">Selecciona</option>
                            <?php foreach ($types as $type): ?>
                                <option value="<?= e($type['id']) ?>" data-type-name="<?= e($type['name']) ?>" <?= $oldType == $type['id'] ? 'selected' : '' ?>><?= e(ucfirst(strtolower(str_replace('_', ' ', $type['name'])))) ?></option>
                            <?php endforeach; ?>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="institutional_id">Identificador institucional</label>
                        <input class="form-control" id="institutional_id" name="institutional_id" value="<?= old('institutional_id') ?>" required>
                        <div class="form-help">Boleta, número de empleado o folio de visitante autorizado.</div>
                    </div>
                </div>
                <div class="form-wizard-context">
                    <i class="fa-solid fa-building-columns" aria-hidden="true"></i>
                    <span><strong>Registro exclusivo para ESCOM</strong><small>Las cuentas nuevas quedan pendientes hasta la revisión del superadministrador.</small></span>
                </div>
                <div class="form-wizard-footer">
                    <span class="muted">La cuenta quedará pendiente de revisión administrativa.</span>
                    <div class="form-wizard-actions"><button class="btn btn-primary" type="button" data-step-next>Continuar <i class="fa-solid fa-arrow-right" aria-hidden="true"></i></button></div>
                </div>
            </section>

            <section class="form-wizard-panel" id="form-step-panel-2" data-form-step="2" role="tabpanel" aria-labelledby="form-step-2" hidden>
                <div class="form-wizard-panel-heading">
                    <h3 data-step-heading>2. Datos personales</h3>
                    <p>Usaremos estos datos para identificarte en el acceso y mantener comunicación.</p>
                </div>
                <div class="form-grid">
                    <div class="form-group">
                        <label for="first_name">Nombre(s)</label>
                        <input class="form-control" id="first_name" name="first_name" value="<?= old('first_name') ?>" required>
                    </div>
                    <div class="form-group">
                        <label for="last_name">Apellidos</label>
                        <input class="form-control" id="last_name" name="last_name" value="<?= old('last_name') ?>" required>
                    </div>
                    <div class="form-group">
                        <label for="email">Correo electrónico</label>
                        <input class="form-control" id="email" type="email" name="email" value="<?= old('email') ?>" required>
                        <div class="form-help" data-email-help>Para estudiantes y personal institucional se requiere correo del IPN.</div>
                    </div>
                    <div class="form-group">
                        <label for="phone">Teléfono <span class="muted">(opcional)</span></label>
                        <input class="form-control" id="phone" name="phone" value="<?= old('phone') ?>" inputmode="tel">
                    </div>
                </div>
                <div class="form-wizard-footer">
                    <span class="muted">Paso 2 de 4</span>
                    <div class="form-wizard-actions"><button class="btn btn-secondary" type="button" data-step-prev><i class="fa-solid fa-arrow-left" aria-hidden="true"></i> Atrás</button><button class="btn btn-primary" type="button" data-step-next>Continuar <i class="fa-solid fa-arrow-right" aria-hidden="true"></i></button></div>
                </div>
            </section>

            <section class="form-wizard-panel" id="form-step-panel-3" data-form-step="3" role="tabpanel" aria-labelledby="form-step-3" hidden>
                <div class="form-wizard-panel-heading">
                    <h3 data-step-heading>3. Evidencias de identidad</h3>
                    <p>Adjunta documentos legibles para que el superadministrador pueda validar tu solicitud.</p>
                </div>
                <div class="form-grid">
                    <div class="form-group">
                        <label for="identity_document">INE <span class="required-mark">*</span></label>
                        <input class="form-control" id="identity_document" name="identity_document" type="file" accept="image/jpeg,image/png,image/webp,application/pdf" required>
                        <div class="form-help">JPG, PNG, WEBP o PDF · máximo 5 MB.</div>
                    </div>
                    <div class="form-group" data-institutional-document-group>
                        <label for="institutional_document">Credencial escolar <span data-institutional-required class="required-mark">*</span></label>
                        <input class="form-control" id="institutional_document" name="institutional_document" type="file" accept="image/jpeg,image/png,image/webp,application/pdf">
                        <div class="form-help" data-institutional-help>Obligatoria para estudiantes; opcional para otros perfiles.</div>
                    </div>
                    <div class="form-group">
                        <label for="profile_photo">Fotografía del usuario <span class="muted">(opcional)</span></label>
                        <input class="form-control" id="profile_photo" name="profile_photo" type="file" accept="image/jpeg,image/png,image/webp">
                        <div class="form-help">Ayuda a seguridad a confirmar la identidad en el acceso.</div>
                    </div>
                </div>
                <div class="form-wizard-context">
                    <i class="fa-solid fa-lock" aria-hidden="true"></i>
                    <span><strong>Documentos protegidos</strong><small>Solo personal autorizado podrá consultarlos; no se mostrarán en el QR.</small></span>
                </div>
                <div class="form-wizard-footer">
                    <span class="muted">Paso 3 de 4</span>
                    <div class="form-wizard-actions"><button class="btn btn-secondary" type="button" data-step-prev><i class="fa-solid fa-arrow-left" aria-hidden="true"></i> Atrás</button><button class="btn btn-primary" type="button" data-step-next>Continuar <i class="fa-solid fa-arrow-right" aria-hidden="true"></i></button></div>
                </div>
            </section>

            <section class="form-wizard-panel" id="form-step-panel-4" data-form-step="4" role="tabpanel" aria-labelledby="form-step-4" hidden>
                <div class="form-wizard-panel-heading">
                    <h3 data-step-heading>4. Seguridad y envío</h3>
                    <p>Define una contraseña segura y confirma el uso responsable de tu información.</p>
                </div>
                <div class="form-group">
                    <label for="password">Contraseña</label>
                    <input class="form-control" id="password" type="password" name="password" minlength="8" required autocomplete="new-password">
                    <div class="form-help">Mínimo 8 caracteres.</div>
                </div>
                <label class="form-check form-privacy-check">
                    <input type="checkbox" name="privacy_accepted" value="1" <?= (($_SESSION['_old']['privacy_accepted'] ?? '') === '1') ? 'checked' : '' ?> required>
                    <span>Acepto el aviso de privacidad y el uso de mis datos para validar el acceso a ESCOM.</span>
                </label>
                <div class="form-wizard-context">
                    <i class="fa-solid fa-clipboard-check" aria-hidden="true"></i>
                    <span><strong>Tu solicitud está lista para revisión</strong><small>El superadministrador validará tus datos antes de habilitar tu cuenta y QR.</small></span>
                </div>
                <div class="form-wizard-footer">
                    <span class="muted">Paso 4 de 4</span>
                    <div class="form-wizard-actions"><button class="btn btn-secondary" type="button" data-step-prev><i class="fa-solid fa-arrow-left" aria-hidden="true"></i> Atrás</button><button class="btn btn-primary" type="submit"><i class="fa-solid fa-paper-plane" aria-hidden="true"></i> Enviar registro</button></div>
                </div>
            </section>
        </form>
        <p class="muted register-back-link"><a href="<?= e(url('/login')) ?>"><i class="fa-solid fa-arrow-left" aria-hidden="true"></i> Volver al inicio de sesión</a></p>
    </div>
</div>
