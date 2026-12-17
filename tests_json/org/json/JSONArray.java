package org.json;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * JVM birim testleri için RFC 8259 uyumlu saf Java JSONArray uygulaması.
 * Yalnızca test classpath'inde yer alır; APK/DEX çıktısına kesinlikle dahil edilmez.
 */
public class JSONArray {

    private final List<Object> liste = new ArrayList<Object>();

    public JSONArray() {
    }

    public JSONArray(String json) throws JSONException {
        if (json == null) {
            throw new JSONException("Null JSON dizi metni");
        }
        Object parsed = new JSONObject.Tokener(json).okuDeger();
        if (!(parsed instanceof JSONArray)) {
            throw new JSONException("JSONArray '[' ile başlamalıdır");
        }
        this.liste.addAll(((JSONArray) parsed).liste);
    }

    public JSONArray(Collection<?> copyFrom) {
        if (copyFrom != null) {
            for (Object item : copyFrom) {
                liste.add(item == null ? JSONObject.NULL : item);
            }
        }
    }

    public int length() {
        return liste.size();
    }

    public boolean isNull(int index) {
        Object val = opt(index);
        return val == null || val == JSONObject.NULL;
    }

    public JSONArray put(Object value) {
        liste.add(value == null ? JSONObject.NULL : value);
        return this;
    }

    public JSONArray put(boolean value) {
        return put(Boolean.valueOf(value));
    }

    public JSONArray put(int value) {
        return put(Integer.valueOf(value));
    }

    public JSONArray put(long value) {
        return put(Long.valueOf(value));
    }

    public JSONArray put(double value) throws JSONException {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new JSONException("Geçersiz sayısal değer");
        }
        return put(Double.valueOf(value));
    }

    public JSONArray put(int index, Object value) throws JSONException {
        if (index < 0) {
            throw new JSONException("Negatif dizi indeksi: " + index);
        }
        while (liste.size() <= index) {
            liste.add(JSONObject.NULL);
        }
        liste.set(index, value == null ? JSONObject.NULL : value);
        return this;
    }

    public Object opt(int index) {
        return (index >= 0 && index < liste.size()) ? liste.get(index) : null;
    }

    public Object get(int index) throws JSONException {
        Object val = opt(index);
        if (val == null) {
            throw new JSONException("Geçersiz dizi indeksi: " + index);
        }
        return val;
    }

    public String optString(int index) {
        return optString(index, "");
    }

    public String optString(int index, String fallback) {
        Object val = opt(index);
        if (val == null || val == JSONObject.NULL) {
            return fallback;
        }
        return String.valueOf(val);
    }

    public String getString(int index) throws JSONException {
        Object val = get(index);
        if (val == JSONObject.NULL) {
            throw new JSONException("Null string indekste: " + index);
        }
        return String.valueOf(val);
    }

    public int optInt(int index) {
        return optInt(index, 0);
    }

    public int optInt(int index, int fallback) {
        Number n = JSONObject.sayiyaCevir(opt(index));
        return n != null ? n.intValue() : fallback;
    }

    public int getInt(int index) throws JSONException {
        Object val = get(index);
        Number n = JSONObject.sayiyaCevir(val);
        if (n == null) {
            throw new JSONException("int değer değil: " + index);
        }
        return n.intValue();
    }

    public long optLong(int index) {
        return optLong(index, 0L);
    }

    public long optLong(int index, long fallback) {
        Number n = JSONObject.sayiyaCevir(opt(index));
        return n != null ? n.longValue() : fallback;
    }

    public long getLong(int index) throws JSONException {
        Object val = get(index);
        Number n = JSONObject.sayiyaCevir(val);
        if (n == null) {
            throw new JSONException("long değer değil: " + index);
        }
        return n.longValue();
    }

    public double optDouble(int index) {
        return optDouble(index, Double.NaN);
    }

    public double optDouble(int index, double fallback) {
        Number n = JSONObject.sayiyaCevir(opt(index));
        return n != null ? n.doubleValue() : fallback;
    }

    public double getDouble(int index) throws JSONException {
        Object val = get(index);
        Number n = JSONObject.sayiyaCevir(val);
        if (n == null) {
            throw new JSONException("double değer değil: " + index);
        }
        return n.doubleValue();
    }

    public boolean optBoolean(int index) {
        return optBoolean(index, false);
    }

    public boolean optBoolean(int index, boolean fallback) {
        Object val = opt(index);
        if (val instanceof Boolean) return ((Boolean) val).booleanValue();
        if (val instanceof String) {
            String s = (String) val;
            if ("true".equalsIgnoreCase(s)) return true;
            if ("false".equalsIgnoreCase(s)) return false;
        }
        return fallback;
    }

    public boolean getBoolean(int index) throws JSONException {
        Object val = get(index);
        if (val instanceof Boolean) return ((Boolean) val).booleanValue();
        if (val instanceof String) {
            String s = (String) val;
            if ("true".equalsIgnoreCase(s)) return true;
            if ("false".equalsIgnoreCase(s)) return false;
        }
        throw new JSONException("boolean değer değil: " + index);
    }

    public JSONObject optJSONObject(int index) {
        Object val = opt(index);
        return (val instanceof JSONObject) ? (JSONObject) val : null;
    }

    public JSONObject getJSONObject(int index) throws JSONException {
        Object val = get(index);
        if (val instanceof JSONObject) return (JSONObject) val;
        throw new JSONException("JSONObject değil: " + index);
    }

    public JSONArray optJSONArray(int index) {
        Object val = opt(index);
        return (val instanceof JSONArray) ? (JSONArray) val : null;
    }

    public JSONArray getJSONArray(int index) throws JSONException {
        Object val = get(index);
        if (val instanceof JSONArray) return (JSONArray) val;
        throw new JSONException("JSONArray değil: " + index);
    }

    public Object remove(int index) {
        return (index >= 0 && index < liste.size()) ? liste.remove(index) : null;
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
        sb.append('[');
        for (int i = 0; i < liste.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            if (indentSpaces > 0) {
                sb.append('\n');
                JSONObject.boslukEkle(sb, depth + indentSpaces);
            }
            JSONObject.degerYaz(sb, liste.get(i), depth + indentSpaces, indentSpaces);
        }
        if (!liste.isEmpty() && indentSpaces > 0) {
            sb.append('\n');
            JSONObject.boslukEkle(sb, depth);
        }
        sb.append(']');
    }
}
