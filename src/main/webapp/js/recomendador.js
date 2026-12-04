/* Recomendador de menú: quiz de cinco preguntas y un combo sugerido por /api/recomendar. */
(function () {
    'use strict';

    var B = window.Blossom;
    var app = document.getElementById('quiz-app');
    if (!B || !app) {
        return;
    }
    var elPregunta = document.getElementById('quiz-pregunta');
    var elResultado = document.getElementById('quiz-resultado');
    var elBarra = document.getElementById('quiz-barra');
    var elContador = document.getElementById('quiz-contador');

    var PREGUNTAS = [
        {clave: 'momento', texto: '¿Para qué momento del día?', opciones: [
            {valor: 'manana', icono: '🌅', texto: 'Desayuno o mañana'},
            {valor: 'tarde', icono: '🌇', texto: 'Merienda o tarde'},
            {valor: 'todo', icono: '🕒', texto: 'Me da igual'}]},
        {clave: 'sabor', texto: '¿Dulce o salado?', opciones: [
            {valor: 'dulce', icono: '🍰', texto: 'Dulce, por favor'},
            {valor: 'salado', icono: '🥑', texto: 'Salado'},
            {valor: 'sorpresa', icono: '🎲', texto: 'Sorprendeme'}]},
        {clave: 'energia', texto: '¿Cuánta energía necesitás?', opciones: [
            {valor: '0', icono: '🌙', texto: 'Sin cafeína'},
            {valor: '1', icono: '🍃', texto: 'Suave'},
            {valor: '2', icono: '☕', texto: 'Normal'},
            {valor: '3', icono: '⚡', texto: 'Bien cargado'}]},
        {clave: 'hambre', texto: '¿Qué tan hambre tenés?', opciones: [
            {valor: '1', icono: '🍪', texto: 'Un bocadito'},
            {valor: '2', icono: '🥐', texto: 'Algo rico'},
            {valor: '3', icono: '🍽️', texto: 'Hambre de verdad'}]},
        {clave: 'compania', texto: '¿Con quién venís?', opciones: [
            {valor: 'solo', icono: '📖', texto: 'Solo/a'},
            {valor: 'pareja', icono: '💞', texto: 'En pareja'},
            {valor: 'grupo', icono: '🎉', texto: 'En grupo'}]}
    ];

    var respuestas = {};
    var paso = 0;
    var datos = null;
    var indice = 0;

    function h(tag, props) {
        var el = document.createElement(tag);
        props = props || {};
        Object.keys(props).forEach(function (k) {
            if (k === 'class') {
                el.className = props[k];
            } else if (k === 'text') {
                el.textContent = props[k];
            } else if (k.indexOf('on') === 0) {
                el.addEventListener(k.slice(2), props[k]);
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

    function vaciar(el) {
        while (el.firstChild) {
            el.removeChild(el.firstChild);
        }
    }

    function dinero(n) {
        return '$' + Number(n).toLocaleString('es-AR', {maximumFractionDigits: 0});
    }

    function mostrarPregunta() {
        elResultado.hidden = true;
        elPregunta.hidden = false;
        var p = PREGUNTAS[paso];
        elContador.textContent = 'Pregunta ' + (paso + 1) + ' de ' + PREGUNTAS.length;
        elBarra.style.width = (paso / PREGUNTAS.length * 100) + '%';
        vaciar(elPregunta);
        elPregunta.appendChild(h('h2', {text: p.texto}));
        var grilla = h('div', {class: 'quiz-opciones'});
        p.opciones.forEach(function (o) {
            grilla.appendChild(h('button', {
                type: 'button',
                class: 'quiz-opcion' + (respuestas[p.clave] === o.valor ? ' elegida' : ''),
                onclick: function () {
                    respuestas[p.clave] = o.valor;
                    if (paso < PREGUNTAS.length - 1) {
                        paso++;
                        mostrarPregunta();
                    } else {
                        pedirCombo();
                    }
                }
            }, h('span', {class: 'quiz-icono', 'aria-hidden': 'true', text: o.icono}), h('span', {text: o.texto})));
        });
        elPregunta.appendChild(grilla);
        if (paso > 0) {
            elPregunta.appendChild(h('button', {
                type: 'button', class: 'quiz-volver', text: '← Volver',
                onclick: function () {
                    paso--;
                    mostrarPregunta();
                }
            }));
        }
    }

    function pedirCombo() {
        elBarra.style.width = '100%';
        elContador.textContent = '';
        vaciar(elPregunta);
        elPregunta.appendChild(h('p', {class: 'quiz-cargando', text: 'Armando tu combo…'}));
        var qs = Object.keys(respuestas).map(function (k) {
            return k + '=' + encodeURIComponent(respuestas[k]);
        }).join('&');
        B.obtenerJSON('/api/recomendar?' + qs).then(function (r) {
            if (r.status === 200 && r.datos && r.datos.comidas && r.datos.bebidas) {
                datos = r.datos;
                indice = 0;
                mostrarCombo();
            } else {
                error((r.datos && r.datos.mensaje) || 'No pudimos armar tu combo.');
            }
        }).catch(function () {
            error('Error de conexión. Intentá nuevamente.');
        });
    }

    function error(texto) {
        vaciar(elPregunta);
        elPregunta.appendChild(h('p', {class: 'mensaje-error', text: texto}));
        elPregunta.appendChild(h('button', {type: 'button', class: 'boton', text: 'Reintentar', onclick: pedirCombo}));
    }

    function tarjeta(etiqueta, plato) {
        return h('a', {class: 'combo-plato', href: B.CTX + '/menu/' + plato.id},
            h('img', {src: B.CTX + '/' + plato.imagen, alt: plato.nombre, loading: 'lazy'}),
            h('span', {class: 'combo-etiqueta', text: etiqueta}),
            h('strong', {text: plato.nombre}),
            h('small', {text: plato.descripcion}),
            h('span', {class: 'combo-precio', text: dinero(plato.precio)}));
    }

    function mostrarCombo() {
        var bebida = datos.bebidas[indice % datos.bebidas.length];
        var comida = datos.comidas[indice % datos.comidas.length];
        var extra = null;
        if (datos.compartir.length) {
            for (var i = 0; i < datos.compartir.length; i++) {
                var cand = datos.compartir[(indice + i) % datos.compartir.length];
                if (cand.id !== comida.id) {
                    extra = cand;
                    break;
                }
            }
        }
        var total = Number(bebida.precio) + Number(comida.precio) + (extra ? Number(extra.precio) : 0);
        var hayOtra = datos.bebidas.length > 1 || datos.comidas.length > 1;

        elPregunta.hidden = true;
        elResultado.hidden = false;
        elContador.textContent = '¡Listo!';
        vaciar(elResultado);
        elResultado.appendChild(h('h2', {text: datos.titulo}));
        var platos = h('div', {class: 'combo-platos'}, tarjeta('Para tomar', bebida), tarjeta('Para comer', comida));
        if (extra) {
            platos.appendChild(tarjeta('Para compartir', extra));
        }
        elResultado.appendChild(platos);
        elResultado.appendChild(h('p', {class: 'combo-total'}, 'Total del combo: ', h('strong', {text: dinero(total)})));
        elResultado.appendChild(h('div', {class: 'combo-acciones'},
            hayOtra ? h('button', {
                type: 'button', class: 'boton boton-secundario', text: 'Probar otra combinación',
                onclick: function () {
                    indice++;
                    mostrarCombo();
                }
            }) : null,
            h('button', {
                type: 'button', class: 'boton boton-secundario', text: 'Volver a empezar',
                onclick: function () {
                    respuestas = {};
                    paso = 0;
                    mostrarPregunta();
                }
            }),
            h('a', {class: 'boton', href: B.CTX + '/contacto', text: 'Reservá tu mesa'})));
        elResultado.scrollIntoView({behavior: 'smooth', block: 'nearest'});
    }

    mostrarPregunta();
})();
