package com.mostafa.rps;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    final Random rnd = new Random();
    final String[] namesEn = { "Rock", "Paper", "Scissors" };
    final String[] namesAr = { "حجر", "ورقة", "مقص" };
    final String[] icons = { "\u270A", "\u270B", "\u270C" };
    TextView result, stats;
    int win, lose, draw, streak, best;
    SharedPreferences sp;

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("Rock Paper Scissors", "حجر ورقة مقص"));
        sp = getSharedPreferences("rps", MODE_PRIVATE);
        best = sp.getInt("best", 0);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        stats = new TextView(this);
        stats.setTextSize(18);
        stats.setGravity(Gravity.CENTER);
        root.addView(stats, new LinearLayout.LayoutParams(-1, -2));
        result = new TextView(this);
        result.setTextSize(26);
        result.setGravity(Gravity.CENTER);
        result.setText(t("Choose your move", "اختار حركتك"));
        root.addView(result, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < 3; i++) {
            final int mv = i;
            Button btn = new Button(this);
            btn.setText(icons[i] + "\n" + t(namesEn[i], namesAr[i]));
            btn.setTextSize(18);
            btn.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { play(mv); } });
            row.addView(btn, new LinearLayout.LayoutParams(0, dp(100), 1));
        }
        root.addView(row, new LinearLayout.LayoutParams(-1, -2));
        Button reset = new Button(this);
        reset.setText(t("Reset score", "تصفير النتيجة"));
        reset.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { win = 0; lose = 0; draw = 0; streak = 0; result.setText(t("Choose your move", "اختار حركتك")); update(); } });
        root.addView(reset, new LinearLayout.LayoutParams(-1, -2));
        setContentView(root);
        update();
    }

    void update() {
        stats.setText(t("Wins ", "فوز ") + win + "   " + t("Losses ", "خسارة ") + lose + "   " + t("Draws ", "تعادل ") + draw
            + "\n" + t("Streak ", "السلسلة ") + streak + "   " + t("Best ", "الأفضل ") + best);
    }

    void play(int me) {
        int cpu = rnd.nextInt(3);
        String line = t("You: ", "انت: ") + icons[me] + "   " + t("Phone: ", "الموبايل: ") + icons[cpu] + "\n";
        if (me == cpu) {
            draw++;
            line += t("Draw", "تعادل");
        } else if ((me + 1) % 3 == cpu) {
            lose++;
            streak = 0;
            line += t("You lose", "خسرت");
        } else {
            win++;
            streak++;
            line += t("You win!", "كسبت!");
            if (streak > best) { best = streak; sp.edit().putInt("best", best).apply(); }
        }
        result.setText(line);
        update();
    }
}
