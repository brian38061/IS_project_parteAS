document.addEventListener('DOMContentLoaded', () => {
    const page = document.querySelector('.incidents-page');
    if (!page) return;

    const input = page.querySelector('[data-incident-filter]');
    const rows = [...page.querySelectorAll('[data-table-row]')];
    const count = page.querySelector('[data-filter-count]');
    const empty = page.querySelector('.incidents-filter-empty');
    const baseEmpty = page.querySelector('.incidents-empty-state');
    const filterRoot = page.querySelector('[data-incidents-filters]');
    const dropdowns = [...page.querySelectorAll('[data-filter-dropdown]')];
    const typeOptions = [...page.querySelectorAll('[data-incident-type-option]')];
    const statusOptions = [...page.querySelectorAll('[data-incident-status-option]')];
    const applyButton = page.querySelector('[data-incidents-apply]');
    const clearButton = page.querySelector('[data-incidents-clear]');

    if (!input || !filterRoot) return;

    const statusLabels = {
        ALL: 'Todos',
        OPEN: 'Abiertas',
        IN_REVIEW: 'En revisión',
        RESOLVED: 'Resueltas',
        CANCELLED: 'Canceladas',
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
            if (menu) menu.hidden = true;
            trigger?.setAttribute('aria-expanded', 'false');
        });
    };

    const updateTypeLabel = () => {
        const dropdown = page.querySelector('[data-filter-key="type"]');
        const label = dropdown?.querySelector('[data-filter-value]');
        if (!label) return;

        const selected = typeOptions.filter((option) => option.checked && option.value !== '');
        label.textContent = selected.length === 0
            ? 'Todos'
            : selected.length === 1
                ? selected[0].parentElement.querySelector('span:last-child')?.textContent.trim() || '1 seleccionado'
                : selected.length + ' seleccionados';
    };

    const updateStatusLabel = () => {
        const dropdown = page.querySelector('[data-filter-key="status"]');
        const label = dropdown?.querySelector('[data-filter-value]');
        const selected = statusOptions.find((option) => option.checked);
        if (label && selected) label.textContent = statusLabels[selected.value] || 'Todos';
    };

    const resetTypeDraft = () => {
        typeOptions.forEach((option) => {
            option.checked = option.value === '';
        });
        updateTypeLabel();
    };

    const resetStatusDraft = () => {
        statusOptions.forEach((option) => {
            option.checked = option.value === 'ALL';
        });
        updateStatusLabel();
    };

    const updateView = (applied) => {
        let visible = 0;

        rows.forEach((row) => {
            const matchesQuery = !applied.query || normalize(row.textContent).includes(applied.query);
            const matchesType = applied.types.length === 0
                || applied.types.includes(normalize(row.dataset.incidentType || ''));
            const matchesStatus = applied.status === 'ALL'
                || row.dataset.incidentStatus === applied.status;
            const matches = matchesQuery && matchesType && matchesStatus;
            row.hidden = !matches;
            if (matches) visible += 1;
        });

        const hasActiveFilter = Boolean(applied.query || applied.types.length || applied.status !== 'ALL');
        const hasResults = visible > 0;
        filterRoot.classList.toggle('has-active-filter', hasActiveFilter);
        if (count) count.textContent = String(visible);
        if (baseEmpty) baseEmpty.hidden = rows.length > 0;
        if (empty) empty.hidden = rows.length === 0 || hasResults;
    };

    let applied = { query: '', types: [], status: 'ALL' };

    const applyFilters = () => {
        applied = {
            query: normalize(input.value.trim()),
            types: typeOptions
                .filter((option) => option.checked && option.value !== '')
                .map((option) => normalize(option.value)),
            status: statusOptions.find((option) => option.checked)?.value || 'ALL',
        };
        closeDropdowns();
        updateView(applied);
    };

    const clearFilters = () => {
        input.value = '';
        resetTypeDraft();
        resetStatusDraft();
        applied = { query: '', types: [], status: 'ALL' };
        closeDropdowns();
        updateView(applied);
        input.focus();
    };

    dropdowns.forEach((dropdown) => {
        const trigger = dropdown.querySelector('[data-filter-trigger]');
        const menu = dropdown.querySelector('[data-filter-menu]');
        trigger?.addEventListener('click', (event) => {
            event.stopPropagation();
            const willOpen = menu?.hidden;
            closeDropdowns(dropdown);
            if (menu) menu.hidden = !willOpen;
            trigger.setAttribute('aria-expanded', String(Boolean(willOpen)));
        });
    });

    typeOptions.forEach((option) => {
        option.addEventListener('change', () => {
            if (option.value === '' && option.checked) {
                typeOptions.forEach((item) => {
                    if (item !== option) item.checked = false;
                });
            } else if (option.value !== '' && option.checked) {
                const allOption = typeOptions.find((item) => item.value === '');
                if (allOption) allOption.checked = false;
            }

            if (!typeOptions.some((item) => item.checked)) {
                const allOption = typeOptions.find((item) => item.value === '');
                if (allOption) allOption.checked = true;
            }
            updateTypeLabel();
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
        const isTyping = target instanceof HTMLElement
            && (target.matches('input, textarea, select, [contenteditable="true"]') || target.isContentEditable);
        if (event.key === 'Escape') closeDropdowns();
        if (event.key === '/' && !isTyping) {
            event.preventDefault();
            input.focus();
        }
    });

    updateTypeLabel();
    updateStatusLabel();
    updateView(applied);
});
