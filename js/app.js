document.addEventListener('DOMContentLoaded', () => {
    const body = document.body;
    const collapseButton = document.querySelector('[data-sidebar-collapse]');
    const sidebarStorageKey = 'ipn-sidebar-collapsed';

    const setCollapsed = (collapsed, persist = true) => {
        body.classList.toggle('sidebar-collapsed', collapsed);

        if (collapseButton) {
            const label = collapsed ? 'Expandir menú lateral' : 'Comprimir menú lateral';
            collapseButton.setAttribute('aria-expanded', collapsed ? 'false' : 'true');
            collapseButton.setAttribute('aria-label', label);
            collapseButton.setAttribute('title', label);
        }

        if (persist) {
            try {
                window.localStorage.setItem(sidebarStorageKey, collapsed ? '1' : '0');
            } catch (error) {
                // El menú sigue funcionando si el navegador bloquea localStorage.
            }
        }
    };

    try {
        setCollapsed(window.localStorage.getItem(sidebarStorageKey) === '1', false);
    } catch (error) {
        setCollapsed(false, false);
    }

    collapseButton?.addEventListener('click', () => {
        setCollapsed(!body.classList.contains('sidebar-collapsed'));
    });

    const openSidebar = () => body.classList.add('sidebar-open');
    const closeSidebar = () => body.classList.remove('sidebar-open');

    document.querySelector('[data-sidebar-open]')?.addEventListener('click', openSidebar);
    document.querySelector('[data-sidebar-close]')?.addEventListener('click', closeSidebar);
    document.querySelectorAll('.nav-link').forEach((link) => link.addEventListener('click', closeSidebar));

    document.querySelectorAll('[data-nav-group-toggle]').forEach((toggle) => {
        const target = document.getElementById(toggle.dataset.navGroupToggle);
        if (!target) return;

        toggle.addEventListener('click', () => {
            const isOpen = target.classList.toggle('is-open');
            toggle.classList.toggle('is-open', isOpen);
            toggle.setAttribute('aria-expanded', isOpen ? 'true' : 'false');
        });
    });

    document.querySelectorAll('[data-confirm]').forEach((form) => {
        form.addEventListener('submit', (event) => {
            if (!window.confirm(form.dataset.confirm)) {
                event.preventDefault();
            }
        });
    });

    document.querySelectorAll('form').forEach((form) => {
        form.addEventListener('submit', () => {
            if (form.matches('[data-form-wizard]')) return;
            const button = form.querySelector('button[type="submit"]');
            if (button && !form.dataset.allowMultiple) {
                button.disabled = true;
                button.classList.add('is-loading');
            }
        });
    });

    document.querySelectorAll('[data-table-filter]').forEach((input) => {
        const rows = [...document.querySelectorAll('[data-table-row]')];
        input.addEventListener('input', () => {
            const query = input.value.toLowerCase().trim();
            rows.forEach((row) => {
                row.hidden = query !== '' && !row.textContent.toLowerCase().includes(query);
            });
        });
    });
});
