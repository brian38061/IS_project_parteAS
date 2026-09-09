document.addEventListener('DOMContentLoaded', () => {
    const page = document.querySelector('.accesses-page');
    if (!page) return;

    const input = page.querySelector('[data-access-filter]');
    const rows = [...page.querySelectorAll('[data-access-row]')];
    const empty = page.querySelector('.access-filter-empty');
    const filterRoot = page.querySelector('[data-access-filters]');
    const dropdowns = [...page.querySelectorAll('[data-filter-dropdown]')];
    const pointOptions = [...page.querySelectorAll('[data-point-option]')];
    const statusOptions = [...page.querySelectorAll('[data-access-status-option]')];
    const applyButton = page.querySelector('[data-access-apply]');
    const clearButton = page.querySelector('[data-access-clear]');

    if (!input || !filterRoot) return;

    const statusLabels = {
        ALL: 'Todos',
        OPEN: filterRoot.dataset.currentView === 'inside' ? 'Dentro' : 'Abiertos',
        CLOSED: 'Cerrados',
        INCIDENT: 'Incidencias',
    };

    const normalize = (value) => String(value || '')
        .toLocaleLowerCase('es-MX')
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '');

    const closeDropdowns = (except = null) => {
        dropdowns.forEach((dropdown) => {
            if (dropdown === except) return;
            const trigger = dropdown.querySelector('[data-filter-trigger]');
            const menu = dropdown.querySelector('[data-filter-menu]');
            menu.hidden = true;
            trigger.setAttribute('aria-expanded', 'false');
        });
    };

    const updatePointLabel = () => {
        const dropdown = page.querySelector('[data-filter-key="point"]');
        if (!dropdown) return;

        const label = dropdown.querySelector('[data-filter-value]');
        const selected = pointOptions.filter((option) => option.checked && option.value !== '');
        label.textContent = selected.length === 0
            ? 'Todos'
            : selected.length === 1
                ? selected[0].parentElement.querySelector('span:last-child')?.textContent.trim() || '1 seleccionado'
                : selected.length + ' seleccionados';
    };

    const updateStatusLabel = () => {
        const dropdown = page.querySelector('[data-filter-key="status"]');
        const selected = statusOptions.find((option) => option.checked);
        if (dropdown && selected) {
            dropdown.querySelector('[data-filter-value]').textContent = statusLabels[selected.value] || 'Todos';
        }
    };

    const resetPointDraft = () => {
        pointOptions.forEach((option) => {
            option.checked = option.value === '';
        });
        updatePointLabel();
    };

    const resetStatusDraft = () => {
        statusOptions.forEach((option) => {
            option.checked = option.value === 'ALL';
        });
        updateStatusLabel();
    };

    const updateResults = (applied) => {
        let visible = 0;

        rows.forEach((row) => {
            const matchesQuery = !applied.query || normalize(row.textContent).includes(applied.query);
            const rowPoints = normalize(row.dataset.accessPoint || '');
            const matchesPoint = applied.points.length === 0
                || applied.points.some((point) => rowPoints.includes(point));
            const matchesStatus = applied.status === 'ALL'
                || row.dataset.accessStatus === applied.status;
            const matches = matchesQuery && matchesPoint && matchesStatus;
            row.hidden = !matches;
            if (matches) visible += 1;
        });

        if (empty) empty.hidden = rows.length === 0 || visible > 0;
        filterRoot.classList.toggle(
            'has-active-filter',
            Boolean(applied.query || applied.points.length || applied.status !== 'ALL'),
        );
    };

    let applied = { query: '', points: [], status: 'ALL' };

    const applyFilters = () => {
        applied = {
            query: normalize(input.value.trim()),
            points: pointOptions
                .filter((option) => option.checked && option.value !== '')
                .map((option) => normalize(option.value)),
            status: statusOptions.find((option) => option.checked)?.value || 'ALL',
        };
        closeDropdowns();
        updateResults(applied);
    };

    const clearFilters = () => {
        input.value = '';
        resetPointDraft();
        resetStatusDraft();
        applied = { query: '', points: [], status: 'ALL' };
        closeDropdowns();
        updateResults(applied);
        input.focus();
    };

    dropdowns.forEach((dropdown) => {
        const trigger = dropdown.querySelector('[data-filter-trigger]');
        const menu = dropdown.querySelector('[data-filter-menu]');
        trigger.addEventListener('click', (event) => {
            event.stopPropagation();
            const willOpen = menu.hidden;
            closeDropdowns(dropdown);
            menu.hidden = !willOpen;
            trigger.setAttribute('aria-expanded', String(willOpen));
        });
    });

    pointOptions.forEach((option) => {
        option.addEventListener('change', () => {
            if (option.value === '' && option.checked) {
                pointOptions.forEach((item) => {
                    if (item !== option) item.checked = false;
                });
            } else if (option.value !== '' && option.checked) {
                const allOption = pointOptions.find((item) => item.value === '');
                if (allOption) allOption.checked = false;
            }

            if (!pointOptions.some((item) => item.checked)) {
                const allOption = pointOptions.find((item) => item.value === '');
                if (allOption) allOption.checked = true;
            }
            updatePointLabel();
        });
    });

    statusOptions.forEach((option) => option.addEventListener('change', updateStatusLabel));
    applyButton?.addEventListener('click', applyFilters);
    clearButton?.addEventListener('click', clearFilters);
    input.addEventListener('keydown', (event) => {
        if (event.key === 'Enter') {
            event.preventDefault();
            applyFilters();
        }
    });

    document.addEventListener('click', () => closeDropdowns());
    document.addEventListener('keydown', (event) => {
        const target = event.target;
        if (event.key === 'Escape') closeDropdowns();
        if (event.key === '/' && target !== input && !['INPUT', 'TEXTAREA', 'SELECT'].includes(target.tagName)) {
            event.preventDefault();
            input.focus();
        }
    });

    updatePointLabel();
    updateStatusLabel();
    updateResults(applied);
});
