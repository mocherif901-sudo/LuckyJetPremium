package com.example.luckyjetpremium;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class MainActivity extends Activity {
    private static final String PREFS = "lucky_jet_stats";
    private static final String HISTORY_KEY = "multipliers";
    private static final int MAX_HISTORY = 100;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ArrayDeque<String> history = new ArrayDeque<>();

    private TextView clockView, countdownView, targetView, statusView;
    private TextView statsView, frequencyView, historyView;
    private EditText multiplierInput;
    private Button estimateButton;
    private long targetMillis = 0L;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            long now = System.currentTimeMillis();
            clockView.setText("HEURE DE CÔTE D’IVOIRE  •  " + format(now, "HH:mm:ss"));

            if (targetMillis > 0L) {
                long remaining = Math.max(0L, targetMillis - now);
                long seconds = remaining / 1000L;
                countdownView.setText(String.format(Locale.FRANCE, "%02d:%02d",
                        seconds / 60, seconds % 60));
                targetView.setText("Heure cible : " + format(targetMillis, "HH:mm:ss") + " (GMT)");

                if (remaining == 0L) {
                    targetMillis = 0L;
                    statusView.setText("Compte à rebours terminé. Le prochain multiplicateur reste inconnu.");
                    estimateButton.setText("LANCER UN NOUVEAU COMPTE À REBOURS");
                }
            }
            handler.postDelayed(this, 1000L);
        }
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(0xFF071426);
        getWindow().setNavigationBarColor(0xFF071426);
        loadHistory();
        buildUi();
        refreshAnalysis();
        handler.post(ticker);
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(0xFF071426);
        

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(22), dp(20), dp(24));
        scroll.addView(page);
ImageView logo = new ImageView(this);
logo.setImageResource(R.drawable.lucky_jet_logo);
logo.setAdjustViewBounds(true);
logo.setScaleType(ImageView.ScaleType.FIT_CENTER);

LinearLayout.LayoutParams logoLp =
        new LinearLayout.LayoutParams(dp(130), dp(130));
logoLp.gravity = Gravity.CENTER;
logoLp.bottomMargin = dp(12);

