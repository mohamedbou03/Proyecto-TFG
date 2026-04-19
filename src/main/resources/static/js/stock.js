/* stock.js — Gestión de stock en tiempo real (AJAX) */

function getCsrfToken()  { return document.querySelector('meta[name="_csrf"]')?.content; }
function getCsrfHeader() { return document.querySelector('meta[name="_csrf_header"]')?.content; }

function postHeaders() {
    const h = { 'Content-Type': 'application/x-www-form-urlencoded' };
    const token = getCsrfToken();
    const header = getCsrfHeader();
    if (token && header) h[header] = token;
    return h;
}

function feedbackInput(el, ok) {
    el.style.outline = `2px solid ${ok ? '#16a34a' : '#dc2626'}`;
    if (ok) setTimeout(() => { el.style.outline = 'none'; }, 1000);
}

// ── Actualizar stock crítico (mínimo) ────────────────────────
function guardarCritico(input) {
    const id = input.getAttribute('data-id');
    const valorRaw = input.value;
    const valorNum = parseInt(valorRaw);
    input.style.outline = '2px solid #2563eb';

    const params = new URLSearchParams({ id, valor: valorRaw });
    fetch('/admin/stock/actualizar-critico', {
        method: 'POST',
        headers: postHeaders(),
        body: params
    })
        .then(res => {
            if (!res.ok) throw new Error('Error servidor');
            feedbackInput(input, true);
            actualizarEstiloFila(input, valorNum);
            recalcularContadorGlobal();
        })
        .catch(err => {
            console.error(err);
            feedbackInput(input, false);
            alert('Error al guardar el mínimo.');
        });
}

function actualizarEstiloFila(inputElement, nuevoMinimo) {
    const fila = inputElement.closest('tr');
    const badge = fila.querySelector('.qty');
    const actual = parseInt(badge.textContent);
    badge.classList.remove('qty-ok', 'qty-low', 'qty-zero');
    if (actual === 0) badge.classList.add('qty-zero');
    else if (actual <= nuevoMinimo) badge.classList.add('qty-low');
    else badge.classList.add('qty-ok');
}

function recalcularContadorGlobal() {
    let contador = 0;
    document.querySelectorAll('tbody tr').forEach(fila => {
        const badge = fila.querySelector('.qty');
        if (badge && (badge.classList.contains('qty-low') || badge.classList.contains('qty-zero'))) {
            contador++;
        }
    });
    const stat = document.querySelector('.stat-value.danger, .stat-value[data-tipo="critico"]');
    if (stat) stat.textContent = contador;
}

// ── Ajustar cantidad (+/-) ───────────────────────────────────
function ajustarCantidad(id, delta) {
    const fila = document.querySelector(`tr[data-stock-id="${id}"]`);
    const badge = fila?.querySelector('.qty');
    const minInput = fila?.querySelector('.input-critico');
    const actual = parseInt(badge?.textContent ?? '0');
    const nueva = Math.max(0, actual + delta);
    const params = new URLSearchParams({ id, delta });
    if (badge) badge.style.opacity = '0.5';

    fetch('/admin/stock/ajustar', {
        method: 'POST',
        headers: postHeaders(),
        body: params
    })
        .then(res => {
            if (!res.ok) throw new Error('Error servidor');
            return res.text();
        })
        .then(() => {
            if (badge) {
                badge.textContent = nueva;
                badge.style.opacity = '1';
                const minimo = parseInt(minInput?.value ?? '0');
                badge.classList.remove('qty-ok', 'qty-low', 'qty-zero');
                if (nueva === 0) badge.classList.add('qty-zero');
                else if (nueva <= minimo) badge.classList.add('qty-low');
                else badge.classList.add('qty-ok');
            }
            recalcularContadorGlobal();
            actualizarTotalGlobal(delta);
        })
        .catch(err => {
            console.error(err);
            if (badge) badge.style.opacity = '1';
            alert('Error al ajustar la cantidad.');
        });
}

function actualizarTotalGlobal(delta) {
    const stat = document.querySelector('[data-tipo="total"]');
    if (stat) stat.textContent = Math.max(0, parseInt(stat.textContent) + delta);
}

