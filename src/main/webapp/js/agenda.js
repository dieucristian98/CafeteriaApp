/* Agenda de Blossom: reservas de mesa (días y horarios disponibles), autogestión de reservas por código y calendario de eventos
con inscripción. Usa los helpers que expone main.js en window.Blossom y la API REST (/api/reservas, /api/eventos, /api/mi-reserva). */
(function () {
    'use strict';

    var B = window.Blossom;
    if (!B) {
        return;
    }

    /* ---------- Utilidades ---------- */
    var MESES = ['enero', 'febrero', 'marzo', 'abril', 'mayo', 'junio', 'julio', 'agosto', 'septiembre', 'octubre', 'noviembre', 'diciembre'];
    var DIAS_LARGO = ['lunes', 'martes', 'miércoles', 'jueves', 'viernes', 'sábado', 'domingo'];
    var DIAS_CORTO = ['Lun', 'Mar', 'Mié', 'Jue', 'Vie', 'Sáb', 'Dom'];

    function pad(n) {
        return n < 10 ? '0' + n : '' + n;
    }

    function iso(d) {
        return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate());
    }

    function parseISO(s) {
        var p = s.split('-');
        return new Date(parseInt(p[0], 10), parseInt(p[1], 10) - 1, parseInt(p[2], 10));
    }

    function indiceDia(d) {
        return (d.getDay() + 6) % 7; /* lunes = 0 */
    }

    function fechaLarga(d) {
        return DIAS_LARGO[indiceDia(d)] + ' ' + d.getDate() + ' de ' + MESES[d.getMonth()];
    }

    function sumarDias(d, n) {
        var r = new Date(d.getFullYear(), d.getMonth(), d.getDate() + n);
        return r;
    }

    function mismoMes(a, b) {
        return a.getFullYear() === b.getFullYear() && a.getMonth() === b.getMonth();
    }

    function capitalizar(t) {
        return t.charAt(0).toUpperCase() + t.slice(1);
    }

    /* Crea elementos sin usar innerHTML, así nada de lo que viene de la base (títulos, descripciones) se interpreta como HTML. */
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
                el.setAttribute(k, props[k] === true ? '' : props[k]);
            }
        });
        for (var i = 2; i < arguments.length; i++) {
            var c = arguments[i];
            if (c === null || c === undefined || c === false) {
                continue;
            }
            el.appendChild(typeof c === 'string' ? document.createTextNode(c) : c);
        }
        return el;
    }

    function vaciar(el) {
        while (el.firstChild) {
            el.removeChild(el.firstChild);
        }
    }

    /* Un solo fetch "en vuelo" por cuadro: si el usuario cambia de mes rápido, se ignora la respuesta vieja. */
    function ultimoPedido() {
        var n = 0;
        return {
            nuevo: function () {
                return ++n;
            },
            vigente: function (id) {
                return id === n;
            }
        };
    }

    function textoEstadoInscripcion(estado) {
        return {confirmada: 'Confirmada', espera: 'En lista de espera', cancelada: 'Cancelada'}[estado] || estado;
    }

    /* "Pase" con QR: al escanearlo en el local se abre el check-in con este código cargado. Suma un sello al Pasaporte Blossom. */
    function pasePanel(codigo) {
        if (typeof window.qrcode !== 'function') {
            return null;
        }
        var svg;
        try {
            var qr = window.qrcode(0, 'M');
            qr.addData(B.CTX + '/admin/checkin?codigo=' + encodeURIComponent(codigo));
            qr.make();
            svg = qr.createSvgTag({cellSize: 4, margin: 0, scalable: true});
        } catch (e) {
            return null;
        }
        var caja = h('div', {class: 'pase-qr-img', role: 'img', 'aria-label': 'Código QR de tu reserva ' + codigo});
        caja.innerHTML = svg; /* SVG generado por la librería a partir del código: no incluye texto del usuario. */
        return h('div', {class: 'pase-qr'},
            caja,
            h('div', {class: 'pase-qr-texto'},
                h('strong', {text: 'Tu pase'}),
                h('p', {text: 'Mostrá este QR al llegar al local y sumá un sello a tu Pasaporte Blossom.'}),
                h('a', {href: B.CTX + '/pasaporte', text: 'Ver mi pasaporte →'})));
    }

    /* =========================================================
       1) RESERVA DE MESA
       ========================================================= */
    var appReserva = document.getElementById('reserva-app');
    if (appReserva) {
        iniciarReserva(appReserva);
    }

    function iniciarReserva(app) {
        var elCal = document.getElementById('cal-reserva');
        var elTituloMes = document.getElementById('cal-reserva-mes');
        var btnPrev = document.getElementById('cal-reserva-prev');
        var btnNext = document.getElementById('cal-reserva-next');
        var inputPersonas = document.getElementById('reserva-personas');
        var btnMenos = document.getElementById('personas-menos');
        var btnMas = document.getElementById('personas-mas');
        var elTituloHorarios = document.getElementById('titulo-horarios');
        var elFranjas = document.getElementById('franjas');
        var form = document.getElementById('form-reserva');
        var elResumen = document.getElementById('reserva-resumen');
        var elMsg = document.getElementById('reserva-mensaje');
        var elOk = document.getElementById('reserva-confirmacion');
        var elPasos = app.querySelectorAll('.pasos li');

        var cfg = {maxPersonas: 12, diasAdelante: 90, hoy: iso(new Date())};
        var st = {personas: 2, mes: null, fecha: null, hora: null};
        var pedidoMes = ultimoPedido();
        var pedidoDia = ultimoPedido();

        function marcarPaso(n) {
            elPasos.forEach(function (li, i) {
                li.classList.toggle('hecho', i < n);
                li.classList.toggle('actual', i === n);
            });
        }

        function hoy() {
            return parseISO(cfg.hoy);
        }

        function ultimoDia() {
            return sumarDias(hoy(), cfg.diasAdelante);
        }

        /* --- Personas --- */
        function setPersonas(n) {
            n = Math.max(1, Math.min(cfg.maxPersonas, n));
            st.personas = n;
            inputPersonas.value = n;
            btnMenos.disabled = n <= 1;
            btnMas.disabled = n >= cfg.maxPersonas;
            st.hora = null;
            ocultarForm();
            cargarMes();
            if (st.fecha) {
                cargarHorarios();
            }
        }

        btnMenos.addEventListener('click', function () {
            setPersonas(st.personas - 1);
        });
        btnMas.addEventListener('click', function () {
            setPersonas(st.personas + 1);
        });
        inputPersonas.addEventListener('change', function () {
            setPersonas(parseInt(inputPersonas.value, 10) || 1);
        });

        /* --- Calendario mensual --- */
        btnPrev.addEventListener('click', function () {
            st.mes = new Date(st.mes.getFullYear(), st.mes.getMonth() - 1, 1);
            cargarMes();
        });
        btnNext.addEventListener('click', function () {
            st.mes = new Date(st.mes.getFullYear(), st.mes.getMonth() + 1, 1);
            cargarMes();
        });

        function cargarMes() {
            var id = pedidoMes.nuevo();
            elTituloMes.textContent = capitalizar(MESES[st.mes.getMonth()]) + ' ' + st.mes.getFullYear();
            btnPrev.disabled = mismoMes(st.mes, hoy()) || st.mes < hoy();
            var siguiente = new Date(st.mes.getFullYear(), st.mes.getMonth() + 1, 1);
            btnNext.disabled = siguiente > ultimoDia();
            elCal.setAttribute('aria-busy', 'true');

            B.obtenerJSON('/api/reservas/disponibilidad?mes=' + st.mes.getFullYear() + '-' + pad(st.mes.getMonth() + 1)
                + '&personas=' + st.personas).then(function (r) {
                if (!pedidoMes.vigente(id)) {
                    return;
                }
                elCal.removeAttribute('aria-busy');
                if (!r.datos || !r.datos.dias) {
                    pintarMes([], true);
                    return;
                }
                pintarMes(r.datos.dias, false);
            }).catch(function () {
                if (pedidoMes.vigente(id)) {
                    pintarMes([], true);
                }
            });
        }

        function pintarMes(dias, error) {
            vaciar(elCal);
            DIAS_CORTO.forEach(function (d) {
                elCal.appendChild(h('div', {class: 'cal-dow', text: d, 'aria-hidden': 'true'}));
            });
            if (error) {
                elCal.appendChild(h('p', {class: 'cal-error mensaje-error', text: 'No pudimos cargar la agenda. Recargá la página.'}));
                return;
            }
            var primero = new Date(st.mes.getFullYear(), st.mes.getMonth(), 1);
            for (var i = 0; i < indiceDia(primero); i++) {
                elCal.appendChild(h('div', {class: 'cal-vacio', 'aria-hidden': 'true'}));
            }
            dias.forEach(function (d) {
                var f = parseISO(d.fecha);
                var libre = d.estado === 'disponible' || d.estado === 'pocos';
                var etiqueta = {
                    disponible: 'con lugares disponibles',
                    pocos: 'con pocos lugares',
                    completo: 'completo',
                    cerrado: 'cerrado' + (d.motivo ? ' (' + d.motivo + ')' : ''),
                    no_reservable: d.motivo ? d.motivo.toLowerCase() : 'no disponible'
                }[d.estado];
                var btn = h('button', {
                    type: 'button',
                    class: 'cal-dia estado-' + d.estado + (st.fecha === d.fecha ? ' seleccionado' : ''),
                    disabled: !libre,
                    title: etiqueta ? capitalizar(etiqueta) : '',
                    'aria-label': fechaLarga(f) + ', ' + etiqueta,
                    'aria-pressed': st.fecha === d.fecha ? 'true' : 'false',
                    'data-fecha': d.fecha,
                    onclick: function () {
                        elegirDia(d.fecha);
                    }
                }, h('span', {class: 'cal-num', text: '' + f.getDate()}));
                if (d.fecha === cfg.hoy) {
                    btn.classList.add('es-hoy');
                }
                elCal.appendChild(btn);
            });
        }

        /* --- Franjas horarias --- */
        function elegirDia(fecha) {
            st.fecha = fecha;
            st.hora = null;
            ocultarForm();
            elCal.querySelectorAll('.cal-dia').forEach(function (b) {
                var sel = b.getAttribute('data-fecha') === fecha;
                b.classList.toggle('seleccionado', sel);
                b.setAttribute('aria-pressed', sel ? 'true' : 'false');
            });
            marcarPaso(2);
            cargarHorarios();
        }

        function cargarHorarios() {
            var id = pedidoDia.nuevo();
            elTituloHorarios.textContent = capitalizar(fechaLarga(parseISO(st.fecha)));
            vaciar(elFranjas);
            elFranjas.appendChild(h('p', {class: 'franjas-estado', text: 'Buscando horarios…'}));

            B.obtenerJSON('/api/reservas/horarios?fecha=' + st.fecha + '&personas=' + st.personas).then(function (r) {
                if (!pedidoDia.vigente(id)) {
                    return;
                }
                vaciar(elFranjas);
                if (!r.datos || !r.datos.franjas) {
                    elFranjas.appendChild(h('p', {class: 'mensaje-error', text: (r.datos && r.datos.mensaje) || 'No pudimos cargar los horarios.'}));
                    return;
                }
                if (r.datos.estado === 'cerrado' || r.datos.estado === 'no_reservable') {
                    elFranjas.appendChild(h('p', {class: 'franjas-estado', text: r.datos.motivo || 'No hay reservas para ese día.'}));
                    return;
                }
                var hayLibres = false;
                var grupo = h('div', {class: 'franjas-grid', role: 'group', 'aria-label': 'Horarios disponibles'});
                r.datos.franjas.forEach(function (fr) {
                    var libre = fr.estado !== 'completo';
                    hayLibres = hayLibres || libre;
                    var sub = !libre ? (fr.libres > 0 && fr.libres < st.personas ? 'No entran ' + st.personas : 'Completo')
                        : (fr.estado === 'pocos' ? 'Quedan ' + fr.libres : 'Disponible');
                    grupo.appendChild(h('button', {
                        type: 'button',
                        class: 'franja estado-' + fr.estado + (st.hora === fr.hora ? ' seleccionada' : ''),
                        disabled: !libre,
                        'data-hora': fr.hora,
                        'aria-pressed': st.hora === fr.hora ? 'true' : 'false',
                        onclick: function () {
                            elegirHora(fr.hora);
                        }
                    }, h('strong', {text: fr.hora}), h('small', {text: sub})));
                });
                elFranjas.appendChild(grupo);
                if (!hayLibres) {
                    elFranjas.appendChild(h('p', {class: 'franjas-estado',
                        text: 'Ese día no tiene lugar para ' + st.personas + (st.personas === 1 ? ' persona' : ' personas') + '. Probá con otra fecha o con menos personas.'}));
                }
            }).catch(function () {
                if (pedidoDia.vigente(id)) {
                    vaciar(elFranjas);
                    elFranjas.appendChild(h('p', {class: 'mensaje-error', text: 'Error de conexión. Intentá nuevamente.'}));
                }
            });
        }

        function elegirHora(hora) {
            st.hora = hora;
            elFranjas.querySelectorAll('.franja').forEach(function (b) {
                var sel = b.getAttribute('data-hora') === hora;
                b.classList.toggle('seleccionada', sel);
                b.setAttribute('aria-pressed', sel ? 'true' : 'false');
            });
            vaciar(elResumen);
            elResumen.appendChild(h('strong', {text: capitalizar(fechaLarga(parseISO(st.fecha))) + ' · ' + hora + ' hs'}));
            elResumen.appendChild(h('span', {text: st.personas + (st.personas === 1 ? ' persona' : ' personas')}));
            form.hidden = false;
            elOk.hidden = true;
            B.mostrarMensaje(elMsg, '', true);
            marcarPaso(3);
            form.scrollIntoView({behavior: 'smooth', block: 'nearest'});
            var nombre = form.querySelector('[name="nombre"]');
            if (nombre) {
                nombre.focus({preventScroll: true});
            }
        }

        function ocultarForm() {
            form.hidden = true;
            if (st.fecha) {
                marcarPaso(2);
            } else {
                marcarPaso(1);
            }
        }

        /* --- Envío --- */
        form.addEventListener('submit', function (e) {
            e.preventDefault();
            var nombre = form.nombre.value.trim();
            var email = form.email.value.trim();
            if (nombre.length < 2) {
                B.mostrarMensaje(elMsg, 'Ingresá tu nombre completo.', false);
                form.nombre.focus();
                return;
            }
            if (!B.EMAIL_REGEX.test(email)) {
                B.mostrarMensaje(elMsg, 'Ingresá un email válido.', false);
                form.email.focus();
                return;
            }
            if (!st.fecha || !st.hora) {
                B.mostrarMensaje(elMsg, 'Elegí un día y un horario.', false);
                return;
            }
            var boton = form.querySelector('button[type="submit"]');
            boton.disabled = true;
            B.mostrarMensaje(elMsg, 'Reservando tu mesa…', true);

            B.enviarJSON('/api/reservas', {
                nombre: nombre,
                email: email,
                telefono: form.telefono.value.trim(),
                fecha: st.fecha,
                hora: st.hora,
                personas: st.personas,
                mensaje: form.mensaje.value.trim()
            }).then(function (r) {
                boton.disabled = false;
                if (r.datos && r.datos.ok) {
                    mostrarConfirmacion(r.datos, email);
                    form.reset();
                    st.hora = null;
                    form.hidden = true;
                    cargarMes();
                    cargarHorarios();
                } else {
                    B.mostrarMensaje(elMsg, (r.datos && r.datos.mensaje) || 'No pudimos guardar tu reserva.', false);
                    if (r.status === 409) {
                        /* Alguien se llevó el último lugar: se refresca lo que se ve. */
                        st.hora = null;
                        cargarMes();
                        cargarHorarios();
                    }
                }
            }).catch(function () {
                boton.disabled = false;
                B.mostrarMensaje(elMsg, 'Error de conexión. Intentá nuevamente.', false);
            });
        });

        function mostrarConfirmacion(d, email) {
            vaciar(elOk);
            elOk.appendChild(h('h3', {text: '¡Mesa reservada!'}));
            elOk.appendChild(h('p', {text: d.mensaje}));
            elOk.appendChild(h('p', {class: 'codigo-reserva'}, 'Tu código: ', h('strong', {text: d.codigo})));
            elOk.appendChild(h('p', {text: capitalizar(fechaLarga(parseISO(d.fecha))) + ' · ' + d.hora + ' hs · '
                + d.personas + (d.personas === 1 ? ' persona' : ' personas')}));
            var pase = pasePanel(d.codigo);
            if (pase) {
                elOk.appendChild(pase);
            }
            elOk.appendChild(h('p', {class: 'nota', text: 'Guardá el código: con él y tu email (' + email + ') podés consultar o cancelar tu reserva más abajo.'}));
            elOk.hidden = false;
            elOk.scrollIntoView({behavior: 'smooth', block: 'nearest'});
            marcarPaso(4);
            var campoCodigo = document.getElementById('mi-codigo');
            if (campoCodigo) {
                campoCodigo.value = d.codigo;
            }
            var campoEmail = document.getElementById('mi-email');
            if (campoEmail) {
                campoEmail.value = email;
            }
        }

        /* Para que "Mi reserva" pueda refrescar la agenda después de cancelar. */
        B.refrescarAgenda = function () {
            cargarMes();
            if (st.fecha) {
                cargarHorarios();
            }
        };

        /* --- Arranque: se pide la configuración y se muestra el mes actual --- */
        B.obtenerJSON('/api/reservas/config').then(function (r) {
            if (r.datos) {
                cfg = r.datos;
            }
        }).catch(function () {
        }).then(function () {
            inputPersonas.max = cfg.maxPersonas;
            st.mes = new Date(hoy().getFullYear(), hoy().getMonth(), 1);
            marcarPaso(1);
            setPersonas(st.personas);
            document.getElementById('texto-max-personas').textContent = cfg.maxPersonas;
        });
    }

    /* =========================================================
       2) MI RESERVA (consultar / cancelar)
       ========================================================= */
    var formMi = document.getElementById('form-mi-reserva');
    if (formMi) {
        var elMiMsg = document.getElementById('mi-mensaje');
        var elMiRes = document.getElementById('mi-resultado');

        formMi.addEventListener('submit', function (e) {
            e.preventDefault();
            var codigo = formMi.codigo.value.trim();
            var email = formMi.email.value.trim();
            vaciar(elMiRes);
            if (!codigo || !B.EMAIL_REGEX.test(email)) {
                B.mostrarMensaje(elMiMsg, 'Ingresá el código y un email válido.', false);
                return;
            }
            B.mostrarMensaje(elMiMsg, 'Buscando…', true);
            B.enviarJSON('/api/mi-reserva/buscar', {codigo: codigo, email: email}).then(function (r) {
                if (!r.datos || !r.datos.ok) {
                    B.mostrarMensaje(elMiMsg, (r.datos && r.datos.mensaje) || 'No pudimos encontrar tu reserva.', false);
                    return;
                }
                B.mostrarMensaje(elMiMsg, '', true);
                pintarMiReserva(r.datos, codigo, email);
            }).catch(function () {
                B.mostrarMensaje(elMiMsg, 'Error de conexión. Intentá nuevamente.', false);
            });
        });

        function pintarMiReserva(d, codigo, email) {
            var activa = d.estado !== 'cancelada';
            var detalle = d.tipo === 'mesa'
                ? capitalizar(fechaLarga(parseISO(d.fecha))) + ' · ' + d.hora + ' hs · ' + d.personas + (d.personas === 1 ? ' persona' : ' personas')
                : d.titulo + ' · ' + d.lugares + (d.lugares === 1 ? ' lugar' : ' lugares');
            var estado = d.tipo === 'mesa' ? ({confirmada: 'Confirmada', pendiente: 'Pendiente', cancelada: 'Cancelada'}[d.estado] || d.estado)
                : textoEstadoInscripcion(d.estado);
            var tarjeta = h('div', {class: 'mi-tarjeta'},
                h('p', {class: 'mi-tipo', text: d.tipo === 'mesa' ? 'Reserva de mesa' : 'Inscripción a evento'}),
                h('h3', {text: d.nombre}),
                h('p', {text: detalle}),
                h('span', {class: 'badge-estado badge-' + d.estado, text: estado})
            );
            if (activa && d.estado !== 'espera') {
                var pase = pasePanel(d.codigo);
                if (pase) {
                    tarjeta.appendChild(pase);
                }
            }
            if (activa) {
                tarjeta.appendChild(h('button', {
                    type: 'button',
                    class: 'boton boton-secundario boton-peligro',
                    text: 'Cancelar reserva',
                    onclick: function (ev) {
                        if (!window.confirm('¿Seguro que querés cancelar esta reserva?')) {
                            return;
                        }
                        ev.target.disabled = true;
                        B.enviarJSON('/api/mi-reserva/cancelar', {codigo: codigo, email: email}).then(function (r) {
                            if (r.datos && r.datos.ok) {
                                B.mostrarMensaje(elMiMsg, r.datos.mensaje, true);
                                vaciar(elMiRes);
                                if (window.Blossom.refrescarAgenda) {
                                    window.Blossom.refrescarAgenda();
                                }
                            } else {
                                ev.target.disabled = false;
                                B.mostrarMensaje(elMiMsg, (r.datos && r.datos.mensaje) || 'No pudimos cancelar.', false);
                            }
                        }).catch(function () {
                            ev.target.disabled = false;
                            B.mostrarMensaje(elMiMsg, 'Error de conexión. Intentá nuevamente.', false);
                        });
                    }
                }));
            }
            elMiRes.appendChild(tarjeta);
        }
    }

    /* =========================================================
       3) INSCRIPCIÓN A EVENTO (se usa en el calendario y en el detalle)
       ========================================================= */
    function crearFormInscripcion(evento, alTerminar) {
        var completo = evento.disponibles <= 0;
        var inputLugares = h('input', {type: 'number', id: 'lugares-' + evento.id, name: 'lugares', min: '1', max: '6', value: '1', required: true});
        var msg = h('p', {class: 'form-mensaje', role: 'status', 'aria-live': 'polite'});
        var boton = h('button', {type: 'submit', class: 'boton', text: completo ? 'Anotarme en la lista de espera' : 'Reservar mi lugar'});
        var form = h('form', {class: 'form-inscripcion', novalidate: true},
            h('label', {for: 'nombre-' + evento.id, text: 'Nombre y apellido *'}),
            h('input', {type: 'text', id: 'nombre-' + evento.id, name: 'nombre', required: true, maxlength: '150', autocomplete: 'name'}),
            h('label', {for: 'email-' + evento.id, text: 'Email *'}),
            h('input', {type: 'email', id: 'email-' + evento.id, name: 'email', required: true, autocomplete: 'email'}),
            h('label', {for: 'tel-' + evento.id, text: 'Teléfono'}),
            h('input', {type: 'tel', id: 'tel-' + evento.id, name: 'telefono', maxlength: '50', autocomplete: 'tel'}),
            h('label', {for: 'lugares-' + evento.id, text: 'Cantidad de lugares'}),
            inputLugares, boton, msg);

        form.addEventListener('submit', function (e) {
            e.preventDefault();
            var nombre = form.nombre.value.trim();
            var email = form.email.value.trim();
            var lugares = parseInt(inputLugares.value, 10);
            if (nombre.length < 2) {
                B.mostrarMensaje(msg, 'Ingresá tu nombre completo.', false);
                return;
            }
            if (!B.EMAIL_REGEX.test(email)) {
                B.mostrarMensaje(msg, 'Ingresá un email válido.', false);
                return;
            }
            if (!lugares || lugares < 1 || lugares > 6) {
                B.mostrarMensaje(msg, 'Podés reservar de 1 a 6 lugares.', false);
                return;
            }
            boton.disabled = true;
            B.mostrarMensaje(msg, 'Enviando…', true);
            B.enviarJSON('/api/eventos/' + evento.id + '/inscripciones', {
                nombre: nombre, email: email, telefono: form.telefono.value.trim(), lugares: lugares
            }).then(function (r) {
                boton.disabled = false;
                if (r.datos && r.datos.ok) {
                    vaciar(form);
                    form.appendChild(h('div', {class: 'inscripcion-ok' + (r.datos.estado === 'espera' ? ' espera' : '')},
                        h('strong', {text: r.datos.estado === 'espera' ? 'Estás en la lista de espera' : '¡Lugar reservado!'}),
                        h('p', {text: r.datos.mensaje}),
                        h('p', {class: 'codigo-reserva'}, 'Tu código: ', h('strong', {text: r.datos.codigo})),
                        r.datos.estado === 'espera' ? null : pasePanel(r.datos.codigo),
                        h('p', {class: 'nota', text: 'Con este código y tu email podés consultar o cancelar desde la sección "Mi reserva" de Contacto.'})));
                    if (alTerminar) {
                        alTerminar();
                    }
                } else {
                    B.mostrarMensaje(msg, (r.datos && r.datos.mensaje) || 'No pudimos registrar tu inscripción.', false);
                    if (r.status === 409 && alTerminar) {
                        alTerminar();
                    }
                }
            }).catch(function () {
                boton.disabled = false;
                B.mostrarMensaje(msg, 'Error de conexión. Intentá nuevamente.', false);
            });
        });
        return form;
    }

    /* Formulario de inscripción de la página de detalle del evento. */
    var contDetalle = document.getElementById('inscripcion-detalle');
    if (contDetalle) {
        var evDetalle = {
            id: parseInt(contDetalle.getAttribute('data-evento-id'), 10),
            disponibles: parseInt(contDetalle.getAttribute('data-disponibles'), 10)
        };
        if (contDetalle.getAttribute('data-finalizado') !== 'true') {
            contDetalle.appendChild(crearFormInscripcion(evDetalle, null));
        }
    }

    /* =========================================================
       4) CALENDARIO DE EVENTOS (grilla mensual / semanal)
       ========================================================= */
    var appEventos = document.getElementById('cal-eventos');
    if (appEventos) {
        iniciarCalendarioEventos(appEventos);
    }

    function claseCupo(e) {
        if (e.disponibles <= 0) {
            return 'completo';
        }
        return e.disponibles * 4 <= e.cupos ? 'pocos' : 'disponible';
    }

    function textoCupo(e) {
        if (e.disponibles <= 0) {
            return e.enEspera > 0 ? 'Completo · ' + e.enEspera + ' en espera' : 'Completo · lista de espera';
        }
        return e.disponibles === 1 ? 'Queda 1 lugar' : 'Quedan ' + e.disponibles + ' lugares';
    }

    function iniciarCalendarioEventos(app) {
        var elGrilla = document.getElementById('cal-eventos-grilla');
        var elTitulo = document.getElementById('cal-eventos-titulo');
        var btnPrev = document.getElementById('cal-eventos-prev');
        var btnNext = document.getElementById('cal-eventos-next');
        var btnHoy = document.getElementById('cal-eventos-hoy');
        var btnMes = document.getElementById('vista-mes');
        var btnSemana = document.getElementById('vista-semana');
        var elPanel = document.getElementById('panel-eventos');
        var elPanelTitulo = document.getElementById('panel-eventos-titulo');
        var elPanelLista = document.getElementById('panel-eventos-lista');

        var st = {vista: 'mes', ancla: null, hoy: new Date(), eventos: [], seleccionado: null};
        var pedido = ultimoPedido();

        function porDia() {
            var mapa = {};
            st.eventos.forEach(function (e) {
                (mapa[e.fecha] = mapa[e.fecha] || []).push(e);
            });
            return mapa;
        }

        function rango() {
            if (st.vista === 'semana') {
                var lunes = sumarDias(st.ancla, -indiceDia(st.ancla));
                return {desde: lunes, hasta: sumarDias(lunes, 6)};
            }
            var primero = new Date(st.ancla.getFullYear(), st.ancla.getMonth(), 1);
            var ultimo = new Date(st.ancla.getFullYear(), st.ancla.getMonth() + 1, 0);
            var d = sumarDias(primero, -indiceDia(primero));
            return {desde: d, hasta: sumarDias(ultimo, 6 - indiceDia(ultimo))};
        }

        /* soloGrilla: se actualizan los cupos del calendario sin tocar el panel (para no borrar el mensaje de confirmación). */
        function cargar(soloGrilla) {
            var id = pedido.nuevo();
            var r = rango();
            elGrilla.setAttribute('aria-busy', 'true');
            B.obtenerJSON('/api/eventos?desde=' + iso(r.desde) + '&hasta=' + iso(r.hasta)).then(function (resp) {
                if (!pedido.vigente(id)) {
                    return;
                }
                elGrilla.removeAttribute('aria-busy');
                if (!resp.datos || !resp.datos.eventos) {
                    elGrilla.textContent = 'No pudimos cargar los eventos. Recargá la página.';
                    return;
                }
                st.hoy = parseISO(resp.datos.hoy);
                st.eventos = resp.datos.eventos;
                pintar();
                if (soloGrilla !== true) {
                    pintarPanel();
                }
            }).catch(function () {
                if (pedido.vigente(id)) {
                    elGrilla.textContent = 'Error de conexión al cargar los eventos.';
                }
            });
        }

        function encabezadoTitulo() {
            if (st.vista === 'mes') {
                elTitulo.textContent = capitalizar(MESES[st.ancla.getMonth()]) + ' ' + st.ancla.getFullYear();
            } else {
                var r = rango();
                elTitulo.textContent = r.desde.getDate() + (r.desde.getMonth() !== r.hasta.getMonth() ? ' de ' + MESES[r.desde.getMonth()] : '')
                    + ' – ' + r.hasta.getDate() + ' de ' + MESES[r.hasta.getMonth()] + ' ' + r.hasta.getFullYear();
            }
        }

        function pintar() {
            encabezadoTitulo();
            btnMes.setAttribute('aria-pressed', st.vista === 'mes' ? 'true' : 'false');
            btnSemana.setAttribute('aria-pressed', st.vista === 'semana' ? 'true' : 'false');
            elGrilla.className = 'cal-eventos-grilla vista-' + st.vista;
            vaciar(elGrilla);
            DIAS_CORTO.forEach(function (d) {
                elGrilla.appendChild(h('div', {class: 'cal-dow', text: d, 'aria-hidden': 'true'}));
            });
            var r = rango();
            var mapa = porDia();
            for (var d = r.desde; d <= r.hasta; d = sumarDias(d, 1)) {
                elGrilla.appendChild(celdaDia(d, mapa[iso(d)] || []));
            }
        }

        function celdaDia(d, eventos) {
            var clave = iso(d);
            var fueraDeMes = st.vista === 'mes' && !mismoMes(d, st.ancla);
            var celda = h('div', {
                class: 'cal-celda' + (fueraDeMes ? ' fuera' : '') + (iso(st.hoy) === clave ? ' es-hoy' : '')
                    + (st.seleccionado === clave ? ' seleccionado' : '') + (eventos.length ? ' con-eventos' : '') + (d < st.hoy ? ' pasado' : ''),
                'data-fecha': clave
            });
            var cab = h('button', {
                type: 'button', class: 'cal-celda-cab',
                'aria-label': fechaLarga(d) + (eventos.length ? ', ' + eventos.length + (eventos.length === 1 ? ' evento' : ' eventos') : ', sin eventos'),
                onclick: function () {
                    seleccionar(clave);
                }
            }, h('span', {class: 'cal-num', text: '' + d.getDate()}));
            if (st.vista === 'semana') {
                cab.appendChild(h('span', {class: 'cal-mes-mini', text: MESES[d.getMonth()].slice(0, 3)}));
            }
            celda.appendChild(cab);

            var lista = h('ul', {class: 'cal-chips'});
            var maxVisibles = st.vista === 'semana' ? 99 : 2;
            eventos.slice(0, maxVisibles).forEach(function (e) {
                lista.appendChild(h('li', {},
                    h('button', {
                        type: 'button',
                        class: 'chip-evento cupo-' + claseCupo(e) + (d < st.hoy ? ' pasado' : ''),
                        title: e.titulo + ' · ' + e.hora + ' hs · ' + textoCupo(e),
                        onclick: function () {
                            seleccionar(clave, e.id);
                        }
                    }, h('span', {class: 'chip-hora', text: e.hora}), h('span', {class: 'chip-titulo', text: e.titulo}))));
            });
            if (eventos.length > maxVisibles) {
                lista.appendChild(h('li', {class: 'chip-mas'}, h('button', {
                    type: 'button', text: '+' + (eventos.length - maxVisibles) + ' más',
                    onclick: function () {
                        seleccionar(clave);
                    }
                })));
            }
            celda.appendChild(lista);
            if (eventos.length) {
                /* En pantallas chicas los chips se reemplazan por puntos de color. */
                var puntos = h('div', {class: 'cal-puntos', 'aria-hidden': 'true'});
                eventos.forEach(function (e) {
                    puntos.appendChild(h('span', {class: 'punto cupo-' + claseCupo(e)}));
                });
                celda.appendChild(puntos);
            }
            return celda;
        }

        function seleccionar(clave, eventoId) {
            st.seleccionado = clave;
            st.eventoAbierto = eventoId || null;
            elGrilla.querySelectorAll('.cal-celda').forEach(function (c) {
                c.classList.toggle('seleccionado', c.getAttribute('data-fecha') === clave);
            });
            pintarPanel();
            elPanel.scrollIntoView({behavior: 'smooth', block: 'nearest'});
        }

        function pintarPanel() {
            vaciar(elPanelLista);
            if (!st.seleccionado) {
                elPanelTitulo.textContent = 'Elegí un día del calendario';
                elPanelLista.appendChild(h('p', {class: 'franjas-estado',
                    text: 'Tocá un día o un evento para ver los detalles y reservar tu lugar. Los eventos resaltados tienen lugares disponibles.'}));
                return;
            }
            var f = parseISO(st.seleccionado);
            elPanelTitulo.textContent = capitalizar(fechaLarga(f));
            var eventos = porDia()[st.seleccionado] || [];
            if (!eventos.length) {
                elPanelLista.appendChild(h('p', {class: 'franjas-estado', text: 'No hay eventos programados para este día.'}));
                return;
            }
            eventos.forEach(function (e) {
                elPanelLista.appendChild(tarjetaEvento(e, f < st.hoy));
            });
        }

        function tarjetaEvento(e, pasado) {
            var cupo = claseCupo(e);
            var contForm = h('div', {class: 'evento-form', hidden: st.eventoAbierto !== e.id});
            var btnReservar = null;
            if (!pasado) {
                btnReservar = h('button', {
                    type: 'button', class: 'boton' + (cupo === 'completo' ? ' boton-secundario' : ''),
                    text: cupo === 'completo' ? 'Lista de espera' : 'Reservar lugar',
                    'aria-expanded': st.eventoAbierto === e.id ? 'true' : 'false',
                    onclick: function () {
                        var abrir = contForm.hidden;
                        contForm.hidden = !abrir;
                        btnReservar.setAttribute('aria-expanded', abrir ? 'true' : 'false');
                        if (abrir && !contForm.firstChild) {
                            contForm.appendChild(crearFormInscripcion(e, function () {
                    cargar(true);
                }));
                        }
                    }
                });
                if (st.eventoAbierto === e.id) {
                    contForm.appendChild(crearFormInscripcion(e, function () {
                    cargar(true);
                }));
                }
            }
            var barra = h('div', {class: 'barra-cupo'}, h('span', {
                class: 'barra-cupo-relleno cupo-' + cupo,
                style: 'width:' + Math.min(100, Math.round(((e.cupos - e.disponibles) / Math.max(1, e.cupos)) * 100)) + '%'
            }));
            return h('article', {class: 'evento-card'},
                h('img', {src: B.CTX + '/' + e.imagen, alt: e.titulo, loading: 'lazy'}),
                h('div', {class: 'evento-card-info'},
                    h('p', {class: 'evento-fecha', text: e.hora + ' hs'}),
                    h('h3', {text: e.titulo}),
                    h('p', {class: 'evento-desc', text: e.descripcion}),
                    barra,
                    h('p', {class: 'cupo-texto cupo-' + cupo, text: pasado ? 'Evento finalizado' : textoCupo(e) + ' · ' + e.cupos + ' en total'}),
                    h('div', {class: 'evento-card-acciones'}, btnReservar,
                        h('a', {class: 'boton boton-secundario', href: B.CTX + '/eventos/' + e.id, text: 'Ver detalle'})),
                    contForm));
        }

        /* --- Navegación --- */
        function mover(delta) {
            if (st.vista === 'mes') {
                st.ancla = new Date(st.ancla.getFullYear(), st.ancla.getMonth() + delta, 1);
            } else {
                st.ancla = sumarDias(st.ancla, 7 * delta);
            }
            st.seleccionado = null;
            cargar();
        }

        btnPrev.addEventListener('click', function () {
            mover(-1);
        });
        btnNext.addEventListener('click', function () {
            mover(1);
        });
        btnHoy.addEventListener('click', function () {
            st.ancla = new Date(st.hoy.getFullYear(), st.hoy.getMonth(), st.vista === 'mes' ? 1 : st.hoy.getDate());
            st.seleccionado = iso(st.hoy);
            cargar();
        });
        btnMes.addEventListener('click', function () {
            if (st.vista !== 'mes') {
                st.vista = 'mes';
                st.ancla = new Date(st.ancla.getFullYear(), st.ancla.getMonth(), 1);
                cargar();
            }
        });
        btnSemana.addEventListener('click', function () {
            if (st.vista !== 'semana') {
                st.vista = 'semana';
                st.ancla = st.seleccionado ? parseISO(st.seleccionado)
                    : (mismoMes(st.hoy, st.ancla) ? st.hoy : new Date(st.ancla.getFullYear(), st.ancla.getMonth(), 1));
                cargar();
            }
        });

        /* Arranque: mes actual (se corrige con la fecha del servidor en la primera respuesta). */
        st.hoy = new Date();
        st.hoy.setHours(0, 0, 0, 0);
        st.ancla = new Date(st.hoy.getFullYear(), st.hoy.getMonth(), 1);
        var inicial = parseISO(appEventos.getAttribute('data-inicial') || iso(st.hoy));
        st.ancla = new Date(inicial.getFullYear(), inicial.getMonth(), 1);
        if (appEventos.getAttribute('data-inicial')) {
            st.seleccionado = appEventos.getAttribute('data-inicial');
        }
        pintarPanel();
        cargar();
    }
})();
