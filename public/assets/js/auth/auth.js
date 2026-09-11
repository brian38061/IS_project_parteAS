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
});
