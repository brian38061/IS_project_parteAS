document.addEventListener('DOMContentLoaded', () => {
    const modal = document.querySelector('[data-users-modal]');
    const openModalButton = document.querySelector('[data-users-create-open]');
    const closeModalButtons = [...document.querySelectorAll('[data-users-modal-close]')];
    let lastFocusedElement = null;

    const setModalOpen = (open) => {
        if (!modal) return;
        modal.hidden = !open;
        document.body.classList.toggle('user-create-modal-open', open);
        if (open) {
            lastFocusedElement = document.activeElement;
            modal.querySelector('input, select')?.focus({ preventScroll: true });
        } else {
            lastFocusedElement?.focus?.({ preventScroll: true });
        }
    };

    if (modal) {
        if (!modal.hidden) document.body.classList.add('user-create-modal-open');
        openModalButton?.addEventListener('click', () => setModalOpen(true));
        closeModalButtons.forEach((button) => button.addEventListener('click', () => setModalOpen(false)));
        modal.addEventListener('click', (event) => {
            if (event.target === modal) setModalOpen(false);
        });
        document.addEventListener('keydown', (event) => {
            if (event.key === 'Escape' && !modal.hidden) setModalOpen(false);
        });
    }

    document.querySelectorAll('[data-password-toggle]').forEach((button) => {
        const input = document.getElementById(button.dataset.passwordToggle);
        const icon = button.querySelector('i');
        if (!input) return;
        button.addEventListener('click', () => {
            const visible = input.type === 'text';
            input.type = visible ? 'password' : 'text';
            button.setAttribute('aria-label', visible ? 'Mostrar contraseña' : 'Ocultar contraseña');
            icon?.classList.toggle('fa-eye', visible);
            icon?.classList.toggle('fa-eye-slash', !visible);
        });
    });

    const managedForm = document.querySelector('[data-user-create-form]');
    if (managedForm) {
        const typeSelect = managedForm.querySelector('[data-managed-user-type]');
        const institutionalDocument = managedForm.querySelector('[name="institutional_document"]');
        const institutionalRequired = managedForm.querySelector('[data-institutional-required]');
        const institutionalHelp = managedForm.querySelector('[data-institutional-help]');

        const syncInstitutionalDocument = () => {
            const selectedType = typeSelect?.selectedOptions?.[0]?.dataset.typeName || '';
            const isStudent = selectedType === 'ESTUDIANTE';
            if (institutionalDocument) institutionalDocument.required = isStudent;
            if (institutionalRequired) {
                institutionalRequired.textContent = isStudent ? '*' : '(opcional)';
                institutionalRequired.classList.toggle('required-mark', isStudent);
                institutionalRequired.classList.toggle('muted', !isStudent);
            }
            if (institutionalHelp) {
                institutionalHelp.textContent = isStudent
                    ? 'Obligatoria para validar la pertenencia de estudiantes · máximo 5 MB.'
                    : 'Opcional para otros perfiles; adjúntala si la persona cuenta con una credencial.';
            }
        };

        typeSelect?.addEventListener('change', syncInstitutionalDocument);
        syncInstitutionalDocument();
    }

    const page = document.querySelector('.users-page');
    if (!page) return;

    const input = page.querySelector('[data-users-filter]');
    const rows = [...page.querySelectorAll('[data-user-row]')];
    const baseEmpty = page.querySelector('.users-empty-state');
    const empty = page.querySelector('.users-filter-empty');
    const filterRoot = page.querySelector('[data-users-filters]');
    const dropdowns = [...page.querySelectorAll('[data-filter-dropdown]')];
    const typeOptions = [...page.querySelectorAll('[data-type-option]')];
    const statusOptions = [...page.querySelectorAll('[data-user-status-option]')];
    const applyButton = page.querySelector('[data-users-apply]');
    const clearButton = page.querySelector('[data-users-clear]');

    page.querySelectorAll('[data-status-select]').forEach((select) => {
        select.addEventListener('change', () => {
            if (!select.value) return;

            if (window.confirm('¿Confirmas el cambio de estado de esta cuenta?')) {
                select.form?.submit();
            } else {
                select.value = '';
            }
        });
    });

    if (!input || !filterRoot) return;

    const statusLabels = {
        ALL: 'Todos',
        ACTIVE: 'Activos',
        PENDING_REVIEW: 'Pendientes',
        SUSPENDED: 'Suspendidos',
        REJECTED: 'Rechazados',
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

    const updateTypeLabel = () => {
        const dropdown = page.querySelector('[data-filter-key="type"]');
        if (!dropdown) return;

        const label = dropdown.querySelector('[data-filter-value]');
        const selected = typeOptions.filter((option) => option.checked && option.value !== '');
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
                || applied.types.includes(normalize(row.dataset.userType || ''));
            const matchesStatus = applied.status === 'ALL'
                || row.dataset.userStatus === applied.status;
            const matches = matchesQuery && matchesType && matchesStatus;
            row.hidden = !matches;
            if (matches) visible += 1;
        });

        const hasActiveFilter = Boolean(applied.query || applied.types.length || applied.status !== 'ALL');
        const hasResults = visible > 0;
        filterRoot.classList.toggle('has-active-filter', hasActiveFilter);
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
        trigger.addEventListener('click', (event) => {
            event.stopPropagation();
            const willOpen = menu.hidden;
            closeDropdowns(dropdown);
            menu.hidden = !willOpen;
            trigger.setAttribute('aria-expanded', String(willOpen));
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
        if (event.key === 'Escape') closeDropdowns();
        if (event.key === '/' && target !== input && !['INPUT', 'TEXTAREA', 'SELECT'].includes(target.tagName)) {
            event.preventDefault();
            input.focus();
        }
    });

    updateTypeLabel();
    updateStatusLabel();
    updateView(applied);
});
