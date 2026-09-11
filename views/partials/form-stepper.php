<?php
$formSteps = $formSteps ?? [];
$currentStep = max(1, min((int) ($currentStep ?? 1), count($formSteps)));
$interactiveStepper = $interactiveStepper ?? true;

if (!$formSteps) {
    return;
}
?>
<nav class="form-stepper" data-form-stepper data-current-step="<?= e((string) $currentStep) ?>" style="--form-step-count: <?= e((string) count($formSteps)) ?>" aria-label="Pasos del formulario">
    <div class="form-stepper-nav" role="tablist">
        <?php foreach ($formSteps as $step => $meta):
            $step = (int) $step;
            $meta = is_array($meta) ? $meta : ['label' => (string) $meta];
            $label = (string) ($meta['label'] ?? 'Paso ' . $step);
            $description = (string) ($meta['description'] ?? '');
            $icon = (string) ($meta['icon'] ?? 'fa-circle');
            $isActive = $step === $currentStep;
            $isComplete = $step < $currentStep;
        ?>
            <?php if ($interactiveStepper): ?><button id="form-step-<?= e((string) $step) ?>" class="form-stepper-tab <?= $isActive ? 'is-active' : '' ?> <?= $isComplete ? 'is-complete' : '' ?>" type="button" role="tab" data-step-target="<?= e((string) $step) ?>" aria-controls="form-step-panel-<?= e((string) $step) ?>" aria-selected="<?= $isActive ? 'true' : 'false' ?>">
                <span class="form-stepper-number"><?= $isComplete ? '<i class="fa-solid fa-check" aria-hidden="true"></i>' : e((string) $step) ?></span>
                <span class="form-stepper-icon"><i class="fa-solid <?= e($icon) ?>" aria-hidden="true"></i></span>
                <span class="form-stepper-copy"><strong><?= e($label) ?></strong><?php if ($description !== ''): ?><small><?= e($description) ?></small><?php endif; ?></span>
            </button><?php else: ?><div id="form-step-<?= e((string) $step) ?>" class="form-stepper-tab <?= $isActive ? 'is-active' : '' ?> <?= $isComplete ? 'is-complete' : '' ?>" role="presentation">
                <span class="form-stepper-number"><?= $isComplete ? '<i class="fa-solid fa-check" aria-hidden="true"></i>' : e((string) $step) ?></span>
                <span class="form-stepper-icon"><i class="fa-solid <?= e($icon) ?>" aria-hidden="true"></i></span>
                <span class="form-stepper-copy"><strong><?= e($label) ?></strong><?php if ($description !== ''): ?><small><?= e($description) ?></small><?php endif; ?></span>
            </div><?php endif; ?>
        <?php endforeach; ?>
    </div>
    <div class="form-stepper-footer"><span><i class="fa-solid fa-list-check" aria-hidden="true"></i> Progreso del formulario</span><strong data-stepper-status>Paso <?= e((string) $currentStep) ?> de <?= e((string) count($formSteps)) ?></strong></div>
</nav>
