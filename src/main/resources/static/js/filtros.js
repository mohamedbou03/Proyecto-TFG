/**
 * filtros.js — Módulo UNIFICADO de filtrado server‑side
 *
 * REQUIERE: window.FILTROS_CONFIG definido antes de cargar este script.
 *
 * CONFIGURACIÓN MÍNIMA:
 *   window.FILTROS_CONFIG = {
 *     formId : 'filterForm',
 *     data   : { campo1: [], campo2: [] },   // listas para cada dropdown
 *     attrs  : [                             // definición de cada filtro
 *       { campo:'modelo', inputId:'inputModelo', ddId:'ddModelo',
 *         clearId:'clearModelo', hiddenId:'hModelo', label:'Modelo' }
 *     ]
 *   };
 *
 * FUNCIONES GLOBALES EXPUESTAS:
 *   onAttrInput(input, campo)   → oninput del input
 *   onAttrFocus(input, campo)   → onfocus
 *   onAttrBlur(campo)           → onblur
 *   aplicarFiltroAttr(campo, valor) → selecciona ítem del dropdown
 *   limpiarFiltroAttr(campo)    → limpia un filtro individual
 *   limpiarTodosFiltros()       → limpia todos los filtros y búsqueda
 *   removeTagFiltro(campo)      → elimina un filtro desde un tag
 *   removeTagFromElement(btn)   → obtiene el campo del atributo data‑filtro
 */
