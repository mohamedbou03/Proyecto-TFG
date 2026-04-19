/**
 * nuevo_stock.js
 * Lógica de búsqueda y selección de variante para crear stock.
 *
 * Requiere: VARIANTES_DATA inyectado por Thymeleaf antes de este script.
 *
 * Clases CSS usadas:
 *  - Del HTML/admin.css: .searchable-dropdown (.open), .ss-item (.active),
 *    .ss-empty, .ss-grupo-label, .variante-row (.seleccionada), .variante-row-info,
 *    .pill-*, .mono, .btn .btn-ghost .btn-sm, .tag .tag-blue .tag-remove,
 *    .empty-state, .empty-state-title, .empty-state-sub
 *  - Propias de la vista: .ns-search-clear (.visible), .ns-clear-all (.visible),
 *    .ss-clear-btn (.visible), .ss-input (.filtro-activo)
 */
(function () {

    /* ═══════════════════════════════════════════════════════════
     *  ESTADO
     * ═══════════════════════════════════════════════════════════ */
    let varianteSeleccionada = null;
    let terminoBusqueda      = '';

    const filtrosActivos = {
        modelo:    '',
        categoria: '',
        color:     '',
        talla:     '',
        genero:    ''
    };

    // Configuración de cada filtro de atributo
    const ATTRS = [
        { campo: 'modelo',    inputId: 'inputModelo',    ddId: 'ddModelo',    clearId: 'clearModelo'    },
        { campo: 'categoria', inputId: 'inputCategoria', ddId: 'ddCategoria', clearId: 'clearCategoria' },
        { campo: 'color',     inputId: 'inputColor',     ddId: 'ddColor',     clearId: 'clearColor'     },
        { campo: 'talla',     inputId: 'inputTalla',     ddId: 'ddTalla',     clearId: 'clearTalla'     },
        { campo: 'genero',    inputId: 'inputGenero',    ddId: 'ddGenero',    clearId: 'clearGenero'    }
    ];

    const LABELS = {
        modelo: 'Modelo', categoria: 'Categoría', color: 'Color',
        talla: 'Talla', genero: 'Género', _busqueda: 'Búsqueda'
    };

    /* ═══════════════════════════════════════════════════════════
     *  UTILIDADES
     * ═══════════════════════════════════════════════════════════ */
    function norm(str) {
        return (str || '').toLowerCase()
            .normalize('NFD').replace(/[\u0300-\u036f]/g, '');
    }

    function escHtml(s) {
        return String(s || '')
            .replace(/&/g, '&amp;').replace(/</g, '&lt;')
            .replace(/>/g, '&gt;').replace(/"/g, '&quot;');
    }

    /* ═══════════════════════════════════════════════════════════
     *  FILTROS DE ATRIBUTO — INPUT + DROPDOWN
     * ═══════════════════════════════════════════════════════════ */

    /**
     * Valores únicos disponibles para un campo, aplicando todos los demás
     * filtros activos y el término de búsqueda libre (filtrado contextual).
     */
    function valoresDisponibles(campo) {
        return [...new Set(
            VARIANTES_DATA.filter(v => {
                if (terminoBusqueda) {
                    const texto = norm([v.modelo, v.categoria, v.color, v.talla, v.genero].join(' '));
                    if (!terminoBusqueda.split(/\s+/).filter(Boolean).every(p => texto.includes(p))) return false;
                }
                for (const [k, val] of Object.entries(filtrosActivos)) {
                    if (k === campo) continue;
                    if (val && v[k] !== val) return false;
                }
                return true;
            }).map(v => v[campo])
        )].sort();
    }

    /**
     * Renderiza el dropdown de un atributo.
     * Usa .searchable-dropdown y .open de admin.css,
     * .ss-item, .ss-item.active y .ss-empty también de admin.css.
     */
    function renderDropdownAttr(cfg) {
        const input = document.getElementById(cfg.inputId);
        const dd    = document.getElementById(cfg.ddId);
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
                             onmousedown="aplicarFiltroAttr('${cfg.campo}', ${JSON.stringify(val)})">
                            <span class="ss-modelo">${escHtml(val)}</span>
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
        // Si el usuario borra texto cuando hay un filtro aplicado, limpiarlo
        if (filtrosActivos[campo] && input.value.trim() !== filtrosActivos[campo]) {
            filtrosActivos[campo] = '';
            input.classList.remove('filtro-activo');
            if (varianteSeleccionada) cancelarSeleccion();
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
        // Esperar a que onmousedown del item se ejecute antes de cerrar
        setTimeout(() => {
            const cfg   = ATTRS.find(a => a.campo === campo);
            if (!cfg) return;
            document.getElementById(cfg.ddId)?.classList.remove('open');
            const input = document.getElementById(cfg.inputId);
            if (!input) return;
            // Restaurar el valor aplicado (o vaciar si no hay filtro)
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
        if (input) {
            input.value = valor;
            input.classList.add('filtro-activo');
            document.getElementById(cfg.clearId)?.classList.add('visible');
        }
        document.getElementById(cfg?.ddId)?.classList.remove('open');
        if (varianteSeleccionada) cancelarSeleccion();
        aplicarFiltros();
    };

    window.limpiarFiltroAttr = function (campo) {
        filtrosActivos[campo] = '';
        const cfg   = ATTRS.find(a => a.campo === campo);
        const input = cfg ? document.getElementById(cfg.inputId) : null;
        if (input) {
            input.value = '';
            input.classList.remove('filtro-activo');
            document.getElementById(cfg.clearId)?.classList.remove('visible');
        }
        if (varianteSeleccionada) cancelarSeleccion();
        aplicarFiltros();
        input?.focus();
    };

    /* ═══════════════════════════════════════════════════════════
     *  FILTRADO PRINCIPAL
     * ═══════════════════════════════════════════════════════════ */
    function aplicarFiltros() {
        const filtradas = VARIANTES_DATA.filter(v => {
            if (terminoBusqueda) {
                const texto = norm([v.modelo, v.categoria, v.color, v.talla, v.genero].join(' '));
                if (!terminoBusqueda.split(/\s+/).filter(Boolean).every(p => texto.includes(p))) return false;
            }
            for (const [campo, val] of Object.entries(filtrosActivos)) {
                if (val && v[campo] !== val) return false;
            }
            return true;
        });
        renderLista(filtradas);
        actualizarTagsActivos();
        actualizarBotLimpiar();
    }

    /* ═══════════════════════════════════════════════════════════
     *  RENDER DE LA LISTA DE VARIANTES
     * ═══════════════════════════════════════════════════════════ */
    function renderLista(variantes) {
        const lista = document.getElementById('variantesLista');
        const count = document.getElementById('nsCount');
        if (!lista) return;

        const total = variantes.length;
        count.textContent = `${total} variante${total !== 1 ? 's' : ''} encontrada${total !== 1 ? 's' : ''}`;

        if (!total) {
            // Usa clases .empty-state de admin.css
            lista.innerHTML = `
                <div class="empty-state">
                    <svg class="empty-state-icon" width="36" height="36" viewBox="0 0 24 24"
                         fill="none" stroke="currentColor" stroke-width="1.5">
                        <circle cx="11" cy="11" r="8"/><path d="m21 21-4.35-4.35"/>
                    </svg>
                    <div class="empty-state-title">Sin variantes</div>
                    <div class="empty-state-sub">Prueba con otros filtros</div>
                </div>`;
            return;
        }

        // Usa clases .variante-row, .variante-row-info, .seleccionada,
        // .pill-*, .mono, .btn, .btn-ghost, .btn-sm de admin.css
        lista.innerHTML = variantes.map(v => {
            const esSeleccionada = varianteSeleccionada?.id === v.id;
            return `
            <div class="variante-row ${esSeleccionada ? 'seleccionada' : ''}" data-id="${v.id}">
                <div class="variante-row-info">
                    <span class="pill pill-cat">${escHtml(v.categoria)}</span>
                    <strong class="mono">${escHtml(v.modelo)}</strong>
                    <span class="pill pill-color">${escHtml(v.color)}</span>
                    <span class="pill pill-talla">${escHtml(v.talla)}</span>
                    <span class="pill pill-genero">${escHtml(v.genero)}</span>
                </div>
                <span class="btn btn-ghost btn-sm" style="flex-shrink:0; pointer-events:none;">
                    ${esSeleccionada
                ? '<svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="20 6 9 17 4 12"/></svg> Seleccionada'
                : 'Seleccionar'}
                </span>
            </div>`;
        }).join('');

        // Delegación de eventos segura con data-id
        lista.querySelectorAll('.variante-row[data-id]').forEach(row => {
            row.addEventListener('click', function () {
                const id = parseInt(this.getAttribute('data-id'), 10);
                const variante = VARIANTES_DATA.find(v => v.id === id);
                if (variante) seleccionarVariante(variante);
            });
        });
    }

    /* ═══════════════════════════════════════════════════════════
     *  SELECCIÓN DE VARIANTE
     * ═══════════════════════════════════════════════════════════ */
    window.seleccionarVariante = function (variante) {
        varianteSeleccionada = variante;

        const panel = document.getElementById('stockFormPanel');
        panel.classList.add('visible');

        document.getElementById('varianteIdInput').value = variante.id;

        // Usa clases .pill-* de admin.css dentro de .variante-seleccionada-info
        document.getElementById('varianteSeleccionadaInfo').innerHTML = `
            <span class="pill pill-cat">${escHtml(variante.categoria)}</span>
            <strong class="mono">${escHtml(variante.modelo)}</strong>
            <span class="pill pill-color">${escHtml(variante.color)}</span>
            <span class="pill pill-talla">${escHtml(variante.talla)}</span>
            <span class="pill pill-genero">${escHtml(variante.genero)}</span>`;

        ocultarValidacion();
        aplicarFiltros(); // re-renderizar para marcar la fila como seleccionada
        panel.scrollIntoView({ behavior: 'smooth', block: 'start' });
    };

    window.cancelarSeleccion = function () {
        varianteSeleccionada = null;
        document.getElementById('stockFormPanel')?.classList.remove('visible');
        document.getElementById('varianteIdInput').value = '';
        document.getElementById('varianteSeleccionadaInfo').innerHTML = '';
        ocultarValidacion();
        aplicarFiltros();
    };

    /* ═══════════════════════════════════════════════════════════
     *  LIMPIAR TODOS LOS FILTROS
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

        if (varianteSeleccionada) cancelarSeleccion();
        aplicarFiltros();
    };

    /* ═══════════════════════════════════════════════════════════
     *  TAGS DE FILTROS ACTIVOS
     *  Usa .active-tags, .tag, .tag-blue, .tag-remove de admin.css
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
            if (varianteSeleccionada) cancelarSeleccion();
            aplicarFiltros();
        } else {
            limpiarFiltroAttr(campo); // ya llama a aplicarFiltros internamente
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
            if (varianteSeleccionada) cancelarSeleccion();
            aplicarFiltros();
        });

        clr?.addEventListener('click', function () {
            inp.value = '';
            terminoBusqueda = '';
            clr.classList.remove('visible');
            if (varianteSeleccionada) cancelarSeleccion();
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
     *  VALIDACIÓN DEL FORMULARIO
     * ═══════════════════════════════════════════════════════════ */
    function mostrarValidacion(msg) {
        const el  = document.getElementById('validacionMsg');
        const txt = document.getElementById('validacionTexto');
        if (el && txt) { txt.textContent = msg; el.style.display = 'flex'; }
    }

    function ocultarValidacion() {
        const el = document.getElementById('validacionMsg');
        if (el) el.style.display = 'none';
    }

    document.getElementById('formCrearStock')?.addEventListener('submit', function (e) {
        const varianteId = document.getElementById('varianteIdInput').value;
        const cantidad   = parseInt(document.getElementById('cantidad').value, 10);
        const minimo     = parseInt(document.getElementById('stockCritico').value, 10);

        if (!varianteId) {
            e.preventDefault();
            mostrarValidacion('Debes seleccionar una variante antes de continuar.');
            return;
        }
        if (isNaN(cantidad) || cantidad < 0) {
            e.preventDefault();
            mostrarValidacion('La cantidad inicial debe ser 0 o mayor.');
            return;
        }
        if (isNaN(minimo) || minimo < 0) {
            e.preventDefault();
            mostrarValidacion('El stock mínimo debe ser 0 o mayor.');
        }
    });

    /* ═══════════════════════════════════════════════════════════
     *  PRE-SELECCIÓN EN CASO DE ERROR (variante duplicada)
     * ═══════════════════════════════════════════════════════════ */
    (function preseleccionar() {
        const params     = new URLSearchParams(window.location.search);
        if (params.get('error') !== 'duplicado') return;
        const varianteId = parseInt(params.get('varianteId'), 10);
        if (!varianteId) return;

        setTimeout(() => {
            const row = document.querySelector(`.variante-row[data-id="${varianteId}"]`);
            if (row) {
                row.style.outline       = '2px solid var(--red)';
                row.style.outlineOffset = '-2px';
                row.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
            }
        }, 200);
    })();

    /* ═══════════════════════════════════════════════════════════
     *  INICIALIZACIÓN
     * ═══════════════════════════════════════════════════════════ */
    aplicarFiltros();

})();