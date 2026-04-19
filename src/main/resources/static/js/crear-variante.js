/**
 * crear-variante.js
 * Instancia los campos de autocompletado del formulario de ProductoVariante
 * (crear_productovariante.html y editar_productovariante.html).
 *
 * Requiere: searchable-field.js cargado antes.
 */
(function () {

    const sfColor = new SearchableField({
        inputId:    'colorInput',   clearBtnId: 'colorInputClear',
        hiddenId:   'colorHidden',  dropdownId: 'colorDropdown',
        url:        '/admin/productos/buscar/colores',
        prop:       'nombreColor',  allowCreate: true, required: true
    });

    const sfTalla = new SearchableField({
        inputId:    'tallaInput',   clearBtnId: 'tallaInputClear',
        hiddenId:   'tallaHidden',  dropdownId: 'tallaDropdown',
        url:        '/admin/productos/buscar/tallas',
        prop:       'nombreTalla',  allowCreate: true, required: true
    });

    /* ── Limpiar borde de error al escribir ──────────────────────── */
    ['colorInput', 'tallaInput'].forEach(id => {
        document.getElementById(id).addEventListener('input', function () {
            this.style.borderColor = '';
            this.style.boxShadow   = '';
        });
    });

    /* ── Validación al enviar ────────────────────────────────────── */
    window.validarFormulario = function () {
        [sfColor, sfTalla].forEach(sf => {
            if (sf.input.value.trim() && !sf.hidden.value) {
                sf.hidden.value = sf.input.value.trim();
            }
        });

        const obligatorios = [
            { sf: sfColor, label: 'Color' },
            { sf: sfTalla, label: 'Talla' },
        ];

        for (const { sf, label } of obligatorios) {
            if (!sf.getValue().trim()) {
                sf.input.focus();
                sf.input.style.borderColor = 'var(--red)';
                sf.input.style.boxShadow   = '0 0 0 3px var(--red-light)';
                alert(`El campo "${label}" es obligatorio.`);
                return false;
            }
        }
        return true;
    };

})();
