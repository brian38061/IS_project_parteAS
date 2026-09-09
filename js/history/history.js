document.addEventListener('DOMContentLoaded', () => {
    const page = document.querySelector('.history-page');
    if (!page) return;

    const input = page.querySelector('[data-history-filter]');
    const rows = [...page.querySelectorAll('[data-history-row]')];
    const count = page.querySelector('[data-history-count]');
    const empty = page.querySelector('.history-filter-empty');
    const baseEmpty = page.querySelector('.history-empty-state');
    const statusFilters = [...page.querySelectorAll('[data-history-status]')];
    let selectedStatus = 'ALL';

    const updateResults = () => {
        const query = (input?.value || '').toLowerCase().trim();
        let visible = 0;

        rows.forEach((row) => {
            const matchesStatus = selectedStatus === 'ALL' || row.dataset.historyStatus === selectedStatus;
            const matchesQuery = query === '' || row.textContent.toLowerCase().includes(query);
            const matches = matchesStatus && matchesQuery;
            row.hidden = !matches;
            if (matches) visible += 1;
        });

        if (count) count.textContent = String(visible);
        if (baseEmpty) baseEmpty.hidden = query !== '' || selectedStatus !== 'ALL';
        if (empty) empty.hidden = (query === '' && selectedStatus === 'ALL') || visible > 0;
    };

    input?.addEventListener('input', updateResults);

    statusFilters.forEach((filter) => {
        filter.addEventListener('click', () => {
            selectedStatus = filter.dataset.historyStatus || 'ALL';
            statusFilters.forEach((item) => {
                const isActive = item === filter;
                item.classList.toggle('is-active', isActive);
                item.setAttribute('aria-pressed', isActive ? 'true' : 'false');
            });
            updateResults();
        });
    });

    document.addEventListener('keydown', (event) => {
        const target = event.target;
        const isTyping = target instanceof HTMLElement
            && (target.matches('input, textarea, select, [contenteditable="true"]') || target.isContentEditable);

        if (event.key === '/' && !isTyping) {
            event.preventDefault();
            input?.focus();
        }
    });
});