// ── Eliminar registro de stock ───────────────────────────────
function eliminarStock(id) {
    if (!confirm('¿Eliminar este registro de stock? Esta acción no se puede deshacer.')) return;
    fetch(`/admin/stock/eliminar/${id}`, {
        method: 'POST',
        headers: postHeaders()
    })
        .then(res => {
            if (!res.ok) throw new Error('Error servidor');
            const fila = document.querySelector(`tr[data-stock-id="${id}"]`);
            if (fila) {
                fila.style.transition = 'opacity .3s, transform .3s';
                fila.style.opacity = '0';
                fila.style.transform = 'translateX(20px)';
                setTimeout(() => {
                    fila.remove();
                    recalcularContadorGlobal();
                    actualizarReferenciasBadge();
                }, 300);
            }
        })
        .catch(err => {
            console.error(err);
            alert('Error al eliminar.');
        });
}

function actualizarReferenciasBadge() {
    const count = document.querySelectorAll('tbody tr').length;
    const badge = document.querySelector('[data-tipo="referencias"]');
    const countBadge = document.querySelector('.count-badge');
    if (badge) badge.textContent = count;
    if (countBadge) countBadge.textContent = count;
}

// ── Filtro de Stock Crítico (Toggle) con SVG de alerta ─────────
let mostrarSoloCriticos = false;
const btnToggle = document.getElementById('toggleCriticosBtn');

if (btnToggle) {
    // Guardamos el HTML original (contiene el SVG de alerta y el texto inicial)
    const htmlOriginal = btnToggle.innerHTML;

    btnToggle.addEventListener('click', function() {
        mostrarSoloCriticos = !mostrarSoloCriticos;
        const filas = document.querySelectorAll('tbody tr');
        let visibles = 0;

        filas.forEach(fila => {
            const badgeCantidad = fila.querySelector('.qty');
            const inputMinimo = fila.querySelector('.input-critico');
            if (!badgeCantidad || !inputMinimo) return;

            const cantidad = parseInt(badgeCantidad.textContent);
            const minimo = parseInt(inputMinimo.value);
            const esCritico = cantidad <= minimo;

            if (mostrarSoloCriticos && !esCritico) {
                fila.style.display = 'none';
            } else {
                fila.style.display = '';
                visibles++;
            }
        });

        // Cambiar solo el texto, manteniendo el SVG intacto
        if (mostrarSoloCriticos) {
            btnToggle.innerHTML = htmlOriginal.replace(/Ver solo críticos|Ver todos/g, 'Ver todos');
        } else {
            btnToggle.innerHTML = htmlOriginal.replace(/Ver solo críticos|Ver todos/g, 'Ver solo críticos');
        }

        // Actualizar el contador de la barra
        const countBadge = document.querySelector('.count-badge');
        if (countBadge) {
            const totalReal = document.querySelectorAll('tbody tr').length;
            countBadge.textContent = mostrarSoloCriticos ? `${visibles} críticos` : `${totalReal} registros`;
        }
    });
}

// ── Ordenación por distancia al stock crítico ─────────────────
let ordenActual = 'none';

function obtenerDiferencia(fila) {
    const badge = fila.querySelector('.qty');
    const inputMin = fila.querySelector('.input-critico');
    if (!badge || !inputMin) return 0;
    const cantidad = parseInt(badge.textContent) || 0;
    const minimo = parseInt(inputMin.value) || 0;
    return cantidad - minimo;
}

function ordenarFilasPorMargen(ascendente = true) {
    const tbody = document.querySelector('tbody');
    if (!tbody) return;

    const filas = Array.from(tbody.querySelectorAll('tr'));

    filas.sort((a, b) => {
        const diffA = obtenerDiferencia(a);
        const diffB = obtenerDiferencia(b);
        return ascendente ? diffB - diffA : diffA - diffB;
    });

    filas.forEach(fila => tbody.appendChild(fila));
}

const sortBtn = document.getElementById('sortByMarginBtn');
if (sortBtn) {
    sortBtn.addEventListener('click', function() {
        if (ordenActual === 'none' || ordenActual === 'desc') {
            ordenarFilasPorMargen(true);
            ordenActual = 'asc';
            sortBtn.innerHTML = `<svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M3 6h18M6 12h12M10 18h4"/></svg> Más lejano primero`;
        } else {
            ordenarFilasPorMargen(false);
            ordenActual = 'desc';
            sortBtn.innerHTML = `<svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M3 6h18M6 12h12M10 18h4"/></svg> Más cercano primero`;
        }
    });
}