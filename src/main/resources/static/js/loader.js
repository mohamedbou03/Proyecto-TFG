document.addEventListener("DOMContentLoaded", function () {

    const loader = document.getElementById('loader-container');

    // Thymeleaf convierte th:action → action en el HTML renderizado,
    // así que seleccionamos por el atributo action real.
    const forms = document.querySelectorAll('form[action*="/subir"]');

    forms.forEach(function (form) {
        form.addEventListener('submit', function () {

            // Solo mostramos el loader si hay un archivo seleccionado
            const fileInput = form.querySelector('input[type="file"]');
            if (fileInput && fileInput.files.length > 0) {

                loader.style.setProperty('display', 'flex', 'important');

                // Desactivamos el botón para evitar doble envío
                const submitBtn = form.querySelector('button[type="submit"]');
                if (submitBtn) {
                    submitBtn.disabled = true;
                    submitBtn.style.opacity = '0.6';
                }
            }
        });
    });
});