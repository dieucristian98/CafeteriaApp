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

    /* Formulario de contacto/reservas. */
    var formContacto = document.getElementById('form-contacto');
    if (formContacto) {
        var msgContacto = document.getElementById('contacto-mensaje');

        formContacto.addEventListener('submit', function (e) {
            e.preventDefault();

            var nombre = formContacto.nombre.value.trim();
            var email = formContacto.email.value.trim();
            var fecha = formContacto.fecha.value;
            var personas = parseInt(formContacto.personas.value, 10);

            if (nombre.length < 2) {
                mostrarMensaje(msgContacto, 'Ingresá tu nombre completo.', false);
                formContacto.nombre.focus();
                return;
            }
            if (!EMAIL_REGEX.test(email)) {
                mostrarMensaje(msgContacto, 'Ingresá un email válido.', false);
                formContacto.email.focus();
                return;
            }
            if (!fecha) {
                mostrarMensaje(msgContacto, 'Elegí una fecha para tu reserva.', false);
                formContacto.fecha.focus();
                return;
            }
            var hoy = new Date();
            hoy.setHours(0, 0, 0, 0);
            if (new Date(fecha + 'T00:00:00') < hoy) {
                mostrarMensaje(msgContacto, 'La fecha no puede ser anterior a hoy.', false);
                formContacto.fecha.focus();
                return;
            }
            if (!personas || personas < 1) {
                mostrarMensaje(msgContacto, 'Indicá la cantidad de personas.', false);
                formContacto.personas.focus();
                return;
            }

            mostrarMensaje(msgContacto, 'Enviando...', true);

            enviarJSON('/api/contacto', {
                nombre: nombre,
                email: email,
                telefono: formContacto.telefono.value.trim(),
                fecha: fecha,
                personas: personas,
                mensaje: formContacto.mensaje.value.trim()
            }).then(function (resultado) {
                if (resultado.datos && resultado.datos.ok) {
                    mostrarMensaje(msgContacto, resultado.datos.mensaje, true);
                    formContacto.reset();
                } else {
                    mostrarMensaje(msgContacto, (resultado.datos && resultado.datos.mensaje) || 'No pudimos enviar tu consulta.', false);
                }
            }).catch(function () {
                mostrarMensaje(msgContacto, 'Error de conexión. Intentá nuevamente.', false);
            });
        });
    }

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