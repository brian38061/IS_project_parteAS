document.addEventListener('DOMContentLoaded', () => {
    const password = document.querySelector('#password');
    const passwordToggle = document.querySelector('#password-toggle');

    const togglePassword = () => {
        if (!password || !passwordToggle) return;
        const visible = password.type === 'password';
        password.type = visible ? 'text' : 'password';
        passwordToggle.classList.toggle('fa-eye', visible);
        passwordToggle.classList.toggle('fa-eye-slash', !visible);
        passwordToggle.setAttribute('aria-label', visible ? 'Ocultar contraseña' : 'Mostrar contraseña');
    };

    passwordToggle?.addEventListener('click', togglePassword);
    passwordToggle?.addEventListener('keydown', (event) => {
        if (event.key === 'Enter' || event.key === ' ') {
            event.preventDefault();
            togglePassword();
        }
    });

    const themeButtons = document.querySelectorAll('[data-login-theme-toggle]');
    const applyTheme = (theme) => {
        const dark = theme === 'dark';
        document.body.classList.toggle('dark-mode', dark);
        document.documentElement.setAttribute('data-theme', dark ? 'dark' : 'light');
        themeButtons.forEach((button) => {
            const icon = button.querySelector('i');
            if (icon) icon.className = dark ? 'fa-regular fa-sun' : 'fa-regular fa-moon';
            const label = dark ? 'Cambiar a modo claro' : 'Cambiar a modo oscuro';
            button.setAttribute('aria-label', label);
            button.setAttribute('title', label);
        });
        try { window.localStorage.setItem('ipn-login-theme', dark ? 'dark' : 'light'); } catch (error) {}
    };

    let savedTheme = null;
    try { savedTheme = window.localStorage.getItem('ipn-login-theme'); } catch (error) {}
    applyTheme(savedTheme === 'dark' ? 'dark' : 'light');
    themeButtons.forEach((button) => {
        button.addEventListener('click', () => {
            applyTheme(document.body.classList.contains('dark-mode') ? 'light' : 'dark');
        });
    });

    const registrationType = document.querySelector('[data-registration-type]');
    const institutionalDocument = document.querySelector('#institutional_document');
    const institutionalRequired = document.querySelector('[data-institutional-required]');
    const institutionalHelp = document.querySelector('[data-institutional-help]');
    const emailHelp = document.querySelector('[data-email-help]');
    const refreshRegistrationRequirements = () => {
        const selected = registrationType?.selectedOptions[0]?.dataset.typeName || '';
        const isStudent = selected === 'ESTUDIANTE';
        const personalEmail = ['EXTERNO', 'PERSONAL_LIMPIEZA'].includes(selected);
        if (institutionalDocument) institutionalDocument.required = isStudent;
        if (institutionalRequired) institutionalRequired.hidden = !isStudent;
        if (institutionalHelp) institutionalHelp.textContent = isStudent
            ? 'Obligatoria para estudiantes; JPG, PNG, WEBP o PDF · máximo 5 MB.'
            : 'Opcional si cuentas con credencial laboral o institucional.';
        if (emailHelp) emailHelp.textContent = personalEmail
            ? 'Puedes utilizar un correo personal para este tipo de registro.'
            : 'Para este tipo de usuario se requiere correo institucional del IPN.';
    };
    registrationType?.addEventListener('change', refreshRegistrationRequirements);
    refreshRegistrationRequirements();
});
