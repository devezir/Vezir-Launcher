package org.json;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * JVM birim testleri için RFC 8259 uyumlu saf Java JSONObject uygulaması.
 * Yalnızca test classpath'inde yer alır; APK/DEX çıktısına kesinlikle dahil edilmez.
 */
public class JSONObject {

    public static final Object NULL = new Object() {
        @Override
        public boolean equals(Object o) {
            return o == this || o == null;
        }

        @Override
        public int hashCode() {
            return 0;
        }

        @Override
        public String toString() {
            return "null";
        }
    };

    private final Map<String, Object> harita = new LinkedHashMap<String, Object>();

    public JSONObject() {
    }

    public JSONObject(String json) throws JSONException {
        if (json == null) {
            throw new JSONException("Null JSON metni");
        }
        Object parsed = new Tokener(json).okuDeger();
        if (!(parsed instanceof JSONObject)) {
            throw new JSONException("JSONObject '{' ile başlamalıdır");
        }
        this.harita.putAll(((JSONObject) parsed).harita);
    }

    public JSONObject(Map<?, ?> copyFrom) {
        if (copyFrom != null) {
            for (Map.Entry<?, ?> e : copyFrom.entrySet()) {
                if (e.getKey() != null) {
                    harita.put(String.valueOf(e.getKey()), e.getValue() == null ? NULL : e.getValue());
                }
            }
        }
    }

    public int length() {
        return harita.size();
    }

    public boolean has(String name) {
        return name != null && harita.containsKey(name);
    }

    public boolean isNull(String name) {
        Object val = name != null ? harita.get(name) : null;
        return val == null || val == NULL;
    }

    public Iterator<String> keys() {
        return harita.keySet().iterator();
    }

    public Object remove(String name) {
        return name != null ? harita.remove(name) : null;
    }

    public JSONObject put(String name, Object value) throws JSONException {
        if (name == null) {
            throw new JSONException("Anahtar null olamaz");
        }
        if (value == null) {
            harita.remove(name);
        } else {
            harita.put(name, value);
        }
        return this;
    }

    public JSONObject put(String name, boolean value) throws JSONException {
        return put(name, Boolean.valueOf(value));
    }

    public JSONObject put(String name, int value) throws JSONException {
        return put(name, Integer.valueOf(value));
    }

    public JSONObject put(String name, long value) throws JSONException {
        return put(name, Long.valueOf(value));
    }

