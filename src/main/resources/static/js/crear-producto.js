/**
 * crear-producto.js
 * Instancia los campos de autocompletado del formulario de Producto
 * (crear_producto.html y editar_producto.html).
 *
 * Requiere: searchable-field.js cargado antes.
 */
(function () {

    const sfCategoria = new SearchableField({
        inputId:    'categoriaInput',     clearBtnId: 'categoriaInputClear',
        hiddenId:   'categoriaHidden',    dropdownId: 'categoriaDropdown',
        url:        '/admin/productos/buscar/categorias',
        prop:       'nombreCategoria',    allowCreate: true, required: true
    });

    const sfModelo = new SearchableField({
        inputId:    'modeloInput',        clearBtnId: 'modeloInputClear',
        hiddenId:   'modeloHidden',       dropdownId: 'modeloDropdown',
        url:        '/admin/productos/buscar/modelos',
        prop:       'nombreModelo',       allowCreate: true, required: true
    });

    const sfGenero = new SearchableField({
        inputId:    'generoInput',        clearBtnId: 'generoInputClear',
        hiddenId:   'generoHidden',       dropdownId: 'generoDropdown',
        url:        '/admin/productos/buscar/generos',
        prop:       'nombreGenero',       allowCreate: true, required: true
    });

    const sfSubcategoria = new SearchableField({
        inputId:    'subcategoriaInput',  clearBtnId: 'subcategoriaInputClear',
        hiddenId:   'subcategoriaHidden', dropdownId: 'subcategoriaDropdown',
        url:        '/admin/productos/buscar/subcategorias',
        prop:       'nombreSubcategoria', allowCreate: true, required: false
    });

    /* ── Limpiar borde de error al escribir ──────────────────────── */
    ['categoriaInput', 'modeloInput', 'generoInput', 'subcategoriaInput'].forEach(id => {
        document.getElementById(id).addEventListener('input', function () {
            this.style.borderColor = '';
            this.style.boxShadow   = '';
        });
    });

    /* ── Validación al enviar ────────────────────────────────────── */
    window.validarFormulario = function () {
        // Si el usuario escribió algo sin seleccionar, aceptar lo escrito
        [sfCategoria, sfModelo, sfGenero, sfSubcategoria].forEach(sf => {
            if (sf.input.value.trim() && !sf.hidden.value) {
                sf.hidden.value = sf.input.value.trim();
            }
        });

        const obligatorios = [
            { sf: sfCategoria, label: 'Categoría' },
            { sf: sfModelo,    label: 'Modelo'    },
            { sf: sfGenero,    label: 'Género'    },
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
