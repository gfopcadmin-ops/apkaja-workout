package com.apkaja.workout;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Latihan Rumahan 7 Menit - APK Aja (com.apkaja.workout)
 * 12 gerakan kalistenik, 30 detik latihan + 10 detik istirahat, 1-3 ronde.
 * Timer countdown dengan suara - tidak ada suara (tanpa aset), umpan balik haptic tanpa izin tambahan.
 * Layar tetap menyala saat latihan berjalan. Tanpa iklan, tanpa izin.
 */
public class MainActivity extends Activity {

    private static final int BG = 0xFF1A0A0E;
    private static final int CARD = 0xFF2E141A;
    private static final int ACCENT = 0xFFFF6B5E;
    private static final int GOLD = 0xFFFFD166;
    private static final int TEXT = 0xFFFFF4F1;
    private static final int MUTED = 0xFFCFA8A3;
    private static final int DARK = 0xFF33090A;

    private static final String[] NAMES = {
            "Jumping Jacks", "Wall Sit", "Push-up", "Crunch", "Step-up", "Squat",
            "Triceps Dip", "Plank", "High Knees", "Lunge", "Push-up Putar", "Side Plank"
    };
    private static final String[] TIPS = {
            "Lompat buka-tutup kaki dan ayun tangan ke atas kepala",
            "Sandarkan punggung di dinding, lutut menekuk 90\u00b0",
            "Badan lurus dari kepala ke tumit, turunkan dada lalu dorong",
            "Berbaring, lutut menekuk, angkat bahu tanpa menarik leher",
            "Naik-turun tangga atau kursi kokoh, ganti kaki",
            "Berdiri selebar bahu, duduk ke belakang seperti ke kursi",
            "Tangan di tepi kursi, turunkan badan dengan siku menekuk",
            "Tahan badan lurus bertumpu pada lengan dan ujung kaki",
            "Lari di tempat, angkat lutut setinggi pinggang",
            "Langkah maju, turunkan lutut belakang, lalu kembali",
            "Push-up lalu putar badan ke satu sisi, ganti sisi tiap ulangan",
            "Bertumpu di satu lengan, badan lurus menyamping, ganti sisi"
    };
    private static final int WORK_SEC = 30;
    private static final int REST_SEC = 10;

    private static final int PHASE_IDLE = 0, PHASE_WORK = 1, PHASE_REST = 2, PHASE_DONE = 3;

    private int rounds = 1, roundIdx = 1, exIdx = 0, phase = PHASE_IDLE, remaining = WORK_SEC;
    private boolean running = false;
    private CountDownTimer timer;

