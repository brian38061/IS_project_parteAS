<?php
$oldType = (string) ($_SESSION['_old']['user_type_id'] ?? '');
$oldRole = (string) ($_SESSION['_old']['role_name'] ?? 'PROPIETARIO');
$oldStatus = (string) ($_SESSION['_old']['status'] ?? 'PENDING_REVIEW');
?>
<form class="user-create-form" method="post" action="<?= e(url('/admin/users/store')) ?>" enctype="multipart/form-data" data-user-create-form novalidate>
    <?= csrf_field() ?>

    <section class="user-form-section user-form-section--information">
        <div class="user-form-section-heading"><i class="fa-solid fa-user-gear" aria-hidden="true"></i><h3>Información del usuario</h3></div>
        <div class="user-form-grid">
            <div class="form-group">
                <label for="modal_first_name">Nombre(s) <span class="required-mark">*</span></label>
                <input class="form-control" id="modal_first_name" name="first_name" value="<?= old('first_name') ?>" required placeholder="Nombre(s)" autocomplete="given-name">
            </div>
            <div class="form-group">
                <label for="modal_last_name">Apellidos <span class="required-mark">*</span></label>
                <input class="form-control" id="modal_last_name" name="last_name" value="<?= old('last_name') ?>" required placeholder="Apellidos" autocomplete="family-name">
            </div>
            <div class="form-group">
                <label for="modal_email">Correo electrónico <span class="required-mark">*</span></label>
                <input class="form-control" id="modal_email" type="email" name="email" value="<?= old('email') ?>" required placeholder="nombre@ipn.mx" autocomplete="email">
            </div>
            <div class="form-group">
                <label for="modal_phone">Teléfono <span class="muted">(opcional)</span></label>
                <input class="form-control" id="modal_phone" name="phone" value="<?= old('phone') ?>" inputmode="tel" placeholder="10 dígitos" autocomplete="tel">
            </div>
            <div class="form-group">
                <label for="modal_password">Contraseña <span class="required-mark">*</span></label>
                <div class="user-password-field"><input class="form-control" id="modal_password" type="password" name="password" minlength="8" required placeholder="Mínimo 8 caracteres" autocomplete="new-password"><button type="button" class="user-password-toggle" data-password-toggle="modal_password" aria-label="Mostrar contraseña"><i class="fa-solid fa-eye" aria-hidden="true"></i></button></div>
            </div>
            <div class="form-group">
                <label for="modal_password_confirmation">Confirmar contraseña <span class="required-mark">*</span></label>
                <div class="user-password-field"><input class="form-control" id="modal_password_confirmation" type="password" name="password_confirmation" minlength="8" required placeholder="Repite la contraseña" autocomplete="new-password"><button type="button" class="user-password-toggle" data-password-toggle="modal_password_confirmation" aria-label="Mostrar confirmación de contraseña"><i class="fa-solid fa-eye" aria-hidden="true"></i></button></div>
            </div>
            <div class="form-group">
                <label for="modal_role_name">Rol <span class="required-mark">*</span></label>
                <select class="form-control" id="modal_role_name" name="role_name" required>
                    <option value="">Seleccionar rol</option>
                    <?php foreach ($roles as $role): ?>
                        <?php $roleName = (string) $role['name']; ?>
                        <option value="<?= e($roleName) ?>" <?= $oldRole === $roleName ? 'selected' : '' ?>><?= e(ucfirst(strtolower($roleName))) ?></option>
                    <?php endforeach; ?>
                </select>
            </div>
            <div class="form-group">
                <label for="modal_status">Estado <span class="required-mark">*</span></label>
                <select class="form-control" id="modal_status" name="status" required>
                    <option value="PENDING_REVIEW" <?= $oldStatus === 'PENDING_REVIEW' ? 'selected' : '' ?>>Pendiente de revisión</option>
                    <option value="ACTIVE" <?= $oldStatus === 'ACTIVE' ? 'selected' : '' ?>>Activo</option>
                </select>
            </div>
        </div>
    </section>

    <section class="user-form-section">
        <div class="user-form-section-heading"><i class="fa-solid fa-id-card" aria-hidden="true"></i><h3>Identidad y evidencias</h3></div>
        <div class="user-form-grid">
            <div class="form-group">
                <label for="modal_user_type_id">Tipo de usuario <span class="required-mark">*</span></label>
                <select class="form-control" id="modal_user_type_id" name="user_type_id" data-managed-user-type required>
                    <option value="">Seleccionar tipo</option>
                    <?php foreach ($types as $type): ?>
                        <?php $typeLabel = ucfirst(strtolower(str_replace('_', ' ', (string) $type['name']))); ?>
                        <option value="<?= e($type['id']) ?>" data-type-name="<?= e($type['name']) ?>" <?= $oldType === (string) $type['id'] ? 'selected' : '' ?>><?= e($typeLabel) ?></option>
                    <?php endforeach; ?>
                </select>
            </div>
            <div class="form-group">
                <label for="modal_institutional_id">Identificador institucional <span class="required-mark">*</span></label>
                <input class="form-control" id="modal_institutional_id" name="institutional_id" value="<?= old('institutional_id') ?>" required placeholder="Boleta, empleado o folio">
            </div>
            <div class="form-group">
                <label for="modal_identity_document">INE <span class="required-mark">*</span></label>
                <input class="form-control" id="modal_identity_document" name="identity_document" type="file" accept="image/jpeg,image/png,image/webp,application/pdf" required>
                <div class="form-help">JPG, PNG, WEBP o PDF · máximo 5 MB.</div>
            </div>
            <div class="form-group" data-institutional-document-group>
                <label for="modal_institutional_document">Credencial escolar <span data-institutional-required class="muted">(obligatoria para estudiantes)</span></label>
                <input class="form-control" id="modal_institutional_document" name="institutional_document" type="file" accept="image/jpeg,image/png,image/webp,application/pdf">
                <div class="form-help" data-institutional-help>Para estudiantes es obligatoria; para otros perfiles es opcional.</div>
            </div>
            <div class="form-group">
                <label for="modal_profile_photo">Fotografía de perfil <span class="muted">(opcional)</span></label>
                <input class="form-control" id="modal_profile_photo" name="profile_photo" type="file" accept="image/jpeg,image/png,image/webp">
            </div>
        </div>
    </section>

    <div class="user-create-form-note"><i class="fa-solid fa-circle-info" aria-hidden="true"></i><span>La contraseña debe tener al menos <strong>8 caracteres</strong>. La cuenta y sus evidencias quedarán asociadas únicamente a <strong>ESCOM</strong> y la creación se registrará en la auditoría.</span></div>

    <footer class="users-create-modal-footer">
        <button class="btn btn-secondary" type="button" data-users-modal-close>Cancelar</button>
        <button class="btn btn-primary" type="submit"><i class="fa-solid fa-floppy-disk" aria-hidden="true"></i> Guardar</button>
    </footer>
</form>
