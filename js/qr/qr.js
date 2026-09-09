document.addEventListener('DOMContentLoaded', () => {
    const qrElement = document.querySelector('[data-qr-token]');
    const countdown = document.querySelector('[data-qr-countdown]');
    if (!qrElement || typeof QRCode === 'undefined') return;

    const token = qrElement.dataset.qrToken || '';
    QRCode.toCanvas(token, { width: 224, margin: 2, errorCorrectionLevel: 'M' }, (error, canvas) => {
        if (error) {
            qrElement.textContent = 'No se pudo generar la credencial.';
            return;
        }
        canvas.setAttribute('aria-label', 'Código QR temporal de acceso');
        qrElement.appendChild(canvas);
    });

    const expiry = Number(qrElement.dataset.qrExpires || 0) * 1000;
    const refreshCountdown = () => {
        if (!expiry || !countdown) return;
        const remaining = Math.max(0, Math.ceil((expiry - Date.now()) / 1000));
        if (remaining === 0) {
            countdown.textContent = 'Renovando…';
            window.location.reload();
            return;
        }
        const minutes = Math.floor(remaining / 60);
        const seconds = String(remaining % 60).padStart(2, '0');
        countdown.textContent = `${minutes}:${seconds}`;
    };
    refreshCountdown();
    window.setInterval(refreshCountdown, 1000);
});
