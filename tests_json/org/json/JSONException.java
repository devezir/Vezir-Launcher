package org.json;

/**
 * JVM birim testleri için saf Java JSON istisna sınıfı (android.jar Stub! yerine geçer).
 */
public class JSONException extends Exception {
    public JSONException(String message) {
        super(message);
    }

    public JSONException(String message, Throwable cause) {
        super(message, cause);
    }

    public JSONException(Throwable cause) {
        super(cause);
    }
}
