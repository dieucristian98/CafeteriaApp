/* Pasaporte Blossom: pide /api/pasaporte con el código de una reserva y el email, y dibuja sellos, nivel, premio e insignias. */
(function () {
    'use strict';

    var B = window.Blossom;
    var form = document.getElementById('form-pasaporte');
    var salida = document.getElementById('pasaporte-resultado');
    var msg = document.getElementById('pas-mensaje');
    if (!B || !form || !salida) {
        return;
    }

    var MESES = ['ene', 'feb', 'mar', 'abr', 'may', 'jun', 'jul', 'ago', 'sep', 'oct', 'nov', 'dic'];

    /* Elementos sin innerHTML: nada de lo que viene del servidor se interpreta como HTML. */
    function h(tag, props) {
        var el = document.createElement(tag);
        props = props || {};
        Object.keys(props).forEach(function (k) {
            if (k === 'class') {
                el.className = props[k];
            } else if (k === 'text') {
                el.textContent = props[k];
            } else if (props[k] !== false && props[k] !== null && props[k] !== undefined) {
                el.setAttribute(k, props[k]);
            }
        });
        for (var i = 2; i < arguments.length; i++) {
            var c = arguments[i];
            if (c !== null && c !== undefined && c !== false) {
                el.appendChild(typeof c === 'string' ? document.createTextNode(c) : c);
            }
        }
        return el;
    }

    function fechaCorta(iso) {
        var p = iso.split('-');
        return parseInt(p[2], 10) + ' ' + MESES[parseInt(p[1], 10) - 1] + ' ' + p[0];
    }

    form.addEventListener('submit', function (ev) {
        ev.preventDefault();
        var codigo = form.codigo.value.trim();
        var email = form.email.value.trim();
        if (!codigo || !B.EMAIL_REGEX.test(email)) {
            B.mostrarMensaje(msg, 'Ingresá el código de una reserva y un email válido.', false);
            return;
        }
        B.mostrarMensaje(msg, 'Abriendo tu pasaporte…', true);
        B.enviarJSON('/api/pasaporte', {codigo: codigo, email: email}).then(function (r) {
            if (r.datos && r.datos.ok) {
                B.mostrarMensaje(msg, '', true);
                pintar(r.datos);
            } else {
                B.mostrarMensaje(msg, (r.datos && r.datos.mensaje) || 'No pudimos abrir tu pasaporte.', false);
            }
        }).catch(function () {
            B.mostrarMensaje(msg, 'Error de conexión. Intentá nuevamente.', false);
        });
    });

    function pintar(d) {
        while (salida.firstChild) {
            salida.removeChild(salida.firstChild);
        }

        /* Cuadrícula de sellos del ciclo actual: 5 casilleros, los ganados llevan el sello. */
        var sellos = h('ol', {class: 'sellos', 'aria-label': d.sellosEnCiclo + ' de ' + d.sellosPorPremio + ' sellos del ciclo actual'});
        for (var i = 0; i < d.sellosPorPremio; i++) {
            var lleno = i < d.sellosEnCiclo;
            sellos.appendChild(h('li', {class: 'sello' + (lleno ? ' lleno' : '')},
                lleno ? h('span', {class: 'sello-flor', 'aria-hidden': 'true', text: '✿'}) : h('span', {class: 'sello-num', text: String(i + 1)})));
        }
        sellos.appendChild(h('li', {class: 'sello premio' + (d.premiosDisponibles > 0 ? ' lleno' : ''), 'aria-hidden': 'true'},
            h('span', {text: '🍰'})));

        var faltan = d.sellosPorPremio - d.sellosEnCiclo;
        var estadoPremio = d.premiosDisponibles > 0
            ? h('p', {class: 'pasaporte-premio disponible'}, '🎁 ',
                h('strong', {text: d.premiosDisponibles === 1 ? 'Tenés un postre gratis para canjear.' : 'Tenés ' + d.premiosDisponibles + ' postres gratis para canjear.'}),
                ' Pedilo en la caja mostrando este pasaporte.')
            : h('p', {class: 'pasaporte-premio'},
                'Te ' + (faltan === 1 ? 'falta ' : 'faltan ') + faltan + (faltan === 1 ? ' sello' : ' sellos') + ' para tu próximo postre gratis.');

        var tarjeta = h('div', {class: 'pasaporte-tarjeta'},
            h('p', {class: 'mi-tipo', text: 'Pasaporte Blossom'}),
            h('h2', {text: d.nombre}),
            h('p', {class: 'pasaporte-nivel'}, 'Nivel ', h('strong', {text: d.nivel}), ' · ' + d.sellos + (d.sellos === 1 ? ' sello' : ' sellos') + ' en total'),
            sellos,
            estadoPremio);
        salida.appendChild(tarjeta);

        var ins = h('ul', {class: 'insignias'});
        d.insignias.forEach(function (i) {
            ins.appendChild(h('li', {class: 'insignia' + (i.ganada ? ' ganada' : '')},
                h('span', {class: 'insignia-icono', 'aria-hidden': 'true', text: i.ganada ? '★' : '☆'}),
                h('span', {},
                    h('strong', {text: i.nombre}),
                    h('small', {text: i.descripcion + (i.ganada ? '' : ' (todavía no)')}))));
        });
        salida.appendChild(h('div', {class: 'pasaporte-bloque'}, h('h3', {text: 'Insignias'}), ins));

        var hist = h('div', {class: 'pasaporte-bloque'}, h('h3', {text: 'Tus visitas'}));
        if (d.visitas.length === 0) {
            hist.appendChild(h('p', {text: 'Todavía no registramos visitas. Mostrá el QR de tu reserva al llegar y vas a ver acá tu primer sello.'}));
        } else {
            var lista = h('ul', {class: 'visitas'});
            d.visitas.slice().reverse().forEach(function (v) {
                lista.appendChild(h('li', {},
                    h('span', {class: 'visita-icono', 'aria-hidden': 'true', text: v.tipo === 'evento' ? '🎟️' : '☕'}),
                    h('span', {},
                        h('strong', {text: v.titulo}),
                        h('small', {text: fechaCorta(v.fecha) + ' · ' + v.hora + ' hs'}))));
            });
            hist.appendChild(lista);
        }
        salida.appendChild(hist);
        salida.scrollIntoView({behavior: 'smooth', block: 'nearest'});
    }
})();
