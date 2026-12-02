package com.blossom.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/* JSON mínimo, sin librerías externas (Tomcat no trae JSON-P/JSON-B y así el WAR queda más liviano).
Escribe objetos, listas, textos, números y booleanos, y lee el cuerpo JSON que mandan los formularios del sitio. */
public final class Json {

    private static final int PROFUNDIDAD_MAXIMA = 8;

    private Json() {
    }

    /* Objeto JSON que se arma encadenando add(...). Mantiene el orden en que se agregan las claves. */
    public static final class Obj extends LinkedHashMap<String, Object> {
        public Obj add(String clave, Object valor) {
            put(clave, valor);
            return this;
        }
    }

    public static Obj obj() {
        return new Obj();
    }

    public static List<Object> lista() {
        return new ArrayList<>();
    }

    /* ---------- Escritura ---------- */

    public static String escribir(Object valor) {
        StringBuilder sb = new StringBuilder();
        escribir(valor, sb);
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private static void escribir(Object v, StringBuilder sb) {
        if (v == null) {
            sb.append("null");
        } else if (v instanceof String || v instanceof Character) {
            texto(v.toString(), sb);
        } else if (v instanceof Boolean) {
            sb.append(v);
        } else if (v instanceof Number) {
            sb.append(v);
        } else if (v instanceof Map) {
            sb.append('{');
            boolean primero = true;
            for (Map.Entry<String, Object> e : ((Map<String, Object>) v).entrySet()) {
                if (!primero) {
                    sb.append(',');
                }
                primero = false;
                texto(e.getKey(), sb);
                sb.append(':');
                escribir(e.getValue(), sb);
            }
            sb.append('}');
        } else if (v instanceof Iterable) {
            sb.append('[');
            boolean primero = true;
            for (Object o : (Iterable<Object>) v) {
                if (!primero) {
                    sb.append(',');
                }
                primero = false;
                escribir(o, sb);
            }
            sb.append(']');
        } else {
            texto(v.toString(), sb);
        }
    }

    private static void texto(String s, StringBuilder sb) {
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
    }

    /* ---------- Lectura ---------- */

    /* Lee un objeto JSON. Los valores quedan como String, Long/Double, Boolean, null, Map o List. */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> leerObjeto(String json) {
        Lector lector = new Lector(json);
        lector.saltarEspacios();
        Object v = lector.valor(0);
        lector.saltarEspacios();
        if (!(v instanceof Map) || !lector.fin()) {
            throw new IllegalArgumentException("JSON inválido");
        }
        return (Map<String, Object>) v;
    }

    private static final class Lector {
        private final String s;
        private int i;

        Lector(String s) {
            this.s = s == null ? "" : s;
        }

        boolean fin() {
            return i >= s.length();
        }

        void saltarEspacios() {
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
                i++;
            }
        }

        private char actual() {
            if (i >= s.length()) {
                throw new IllegalArgumentException("JSON incompleto");
            }
            return s.charAt(i);
        }

        private void esperar(char c) {
            if (actual() != c) {
                throw new IllegalArgumentException("Se esperaba '" + c + "'");
            }
            i++;
        }

        Object valor(int profundidad) {
            if (profundidad > PROFUNDIDAD_MAXIMA) {
                throw new IllegalArgumentException("JSON demasiado anidado");
            }
            char c = actual();
            if (c == '{') {
                return objeto(profundidad);
            }
            if (c == '[') {
                return arreglo(profundidad);
            }
            if (c == '"') {
                return cadena();
            }
            if (s.startsWith("true", i)) {
                i += 4;
                return Boolean.TRUE;
            }
            if (s.startsWith("false", i)) {
                i += 5;
                return Boolean.FALSE;
            }
            if (s.startsWith("null", i)) {
                i += 4;
                return null;
            }
            return numero();
        }

        private Map<String, Object> objeto(int profundidad) {
            Map<String, Object> m = new LinkedHashMap<>();
            esperar('{');
            saltarEspacios();
            if (actual() == '}') {
                i++;
                return m;
            }
            while (true) {
                saltarEspacios();
                String clave = cadena();
                saltarEspacios();
                esperar(':');
                saltarEspacios();
                m.put(clave, valor(profundidad + 1));
                saltarEspacios();
                if (actual() == ',') {
                    i++;
                } else {
                    esperar('}');
                    return m;
                }
            }
        }

        private List<Object> arreglo(int profundidad) {
            List<Object> l = new ArrayList<>();
            esperar('[');
            saltarEspacios();
            if (actual() == ']') {
                i++;
                return l;
            }
            while (true) {
                saltarEspacios();
                l.add(valor(profundidad + 1));
                saltarEspacios();
                if (actual() == ',') {
                    i++;
                } else {
                    esperar(']');
                    return l;
                }
            }
        }

        private String cadena() {
            esperar('"');
            StringBuilder sb = new StringBuilder();
            while (true) {
                char c = actual();
                i++;
                if (c == '"') {
                    return sb.toString();
                }
                if (c != '\\') {
                    sb.append(c);
                    continue;
                }
                char e = actual();
                i++;
                switch (e) {
                    case '"', '\\', '/' -> sb.append(e);
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'u' -> {
                        if (i + 4 > s.length()) {
                            throw new IllegalArgumentException("Escape unicode inválido");
                        }
                        sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                        i += 4;
                    }
                    default -> throw new IllegalArgumentException("Escape inválido");
                }
            }
        }

        private Number numero() {
            int inicio = i;
            while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) {
                i++;
            }
            if (inicio == i) {
                throw new IllegalArgumentException("Valor JSON inválido");
            }
            String t = s.substring(inicio, i);
            if (t.contains(".") || t.contains("e") || t.contains("E")) {
                return Double.valueOf(t);
            }
            return Long.valueOf(t);
        }
    }
}