page.addView(logo, logoLp);
        TextView brand = text("LUCKY JET", 29, 0xFFFFD36A, true);
        brand.setGravity(Gravity.CENTER);
        page.addView(brand, matchWrap());

        TextView sub = text("PREMIUM  •  ANALYSEUR STATISTIQUE", 11, 0xFFB7C4D6, true);
        sub.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subLp = matchWrap();
        subLp.bottomMargin = dp(22);
        page.addView(sub, subLp);

        clockView = text("", 13, 0xFFE7EDF5, true);
        clockView.setGravity(Gravity.CENTER);
        page.addView(clockView, matchWrap());

        LinearLayout timerPanel = panel();
        LinearLayout.LayoutParams timerLp = matchWrap();
        timerLp.topMargin = dp(20);
        timerLp.bottomMargin = dp(18);
        page.addView(timerPanel, timerLp);

        TextView timerLabel = text("COMPTE À REBOURS INDICATIF", 12, 0xFFB7C4D6, true);
        timerPanel.addView(timerLabel);
        countdownView = text("02:00", 48, 0xFFFFD36A, true);
        countdownView.setGravity(Gravity.CENTER);
        timerPanel.addView(countdownView);
        targetView = text("Heure cible : en attente", 12, 0xFFE7EDF5, false);
        timerPanel.addView(targetView);

        estimateButton = button("DÉMARRER 2 MINUTES");
        LinearLayout.LayoutParams estimateLp = matchWrap();
        estimateLp.bottomMargin = dp(18);
        page.addView(estimateButton, estimateLp);
        estimateButton.setOnClickListener(v -> {
            targetMillis = System.currentTimeMillis() + 120_000L;
            statusView.setText("Compte à rebours lancé. Il ne prédit pas le résultat du jeu.");
            estimateButton.setText("COMPTE À REBOURS EN COURS");
        });

        statusView = text("Ajoute les multiplicateurs observés pour calculer des statistiques descriptives.", 13, 0xFFE7EDF5, false);
        statusView.setGravity(Gravity.CENTER);
        statusView.setPadding(dp(4), dp(4), dp(4), dp(16));
        page.addView(statusView, matchWrap());

        addSectionTitle(page, "SAISIE D'UN MULTIPLICATEUR");
        TextView inputHint = text("Entre un résultat déjà observé (exemple : 1,85 ou 2.40).", 12, 0xFFB7C4D6, false);
        page.addView(inputHint, matchWrap());

        multiplierInput = new EditText(this);
        multiplierInput.setSingleLine(true);
        multiplierInput.setHint("Ex. 1.85");
        multiplierInput.setTextColor(0xFFFFFFFF);
        multiplierInput.setHintTextColor(0xFF8293A8);
        multiplierInput.setTextSize(17);
        multiplierInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        multiplierInput.setPadding(dp(14), dp(10), dp(14), dp(10));
        multiplierInput.setBackground(roundBg(0xFF10243D, 0xFF52677F, 1, 12));
        LinearLayout.LayoutParams inputLp = matchWrap();
        inputLp.topMargin = dp(10);
        inputLp.bottomMargin = dp(10);
        page.addView(multiplierInput, inputLp);

        Button addButton = button("AJOUTER LE RÉSULTAT");
        LinearLayout.LayoutParams addLp = matchWrap();
        addLp.bottomMargin = dp(22);
        page.addView(addButton, addLp);
        addButton.setOnClickListener(v -> addMultiplier());

        addSectionTitle(page, "TABLEAU DE BORD STATISTIQUE");
        statsView = text("", 13, 0xFFE7EDF5, false);
        statsView.setPadding(dp(14), dp(12), dp(14), dp(12));
        statsView.setBackground(roundBg(0xFF10243D, 0xFF243A54, 1, 12));
        page.addView(statsView, matchWrap());

        addSectionTitle(page, "FRÉQUENCE DES MULTIPLICATEURS");
        frequencyView = text("", 13, 0xFFE7EDF5, false);
        frequencyView.setPadding(dp(14), dp(12), dp(14), dp(12));
        frequencyView.setBackground(roundBg(0xFF10243D, 0xFF243A54, 1, 12));
        page.addView(frequencyView, matchWrap());

        addSectionTitle(page, "HISTORIQUE (100 DERNIERS RÉSULTATS)");
        historyView = text("", 12, 0xFFE7EDF5, false);
        historyView.setPadding(dp(14), dp(12), dp(14), dp(12));
        historyView.setBackground(roundBg(0xFF0D1D31, 0xFF243A54, 1, 12));
        page.addView(historyView, matchWrap());

        Button clearButton = button("EFFACER L'HISTORIQUE");
        LinearLayout.LayoutParams clearLp = matchWrap();
        clearLp.topMargin = dp(12);
        clearLp.bottomMargin = dp(18);
        page.addView(clearButton, clearLp);
        clearButton.setOnClickListener(v -> {
            history.clear();
            saveHistory();
            refreshAnalysis();
            Toast.makeText(this, "Historique effacé", Toast.LENGTH_SHORT).show();
        });

        TextView disclaimer = text(
                "IMPORTANT : Lucky Jet est un jeu de hasard. Ces calculs décrivent uniquement les résultats saisis dans cette application. Ils ne prédisent pas les prochains multiplicateurs et ne garantissent aucun gain. Ne mise pas sur la base de ces statistiques.",
                11, 0xFF9EADBF, false);
        disclaimer.setPadding(dp(2), dp(8), dp(2), 0);
        page.addView(disclaimer, matchWrap());

        setContentView(scroll);
    }

    private void addMultiplier() {
        String raw = multiplierInput.getText().toString().trim().replace(',', '.');
        if (raw.isEmpty()) {
            multiplierInput.setError("Entre un multiplicateur");
            return;
        }

        try {
            double value = Double.parseDouble(raw);
            if (Double.isNaN(value) || Double.isInfinite(value) || value < 1.0 || value > 1000000.0) {
                multiplierInput.setError("Entre une valeur supérieure ou égale à 1.00");
                return;
            }

            String record = String.format(Locale.US, "%.2f", value)
                    + "x  —  " + format(System.currentTimeMillis(), "dd/MM HH:mm:ss");
            if (history.size() >= MAX_HISTORY) {
                history.removeFirst();
            }
            history.addLast(record);
            saveHistory();
            multiplierInput.setText("");
            multiplierInput.setError(null);
            refreshAnalysis();
            statusView.setText("Résultat ajouté. Les statistiques portent uniquement sur l'historique saisi.");
        } catch (NumberFormatException e) {
            multiplierInput.setError("Nombre invalide");
        }
    }

    private void refreshAnalysis() {
        ArrayList<Double> values = new ArrayList<>();
        for (String record : history) {
            int split = record.indexOf('x');
            if (split > 0) {
                try {
                    values.add(Double.parseDouble(record.substring(0, split).trim()));
                } catch (NumberFormatException ignored) {
                    // Ignore malformed saved entries.
                }
            }
        }

        if (values.isEmpty()) {
            statsView.setText("Résultats enregistrés : 0\nMoyenne : —\nMédiane : —\nMinimum : —\nMaximum : —");
            frequencyView.setText("Moins de 1,50x : 0\nDe 1,50x à 1,99x : 0\nDe 2,00x à 4,99x : 0\n5,00x et plus : 0");
            historyView.setText("Aucun résultat enregistré.");
            return;
        }

        double sum = 0.0;
        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;
        int under150 = 0, from150to199 = 0, from200to499 = 0, fivePlus = 0;

        for (double value : values) {
            sum += value;
            min = Math.min(min, value);
            max = Math.max(max, value);
            if (value < 1.5) under150++;
            else if (value < 2.0) from150to199++;
            else if (value < 5.0) from200to499++;
            else fivePlus++;
        }

        ArrayList<Double> sorted = new ArrayList<>(values);
        Collections.sort(sorted);
        double median;
        int middle = sorted.size() / 2;
        if (sorted.size() % 2 == 0) {
            median = (sorted.get(middle - 1) + sorted.get(middle)) / 2.0;
        } else {
            median = sorted.get(middle);
        }

        statsView.setText("Résultats enregistrés : " + values.size()
                + "\nMoyenne : " + number(sum / values.size()) + "x"
                + "\nMédiane : " + number(median) + "x"
                + "\nMinimum : " + number(min) + "x"
                + "\nMaximum : " + number(max) + "x");

        frequencyView.setText("Moins de 1,50x : " + under150 + " (" + percent(under150, values.size()) + ")"
                + "\nDe 1,50x à 1,99x : " + from150to199 + " (" + percent(from150to199, values.size()) + ")"
                + "\nDe 2,00x à 4,99x : " + from200to499 + " (" + percent(from200to499, values.size()) + ")"
                + "\n5,00x et plus : " + fivePlus + " (" + percent(fivePlus, values.size()) + ")");

        StringBuilder builder = new StringBuilder();
        int index = 1;
        for (String record : history) {
            builder.append(index++).append(".  ").append(record).append('\n');
        }
        historyView.setText(builder.toString().trim());
    }

    private String percent(int count, int total) {
        return String.format(Locale.FRANCE, "%.1f%%", count * 100.0 / total);
    }

    private String number(double value) {
        return String.format(Locale.FRANCE, "%.2f", value);
    }

    private void loadHistory() {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        String saved = prefs.getString(HISTORY_KEY, "");
        if (saved == null || saved.isEmpty()) return;
        String[] lines = saved.split("\\n");
        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                if (history.size() >= MAX_HISTORY) history.removeFirst();
                history.addLast(line);
            }
        }
    }

    private void saveHistory() {
        StringBuilder builder = new StringBuilder();
        for (String record : history) {
            if (builder.length() > 0) builder.append('\n');
            builder.append(record);
        }
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putString(HISTORY_KEY, builder.toString()).apply();
    }

    private LinearLayout panel() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(16), dp(20), dp(16), dp(20));
        box.setBackground(roundBg(0xFF10243D, 0xFFFFC85A, 2, 18));
        return box;
    }

    private void addSectionTitle(LinearLayout parent, String value) {
        TextView title = text(value, 12, 0xFFFFD36A, true);
        LinearLayout.LayoutParams lp = matchWrap();
        lp.topMargin = dp(8);
        lp.bottomMargin = dp(8);
        parent.addView(title, lp);
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(0xFF071426);
        b.setTextSize(13);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setAllCaps(false);
        b.setBackground(roundBg(0xFFFFD36A, 0xFFFFD36A, 0, 14));
        b.setMinHeight(dp(52));
        return b;
    }

    private String format(long millis, String pattern) {
        SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.FRANCE);
        sdf.setTimeZone(TimeZone.getTimeZone("Africa/Abidjan"));
        return sdf.format(new Date(millis));
    }

    private TextView text(String value, int sp, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(value);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return tv;
    }

    private GradientDrawable roundBg(int color, int stroke, int strokeWidth, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (strokeWidth > 0) d.setStroke(dp(strokeWidth), stroke);
        return d;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(ticker);
        super.onDestroy();
    }
}
