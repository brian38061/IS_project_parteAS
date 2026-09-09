(function () {
    'use strict';

    const forms = document.querySelectorAll('[data-form-wizard]');

    forms.forEach((form) => {
        const stepper = form.querySelector('[data-form-stepper]');
        const tabs = stepper ? [...stepper.querySelectorAll('[data-step-target]')] : [];
        const panels = [...form.querySelectorAll('[data-form-step]')].sort((a, b) => Number(a.dataset.formStep) - Number(b.dataset.formStep));

        if (!stepper || !tabs.length || !panels.length) return;

        let currentStep = Number(stepper.dataset.currentStep || panels[0].dataset.formStep || 1);
        const minStep = Number(panels[0].dataset.formStep || 1);
        const maxStep = Number(panels[panels.length - 1].dataset.formStep || panels.length);
        const previousButtons = [...form.querySelectorAll('[data-step-prev]')];
        const nextButtons = [...form.querySelectorAll('[data-step-next]')];
        const status = stepper.querySelector('[data-stepper-status]');

        const panelFor = (step) => panels.find((panel) => Number(panel.dataset.formStep) === Number(step));

        const refresh = () => {
            stepper.dataset.currentStep = String(currentStep);
            tabs.forEach((tab) => {
                const step = Number(tab.dataset.stepTarget);
                const active = step === currentStep;
                tab.classList.toggle('is-active', active);
                tab.classList.toggle('is-complete', step < currentStep);
                tab.setAttribute('aria-selected', active ? 'true' : 'false');
            });

            panels.forEach((panel) => {
                const active = Number(panel.dataset.formStep) === currentStep;
                panel.hidden = !active;
                panel.classList.toggle('is-active', active);
                panel.setAttribute('aria-hidden', active ? 'false' : 'true');
            });

            previousButtons.forEach((button) => {
                button.disabled = currentStep <= minStep;
                button.hidden = false;
            });
            nextButtons.forEach((button) => {
                button.hidden = currentStep >= maxStep;
            });
            if (status) status.textContent = `Paso ${currentStep} de ${panels.length}`;
            form.querySelectorAll('[data-review-target]').forEach((target) => {
                const source = form.elements[target.dataset.reviewTarget];
                if (!source) return;
                const value = source.tagName === 'SELECT'
                    ? String(source.selectedOptions?.[0]?.textContent || '').trim()
                    : String(source.value || '').trim();
                target.textContent = value || (target.dataset.reviewTarget === 'model_year' || target.dataset.reviewTarget === 'distinguishing_features' ? 'No indicado' : 'Sin capturar');
            });
        };

        const focusPanel = (step) => {
            const panel = panelFor(step);
            const heading = panel?.querySelector('h3, h2, [data-step-heading]');
            if (heading) {
                heading.setAttribute('tabindex', '-1');
                heading.focus({ preventScroll: true });
            }
        };

        const goTo = (step, shouldFocus = false) => {
            currentStep = Math.max(minStep, Math.min(maxStep, Number(step)));
            refresh();
            if (shouldFocus) focusPanel(currentStep);
        };

        const validatePanel = (panel) => {
            const fields = [...panel.querySelectorAll('input, select, textarea')].filter((field) => !field.disabled && field.type !== 'hidden');
            const invalid = fields.find((field) => !field.checkValidity());
            if (!invalid) return true;
            goTo(panel.dataset.formStep, false);
            invalid.reportValidity();
            invalid.focus({ preventScroll: true });
            return false;
        };

        tabs.forEach((tab) => tab.addEventListener('click', () => goTo(tab.dataset.stepTarget, true)));
        previousButtons.forEach((button) => button.addEventListener('click', () => goTo(currentStep - 1, true)));
        nextButtons.forEach((button) => button.addEventListener('click', () => {
            const panel = panelFor(currentStep);
            if (panel && validatePanel(panel)) goTo(currentStep + 1, true);
        }));

        form.addEventListener('submit', (event) => {
            for (const panel of panels) {
                if (!validatePanel(panel)) {
                    event.preventDefault();
                    return;
                }
            }

            // Los formularios conservan un solo endpoint PHP; después de validar todos los pasos,
            // se envían juntos para no perder compatibilidad con los controladores existentes.
            event.preventDefault();
            HTMLFormElement.prototype.submit.call(form);
        });

        refresh();
    });
})();
