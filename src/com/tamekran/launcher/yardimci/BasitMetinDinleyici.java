package com.tamekran.launcher.yardimci;


import com.tamekran.launcher.*;
import com.tamekran.launcher.R;
import com.tamekran.launcher.arayuz.*;
import com.tamekran.launcher.depo.*;
import com.tamekran.launcher.model.*;
import com.tamekran.launcher.sistem.*;
import android.text.Editable;
import android.text.TextWatcher;

/**
 * Tek metotlu TextWatcher temel sınıfı (DRY).
 * Arama ve filtreleme alanlarında tekrarlanan boş beforeTextChanged/onTextChanged bloklarını ortadan kaldırır.
 */
public abstract class BasitMetinDinleyici implements TextWatcher {

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {}

    @Override
    public void afterTextChanged(Editable s) {
        onMetinDegisti(s != null ? s.toString() : "");
    }

    /** Metin değiştiğinde null-güvenli içerikle çağrılır. */
    protected abstract void onMetinDegisti(String metin);
}
