package com.blossom.util;

import java.security.SecureRandom;

/* Genera los códigos de reserva que ve el cliente, por ejemplo BLS-7K3F9X (mesas) o EVT-4H8QW2 (eventos).
Se evitan caracteres que se confunden (0/O, 1/I). */
public final class Codigos {

    private static final String ALFABETO = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final SecureRandom RANDOM = new SecureRandom();

    private Codigos() {
    }

    public static String nuevo(String prefijo) {
        StringBuilder sb = new StringBuilder(prefijo).append('-');
        for (int i = 0; i < 6; i++) {
            sb.append(ALFABETO.charAt(RANDOM.nextInt(ALFABETO.length())));
        }
        return sb.toString();
    }

    public static String normalizar(String codigo) {
        return codigo == null ? "" : codigo.trim().toUpperCase();
    }
}
