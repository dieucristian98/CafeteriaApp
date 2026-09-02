package com.blossom.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

// Proteccion para hashear contraseñas del panel admin con SHA-256.
public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hash(String texto) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    public static boolean coincide(String textoPlano, String hashGuardado) {
        if (textoPlano == null || hashGuardado == null) {
            return false;
        }
        return hash(textoPlano).equalsIgnoreCase(hashGuardado);
    }
}