    private TextView tvPhase, tvName, tvTime, tvTip, tvNext, tvRound, tvProgress, btnStart, btnReset;
    private final TextView[] roundBtn = new TextView[3];

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable round(int fill, int stroke, float r) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(dp(r));
        if (stroke != 0) g.setStroke(dp(1.2f), stroke);
        return g;
    }

    private TextView label(String s, int color, float size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(size);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        sv.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(24));
        sv.addView(root);

        root.addView(label("Latihan Rumahan 7 Menit", GOLD, 23, true));
        root.addView(label("12 gerakan tanpa alat \u2022 30 detik kerja + 10 detik istirahat", MUTED, 12, false));

        // Pilih jumlah ronde
        LinearLayout rowR = new LinearLayout(this);
        rowR.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rrlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rrlp.topMargin = dp(16);
        root.addView(rowR, rrlp);
        for (int i = 0; i < 3; i++) {
            final int r = i + 1;
            roundBtn[i] = label("Ronde " + r, TEXT, 14, true);
            roundBtn[i].setGravity(Gravity.CENTER);
            roundBtn[i].setPadding(dp(4), dp(12), dp(4), dp(12));
            roundBtn[i].setClickable(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            lp.leftMargin = dp(3);
            lp.rightMargin = dp(3);
            rowR.addView(roundBtn[i], lp);
            roundBtn[i].setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (running || phase != PHASE_IDLE) return;
                    rounds = r;
                    paintRounds();
                    render();
                }
            });
        }

        // Kartu utama
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(round(CARD, 0, 26));
        card.setPadding(dp(18), dp(20), dp(18), dp(20));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(14);
        root.addView(card, clp);

        tvPhase = label("SIAP", ACCENT, 15, true);
        tvPhase.setGravity(Gravity.CENTER);
        card.addView(tvPhase);
        tvName = label(NAMES[0], TEXT, 30, true);
        tvName.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = dp(8);
        card.addView(tvName, nlp);
        tvTime = label("00:30", GOLD, 68, true);
        tvTime.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(4);
        card.addView(tvTime, tlp);
        tvTip = label(TIPS[0], MUTED, 14, false);
        tvTip.setGravity(Gravity.CENTER);
        tvTip.setLineSpacing(dp(3), 1f);
        card.addView(tvTip);
        tvNext = label("", TEXT, 14, true);
        tvNext.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams nx = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nx.topMargin = dp(12);
        card.addView(tvNext, nx);
        tvRound = label("", MUTED, 13, false);
        tvRound.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(6);
        card.addView(tvRound, rlp);

        LinearLayout rowBtn = new LinearLayout(this);
        rowBtn.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rblp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rblp.topMargin = dp(16);
        card.addView(rowBtn, rblp);

        btnStart = label("Mulai", DARK, 18, true);
        btnStart.setGravity(Gravity.CENTER);
        btnStart.setBackground(round(ACCENT, 0, 16));
        LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(0, dp(56), 1.6f);
        sblp.rightMargin = dp(5);
        rowBtn.addView(btnStart, sblp);
        btnStart.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { onStartPause(); } });

        btnReset = label("Ulangi", TEXT, 16, true);
        btnReset.setGravity(Gravity.CENTER);
        btnReset.setBackground(round(0xFF3E1B22, 0x55FF6B5E, 16));
        LinearLayout.LayoutParams rbl2 = new LinearLayout.LayoutParams(0, dp(56), 1f);
        rbl2.leftMargin = dp(5);
        rowBtn.addView(btnReset, rbl2);
        btnReset.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { reset(); } });

        tvProgress = label("", MUTED, 12, false);
        tvProgress.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        plp.topMargin = dp(10);
        root.addView(tvProgress, plp);

        // Panduan daftar gerakan
        LinearLayout guide = new LinearLayout(this);
        guide.setOrientation(LinearLayout.VERTICAL);
        guide.setBackground(round(CARD, 0, 20));
        guide.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        glp.topMargin = dp(14);
        root.addView(guide, glp);
        guide.addView(label("Daftar 12 gerakan", TEXT, 14, true));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < NAMES.length; i++) {
            sb.append(i + 1).append(". ").append(NAMES[i]).append(" \u2014 ").append(TIPS[i]).append("\n");
        }
        TextView list = label(sb.toString().trim(), MUTED, 12.5f, false);
        list.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = dp(6);
        guide.addView(list, llp);
        TextView dis = label("Lakukan pemanasan 2\u20133 menit dulu. Hentikan jika pusing, nyeri dada, atau sesak. Konsultasikan ke dokter bila punya kondisi jantung, persendian, atau sedang hamil.", 0xFFE0B8B2, 12, false);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = dp(8);
        guide.addView(dis, dlp);

        TextView footer = label("APK Aja \u2022 apkaja.com \u2022 v1.0.0", 0xFF7A5A56, 11, false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = dp(18);
        root.addView(footer, flp);

        setContentView(sv);
        paintRounds();
        render();
    }

    private void paintRounds() {
        for (int i = 0; i < 3; i++) {
            boolean on = (i + 1 == rounds);
            roundBtn[i].setBackground(round(on ? ACCENT : 0xFF2E141A, on ? 0 : 0x55FF6B5E, 12));
            roundBtn[i].setTextColor(on ? DARK : TEXT);
        }
    }

    private static String mmss(int sec) {
        int m = sec / 60;
        int s = sec % 60;
        return (m < 10 ? "0" + m : String.valueOf(m)) + ":" + (s < 10 ? "0" + s : String.valueOf(s));
    }

    private void render() {
        if (phase == PHASE_IDLE) {
            tvPhase.setText("SIAP");
            tvPhase.setTextColor(ACCENT);
            tvName.setText(NAMES[0]);
            tvTime.setText(mmss(WORK_SEC));
            tvTip.setText(TIPS[0]);
            tvNext.setText("Berikutnya: " + NAMES[1]);
            tvRound.setText("Ronde 1 dari " + rounds);
            tvProgress.setText("Total " + rounds + " ronde \u00d7 12 gerakan \u2248 " + (rounds * 8 - 1) + " menit (termasuk istirahat)");
            btnStart.setText("Mulai");
        } else if (phase == PHASE_WORK) {
            tvPhase.setText("LATIHAN");
            tvPhase.setTextColor(ACCENT);
            tvName.setText(NAMES[exIdx]);
            tvTime.setText(mmss(remaining));
            tvTip.setText(TIPS[exIdx]);
            String next = exIdx < 11 ? NAMES[exIdx + 1] : (roundIdx < rounds ? NAMES[0] + " (ronde " + (roundIdx + 1) + ")" : "Selesai!");
            tvNext.setText("Berikutnya: " + next);
            tvRound.setText("Ronde " + roundIdx + " dari " + rounds + " \u2022 Gerakan " + (exIdx + 1) + " dari 12");
            tvProgress.setText("");
            btnStart.setText(running ? "Jeda" : "Lanjut");
        } else if (phase == PHASE_REST) {
            tvPhase.setText("ISTIRAHAT");
            tvPhase.setTextColor(GOLD);
            tvName.setText(NAMES[exIdx]);
            tvTime.setText(mmss(remaining));
            tvTip.setText("Tarik napas, siap untuk gerakan berikutnya.");
            tvNext.setText("Berikutnya: " + NAMES[exIdx]);
            tvRound.setText("Ronde " + roundIdx + " dari " + rounds + " \u2022 Gerakan " + (exIdx + 1) + " dari 12");
            tvProgress.setText("");
            btnStart.setText(running ? "Jeda" : "Lanjut");
        } else {
            tvPhase.setText("SELESAI!");
            tvPhase.setTextColor(GOLD);
            tvName.setText("Hebat, latihan tuntas");
            tvTime.setText("00:00");
            tvTip.setText("Minum air, lakukan pendinginan, dan istirahat. Kembali lagi besok.");
            tvNext.setText("");
            tvRound.setText(rounds + " ronde \u2022 12 gerakan");
            tvProgress.setText("");
            btnStart.setText("Mulai Lagi");
        }
    }

    private void onStartPause() {
        if (phase == PHASE_DONE) {
            reset();
            return;
        }
        if (running) {
            pause();
        } else {
            startTick();
        }
    }

    private void pause() {
        running = false;
        if (timer != null) timer.cancel();
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (phase == PHASE_IDLE) {
            phase = PHASE_WORK;
            roundIdx = 1;
            exIdx = 0;
            remaining = WORK_SEC;
        }
        render();
    }

    private void startTick() {
        if (phase == PHASE_IDLE) {
            phase = PHASE_WORK;
            roundIdx = 1;
            exIdx = 0;
            remaining = WORK_SEC;
        }
        running = true;
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        render();
        timer = new CountDownTimer(remaining * 1000L + 50, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                int sec = (int) Math.ceil(millisUntilFinished / 1000.0);
                if (sec < remaining && sec >= 0) remaining = sec;
                render();
            }

            @Override
            public void onFinish() {
                remaining = 0;
                advance();
            }
        };
        timer.start();
        haptic();
    }

    private void advance() {
        if (phase == PHASE_WORK) {
            if (exIdx < 11) {
                exIdx++;
                phase = PHASE_REST;
                remaining = REST_SEC;
            } else if (roundIdx < rounds) {
                roundIdx++;
                exIdx = 0;
                phase = PHASE_REST;
                remaining = REST_SEC;
            } else {
                phase = PHASE_DONE;
                running = false;
                getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                render();
                haptic();
                haptic();
                return;
            }
            haptic();
        } else if (phase == PHASE_REST) {
            phase = PHASE_WORK;
            remaining = WORK_SEC;
            haptic();
        }
        render();
        if (running) {
            timer = new CountDownTimer(remaining * 1000L + 50, 1000L) {
                @Override
                public void onTick(long millisUntilFinished) {
                    int sec = (int) Math.ceil(millisUntilFinished / 1000.0);
                    if (sec < remaining && sec >= 0) remaining = sec;
                    render();
                }

                @Override
                public void onFinish() {
                    remaining = 0;
                    advance();
                }
            };
            timer.start();
        }
    }

    private void reset() {
        if (timer != null) timer.cancel();
        running = false;
        phase = PHASE_IDLE;
        roundIdx = 1;
        exIdx = 0;
        remaining = WORK_SEC;
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        render();
    }

    private void haptic() {
        View v = getWindow().getDecorView();
        v.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (running) {
            running = false;
            if (timer != null) timer.cancel();
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            render();
        }
    }
}