    public JSONObject put(String name, double value) throws JSONException {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new JSONException("Geçersiz sayısal değer");
        }
        return put(name, Double.valueOf(value));
    }

    public Object opt(String name) {
        return name != null ? harita.get(name) : null;
    }

    public Object get(String name) throws JSONException {
        Object val = opt(name);
        if (val == null) {
            throw new JSONException("Bulunamayan anahtar: " + name);
        }
        return val;
    }

    public String optString(String name) {
        return optString(name, "");
    }

    public String optString(String name, String fallback) {
        Object val = opt(name);
        if (val == null || val == NULL) {
            return fallback;
        }
        return String.valueOf(val);
    }

    public String getString(String name) throws JSONException {
        Object val = get(name);
        if (val == NULL) {
            throw new JSONException("Null string: " + name);
        }
        return String.valueOf(val);
    }

    public int optInt(String name) {
        return optInt(name, 0);
    }

    public int optInt(String name, int fallback) {
        Number n = sayiyaCevir(opt(name));
        return n != null ? n.intValue() : fallback;
    }

    public int getInt(String name) throws JSONException {
        Object val = get(name);
        Number n = sayiyaCevir(val);
        if (n == null) {
            throw new JSONException("int değer değil: " + name);
        }
        return n.intValue();
    }

    public long optLong(String name) {
        return optLong(name, 0L);
    }

    public long optLong(String name, long fallback) {
        Number n = sayiyaCevir(opt(name));
        return n != null ? n.longValue() : fallback;
    }

    public long getLong(String name) throws JSONException {
        Object val = get(name);
        Number n = sayiyaCevir(val);
        if (n == null) {
            throw new JSONException("long değer değil: " + name);
        }
        return n.longValue();
    }

    public double optDouble(String name) {
        return optDouble(name, Double.NaN);
    }

    public double optDouble(String name, double fallback) {
        Number n = sayiyaCevir(opt(name));
        return n != null ? n.doubleValue() : fallback;
    }

    public double getDouble(String name) throws JSONException {
        Object val = get(name);
        Number n = sayiyaCevir(val);
        if (n == null) {
            throw new JSONException("double değer değil: " + name);
        }
        return n.doubleValue();
    }

    public boolean optBoolean(String name) {
        return optBoolean(name, false);
    }

    public boolean optBoolean(String name, boolean fallback) {
        Object val = opt(name);
        if (val instanceof Boolean) return ((Boolean) val).booleanValue();
        if (val instanceof String) {
            String s = (String) val;
            if ("true".equalsIgnoreCase(s)) return true;
            if ("false".equalsIgnoreCase(s)) return false;
        }
        return fallback;
    }

    public boolean getBoolean(String name) throws JSONException {
        Object val = get(name);
        if (val instanceof Boolean) return ((Boolean) val).booleanValue();
        if (val instanceof String) {
            String s = (String) val;
            if ("true".equalsIgnoreCase(s)) return true;
            if ("false".equalsIgnoreCase(s)) return false;
        }
        throw new JSONException("boolean değer değil: " + name);
    }

    public JSONObject optJSONObject(String name) {
        Object val = opt(name);
        return (val instanceof JSONObject) ? (JSONObject) val : null;
    }

    public JSONObject getJSONObject(String name) throws JSONException {
        Object val = get(name);
        if (val instanceof JSONObject) return (JSONObject) val;
        throw new JSONException("JSONObject değil: " + name);
    }

    public JSONArray optJSONArray(String name) {
        Object val = opt(name);
        return (val instanceof JSONArray) ? (JSONArray) val : null;
    }

    public JSONArray getJSONArray(String name) throws JSONException {
        Object val = get(name);
        if (val instanceof JSONArray) return (JSONArray) val;
        throw new JSONException("JSONArray değil: " + name);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        yazJson(sb, 0, -1);
        return sb.toString();
    }

    public String toString(int indentSpaces) {
        StringBuilder sb = new StringBuilder();
        yazJson(sb, 0, Math.max(0, indentSpaces));
        return sb.toString();
    }

    void yazJson(StringBuilder sb, int depth, int indentSpaces) {
        sb.append('{');
        boolean ilk = true;
        for (Map.Entry<String, Object> e : harita.entrySet()) {
            if (!ilk) {
                sb.append(',');
            }
            if (indentSpaces > 0) {
                sb.append('\n');
                boslukEkle(sb, depth + indentSpaces);
            }
            kacisliMetinYaz(sb, e.getKey());
            sb.append(indentSpaces > 0 ? ": " : ":");
            degerYaz(sb, e.getValue(), depth + indentSpaces, indentSpaces);
            ilk = false;
        }
        if (!ilk && indentSpaces > 0) {
            sb.append('\n');
            boslukEkle(sb, depth);
        }
        sb.append('}');
    }

    static void boslukEkle(StringBuilder sb, int adet) {
        for (int i = 0; i < adet; i++) {
            sb.append(' ');
        }
    }

    static Number sayiyaCevir(Object val) {
        if (val instanceof Number) return (Number) val;
        if (val instanceof String) {
            try {
                return Double.valueOf((String) val);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    static void degerYaz(StringBuilder sb, Object val, int depth, int indentSpaces) {
        if (val == null || val == NULL) {
            sb.append("null");
        } else if (val instanceof JSONObject) {
            ((JSONObject) val).yazJson(sb, depth, indentSpaces);
        } else if (val instanceof JSONArray) {
            ((JSONArray) val).yazJson(sb, depth, indentSpaces);
        } else if (val instanceof Boolean || val instanceof Number) {
            sb.append(String.valueOf(val));
        } else {
            kacisliMetinYaz(sb, String.valueOf(val));
        }
    }

    static void kacisliMetinYaz(StringBuilder sb, String s) {
        sb.append('"');
        if (s != null) {
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                switch (c) {
                    case '"': sb.append("\\\""); break;
                    case '\\': sb.append("\\\\"); break;
                    case '\b': sb.append("\\b"); break;
                    case '\f': sb.append("\\f"); break;
                    case '\n': sb.append("\\n"); break;
                    case '\r': sb.append("\\r"); break;
                    case '\t': sb.append("\\t"); break;
                    default:
                        if (c < 0x20) {
                            sb.append(String.format("\\u%04x", (int) c));
                        } else {
                            sb.append(c);
                        }
                        break;
                }
            }
        }
        sb.append('"');
    }

    static final class Tokener {
        private final String s;
        private int pos = 0;

        Tokener(String s) {
            this.s = s != null ? s : "";
        }

        Object okuDeger() throws JSONException {
            boslukAtla();
            if (pos >= s.length()) {
                throw new JSONException("Beklenmeyen JSON sonu");
            }
            char c = s.charAt(pos);
            if (c == '{') return okuNesne();
            if (c == '[') return okuDizi();
            if (c == '"') return okuMetin();
            if (c == 't' && s.startsWith("true", pos)) { pos += 4; return Boolean.TRUE; }
            if (c == 'f' && s.startsWith("false", pos)) { pos += 5; return Boolean.FALSE; }
            if (c == 'n' && s.startsWith("null", pos)) { pos += 4; return NULL; }
            if (c == '-' || (c >= '0' && c <= '9')) return okuSayi();
            throw new JSONException("Beklenmeyen karakter '" + c + "' konum: " + pos);
        }

        private JSONObject okuNesne() throws JSONException {
            JSONObject obj = new JSONObject();
            pos++; // '{'
            boslukAtla();
            if (pos < s.length() && s.charAt(pos) == '}') {
                pos++;
                return obj;
            }
            while (true) {
                boslukAtla();
                if (pos >= s.length() || s.charAt(pos) != '"') {
                    throw new JSONException("Nesne anahtarı bekliyor, konum: " + pos);
                }
                String key = okuMetin();
                boslukAtla();
                if (pos >= s.length() || s.charAt(pos) != ':') {
                    throw new JSONException("':' bekliyor, konum: " + pos);
                }
                pos++;
                Object val = okuDeger();
                obj.put(key, val);
                boslukAtla();
                if (pos >= s.length()) {
                    throw new JSONException("Kapanmamış JSONObject");
                }
                char sonraki = s.charAt(pos++);
                if (sonraki == '}') {
                    return obj;
                }
                if (sonraki != ',') {
                    throw new JSONException("',' veya '}' bekliyor, konum: " + (pos - 1));
                }
            }
        }

        private JSONArray okuDizi() throws JSONException {
            JSONArray arr = new JSONArray();
            pos++; // '['
            boslukAtla();
            if (pos < s.length() && s.charAt(pos) == ']') {
                pos++;
                return arr;
            }
            while (true) {
                Object val = okuDeger();
                arr.put(val);
                boslukAtla();
                if (pos >= s.length()) {
                    throw new JSONException("Kapanmamış JSONArray");
                }
                char sonraki = s.charAt(pos++);
                if (sonraki == ']') {
                    return arr;
                }
                if (sonraki != ',') {
                    throw new JSONException("',' veya ']' bekliyor, konum: " + (pos - 1));
                }
            }
        }

        private String okuMetin() throws JSONException {
            pos++; // '"'
            StringBuilder sb = new StringBuilder();
            while (pos < s.length()) {
                char c = s.charAt(pos++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c == '\\') {
                    if (pos >= s.length()) {
                        throw new JSONException("Tamamlanmamış kaçış dizisi");
                    }
                    char esc = s.charAt(pos++);
                    switch (esc) {
                        case '"': sb.append('"'); break;
                        case '\\': sb.append('\\'); break;
                        case '/': sb.append('/'); break;
                        case 'b': sb.append('\b'); break;
                        case 'f': sb.append('\f'); break;
                        case 'n': sb.append('\n'); break;
                        case 'r': sb.append('\r'); break;
                        case 't': sb.append('\t'); break;
                        case 'u':
                            if (pos + 4 > s.length()) {
                                throw new JSONException("Geçersiz unicode kaçış dizisi");
                            }
                            String hex = s.substring(pos, pos + 4);
                            pos += 4;
                            try {
                                sb.append((char) Integer.parseInt(hex, 16));
                            } catch (NumberFormatException nfe) {
                                throw new JSONException("Geçersiz hex unicode: " + hex);
                            }
                            break;
                        default:
                            throw new JSONException("Geçersiz kaçış karakteri: \\" + esc);
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new JSONException("Kapanmamış metin sabiti");
        }

        private Number okuSayi() throws JSONException {
            int bas = pos;
            if (s.charAt(pos) == '-') pos++;
            boolean ondalik = false;
            while (pos < s.length()) {
                char c = s.charAt(pos);
                if (c >= '0' && c <= '9') {
                    pos++;
                } else if (c == '.' || c == 'e' || c == 'E' || c == '+' || c == '-') {
                    if (pos == bas) break;
                    ondalik = true;
                    pos++;
                } else {
                    break;
                }
            }
            String numStr = s.substring(bas, pos);
            try {
                if (ondalik) {
                    return Double.valueOf(numStr);
                }
                long l = Long.parseLong(numStr);
                if (l >= Integer.MIN_VALUE && l <= Integer.MAX_VALUE) {
                    return Integer.valueOf((int) l);
                }
                return Long.valueOf(l);
            } catch (NumberFormatException e) {
                throw new JSONException("Geçersiz sayı: " + numStr);
            }
        }

        private void boslukAtla() {
            while (pos < s.length()) {
                char c = s.charAt(pos);
                if (c == ' ' || c == '\t' || c == '\n' || c == '\r' || c == '\ufeff') {
                    pos++;
                } else {
                    break;
                }
            }
        }
    }
}
