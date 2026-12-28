package com.arabizi.keyboard;

import android.inputmethodservice.InputMethodService;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import java.util.*;

public class KeyboardService extends InputMethodService {
    private static final String LETTERS = "ابتثجحخدذرزسشصضطظعغفقكلمنهويأإآءؤئةى";
    private static final String[] LATIN = {"a","b","t","th","j","7","5","d","th","r","z","s","sh","9","9'",
        "6","6'","3","3'","f","8","k","l","m","n","h","o","i","2a","2e","2a","2","2","2","a","a"};
    private static final Map<String, String> SPECIAL = new HashMap<>();
    static { SPECIAL.put("الوو", "Alllo"); } // ضيف كلماتك الخاصة هون

    private boolean arabizi = true;
    private final StringBuilder arabic = new StringBuilder();
    private String typed = "";

    @Override public void onStartInput(EditorInfo info, boolean restarting) { reset(); }
    @Override public boolean onEvaluateFullscreenMode() { return false; }
    private void reset() { arabic.setLength(0); typed = ""; }

    @Override public View onCreateInputView() {
        LinearLayout board = new LinearLayout(this);
        board.setOrientation(LinearLayout.VERTICAL);
        board.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        board.setBackgroundColor(0xff202124);
        for (String keys : new String[]{"ضصثقفغعهخحجد", "شسيبلاتنمكط", "ئءؤرىةوزظذ", "أإآ،؟.!"}) {
            LinearLayout row = row(board);
            for (char c : keys.toCharArray()) key(row, String.valueOf(c), 1, () -> type(c));
        }
        LinearLayout row = row(board);
        key(row, "🌐", 1.5f, () -> ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker());
        Button mode = key(row, "عربيزي", 2, null);
        mode.setOnClickListener(v -> {
            arabizi = !arabizi; reset();
            mode.setText(arabizi ? "عربيزي" : "عربي");
        });
        key(row, "مسافة", 4, this::space);
        key(row, "⌫", 1.5f, () -> { reset(); sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL); });
        key(row, "⏎", 1.5f, () -> { finishWord(); sendKeyChar('\n'); });
        return board;
    }

    private LinearLayout row(LinearLayout board) {
        LinearLayout r = new LinearLayout(this);
        board.addView(r);
        return r;
    }

    private Button key(LinearLayout row, String label, float weight, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(18);
        b.setPadding(0, 0, 0, 0);
        b.setMinWidth(0); b.setMinimumWidth(0);
        if (action != null) b.setOnClickListener(v -> action.run());
        int h = (int) (46 * getResources().getDisplayMetrics().density);
        row.addView(b, new LinearLayout.LayoutParams(0, h, weight));
        return b;
    }

    private void type(char c) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        int i = LETTERS.indexOf(c);
        if (!arabizi || i < 0) {
            if (i < 0) finishWord();
            ic.commitText(String.valueOf(c), 1);
            return;
        }
        String out = LATIN[i];
        if (arabic.length() == 0 && c == 'و') out = "w";
        if (arabic.length() == 0 && c == 'ي') out = "y";
        arabic.append(c);
        typed += out;
        ic.commitText(out, 1);
    }

    private void finishWord() {
        InputConnection ic = getCurrentInputConnection();
        String special = SPECIAL.get(arabic.toString());
        if (ic != null && special != null) {
            CharSequence before = ic.getTextBeforeCursor(typed.length(), 0);
            if (before != null && typed.contentEquals(before)) {
                ic.deleteSurroundingText(typed.length(), 0);
                ic.commitText(special, 1);
            }
        }
        reset();
    }

    private void space() {
        finishWord();
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(" ", 1);
    }
}
