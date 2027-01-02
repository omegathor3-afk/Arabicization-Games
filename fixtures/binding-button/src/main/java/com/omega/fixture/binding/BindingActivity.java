package com.omega.fixture.binding;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.app.LocaleManager;
import android.os.LocaleList;
import android.widget.Button;
import android.widget.TextView;

/**
 * A fixture activity, not a game: it does what a game's UI layer does with an input binding.
 *
 * The string table holds "[interact] Open the door". The label the player reads has the token replaced by an icon,
 * and the token itself is never translated - if the Arabic build turned it into Arabic text, the swap below finds
 * nothing and the button shows the raw token, which is the failure this fixture exists to catch.
 */
public class BindingActivity extends Activity {

    static final String BINDING_TOKEN = "[interact]";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // The APK localizer adds an -ar resource configuration. Select Arabic as this
        // fixture app's locale so the device test verifies Android resource resolution,
        // rather than accidentally exercising the English default on an English emulator.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            LocaleManager localeManager = getSystemService(LocaleManager.class);
            if (localeManager != null) {
                LocaleList applicationLocales = localeManager.getApplicationLocales();
                // An empty LocaleList is valid before the user selects an app language.
                // LocaleList.get(0) returns null in that state, so guard it before getLanguage().
                if (applicationLocales.isEmpty() || applicationLocales.get(0) == null
                        || !"ar".equals(applicationLocales.get(0).getLanguage())) {
                    localeManager.setApplicationLocales(LocaleList.forLanguageTags("ar"));
                    return; // LocaleManager recreates the activity with the Arabic resources.
                }
            }
        }
        setContentView(R.layout.activity_binding);
        Button button = findViewById(R.id.binding_button);
        TextView result = findViewById(R.id.binding_result);
        String label = getString(R.string.binding_button_label);
        boolean bindingPresent = label.contains(BINDING_TOKEN);
        // The swap a game's UI layer performs: token out, icon in. The token stays in the resource either way.
        button.setText(label.replace(BINDING_TOKEN, "\uD83D\uDC46"));
        button.setOnClickListener(v -> result.setText(
                bindingPresent ? R.string.binding_result_fired : R.string.binding_result_idle));
    }
}
