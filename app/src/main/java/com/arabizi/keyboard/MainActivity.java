package com.arabizi.keyboard;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;

public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(40, 160, 40, 40);
        Button on = new Button(this);
        on.setText("1) فعّل الكيبورد");
        on.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        Button pick = new Button(this);
        pick.setText("2) اختار الكيبورد");
        pick.setOnClickListener(v -> ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker());
        EditText test = new EditText(this);
        test.setHint("جرّب هون");
        l.addView(on); l.addView(pick); l.addView(test);
        setContentView(l);
    }
}
