package com.blossom.util;

/* Error de negocio de la agenda (sin lugar, día cerrado, datos fuera de regla...). Es distinto de un SQLException: el mensaje
está pensado para mostrárselo tal cual a la persona que reserva. */
public class AgendaException extends Exception {

    public AgendaException(String mensaje) {
        super(mensaje);
    }
}
