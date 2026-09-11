<?php
$module = 'users';
$formSteps = [
    1 => ['label' => 'Identidad', 'description' => 'Tipo y permisos', 'icon' => 'fa-id-card'],
    2 => ['label' => 'Datos personales', 'description' => 'Nombre y contacto', 'icon' => 'fa-user'],
    3 => ['label' => 'Evidencias', 'description' => 'Documentos de respaldo', 'icon' => 'fa-file-shield'],
    4 => ['label' => 'Confirmación', 'description' => 'Revisar y crear', 'icon' => 'fa-user-plus'],
];
$currentStep = 1;
$modalContext = $modalContext ?? false;
$oldType = (string) ($_SESSION['_old']['user_type_id'] ?? '');
$oldRole = (string) ($_SESSION['_old']['role_name'] ?? 'PROPIETARIO');
$oldStatus = (string) ($_SESSION['_old']['status'] ?? 'PENDING_REVIEW');
?>
<?php if (!$modalContext): ?><div class="form-page-shell user-create-page">
    <div class="section-head page-intro">
        <div>
            <span class="kicker">Nueva cuenta · ESCOM</span>
            <h2>Crear usuario</h2>
            <p class="muted">Captura la identidad, los permisos y las evidencias para registrar una cuenta institucional.</p>
        </div>
        <a class="btn btn-secondary btn-sm" href="<?= e(url('/admin/users')) ?>"><i class="fa-solid fa-arrow-left" aria-hidden="true"></i> Volver a usuarios</a>
    </div><?php endif; ?>

    <form class="card form-card form-wizard-form" method="post" action="<?= e(url('/admin/users/store')) ?>" enctype="multipart/form-data" data-form-wizard data-user-create-form novalidate>
        <?= csrf_field() ?>
        <?php require BASE_PATH . '/views/partials/form-stepper.php'; ?>

        <section class="form-wizard-panel" id="form-step-panel-1" data-form-step="1" role="tabpanel" aria-labelledby="form-step-1">
            <div class="form-wizard-panel-heading">
                <h3 data-step-heading>1. Identidad y permisos</h3>
                <p>Define el perfil institucional y el acceso que tendrá la cuenta en el portal.</p>
            </div>
            <div class="form-grid">
                <div class="form-group">
                    <label for="user_type_id">Tipo de usuario <span class="required-mark">*</span></label>
                    <select class="form-control" id="user_type_id" name="user_type_id" data-managed-user-type required>
                        <option value="">Selecciona un tipo</option>
                        <?php foreach ($types as $type): ?>
                            <?php $typeLabel = ucfirst(strtolower(str_replace('_', ' ', (string) $type['name']))); ?>
                            <option value="<?= e($type['id']) ?>" data-type-name="<?= e($type['name']) ?>" <?= $oldType === (string) $type['id'] ? 'selected' : '' ?>><?= e($typeLabel) ?></option>
                        <?php endforeach; ?>
                    </select>
                    <div class="form-help">El tipo ayuda a aplicar las validaciones de identidad y correo.</div>
                </div>
                <div class="form-group">
                    <label for="institutional_id">Identificador institucional <span class="required-mark">*</span></label>
                    <input class="form-control" id="institutional_id" name="institutional_id" value="<?= old('institutional_id') ?>" required placeholder="Boleta, empleado o folio">
                    <div class="form-help">Debe ser único dentro de ESCOM.</div>
                </div>
                <div class="form-group">
                    <label for="role_name">Rol en el sistema <span class="required-mark">*</span></label>
                    <select class="form-control" id="role_name" name="role_name" required>
                        <option value="">Selecciona un rol</option>
                        <?php foreach ($roles as $role): ?>
                            <?php $roleName = (string) $role['name']; ?>
                            <option value="<?= e($roleName) ?>" <?= $oldRole === $roleName ? 'selected' : '' ?>><?= e(ucfirst(strtolower($roleName))) ?></option>
                        <?php endforeach; ?>
                    </select>
                    <div class="form-help">Los permisos se asignan a partir del rol seleccionado.</div>
                </div>
                <div class="form-group">
                    <label for="status">Estado inicial <span class="required-mark">*</span></label>
                    <select class="form-control" id="status" name="status" required>
                        <option value="PENDING_REVIEW" <?= $oldStatus === 'PENDING_REVIEW' ? 'selected' : '' ?>>Pendiente de revisión</option>
                        <option value="ACTIVE" <?= $oldStatus === 'ACTIVE' ? 'selected' : '' ?>>Activo</option>
                    </select>
                    <div class="form-help">Activa directamente solo las cuentas que ya fueron verificadas.</div>
                </div>
            </div>
            <div class="form-wizard-context">
                <i class="fa-solid fa-building-columns" aria-hidden="true"></i>
                <span><strong>Registro exclusivo para ESCOM</strong><small>La unidad académica se asigna automáticamente para mantener el control del plantel.</small></span>
            </div>
            <div class="form-wizard-footer">
                <span class="muted">Paso 1 de 4</span>
                <div class="form-wizard-actions"><button class="btn btn-primary" type="button" data-step-next>Continuar <i class="fa-solid fa-arrow-right" aria-hidden="true"></i></button></div>
            </div>
        </section>

        <section class="form-wizard-panel" id="form-step-panel-2" data-form-step="2" role="tabpanel" aria-labelledby="form-step-2" hidden>
            <div class="form-wizard-panel-heading">
                <h3 data-step-heading>2. Datos personales</h3>
                <p>Registra la información que permitirá identificar y contactar a la persona.</p>
            </div>
            <div class="form-grid">
                <div class="form-group">
                    <label for="first_name">Nombre(s) <span class="required-mark">*</span></label>
                    <input class="form-control" id="first_name" name="first_name" value="<?= old('first_name') ?>" required placeholder="Nombre(s)" autocomplete="given-name">
                </div>
                <div class="form-group">
                    <label for="last_name">Apellidos <span class="required-mark">*</span></label>
                    <input class="form-control" id="last_name" name="last_name" value="<?= old('last_name') ?>" required placeholder="Apellidos" autocomplete="family-name">
                </div>
                <div class="form-group">
                    <label for="email">Correo electrónico <span class="required-mark">*</span></label>
                    <input class="form-control" id="email" type="email" name="email" value="<?= old('email') ?>" required placeholder="nombre@ipn.mx" autocomplete="email">
                    <div class="form-help" data-managed-email-help>Para perfiles institucionales se requiere correo del IPN; externos, limpieza y policía pueden usar otro correo.</div>
                </div>
                <div class="form-group">
                    <label for="phone">Teléfono <span class="muted">(opcional)</span></label>
                    <input class="form-control" id="phone" name="phone" value="<?= old('phone') ?>" inputmode="tel" placeholder="10 dígitos" autocomplete="tel">
                </div>
            </div>
            <div class="form-wizard-footer">
                <span class="muted">Paso 2 de 4</span>
                <div class="form-wizard-actions"><button class="btn btn-secondary" type="button" data-step-prev><i class="fa-solid fa-arrow-left" aria-hidden="true"></i> Atrás</button><button class="btn btn-primary" type="button" data-step-next>Continuar <i class="fa-solid fa-arrow-right" aria-hidden="true"></i></button></div>
            </div>
        </section>

        <section class="form-wizard-panel" id="form-step-panel-3" data-form-step="3" role="tabpanel" aria-labelledby="form-step-3" hidden>
            <div class="form-wizard-panel-heading">
                <h3 data-step-heading>3. Evidencias y seguridad</h3>
                <p>Adjunta documentos legibles y define una contraseña temporal para la cuenta.</p>
            </div>
            <div class="form-grid">
                <div class="form-group">
                    <label for="identity_document">INE <span class="required-mark">*</span></label>
                    <input class="form-control" id="identity_document" name="identity_document" type="file" accept="image/jpeg,image/png,image/webp,application/pdf" required>
                    <div class="form-help">Obligatoria para validar la identidad · JPG, PNG, WEBP o PDF · máximo 5 MB.</div>
                </div>
                <div class="form-group" data-institutional-document-group>
                    <label for="institutional_document">Credencial escolar <span data-institutional-required class="muted">(obligatoria para estudiantes)</span></label>
                    <input class="form-control" id="institutional_document" name="institutional_document" type="file" accept="image/jpeg,image/png,image/webp,application/pdf">
                    <div class="form-help" data-institutional-help>Para estudiantes es obligatoria; para otros perfiles es opcional si cuentan con ella.</div>
                </div>
                <div class="form-group">
                    <label for="profile_photo">Fotografía de perfil <span class="muted">(opcional)</span></label>
                    <input class="form-control" id="profile_photo" name="profile_photo" type="file" accept="image/jpeg,image/png,image/webp">
                    <div class="form-help">Puede ayudar a seguridad a confirmar la identidad en el acceso.</div>
                </div>
                <div class="form-group">
                    <label for="password">Contraseña inicial <span class="required-mark">*</span></label>
                    <input class="form-control" id="password" type="password" name="password" minlength="8" required autocomplete="new-password" placeholder="Mínimo 8 caracteres">
                    <div class="form-help">Entrégala por un canal seguro y solicita al usuario cambiarla después.</div>
                </div>
            </div>
            <div class="form-wizard-context">
                <i class="fa-solid fa-shield-halved" aria-hidden="true"></i>
                <span><strong>Documentos protegidos</strong><small>Las evidencias se almacenan en una ruta privada y solo las consulta personal autorizado.</small></span>
            </div>
            <div class="form-wizard-footer">
                <span class="muted">Paso 3 de 4</span>
                <div class="form-wizard-actions"><button class="btn btn-secondary" type="button" data-step-prev><i class="fa-solid fa-arrow-left" aria-hidden="true"></i> Atrás</button><button class="btn btn-primary" type="button" data-step-next>Revisar datos <i class="fa-solid fa-arrow-right" aria-hidden="true"></i></button></div>
            </div>
        </section>

        <section class="form-wizard-panel" id="form-step-panel-4" data-form-step="4" role="tabpanel" aria-labelledby="form-step-4" hidden>
            <div class="form-wizard-panel-heading">
                <h3 data-step-heading>4. Confirmar creación</h3>
                <p>Revisa el resumen y crea la cuenta para que aparezca en el directorio administrativo.</p>
            </div>
            <div class="form-wizard-review">
                <div class="form-wizard-review-item"><small>Tipo</small><strong data-review-target="user_type_id">Sin seleccionar</strong></div>
                <div class="form-wizard-review-item"><small>Identificador</small><strong data-review-target="institutional_id">Sin capturar</strong></div>
                <div class="form-wizard-review-item"><small>Nombre</small><strong data-review-target="first_name">Sin capturar</strong></div>
                <div class="form-wizard-review-item"><small>Apellidos</small><strong data-review-target="last_name">Sin capturar</strong></div>
                <div class="form-wizard-review-item"><small>Correo</small><strong data-review-target="email">Sin capturar</strong></div>
                <div class="form-wizard-review-item"><small>Rol</small><strong data-review-target="role_name">Sin seleccionar</strong></div>
                <div class="form-wizard-review-item"><small>Estado inicial</small><strong data-review-target="status">Pendiente de revisión</strong></div>
            </div>
            <div class="form-wizard-context">
                <i class="fa-solid fa-clipboard-check" aria-hidden="true"></i>
                <span><strong>La creación queda auditada</strong><small>El sistema registrará qué administrador creó la cuenta, con qué rol y en qué estado inicial.</small></span>
            </div>
            <div class="form-wizard-footer">
                <span class="muted">Paso 4 de 4</span>
                <div class="form-wizard-actions"><button class="btn btn-secondary" type="button" data-step-prev><i class="fa-solid fa-arrow-left" aria-hidden="true"></i> Editar</button><button class="btn btn-primary" type="submit"><i class="fa-solid fa-user-plus" aria-hidden="true"></i> Crear usuario</button></div>
            </div>
        </section>
    </form>
<?php if (!$modalContext): ?></div><?php endif; ?>
