package com.minedu.planificacion.diploma.certificacion_backend.helpers;

import java.security.SecureRandom;

public class GeneradorCodigo {
    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String generarCodigo(int longitud) {
        StringBuilder sb = new StringBuilder(longitud);
        for (int i = 0; i < longitud; i++) {
            int index = RANDOM.nextInt(ALFABETO.length());
            sb.append(ALFABETO.charAt(index));
        }
        return sb.toString();
    }
}
