<section id="login-page" class="login-page">
    <div class="lp-left">
        <div class="lp-rings" aria-hidden="true"><span></span><span></span><span></span><span></span><span></span></div>
        <div class="lp-blob" aria-hidden="true"></div>

        <div class="lp-topleft">
            <span class="lp-brand-mark"><img src="<?= e(asset('img/logo')) ?>" alt="Logo Control IPN" onerror="this.hidden=true;this.nextElementSibling.hidden=false"><i class="fa-solid fa-motorcycle" aria-hidden="true" hidden></i></span>
            <span class="lp-brand-name">Control IPN</span>
        </div>
        <div class="lp-lang">
            <button class="lp-theme-toggle" type="button" data-login-theme-toggle aria-label="Cambiar a modo oscuro" title="Cambiar a modo oscuro">
                <i class="fa-regular fa-moon" aria-hidden="true"></i>
            </button>
        </div>

        <div class="lp-hero">
            <div class="lp-sup">Movilidad segura · ESCOM</div>
            <div class="lp-unity-mark"><img src="<?= e(asset('img/logo')) ?>" alt="Logo Control IPN" onerror="this.hidden=true;this.nextElementSibling.hidden=false"><i class="fa-solid fa-shield-halved" aria-hidden="true" hidden></i></div>
            <h1>Control inteligente<br><strong>para tu motocicleta</strong></h1>
            <p>Gestiona accesos, códigos QR y movimientos<br>desde una experiencia simple y segura.</p>
            <div class="lp-features">
                <span class="lp-feature"><i class="fa-solid fa-qrcode" aria-hidden="true"></i> QR seguro</span>
                <span class="lp-feature"><i class="fa-solid fa-right-left" aria-hidden="true"></i> Accesos</span>
                <span class="lp-feature"><i class="fa-solid fa-clock-rotate-left" aria-hidden="true"></i> Historial</span>
                <span class="lp-feature"><i class="fa-solid fa-triangle-exclamation" aria-hidden="true"></i> Incidencias</span>
            </div>
        </div>
    </div>

    <div class="lp-right">
        <div class="lp-right-theme">
            <button class="lp-theme-toggle" type="button" data-login-theme-toggle aria-label="Cambiar a modo oscuro" title="Cambiar a modo oscuro">
                <i class="fa-regular fa-moon" aria-hidden="true"></i>
            </button>
        </div>

        <div class="login-box">
            <img class="lp-logo-right" src="<?= e(asset('img/logo')) ?>" alt="Logo Control IPN" onerror="this.hidden=true">
            <div class="kicker">IPN · ESCOM</div>
            <h1>Iniciar sesión</h1>
            <p class="lp-tagline">Ingresa para consultar tu QR o gestionar el control de accesos.</p>

            <form method="post" action="<?= e(url('/login')) ?>" autocomplete="on">
                <?= csrf_field() ?>
                <div class="lp-fg">
                    <label for="email">Correo institucional</label>
                    <div class="lp-iw">
                        <input id="email" name="email" type="email" required autocomplete="username" placeholder="nombre@ipn.mx">
                        <i class="lp-fi fa-regular fa-envelope" aria-hidden="true"></i>
                    </div>
                </div>

                <div class="lp-fg">
                    <label for="password">Contraseña</label>
                    <div class="lp-iw">
                        <input id="password" name="password" type="password" required autocomplete="current-password" placeholder="Ingresa tu contraseña">
                        <i class="lp-fi lp-tpw fa-solid fa-eye-slash" id="password-toggle" role="button" aria-label="Mostrar contraseña" tabindex="0"></i>
                    </div>
                </div>

                <button class="lp-login-btn" type="submit">
                    <i class="fa-solid fa-right-to-bracket" aria-hidden="true"></i>
                    <span>Iniciar sesión</span>
                </button>
            </form>

            <p class="login-register">¿Aún no tienes cuenta? <a href="<?= e(url('/register')) ?>">Regístrate aquí</a></p>
        </div>

        <div class="lp-footer">© <?= date('Y') ?> Control Motocicletas IPN · Acceso institucional</div>
    </div>
</section>
