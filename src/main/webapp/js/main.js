(function () {
    'use strict';

    var CTX = (function () {
        /*  tomando como referencia la ruta del script actual, se calcula el context path. */
        var scripts = document.getElementsByTagName('script');
        var src = scripts[scripts.length - 1].src;
        return src.split('/js/main.js')[0];
    })();

    var csrfToken = (document.querySelector('meta[name="csrf-token"]') || {}).content || '';

    /* Menú Burger. */
    var toggle = document.getElementById('menu-toggle');
    var nav = document.getElementById('nav-principal');
    if (toggle && nav) {
        toggle.addEventListener('click', function () {
            var abierto = nav.classList.toggle('abierto');
            toggle.setAttribute('aria-expanded', abierto ? 'true' : 'false');
        });
        nav.querySelectorAll('a').forEach(function (a) {
            a.addEventListener('click', function () {
                nav.classList.remove('abierto');
                toggle.setAttribute('aria-expanded', 'false');
            });
        });
    }

    /* El header se achica un poco al hacer scroll, así el logo grande no le quita lugar al contenido. */
    var header = document.querySelector('.site-header');
    if (header) {
        var ajustarHeader = function () {
            header.classList.toggle('compacto', window.scrollY > 60);
        };
        ajustarHeader();
        window.addEventListener('scroll', ajustarHeader, {passive: true});
    }

    /* El natrón para volver hacia arriba. */
    var btnArriba = document.getElementById('btn-volver-arriba');
    if (btnArriba) {
        window.addEventListener('scroll', function () {
            btnArriba.classList.toggle('visible', window.scrollY > 400);
        });
        btnArriba.addEventListener('click', function () {
            window.scrollTo({top: 0, behavior: 'smooth'});
        });
    }

    /* Para el popup de promociones que se va a mostrar una vez por c/u de las sesiones. */
    var popup = document.getElementById('popup-promo');
    var popupCerrar = document.getElementById('popup-cerrar');
    if (popup && popupCerrar) {
        var yaVisto = sessionStorage.getItem('blossom_popup_visto');
        if (!yaVisto) {
            setTimeout(function () {
                popup.hidden = false;
                sessionStorage.setItem('blossom_popup_visto', '1');
            }, 3500);
        }
        popupCerrar.addEventListener('click', function () {
            popup.hidden = true;
        });
        popup.addEventListener('click', function (e) {
            if (e.target === popup) popup.hidden = true;
        });
        document.addEventListener('keydown', function (e) {
            if (e.key === 'Escape' && !popup.hidden) popup.hidden = true;
        });
    }

    /* Helpers de validación. */
    var EMAIL_REGEX = /^[\w.+-]+@[\w-]+\.[a-zA-Z]{2,}$/;

    function mostrarMensaje(el, texto, ok) {
        el.textContent = texto;
        el.classList.remove('ok', 'error');
        el.classList.add(ok ? 'ok' : 'error');
    }

    async function enviarJSON(url, payload) {
        var respuesta = await fetch(CTX + url, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-CSRF-TOKEN': csrfToken
            },
            body: JSON.stringify(payload)
        });
        var datos = null;
        try {
            datos = await respuesta.json();
        } catch (e) { 
        }
        return {status: respuesta.status, datos: datos};
    }

    /* Helpers compartidos con js/agenda.js (reservas y calendario de eventos). */
    window.Blossom = {
        CTX: CTX,
        EMAIL_REGEX: EMAIL_REGEX,
        mostrarMensaje: mostrarMensaje,
        enviarJSON: enviarJSON,
        obtenerJSON: async function (url) {
            var respuesta = await fetch(CTX + url, {headers: {'Accept': 'application/json'}});
            var datos = null;
            try {
                datos = await respuesta.json();
            } catch (e) {
            }
            return {status: respuesta.status, datos: datos};
        }
    };

    /* Formulario de newsletter. */
    var formNewsletter = document.getElementById('form-newsletter');
    if (formNewsletter) {
        var msgNewsletter = document.getElementById('newsletter-mensaje');

        formNewsletter.addEventListener('submit', function (e) {
            e.preventDefault();
            var email = formNewsletter.email.value.trim();

            if (!EMAIL_REGEX.test(email)) {
                mostrarMensaje(msgNewsletter, 'Ingresá un email válido.', false);
                return;
            }

            mostrarMensaje(msgNewsletter, 'Enviando...', true);

            enviarJSON('/api/newsletter', {email: email}).then(function (resultado) {
                if (resultado.datos && resultado.datos.ok) {
                    mostrarMensaje(msgNewsletter, resultado.datos.mensaje, true);
                    formNewsletter.reset();
                } else {
                    mostrarMensaje(msgNewsletter, (resultado.datos && resultado.datos.mensaje) || 'No pudimos completar la suscripción.', false);
                }
            }).catch(function () {
                mostrarMensaje(msgNewsletter, 'Error de conexión. Intentá nuevamente.', false);
            });
        });
    }
})();