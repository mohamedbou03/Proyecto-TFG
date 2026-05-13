/**
 * searchable-field.js
 * Componente de input con autocompletado y creación dinámica.
 * Reutilizado en: crear_producto, editar_producto,
 *                 crear_productovariante, editar_productovariante,
 *                 confirmacion_normalizacion (con localData)
 *
 * Depende de clases CSS en admin.css:
 *   .searchable-select-wrapper  .searchable-dropdown  .open
 *   .ss-item  .ss-new  .ss-focused  .ss-empty  .ss-icono  .ss-modelo
 *   .ss-loading  .ss-clear
 */
class SearchableField {
    constructor(cfg) {
        this.input       = document.getElementById(cfg.inputId);
        this.clearBtn    = document.getElementById(cfg.clearBtnId);
        this.hidden      = document.getElementById(cfg.hiddenId);
        this.dropdown    = document.getElementById(cfg.dropdownId);
        this.url         = cfg.url || null;
        this.prop        = cfg.prop || 'nombre';
        this.allowCreate = cfg.allowCreate !== false;
        this.required    = cfg.required || false;

        // ---- NUEVO: soporte de datos locales ----
        /** @type {Array|null} */
        this.localData = cfg.localData || null;   // array de strings (o array de objetos con [prop])

        this._focusIdx = -1;
        this._items    = [];
        this._timer    = null;
        this._open     = false;

        this._syncClear();
        this._bind();
    }

    _bind() {
        this.input.addEventListener('input', () => {
            this._syncClear();
            clearTimeout(this._timer);
            this._timer = setTimeout(() => this._search(this.input.value.trim()), 200); // un poco más rápido en local
        });

        this.input.addEventListener('focus', () => {
            this._search(this.input.value.trim());
        });

        this.input.addEventListener('keydown', e => {
            if (!this._open) return;
            if      (e.key === 'ArrowDown') { e.preventDefault(); this._moveFocus(1);  }
            else if (e.key === 'ArrowUp')   { e.preventDefault(); this._moveFocus(-1); }
            else if (e.key === 'Enter')     { e.preventDefault(); this._selectFocused(); }
            else if (e.key === 'Escape' || e.key === 'Tab') { this._close(); }
        });

        this.clearBtn.addEventListener('mousedown', e => {
            e.preventDefault();
            this._clear();
        });

        document.addEventListener('click', e => {
            if (!this.input.contains(e.target) && !this.dropdown.contains(e.target)) {
                this._close();
            }
        });
    }

    async _search(q) {
        if (this.localData) {
            // ---- BÚSQUEDA LOCAL ----
            this._searchLocal(q);
            return;
        }

        // ---- BÚSQUEDA REMOTA ----
        const wrap = this.input.parentElement;
        wrap.classList.add('ss-loading');
        try {
            const res   = await fetch(`${this.url}?q=${encodeURIComponent(q || '')}`);
            const items = await res.json();
            this._render(items, q);
        } catch {
            this._render([], q);
        } finally {
            wrap.classList.remove('ss-loading');
        }
    }

