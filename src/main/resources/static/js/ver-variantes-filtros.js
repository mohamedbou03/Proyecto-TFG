    /**
 * ver-variantes-filtros.js
 * Filtrado client-side del DOM para ver_productovariante.html.
 * Mismo patrón visual que nuevo_stock.js pero filtra chips ya renderizados.
 *
 * Requiere: FILTROS_VARIANTES inyectado por Thymeleaf antes de este script.
 * Los chips deben tener data-color, data-talla, data-genero.
 */
(function () {

    /* ═══════════════════════════════════════════════════════════
     *  ESTADO
     * ═══════════════════════════════════════════════════════════ */

    let terminoBusqueda = '';

    const filtrosActivos = {
        color:  '',
        talla:  '',
        genero: ''
    };

    const ATTRS = [
        { campo: 'color',  inputId: 'inputColor',  ddId: 'ddColor',  clearId: 'clearColor',  label: 'Color'  },
        { campo: 'talla',  inputId: 'inputTalla',  ddId: 'ddTalla',  clearId: 'clearTalla',  label: 'Talla'  },
        { campo: 'genero', inputId: 'inputGenero', ddId: 'ddGenero', clearId: 'clearGenero', label: 'Género' }
    ];

    const DATA_KEY = { color: 'colores', talla: 'tallas', genero: 'generos' };

    const LABELS = { color: 'Color', talla: 'Talla', genero: 'Género', _busqueda: 'Búsqueda' };

    /* ═══════════════════════════════════════════════════════════
     *  UTILIDADES
     * ═══════════════════════════════════════════════════════════ */

    function norm(str) {
        return (str || '').toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '');
    }

    function escHtml(s) {
        return String(s || '')
            .replace(/&/g, '&amp;').replace(/</g, '&lt;')
            .replace(/>/g, '&gt;').replace(/"/g, '&quot;');
    }

    function marcar(texto, q) {
        if (!q) return escHtml(texto);
        const i = texto.toLowerCase().indexOf(q.toLowerCase());
        if (i === -1) return escHtml(texto);
        return escHtml(texto.slice(0, i))
            + '<mark>' + escHtml(texto.slice(i, i + q.length)) + '</mark>'
            + escHtml(texto.slice(i + q.length));
    }

    /* ═══════════════════════════════════════════════════════════
     *  FILTRADO PRINCIPAL — Muestra/oculta chips del DOM
     * ═══════════════════════════════════════════════════════════ */

    function aplicarFiltros() {
        const chips  = document.querySelectorAll('.variante-chip[data-color]');
        const grupos = document.querySelectorAll('.variantes-grupo');
        let visible  = 0;

        chips.forEach(chip => {
            const color  = chip.dataset.color  || '';
            const talla  = chip.dataset.talla  || '';
            const genero = chip.dataset.genero  || '';

            // Filtro por atributo
            if (filtrosActivos.color  && color  !== filtrosActivos.color)  { chip.style.display = 'none'; return; }
            if (filtrosActivos.talla  && talla  !== filtrosActivos.talla)  { chip.style.display = 'none'; return; }
            if (filtrosActivos.genero && genero !== filtrosActivos.genero) { chip.style.display = 'none'; return; }

            // Filtro por texto libre
            if (terminoBusqueda) {
                const texto = norm([color, talla, genero].join(' '));
                const pasa  = terminoBusqueda.split(/\s+/).filter(Boolean).every(p => texto.includes(p));
                if (!pasa) { chip.style.display = 'none'; return; }
            }

            chip.style.display = '';
            visible++;
        });

        // Ocultar grupos cuyo header de color no tiene chips visibles
        grupos.forEach(grupo => {
            const chipsGrupo   = grupo.querySelectorAll('.variante-chip[data-color]');
            const hayVisible   = [...chipsGrupo].some(c => c.style.display !== 'none');
            grupo.style.display = hayVisible ? '' : 'none';

            // Actualizar badge de tallas en el header del grupo
            if (hayVisible) {
                const visiblesEnGrupo = [...chipsGrupo].filter(c => c.style.display !== 'none').length;
                const badge = grupo.querySelector('.count-badge');
                if (badge) badge.textContent = visiblesEnGrupo + (visiblesEnGrupo === 1 ? ' talla' : ' tallas');
            }
        });

        // Mostrar empty-state global si todo está oculto
        let emptyState = document.getElementById('variantesEmptyFilter');
        const hayGrupos = [...grupos].some(g => g.style.display !== 'none');
        if (!emptyState) {
            emptyState = document.createElement('div');
            emptyState.id = 'variantesEmptyFilter';
            emptyState.className = 'empty-state';
            emptyState.innerHTML = '<div class="empty-state-icon">🔍</div>'
                + '<div class="empty-state-title">Sin variantes</div>'
                + '<div class="empty-state-sub">Prueba con otros filtros</div>';
            document.getElementById('variantesContenedor')?.appendChild(emptyState);
        }
        emptyState.style.display = hayGrupos ? 'none' : '';

        // Actualizar contador global
        const counter = document.getElementById('variantesCount');
        if (counter) {
            counter.textContent = visible === 0
                ? 'Sin variantes con los filtros actuales'
                : `${visible} variante${visible !== 1 ? 's' : ''} encontrada${visible !== 1 ? 's' : ''}`;
        }

        actualizarTagsActivos();
        actualizarBotLimpiar();
    }

    /* ═══════════════════════════════════════════════════════════
     *  FILTROS DE ATRIBUTO — DROPDOWN (valores disponibles)
     * ═══════════════════════════════════════════════════════════ */

    /**
     * Valores únicos disponibles para un campo,
     * aplicando los demás filtros activos y el término de búsqueda
     * (filtrado contextual como en nuevo_stock).
     */
    function valoresDisponibles(campo) {
        const chips = document.querySelectorAll('.variante-chip[data-color]');
        return [...new Set(
            [...chips].filter(chip => {
                const color  = chip.dataset.color  || '';
                const talla  = chip.dataset.talla  || '';
                const genero = chip.dataset.genero  || '';

                if (terminoBusqueda) {
                    const texto = norm([color, talla, genero].join(' '));
                    if (!terminoBusqueda.split(/\s+/).filter(Boolean).every(p => texto.includes(p))) return false;
                }
                for (const [k, val] of Object.entries(filtrosActivos)) {
                    if (k === campo) continue;
                    const chipVal = chip.dataset[k] || '';
                    if (val && chipVal !== val) return false;
                }
                return true;
            }).map(chip => chip.dataset[campo] || '')
                .filter(Boolean)
        )].sort();
    }

    function renderDropdownAttr(cfg) {
        const input   = document.getElementById(cfg.inputId);
        const dd      = document.getElementById(cfg.ddId);
        if (!input || !dd) return;

        const query   = norm(input.value.trim());
        const activo  = filtrosActivos[cfg.campo];
        const opciones = valoresDisponibles(cfg.campo).filter(v => norm(v).includes(query));

        if (!opciones.length) {
            dd.innerHTML = '<div class="ss-empty">Sin coincidencias</div>';
        } else {
            dd.innerHTML = opciones.map(val => {
                const esActivo = val === activo;
                return `<div class="ss-item ${esActivo ? 'active' : ''}"
                             onmousedown="aplicarFiltroAttr('${cfg.campo}', ${JSON.stringify(escHtml(val))})">
                            <span class="ss-modelo">${marcar(val, input.value.trim())}</span>
                            ${esActivo
                    ? '<svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" style="margin-left:auto;flex-shrink:0"><polyline points="20 6 9 17 4 12"/></svg>'
                    : ''}
                        </div>`;
            }).join('');
        }
        dd.classList.add('open');
    }

    function cerrarTodosDropdowns() {
        ATTRS.forEach(cfg => document.getElementById(cfg.ddId)?.classList.remove('open'));
    }

    /* ── Callbacks expuestos al HTML ── */

    window.onAttrInput = function (input, campo) {
        const cfg = ATTRS.find(a => a.campo === campo);
        if (!cfg) return;
        if (filtrosActivos[campo] && input.value.trim() !== filtrosActivos[campo]) {
            filtrosActivos[campo] = '';
            input.classList.remove('filtro-activo');
            aplicarFiltros();
        }
        document.getElementById(cfg.clearId)?.classList.toggle('visible', input.value.length > 0);
        renderDropdownAttr(cfg);
    };

    window.onAttrFocus = function (input, campo) {
        cerrarTodosDropdowns();
        const cfg = ATTRS.find(a => a.campo === campo);
        if (cfg) renderDropdownAttr(cfg);
    };

    window.onAttrBlur = function (campo) {
        setTimeout(() => {
            const cfg   = ATTRS.find(a => a.campo === campo);
            if (!cfg) return;
            document.getElementById(cfg.ddId)?.classList.remove('open');
            const input = document.getElementById(cfg.inputId);
            if (!input) return;
            input.value = filtrosActivos[campo] || '';
            if (!filtrosActivos[campo]) {
                document.getElementById(cfg.clearId)?.classList.remove('visible');
            }
        }, 150);
    };

    window.aplicarFiltroAttr = function (campo, valor) {
        filtrosActivos[campo] = valor;
        const cfg   = ATTRS.find(a => a.campo === campo);
        const input = cfg ? document.getElementById(cfg.inputId) : null;
        if (input) { input.value = valor; input.classList.add('filtro-activo'); }
        document.getElementById(cfg?.clearId)?.classList.add('visible');
        document.getElementById(cfg?.ddId)?.classList.remove('open');
        aplicarFiltros();
        input?.focus();
    };

    window.limpiarFiltroAttr = function (campo) {
        filtrosActivos[campo] = '';
        const cfg   = ATTRS.find(a => a.campo === campo);
        const input = cfg ? document.getElementById(cfg.inputId) : null;
        if (input) { input.value = ''; input.classList.remove('filtro-activo'); }
        document.getElementById(cfg?.clearId)?.classList.remove('visible');
        aplicarFiltros();
        input?.focus();
    };

    /* ═══════════════════════════════════════════════════════════
     *  LIMPIAR TODO
     * ═══════════════════════════════════════════════════════════ */
    window.limpiarTodosFiltros = function () {
        terminoBusqueda = '';
        const inp = document.getElementById('nsSearchInput');
        if (inp) inp.value = '';
        document.getElementById('nsSearchClear')?.classList.remove('visible');

        ATTRS.forEach(cfg => {
            filtrosActivos[cfg.campo] = '';
            const input = document.getElementById(cfg.inputId);
            if (input) { input.value = ''; input.classList.remove('filtro-activo'); }
            document.getElementById(cfg.clearId)?.classList.remove('visible');
        });
        aplicarFiltros();
    };

    /* ═══════════════════════════════════════════════════════════
     *  TAGS DE FILTROS ACTIVOS (renderizado JS)
     * ═══════════════════════════════════════════════════════════ */
    function actualizarTagsActivos() {
        const container = document.getElementById('nsActiveTags');
        if (!container) return;

        const entradas = Object.entries(filtrosActivos).filter(([, v]) => v);
        if (terminoBusqueda) entradas.push(['_busqueda', terminoBusqueda]);

        container.innerHTML = entradas.map(([campo, val]) => `
            <span class="tag tag-blue">
                ${escHtml(LABELS[campo])}: <strong>${escHtml(val)}</strong>
                <button type="button" class="tag-remove" onclick="quitarTag('${campo}')">×</button>
            </span>`).join('');
    }

    window.quitarTag = function (campo) {
        if (campo === '_busqueda') {
            terminoBusqueda = '';
            const inp = document.getElementById('nsSearchInput');
            if (inp) inp.value = '';
            document.getElementById('nsSearchClear')?.classList.remove('visible');
            aplicarFiltros();
        } else {
            limpiarFiltroAttr(campo);
        }
    };

    function actualizarBotLimpiar() {
        const hayFiltros = terminoBusqueda || Object.values(filtrosActivos).some(v => v);
        document.getElementById('nsClearAll')?.classList.toggle('visible', hayFiltros);
    }

    /* ═══════════════════════════════════════════════════════════
     *  BUSCADOR DE TEXTO LIBRE
     * ═══════════════════════════════════════════════════════════ */
    (function initSearch() {
        const inp = document.getElementById('nsSearchInput');
        const clr = document.getElementById('nsSearchClear');
        if (!inp) return;

        inp.addEventListener('input', function () {
            terminoBusqueda = norm(this.value.trim());
            clr?.classList.toggle('visible', this.value.length > 0);
            aplicarFiltros();
        });

        clr?.addEventListener('click', function () {
            inp.value      = '';
            terminoBusqueda = '';
            clr.classList.remove('visible');
            aplicarFiltros();
            inp.focus();
        });
    })();

    /* ═══════════════════════════════════════════════════════════
     *  CERRAR DROPDOWNS AL HACER CLIC FUERA
     * ═══════════════════════════════════════════════════════════ */
    document.addEventListener('click', function (e) {
        if (!e.target.closest('.searchable-select-wrapper')) {
            cerrarTodosDropdowns();
        }
    });

    /* ═══════════════════════════════════════════════════════════
     *  INICIALIZACIÓN
     * ═══════════════════════════════════════════════════════════ */
    aplicarFiltros();

})();