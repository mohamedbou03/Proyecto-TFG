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