(function() {
    'use strict';

    const CONFIG = window.FILTROS_CONFIG;
    if (!CONFIG || !Array.isArray(CONFIG.attrs)) {
        console.warn('[filtros] window.FILTROS_CONFIG no definido o inválido.');
        return;
    }

    const form = document.getElementById(CONFIG.formId || 'filterForm');
    const ATTRS = CONFIG.attrs;
    const DATA = CONFIG.data || {};

    // Estado: valores actuales de los filtros (leídos desde hidden fields)
    const filtrosActivos = {};
    ATTRS.forEach(cfg => {
        const hidden = cfg.hiddenId ? document.getElementById(cfg.hiddenId) : null;
        filtrosActivos[cfg.campo] = hidden?.value || '';
    });

    // ── Utilidades ─────────────────────────────────────────────
    function norm(str) {
        return (str || '').toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '');
    }
    function escHtml(s) {
        return String(s || '').replace(/&/g, '&amp;').replace(/</g, '&lt;')
            .replace(/>/g, '&gt;').replace(/"/g, '&quot;');
    }
    function marcar(texto, q) {
        if (!q) return escHtml(texto);
        const i = texto.toLowerCase().indexOf(q.toLowerCase());
        if (i === -1) return escHtml(texto);
        return escHtml(texto.slice(0, i)) + '<mark>' + escHtml(texto.slice(i, i + q.length)) + '</mark>' + escHtml(texto.slice(i + q.length));
    }

    // ── Renderizado de dropdown ───────────────────────────────
    function renderDropdownAttr(cfg) {
        const input = document.getElementById(cfg.inputId);
        const dd = document.getElementById(cfg.ddId);
        if (!input || !dd) return;

        const query = norm(input.value.trim());
        const activo = filtrosActivos[cfg.campo] || '';
        const lista = DATA[cfg.campo] || [];
        const opciones = query ? lista.filter(v => norm(v).includes(query)) : lista;

        if (!opciones.length) {
            dd.innerHTML = '<div class="ss-empty">Sin coincidencias</div>';
        } else {
            dd.innerHTML = opciones.map(val => {
                const esActivo = val === activo;
                return `<div class="ss-item ${esActivo ? 'active' : ''}"
                             onmousedown="aplicarFiltroAttr('${cfg.campo}', ${JSON.stringify(escHtml(val))})">
                            <span class="ss-modelo">${marcar(val, input.value.trim())}</span>
                            ${esActivo ? '<svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" style="margin-left:auto;flex-shrink:0"><polyline points="20 6 9 17 4 12"/></svg>' : ''}
                        </div>`;
            }).join('');
        }
        dd.classList.add('open');
    }

    function cerrarTodosDropdowns() {
        ATTRS.forEach(cfg => document.getElementById(cfg.ddId)?.classList.remove('open'));
    }

    // ── Callbacks globales ────────────────────────────────────
    window.onAttrInput = function(input, campo) {
        const cfg = ATTRS.find(a => a.campo === campo);
        if (!cfg) return;
        if (filtrosActivos[campo] && input.value.trim() !== filtrosActivos[campo]) {
            filtrosActivos[campo] = '';
            const hidden = document.getElementById(cfg.hiddenId);
            if (hidden) hidden.value = '';
            input.classList.remove('filtro-activo');
        }
        document.getElementById(cfg.clearId)?.classList.toggle('visible', input.value.length > 0);
        renderDropdownAttr(cfg);
    };

    window.onAttrFocus = function(input, campo) {
        cerrarTodosDropdowns();
        const cfg = ATTRS.find(a => a.campo === campo);
        if (cfg) renderDropdownAttr(cfg);
    };

    window.onAttrBlur = function(campo) {
        setTimeout(() => {
            const cfg = ATTRS.find(a => a.campo === campo);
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

    window.aplicarFiltroAttr = function(campo, valor) {
        filtrosActivos[campo] = valor;
        const cfg = ATTRS.find(a => a.campo === campo);
        const input = cfg ? document.getElementById(cfg.inputId) : null;
        const hidden = cfg?.hiddenId ? document.getElementById(cfg.hiddenId) : null;
        if (input) { input.value = valor; input.classList.add('filtro-activo'); }
        if (hidden) hidden.value = valor;
        document.getElementById(cfg?.clearId)?.classList.add('visible');
        document.getElementById(cfg?.ddId)?.classList.remove('open');
        form.submit();
    };

    window.limpiarFiltroAttr = function(campo) {
        filtrosActivos[campo] = '';
        const cfg = ATTRS.find(a => a.campo === campo);
        const input = cfg ? document.getElementById(cfg.inputId) : null;
        const hidden = cfg?.hiddenId ? document.getElementById(cfg.hiddenId) : null;
        if (input) { input.value = ''; input.classList.remove('filtro-activo'); }
        if (hidden) hidden.value = '';
        document.getElementById(cfg?.clearId)?.classList.remove('visible');
        form.submit();
    };

    // Elimina un filtro desde un tag (por nombre de campo)
    window.removeTagFiltro = function(campo) {
        window.limpiarFiltroAttr(campo);
    };

    // Elimina un filtro desde un botón que tiene el atributo data-filtro
    window.removeTagFromElement = function(btn) {
        const tag = btn.closest('[data-filtro]');
        const filtro = tag?.getAttribute('data-filtro');
        if (filtro) window.limpiarFiltroAttr(filtro);
    };

    // Limpiar todos los filtros + búsqueda libre
    window.limpiarTodosFiltros = function() {
        const inp = document.getElementById('nsSearchInput');
        if (inp) inp.value = '';
        document.getElementById('nsSearchClear')?.classList.remove('visible');

        ATTRS.forEach(cfg => {
            filtrosActivos[cfg.campo] = '';
            const input = document.getElementById(cfg.inputId);
            const hidden = cfg.hiddenId ? document.getElementById(cfg.hiddenId) : null;
            if (input) { input.value = ''; input.classList.remove('filtro-activo'); }
            if (hidden) hidden.value = '';
            document.getElementById(cfg.clearId)?.classList.remove('visible');
        });
        form.submit();
    };

    // ── Búsqueda de texto libre (nsSearchInput) ───────────────
    (function initSearch() {
        const inp = document.getElementById('nsSearchInput');
        const clr = document.getElementById('nsSearchClear');
        if (!inp) return;
        clr?.classList.toggle('visible', inp.value.length > 0);
        inp.addEventListener('input', function() {
            clr?.classList.toggle('visible', this.value.length > 0);
        });
        clr?.addEventListener('click', function() {
            inp.value = '';
            clr.classList.remove('visible');
            inp.focus();
            form.submit();
        });
        inp.addEventListener('keydown', e => {
            if (e.key === 'Enter') { e.preventDefault(); form.submit(); }
        });
    })();

    // ── Cerrar dropdowns al clic fuera ────────────────────────
    document.addEventListener('click', function(e) {
        if (!e.target.closest('.searchable-select-wrapper')) {
            cerrarTodosDropdowns();
        }
    });

    // ── Inicialización: sincronizar inputs con filtros activos ─
    (function init() {
        ATTRS.forEach(cfg => {
            const val = filtrosActivos[cfg.campo] || '';
            const input = document.getElementById(cfg.inputId);
            const clr = document.getElementById(cfg.clearId);
            if (!input) return;
            if (val) {
                input.value = val;
                input.classList.add('filtro-activo');
                clr?.classList.add('visible');
            }
        });
        const hayFiltros = Object.values(filtrosActivos).some(v => v) || !!document.getElementById('nsSearchInput')?.value;
        document.getElementById('nsClearAll')?.classList.toggle('visible', hayFiltros);
    })();
})();