    /**
     * Búsqueda local: filtra el array de strings u objetos según q.
     */
    _searchLocal(q) {
        // Convertir a array de objetos con la propiedad uniforme si son strings
        let source = [];
        if (this.localData) {
            source = this.localData.map(item => {
                if (typeof item === 'string') {
                    return { [this.prop]: item };
                }
                return item; // ya es un objeto
            });
        }

        // Filtrar
        let filtered = source;
        if (q) {
            const qNorm = q.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '');
            filtered = source.filter(item => {
                const val = item[this.prop] || '';
                const valNorm = val.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '');
                return valNorm.includes(qNorm);
            });
        }

        // Ordenar: primero los que empiezan por q
        if (q) {
            const qNorm = q.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '');
            const norm = s => (s || '').toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '');
            filtered.sort((a, b) => {
                const na = norm(a[this.prop] || '');
                const nb = norm(b[this.prop] || '');
                const startsA = na.startsWith(qNorm) ? 0 : 1;
                const startsB = nb.startsWith(qNorm) ? 0 : 1;
                return startsA - startsB || na.localeCompare(nb);
            });
        } else {
            filtered.sort((a, b) => (a[this.prop] || '').localeCompare(b[this.prop] || ''));
        }

        this._render(filtered, q);
    }

    _render(items, q) {
        this._focusIdx = -1;
        this._items    = [];

        const norm  = s => (s || '').toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '');
        const normQ = norm(q);

        // items ya vienen ordenados de _search o _searchLocal
        const exactMatch = items.some(i => norm(i[this.prop] || '') === normQ);
        let html = '';

        if (!items.length && !q) {
            html = '<div class="ss-empty">Empieza a escribir para buscar…</div>';
        } else if (!items.length) {
            html = this.allowCreate && q
                ? this._tplNew(q)
                : `<div class="ss-empty">Sin resultados para "<strong>${this._esc(q)}</strong>"</div>`;
        } else {
            items.forEach((item, idx) => {
                const val = item[this.prop] || '';
                html += `<div class="ss-item" role="option" data-idx="${idx}">
                             <span class="ss-modelo">${this._highlight(val, q)}</span>
                         </div>`;
                this._items.push(val);
            });
            if (this.allowCreate && q && !exactMatch) {
                html += this._tplNew(q);
                this._items.push('__new__:' + q);
            }
        }

        this.dropdown.innerHTML = html;

        this.dropdown.querySelectorAll('.ss-item:not(.ss-new)').forEach(el => {
            el.addEventListener('click', () => this._selectByIdx(+el.dataset.idx));
        });
        const newEl = this.dropdown.querySelector('.ss-item.ss-new');
        if (newEl) newEl.addEventListener('click', () => this._selectNew(q));

        this._open = true;
        this.dropdown.classList.add('open');
        this.input.setAttribute('aria-expanded', 'true');
    }

    _tplNew(q) {
        return `<div class="ss-item ss-new" role="option">
                    <span class="ss-icono">✨</span>
                    <span class="ss-modelo">Crear nuevo: <strong>${this._esc(q)}</strong></span>
                </div>`;
    }

    _highlight(text, q) {
        if (!q) return this._esc(text);
        const idx = text.toLowerCase().indexOf(q.toLowerCase());
        if (idx === -1) return this._esc(text);
        return this._esc(text.slice(0, idx))
            + `<mark>${this._esc(text.slice(idx, idx + q.length))}</mark>`
            + this._esc(text.slice(idx + q.length));
    }

    _moveFocus(dir) {
        const els = [...this.dropdown.querySelectorAll('.ss-item')];
        if (!els.length) return;
        els.forEach(e => e.classList.remove('ss-focused'));
        this._focusIdx = Math.max(0, Math.min(els.length - 1, this._focusIdx + dir));
        els[this._focusIdx].classList.add('ss-focused');
        els[this._focusIdx].scrollIntoView({ block: 'nearest' });
    }

    _selectFocused() {
        const els = [...this.dropdown.querySelectorAll('.ss-item')];
        if (this._focusIdx < 0 || this._focusIdx >= els.length) return;
        const el = els[this._focusIdx];
        el.classList.contains('ss-new')
            ? this._selectNew(this.input.value.trim())
            : this._selectByIdx(+el.dataset.idx);
    }

    _selectByIdx(idx) {
        const val = this._items[idx];
        if (val === undefined) return;
        this.input.value  = val;
        this.hidden.value = val;
        this.input.style.borderColor = '';
        this.input.style.boxShadow   = '';
        this._syncClear();
        this._close();
    }

    _selectNew(q) {
        this.input.value  = q;
        this.hidden.value = q;
        this.input.style.borderColor = 'var(--blue)';
        this.input.style.boxShadow   = '0 0 0 3px var(--blue-light)';
        this._syncClear();
        this._close();
    }

    _clear() {
        this.input.value  = '';
        this.hidden.value = '';
        this.input.style.borderColor = '';
        this.input.style.boxShadow   = '';
        this._syncClear();
        this._close();
        this.input.focus();
    }

    _syncClear() {
        this.clearBtn.classList.toggle('visible', this.input.value.length > 0);
    }

    _close() {
        this._open     = false;
        this._focusIdx = -1;
        this.dropdown.classList.remove('open');
        this.input.setAttribute('aria-expanded', 'false');
        this.dropdown.querySelectorAll('.ss-item').forEach(e => e.classList.remove('ss-focused'));
    }

    getValue() { return this.hidden.value; }

    _esc(s) {
        return String(s || '')
            .replace(/&/g, '&amp;').replace(/</g, '&lt;')
            .replace(/>/g, '&gt;').replace(/"/g, '&quot;');
    }
}