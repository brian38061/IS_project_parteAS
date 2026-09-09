document.addEventListener('DOMContentLoaded', () => {
    const page = document.querySelector('.inside-page');
    if (!page) return;

    const time = page.querySelector('[data-live-time]');
    const input = page.querySelector('[data-table-filter]');
    const rows = [...page.querySelectorAll('[data-table-row]')];
    const count = page.querySelector('[data-filter-count]');
    const empty = page.querySelector('.inside-filter-empty');
    const baseEmpty = page.querySelector('.inside-empty-state');

    if (time) {
        const updateTime = () => {
            time.textContent = new Date().toLocaleTimeString('es-MX', {
                hour: '2-digit',
                minute: '2-digit',
            });
        };

        updateTime();
        window.setInterval(updateTime, 30000);
    }

    const updateResults = () => {
        const query = (input?.value || '').toLowerCase().trim();
        let visible = 0;

        rows.forEach((row) => {
            const matches = query === '' || row.textContent.toLowerCase().includes(query);
            row.hidden = !matches;
            if (matches) visible += 1;
        });

        if (count) count.textContent = String(visible);
        if (baseEmpty) baseEmpty.hidden = query !== '';
        if (empty) empty.hidden = query === '' || visible > 0;
    };

    input?.addEventListener('input', updateResults);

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
