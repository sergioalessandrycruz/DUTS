package co.edu.uts.sandrypay.util;

import java.util.UUID;

/** Genera identificadores únicos cortos con un prefijo legible (ej: USR-3F2A9C1B). */
public final class GeneradorId {

    private GeneradorId() {
    }

    public static String nuevo(String prefijo) {
        String aleatorio = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return prefijo + "-" + aleatorio;
    }
}
