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
    const inputCantidad = fila.querySelector('.qty');
    if (!inputCantidad) return;
    const actual = parseInt(inputCantidad.value);
    inputCantidad.classList.remove('qty-ok', 'qty-low', 'qty-zero');
    if (actual === 0) inputCantidad.classList.add('qty-zero');
    else if (actual <= nuevoMinimo) inputCantidad.classList.add('qty-low');
    else inputCantidad.classList.add('qty-ok');
}

function recalcularContadorGlobal() {
    let contador = 0;
    document.querySelectorAll('tbody tr').forEach(fila => {
        const inputCantidad = fila.querySelector('.qty');
        if (inputCantidad && (inputCantidad.classList.contains('qty-low') || inputCantidad.classList.contains('qty-zero'))) {
            contador++;
        }
    });
    const stat = document.querySelector('.stat-value.danger, .stat-value[data-tipo="critico"]');
    if (stat) stat.textContent = contador;
}

// ── Ajustar cantidad (+/-) ───────────────────────────────────
function ajustarCantidad(id, delta) {
    const fila = document.querySelector(`tr[data-stock-id="${id}"]`);
    const inputCantidad = fila?.querySelector('.qty');
    const minInput = fila?.querySelector('.input-critico');
    if (!inputCantidad) return;
    let nueva = Math.max(0, parseInt(inputCantidad.value) + delta);
    const params = new URLSearchParams({ id, delta });
    inputCantidad.style.opacity = '0.5';
    inputCantidad.dataset.programmatic = 'true';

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
            inputCantidad.value = nueva;
            inputCantidad.style.opacity = '1';
            const minimo = parseInt(minInput?.value ?? '0');
            inputCantidad.classList.remove('qty-ok', 'qty-low', 'qty-zero');
            if (nueva === 0) inputCantidad.classList.add('qty-zero');
            else if (nueva <= minimo) inputCantidad.classList.add('qty-low');
            else inputCantidad.classList.add('qty-ok');
            recalcularContadorGlobal();
            actualizarTotalGlobal(delta);
            inputCantidad.setAttribute('data-original-value', nueva);
        })
        .catch(err => {
            console.error(err);
            inputCantidad.style.opacity = '1';
            alert('Error al ajustar la cantidad.');
        })
        .finally(() => {
            delete inputCantidad.dataset.programmatic;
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
    const htmlOriginal = btnToggle.innerHTML;

    btnToggle.addEventListener('click', function() {
        mostrarSoloCriticos = !mostrarSoloCriticos;
        const filas = document.querySelectorAll('tbody tr');
        let visibles = 0;

        filas.forEach(fila => {
            const inputCantidad = fila.querySelector('.qty');
            const inputMinimo = fila.querySelector('.input-critico');
            if (!inputCantidad || !inputMinimo) return;

            const cantidad = parseInt(inputCantidad.value);
            const minimo = parseInt(inputMinimo.value);
            const esCritico = cantidad <= minimo;

            if (mostrarSoloCriticos && !esCritico) {
                fila.style.display = 'none';
            } else {
                fila.style.display = '';
                visibles++;
            }
        });

        if (mostrarSoloCriticos) {
            btnToggle.innerHTML = htmlOriginal.replace(/Ver solo críticos|Ver todos/g, 'Ver todos');
        } else {
            btnToggle.innerHTML = htmlOriginal.replace(/Ver solo críticos|Ver todos/g, 'Ver solo críticos');
        }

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
    const inputCantidad = fila.querySelector('.qty');
    const inputMin = fila.querySelector('.input-critico');
    if (!inputCantidad || !inputMin) return 0;
    const cantidad = parseInt(inputCantidad.value) || 0;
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


/* ── COLOREAR TODOS LOS INPUTS DE EXISTENCIAS AL CARGAR ───── */
(function() {
    function colorearInputs() {
        document.querySelectorAll('.input-cantidad-editable').forEach(function(input) {
            const fila = input.closest('tr');
            const minInput = fila.querySelector('.input-critico');
            if (!minInput) return;
            const cantidad = parseInt(input.value) || 0;
            const minimo = parseInt(minInput.value) || 0;
            input.classList.remove('qty-ok', 'qty-low', 'qty-zero');
            if (cantidad === 0) {
                input.classList.add('qty-zero');
            } else if (cantidad <= minimo) {
                input.classList.add('qty-low');
            } else {
                input.classList.add('qty-ok');
            }
        });
        recalcularContadorGlobal(); // actualizar el indicador de críticos
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', colorearInputs);
    } else {
        colorearInputs();
    }
})();

/* ─────────────────────────────────────────────────────────────
   EDICIÓN MANUAL DE CANTIDAD – MODAL CREADO DINÁMICAMENTE
   ───────────────────────────────────────────────────────────── */
(function() {
    let inputEditando = null;
    let valorOriginal = null;
    let idStock = null;
    let deltaStock = 0;
    let modalElement = null;

    // Crear el modal una sola vez
    function asegurarModal() {
        if (document.getElementById('confirmCantidadModal')) return;
        const modal = document.createElement('div');
        modal.id = 'confirmCantidadModal';
        modal.className = 'modal-overlay';
        modal.style.display = 'none';
        modal.innerHTML = `
            <div class="modal-content">
                <div class="modal-icon-destruct" style="background: rgba(245,158,11,0.1); color: var(--yellow);">
                    <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/>
                        <line x1="12" y1="9" x2="12" y2="13"/>
                        <line x1="12" y1="17" x2="12.01" y2="17"/>
                    </svg>
                </div>
                <div class="modal-title">¿Modificar existencias?</div>
                <div class="modal-desc" id="confirmCantidadMsg">Vas a cambiar la cantidad de este artículo.</div>
                <div class="modal-actions">
                    <button type="button" class="btn btn-danger" id="btnConfirmCantidad">Cambiar</button>
                    <button type="button" class="btn btn-ghost" id="btnCancelCantidad">Cancelar</button>
                </div>
            </div>
        `;
        document.body.appendChild(modal);
        modalElement = modal;
    }

    function mostrarModal(mensaje) {
        asegurarModal();
        document.getElementById('confirmCantidadMsg').innerHTML = mensaje;
        modalElement.style.display = 'flex';
        document.body.style.overflow = 'hidden';
    }

    function cerrarModal() {
        if (!modalElement) return;
        modalElement.style.display = 'none';
        document.body.style.overflow = '';
        if (inputEditando && valorOriginal !== null) {
            inputEditando.value = valorOriginal;
            inputEditando = null;
        }
    }

    // Guardar valor original al enfocar
    document.addEventListener('focusin', function(e) {
        if (!e.target.classList.contains('input-cantidad-editable')) return;
        e.target.setAttribute('data-original-value', e.target.value);
    });

    // Al perder el foco, comprobar cambios y mostrar el modal
    document.addEventListener('blur', function(e) {
        if (!e.target.classList.contains('input-cantidad-editable')) return;
        const input = e.target;
        if (input.dataset.programmatic) return;

        const original = parseInt(input.getAttribute('data-original-value') || input.value);
        const actual   = parseInt(input.value);

        if (isNaN(actual) || actual === original) {
            input.value = original;
            return;
        }
        if (actual < 0) {
            input.value = original;
            alert('La cantidad no puede ser negativa.');
            return;
        }

        inputEditando = input;
        valorOriginal = original;
        idStock = input.getAttribute('data-id');
        deltaStock = actual - original;

        const fila = input.closest('tr');
        const modelo = fila.querySelector('.mono')?.textContent || 'SKU desconocido';
        const msg = `Vas a cambiar la cantidad de <strong>${modelo}</strong> de <strong>${original}</strong> a <strong>${actual}</strong>. ¿Confirmas?`;
        mostrarModal(msg);
    }, true);

    // Delegación de eventos para los botones del modal
    document.addEventListener('click', function(e) {
        if (e.target.id === 'btnConfirmCantidad') {
            if (!inputEditando) return;
            inputEditando.value = valorOriginal;
            inputEditando.setAttribute('data-original-value', valorOriginal + deltaStock);
            cerrarModal();
            ajustarCantidad(idStock, deltaStock);
        }
        if (e.target.id === 'btnCancelCantidad') {
            cerrarModal();
        }
        if (e.target.id === 'confirmCantidadModal') {
            cerrarModal();
        }
    });
})();