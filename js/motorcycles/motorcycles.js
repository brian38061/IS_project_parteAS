document.addEventListener('DOMContentLoaded', () => {
    const modal = document.querySelector('[data-motorcycles-modal]');
    const openModalButton = document.querySelector('[data-motorcycle-create-open]');
    const closeModalButtons = [...document.querySelectorAll('[data-motorcycles-modal-close]')];
    let lastFocusedElement = null;

    const setModalOpen = (open) => {
        if (!modal) return;
        modal.hidden = !open;
        document.body.classList.toggle('motorcycle-create-modal-open', open);
        if (open) {
            lastFocusedElement = document.activeElement;
            modal.querySelector('input, select, button')?.focus({ preventScroll: true });
        } else {
            lastFocusedElement?.focus?.({ preventScroll: true });
        }
    };

    if (modal) {
        openModalButton?.addEventListener('click', () => setModalOpen(true));
        closeModalButtons.forEach((button) => button.addEventListener('click', () => setModalOpen(false)));
        modal.addEventListener('click', (event) => {
            if (event.target === modal) setModalOpen(false);
        });
        document.addEventListener('keydown', (event) => {
            if (event.key === 'Escape' && !modal.hidden) setModalOpen(false);
        });
    }

    const plate = document.querySelector('[name="plate"]');
    plate?.addEventListener('input', () => {
        plate.value = plate.value.toUpperCase();
    });

    document.querySelectorAll('[data-motorcycle-status-select]').forEach((select) => {
        select.addEventListener('change', () => {
            if (!select.value) return;
            const label = select.options[select.selectedIndex]?.textContent || 'actualizar el estado';
            const confirmMessage = '¿Confirmas ' + label.toLocaleLowerCase('es-MX') + ' esta motocicleta?';
            if (window.confirm(confirmMessage)) {
                select.form?.submit();
            } else {
                select.value = '';
            }
        });
    });

    const filter = document.querySelector('[data-motorcycle-filter]');
    const rows = [...document.querySelectorAll('[data-motorcycle-row]')];
    const tableFilterEmpty = document.querySelector('.motorcycles-table .motorcycles-filter-empty');
    const cardFilterEmpty = document.querySelector('.motorcycles-filter-empty');
    const cardGrid = document.querySelector('.motorcycles-grid');
    const filterRoot = document.querySelector('[data-motorcycle-filters]');
    const dropdowns = [...document.querySelectorAll('[data-filter-dropdown]')];
    const ownerOptions = [...document.querySelectorAll('[data-owner-option]')];
    const typeOptions = [...document.querySelectorAll('[data-type-option]')];
    const statusOptions = [...document.querySelectorAll('[data-status-option]')];
    const applyButton = document.querySelector('[data-motorcycle-apply]');
    const clearButton = document.querySelector('[data-motorcycle-clear]');

    if (!filter || !filterRoot) {
        return;
    }

    const statusLabels = {
        ALL: 'Todos',
        ACTIVE: 'Activas',
        PENDING: 'En revisión',
        SUSPENDED: 'Suspendidas',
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

    const updateOwnerLabel = () => {
        const dropdown = document.querySelector('[data-filter-key="owner"]');
        if (!dropdown) return;
        const label = dropdown.querySelector('[data-filter-value]');
        const selected = ownerOptions.filter((option) => option.checked && option.value !== '');
        label.textContent = selected.length === 0
            ? 'Todos'
            : selected.length === 1
                ? selected[0].parentElement.querySelector('span:last-child')?.textContent.trim() || '1 seleccionado'
                : selected.length + ' seleccionados';
    };

    const updateTypeLabel = () => {
        const dropdown = document.querySelector('[data-filter-key="type"]');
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
        const dropdown = document.querySelector('[data-filter-key="status"]');
        const selected = statusOptions.find((option) => option.checked);
        if (dropdown && selected) {
            dropdown.querySelector('[data-filter-value]').textContent = statusLabels[selected.value] || 'Todos';
        }
    };

    const resetOwnerDraft = () => {
        ownerOptions.forEach((option) => {
            option.checked = option.value === '';
        });
        updateOwnerLabel();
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
        let visibleRows = 0;
        rows.forEach((row) => {
            const matchesQuery = !applied.query || normalize(row.textContent).includes(applied.query);
            const rowOwner = normalize(row.dataset.motorcycleOwner || '');
            const matchesOwner = applied.owners.length === 0 || applied.owners.includes(rowOwner);
            const rowType = normalize(row.dataset.motorcycleType || '');
            const matchesType = applied.types.length === 0 || applied.types.includes(rowType);
            const matchesStatus = applied.status === 'ALL' || row.dataset.motorcycleStatusRow === applied.status;
            const visible = matchesQuery && matchesOwner && matchesType && matchesStatus;
            row.hidden = !visible;
            if (visible) visibleRows += 1;
        });

        const hasResults = visibleRows > 0;
        if (tableFilterEmpty) tableFilterEmpty.hidden = rows.length === 0 || hasResults;
        if (cardFilterEmpty) cardFilterEmpty.hidden = rows.length === 0 || hasResults;
        if (cardGrid && rows.length > 0) cardGrid.hidden = !hasResults;
    };

    let applied = { query: '', owners: [], types: [], status: 'ALL' };

    const applyFilters = () => {
        const selectedOwners = ownerOptions
            .filter((option) => option.checked && option.value !== '')
            .map((option) => normalize(option.value));
        const selectedStatus = statusOptions.find((option) => option.checked)?.value || 'ALL';
        applied = {
            query: normalize(filter.value.trim()),
            owners: selectedOwners,
            types: typeOptions
                .filter((option) => option.checked && option.value !== '')
                .map((option) => normalize(option.value)),
            status: selectedStatus,
        };
        filterRoot.classList.toggle('has-active-filter', Boolean(applied.query || applied.owners.length || applied.types.length || applied.status !== 'ALL'));
        closeDropdowns();
        updateView(applied);
    };

    const clearFilters = () => {
        filter.value = '';
        resetOwnerDraft();
        resetTypeDraft();
        resetStatusDraft();
        applied = { query: '', owners: [], types: [], status: 'ALL' };
        filterRoot.classList.remove('has-active-filter');
        closeDropdowns();
        updateView(applied);
        filter.focus();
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

    ownerOptions.forEach((option) => {
        option.addEventListener('change', () => {
            if (option.value === '' && option.checked) {
                ownerOptions.forEach((item) => {
                    if (item !== option) item.checked = false;
                });
            } else if (option.value !== '' && option.checked) {
                const allOption = ownerOptions.find((item) => item.value === '');
                if (allOption) allOption.checked = false;
            }
            if (!ownerOptions.some((item) => item.checked)) {
                const allOption = ownerOptions.find((item) => item.value === '');
                if (allOption) allOption.checked = true;
            }
            updateOwnerLabel();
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
    filter.addEventListener('keydown', (event) => {
        if (event.key === 'Enter') {
            event.preventDefault();
            applyFilters();
        }
    });
    document.addEventListener('click', () => closeDropdowns());
    document.addEventListener('keydown', (event) => {
        const target = event.target;
        if (event.key === 'Escape') closeDropdowns();
        if (event.key === '/' && target !== filter && !['INPUT', 'TEXTAREA', 'SELECT'].includes(target.tagName)) {
            event.preventDefault();
            filter.focus();
        }
    });

    updateOwnerLabel();
    updateTypeLabel();
    updateStatusLabel();
    updateView(applied);
});
