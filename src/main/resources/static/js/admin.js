/**
 * admin.js
 * Utilidades globales del panel de administración.
 * Cargado en todas las páginas a través de _layout.html.
 */
(function () {

    /* ── Confirmación declarativa (data-confirm) ─────────────────
       Uso: <button data-confirm="¿Seguro?">Eliminar</button>
       o en un <form data-confirm="¿Seguro?">
    ──────────────────────────────────────────────────────────── */
    document.addEventListener('click', function (e) {
        const btn = e.target.closest('[data-confirm]');
        if (!btn) return;

        // Si está dentro de un form, el confirm se gestiona en submit
        if (btn.tagName === 'BUTTON' && btn.form && btn.form.hasAttribute('data-confirm')) return;

        const msg = btn.getAttribute('data-confirm');
        if (msg && !confirm(msg)) {
            e.preventDefault();
            e.stopPropagation();
        }
    });

    document.addEventListener('submit', function (e) {
        const form = e.target;
        if (!form.hasAttribute('data-confirm')) return;
        const msg = form.getAttribute('data-confirm');
        if (msg && !confirm(msg)) {
            e.preventDefault();
        }
    });

    /* ── Estado de carga en botones submit ───────────────────────
       Añade la clase .btn-loading al botón mientras se procesa.
       El CSS puede usar esta clase para mostrar un spinner.
    ──────────────────────────────────────────────────────────── */
    document.addEventListener('submit', function (e) {
        const form      = e.target;
        const submitBtn = form.querySelector('[type="submit"]:not([data-no-loading])');
        if (!submitBtn) return;

        // No añadir loading si hay validación que puede fallar
        if (form.hasAttribute('onsubmit')) return;

        setTimeout(() => {
            submitBtn.classList.add('btn-loading');
            submitBtn.disabled = true;
        }, 0);
    });

    /* ── Flash messages: auto-cerrar alertas con .alert-auto-close */
    document.querySelectorAll('.alert-auto-close').forEach(el => {
        setTimeout(() => {
            el.style.transition = 'opacity .4s';
            el.style.opacity    = '0';
            setTimeout(() => el.remove(), 400);
        }, 4000);
    });

    /* ── Activar nav-item activo según la URL ─────────────────── */
    const path = window.location.pathname;
    document.querySelectorAll('.nav-item[href]').forEach(link => {
        if (path.startsWith(link.getAttribute('href'))) {
            link.classList.add('active');
        }
    });

})();

/* ── IGUALAR ANCHO DE TARJETAS HOME-STATS (FINAL CORREGIDO) ── */
function equalizeHomeStats() {
    const containers = document.querySelectorAll('.home-stats');
    containers.forEach(container => {
        const cards = container.querySelectorAll('.hs-card');
        if (cards.length === 0) return;

        // Resetear anchos para medir correctamente
        cards.forEach(card => { card.style.width = 'auto'; });
        let maxWidth = 0;

        // Medir después de que el layout se haya actualizado
        window.requestAnimationFrame(() => {
            cards.forEach(card => {
                const w = card.scrollWidth;
                if (w > maxWidth) maxWidth = w;
            });
            // Aplicar el ancho máximo a todas
            cards.forEach(card => { card.style.width = maxWidth + 'px'; });
        });
    });
}

// Ejecutar cuando todo esté listo: DOM, estilos y fuentes
function scheduleEqualize() {
    // Esperar al siguiente fotograma para estar seguros de que el layout está calculado
    requestAnimationFrame(() => {
        equalizeHomeStats();
    });
}

// 1. Al cargar la página (fonts ready + load event como fallback)
if (document.fonts && document.fonts.ready) {
    document.fonts.ready.then(() => {
        scheduleEqualize();
    });
} else {
    window.addEventListener('load', () => {
        scheduleEqualize();
    });
}

// 2. Al redimensionar la ventana
let resizeTimer;
window.addEventListener('resize', () => {
    clearTimeout(resizeTimer);
    resizeTimer = setTimeout(equalizeHomeStats, 100);
});