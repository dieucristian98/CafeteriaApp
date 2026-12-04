/* Check-in del panel: si el navegador lo soporta (BarcodeDetector, por ejemplo Chrome en Android) muestra un botón para escanear el QR
con la cámara. Si no, el personal puede usar la cámara nativa del celular: el QR ya abre esta página con el código cargado. */
(function () {
    'use strict';

    var boton = document.getElementById('checkin-escanear');
    var caja = document.getElementById('checkin-video-caja');
    var video = document.getElementById('checkin-video');
    var cerrar = document.getElementById('checkin-detener');
    var campo = document.getElementById('checkin-codigo');
    if (!boton || !caja || !video || !cerrar || !campo || !('BarcodeDetector' in window)
            || !navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
        return;
    }
    boton.hidden = false;

    var flujo = null;
    var activo = false;

    function detener() {
        activo = false;
        if (flujo) {
            flujo.getTracks().forEach(function (t) {
                t.stop();
            });
            flujo = null;
        }
        video.srcObject = null;
        caja.hidden = true;
        boton.hidden = false;
    }

    /* El QR trae una URL con ?codigo=XXX; si fuera un código suelto también sirve. */
    function extraerCodigo(texto) {
        try {
            var c = new URL(texto).searchParams.get('codigo');
            if (c) {
                return c;
            }
        } catch (e) {
        }
        return /^(BLS|EVT)-[A-Z0-9]{6}$/i.test(texto.trim()) ? texto.trim() : null;
    }

    boton.addEventListener('click', async function () {
        try {
            var detector = new window.BarcodeDetector({formats: ['qr_code']});
            flujo = await navigator.mediaDevices.getUserMedia({video: {facingMode: 'environment'}});
            video.srcObject = flujo;
            await video.play();
            caja.hidden = false;
            boton.hidden = true;
            activo = true;
            (async function ciclo() {
                while (activo) {
                    try {
                        var codigos = await detector.detect(video);
                        for (var i = 0; i < codigos.length; i++) {
                            var codigo = extraerCodigo(codigos[i].rawValue || '');
                            if (codigo) {
                                detener();
                                campo.value = codigo.toUpperCase();
                                campo.form.submit();
                                return;
                            }
                        }
                    } catch (e) {
                    }
                    await new Promise(function (r) {
                        setTimeout(r, 250);
                    });
                }
            })();
        } catch (e) {
            detener();
            window.alert('No pudimos abrir la cámara. Revisá los permisos del navegador o escribí el código a mano.');
        }
    });
    cerrar.addEventListener('click', detener);
})();
