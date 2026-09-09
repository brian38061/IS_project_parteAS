document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('.dashboard-stat, .module-kpi').forEach((card, index) => {
        card.style.animationDelay = `${index * 70}ms`;
        card.classList.add('module-enter');
    });

    const form = document.querySelector('[data-dashboard-filters]');
    if (!form) return;

    const search = form.querySelector('[data-dashboard-search]');
    const dropdowns = [...form.querySelectorAll('[data-filter-dropdown]')];
    const periodOptions = [...form.querySelectorAll('[data-dashboard-period-option]')];
    const statusOptions = [...form.querySelectorAll('[data-dashboard-status-option]')];
    const rows = [...document.querySelectorAll('[data-dashboard-row]')];
    const baseEmpty = document.querySelector('.dashboard-base-empty');
    const filterEmpty = document.querySelector('.dashboard-filter-empty');

    const normalize = (value) => String(value || '')
        .toLocaleLowerCase('es-MX')
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '');

    const closeDropdowns = (except = null) => {
        dropdowns.forEach((dropdown) => {
            if (dropdown === except) return;
            const trigger = dropdown.querySelector('[data-filter-trigger]');
            const menu = dropdown.querySelector('[data-filter-menu]');
            if (!trigger || !menu) return;
            menu.hidden = true;
            trigger.setAttribute('aria-expanded', 'false');
        });
    };

    const updateLabels = () => {
        const period = periodOptions.find((option) => option.checked);
        const status = statusOptions.find((option) => option.checked);
        const dropdownsByOption = dropdowns.map((dropdown) => ({
            dropdown,
            option: dropdown.querySelector('input:checked'),
        }));
        dropdownsByOption.forEach(({ dropdown, option }) => {
            const value = dropdown.querySelector('[data-filter-value]');
            if (value && option) value.textContent = option.parentElement.querySelector('span:last-child')?.textContent.trim() || 'Todos';
        });
        return { period, status };
    };

    const updateActivity = () => {
        const query = normalize(search?.value.trim());
        const status = statusOptions.find((option) => option.checked)?.value || 'ALL';
        let visible = 0;

        rows.forEach((row) => {
            const matchesQuery = !query || normalize(row.textContent).includes(query);
            const matchesStatus = status === 'ALL' || row.dataset.dashboardStatus === status;
            const matches = matchesQuery && matchesStatus;
            row.hidden = !matches;
            if (matches) visible += 1;
        });

        if (baseEmpty) baseEmpty.hidden = rows.length > 0;
        if (filterEmpty) filterEmpty.hidden = rows.length === 0 || visible > 0;
    };

    dropdowns.forEach((dropdown) => {
        const trigger = dropdown.querySelector('[data-filter-trigger]');
        const menu = dropdown.querySelector('[data-filter-menu]');
        if (!trigger || !menu) return;
        trigger.addEventListener('click', (event) => {
            event.stopPropagation();
            const willOpen = menu.hidden;
            closeDropdowns(dropdown);
            menu.hidden = !willOpen;
            trigger.setAttribute('aria-expanded', String(willOpen));
        });
    });

    [...periodOptions, ...statusOptions].forEach((option) => option.addEventListener('change', updateLabels));
    form.addEventListener('submit', (event) => {
        event.preventDefault();
        closeDropdowns();
        const destination = new URL(form.action, window.location.href);
        const params = new URLSearchParams(new FormData(form));
        params.set('page', 'dashboard');
        destination.search = params.toString();
        window.location.href = destination.toString();
    });
    form.querySelector('[data-dashboard-clear]')?.addEventListener('click', () => {
        window.location.href = form.action;
    });
    document.addEventListener('click', () => closeDropdowns());
    document.addEventListener('keydown', (event) => {
        if (event.key === 'Escape') closeDropdowns();
        if (event.key === '/' && event.target !== search && !['INPUT', 'TEXTAREA', 'SELECT'].includes(event.target.tagName)) {
            event.preventDefault();
            search?.focus();
        }
    });

    updateLabels();
    updateActivity();
});
