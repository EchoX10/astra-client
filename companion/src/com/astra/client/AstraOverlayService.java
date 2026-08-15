package com.astra.client;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

/** Android overlay companion. It never repackages or modifies the Minecraft APK. */
public final class AstraOverlayService extends Service {
    private static final int PURPLE = Color.rgb(168, 85, 247);
    private static final int VIOLET = Color.rgb(123, 63, 242);
    private static final int DARK = Color.rgb(18, 10, 36);
    private static final int PANEL = Color.rgb(27, 16, 52);
    private static final int CARD = Color.rgb(39, 24, 72);
    private static final int TEXT = Color.rgb(248, 245, 255);
    private static final int MUTED = Color.rgb(193, 175, 222);
    private static final int OVERLAY_TYPE_APPLICATION = 2038;
    private static final int OVERLAY_TYPE_SYSTEM = 2003;
    private static volatile boolean running;

    private WindowManager windowManager;
    private SharedPreferences preferences;
    private TextView bubble;
    private LinearLayout panel;
    private TextView profileLabel;
    private Switch hudSwitch;
    private Switch particlesSwitch;
    private Switch animationsSwitch;
    private Switch focusSwitch;
    private TextView hudView;
    private boolean panelVisible;
    private float downX;
    private float downY;
    private int startX;
    private int startY;
    private boolean moved;

    public static boolean isRunning() {
        return running;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        running = true;
        preferences = getSharedPreferences("astra_client", MODE_PRIVATE);
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        startForeground(91, notification());
        if (Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this)) {
            buildOverlay();
        } else {
            stopSelf();
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        removeView(bubble);
        removeView(panel);
        removeView(hudView);
        bubble = null;
        panel = null;
        hudView = null;
        running = false;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private Notification notification() {
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent pending;
        if (Build.VERSION.SDK_INT >= 23) {
            pending = PendingIntent.getActivity(this, 91, open, PendingIntent.FLAG_UPDATE_CURRENT | 0x04000000);
        } else {
            pending = PendingIntent.getActivity(this, 91, open, PendingIntent.FLAG_UPDATE_CURRENT);
        }
        return new Notification.Builder(this)
                .setContentTitle("Astra Client ativo")
                .setContentText("Toque na bolha A para abrir o menu")
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .setContentIntent(pending)
                .setOngoing(true)
                .build();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private int overlayType() {
        return Build.VERSION.SDK_INT >= 26 ? OVERLAY_TYPE_APPLICATION : OVERLAY_TYPE_SYSTEM;
    }

    private WindowManager.LayoutParams params(int width, int height, int gravity) {
        int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
        WindowManager.LayoutParams value = new WindowManager.LayoutParams(
                width, height, overlayType(), flags, PixelFormat.TRANSLUCENT);
        value.gravity = gravity;
        return value;
    }

    private GradientDrawable rounded(int color, float radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private GradientDrawable circleGradient() {
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[] { DARK, VIOLET, PURPLE });
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setStroke(dp(1), Color.rgb(222, 195, 255));
        return drawable;
    }

    private TextView text(String value, float size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER_VERTICAL);
        return view;
    }

    private Button button(String value, int color) {
        Button view = new Button(this);
        view.setText(value);
        view.setTextSize(11);
        view.setTextColor(TEXT);
        view.setAllCaps(false);
        view.setPadding(dp(2), 0, dp(2), 0);
        view.setBackground(rounded(color, 10));
        return view;
    }

    private void buildOverlay() {
        bubble = text("A", 23, TEXT);
        bubble.setTypeface(Typeface.DEFAULT_BOLD);
        bubble.setGravity(Gravity.CENTER);
        bubble.setBackground(circleGradient());
        bubble.setElevation(dp(8));
        bubble.setContentDescription("Abrir Astra Client");
        final WindowManager.LayoutParams bubbleParams = params(dp(58), dp(58), Gravity.TOP | Gravity.LEFT);
        bubbleParams.x = preferences.getInt("bubble_x", dp(18));
        bubbleParams.y = preferences.getInt("bubble_y", dp(110));
        windowManager.addView(bubble, bubbleParams);
        bubble.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View view, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = event.getRawX();
                        downY = event.getRawY();
                        startX = bubbleParams.x;
                        startY = bubbleParams.y;
                        moved = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = event.getRawX() - downX;
                        float dy = event.getRawY() - downY;
                        if (Math.abs(dx) > dp(7) || Math.abs(dy) > dp(7)) moved = true;
                        bubbleParams.x = Math.max(0, startX + (int) dx);
                        bubbleParams.y = Math.max(0, startY + (int) dy);
                        try { windowManager.updateViewLayout(bubble, bubbleParams); } catch (Throwable ignored) { }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (!moved) togglePanel();
                        preferences.edit().putInt("bubble_x", bubbleParams.x)
                                .putInt("bubble_y", bubbleParams.y).apply();
                        return true;
                    default:
                        return true;
                }
            }
        });
        buildPanel();
        applyStartupFlags();
    }

    private void buildPanel() {
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(18), dp(16), dp(18), dp(16));
        panel.setBackground(rounded(PANEL, 20));
        panel.setElevation(dp(12));
        panel.setVisibility(View.GONE);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = text("ASTRA CLIENT", 18, TEXT);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, dp(34), 1));
        TextView close = text("×", 28, MUTED);
        close.setGravity(Gravity.CENTER);
        header.addView(close, new LinearLayout.LayoutParams(dp(38), dp(34)));
        close.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) { togglePanel(); }
        });
        panel.addView(header);

        TextView subtitle = text("Camada Astra separada do jogo oficial", 11, MUTED);
        subtitle.setPadding(0, 0, 0, dp(8));
        panel.addView(subtitle, new LinearLayout.LayoutParams(-1, dp(28)));

        profileLabel = text("Perfil ativo: Balanceado", 13, Color.rgb(218, 194, 255));
        profileLabel.setPadding(dp(12), 0, dp(12), 0);
        profileLabel.setBackground(rounded(CARD, 12));
        panel.addView(profileLabel, new LinearLayout.LayoutParams(-1, dp(38)));

        TextView profileTitle = text("PERFIL DE DESEMPENHO", 10, MUTED);
        profileTitle.setTypeface(Typeface.DEFAULT_BOLD);
        profileTitle.setPadding(0, dp(12), 0, dp(4));
        panel.addView(profileTitle, new LinearLayout.LayoutParams(-1, dp(28)));
        panel.addView(profileButtons(), new LinearLayout.LayoutParams(-1, dp(42)));

        TextView optionsTitle = text("AJUSTES DA CAMADA ASTRA", 10, MUTED);
        optionsTitle.setTypeface(Typeface.DEFAULT_BOLD);
        optionsTitle.setPadding(0, dp(10), 0, dp(4));
        panel.addView(optionsTitle, new LinearLayout.LayoutParams(-1, dp(26)));

        hudSwitch = addSwitch("HUD Astra", "Mostra o perfil ativo na tela");
        particlesSwitch = addSwitch("Partículas reduzidas", "Preferência salva para integração futura");
        animationsSwitch = addSwitch("Animações reduzidas", "Preferência salva para integração futura");
        focusSwitch = addSwitch("Modo foco", "Mantém a tela ativa durante a sessão");

        hudSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton button, boolean checked) {
                preferences.edit().putBoolean("hud", checked).apply();
                updateHud();
            }
        });
        particlesSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton button, boolean checked) {
                preferences.edit().putBoolean("particles", checked).apply();
            }
        });
        animationsSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton button, boolean checked) {
                preferences.edit().putBoolean("animations", checked).apply();
            }
        });
        focusSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton button, boolean checked) {
                preferences.edit().putBoolean("focus", checked).apply();
                applyFocus(checked);
            }
        });

        TextView note = text("O motor Bedrock continua intacto; estas opções não são add-ons nem resource packs.", 10, MUTED);
        note.setPadding(0, dp(8), 0, dp(4));
        panel.addView(note, new LinearLayout.LayoutParams(-1, dp(34)));

        Button reset = button("Restaurar padrão", CARD);
        reset.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) { resetDefaults(); }
        });
        panel.addView(reset, new LinearLayout.LayoutParams(-1, dp(40)));

        Button updater = button("Abrir Astra Updater", VIOLET);
        updater.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                Intent intent = getPackageManager().getLaunchIntentForPackage("com.astra.updater");
                if (intent != null) startActivity(intent);
                else Toast.makeText(AstraOverlayService.this, "Instale o Astra Updater separadamente.", Toast.LENGTH_LONG).show();
            }
        });
        LinearLayout.LayoutParams updaterParams = new LinearLayout.LayoutParams(-1, dp(40));
        updaterParams.setMargins(0, dp(8), 0, 0);
        panel.addView(updater, updaterParams);

        WindowManager.LayoutParams panelParams = params(dp(344), -2, Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        panelParams.x = dp(14);
        windowManager.addView(panel, panelParams);
    }

    private LinearLayout profileButtons() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        addProfileButton(row, "Qualidade", 0);
        addProfileButton(row, "Balanceado", 1);
        addProfileButton(row, "FPS Máximo", 2);
        return row;
    }

    private void addProfileButton(LinearLayout row, String label, final int profile) {
        Button button = button(label, CARD);
        button.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) { applyProfile(profile); }
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -1, 1);
        params.setMargins(dp(2), 0, dp(2), 0);
        row.addView(button, params);
    }

    private Switch addSwitch(String title, String detail) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), 0, dp(8), 0);
        row.setBackground(rounded(CARD, 12));
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(-1, dp(54));
        rowParams.setMargins(0, dp(4), 0, 0);
        panel.addView(row, rowParams);

        Switch switchView = new Switch(this);
        switchView.setText(title);
        switchView.setTextSize(12);
        switchView.setTextColor(TEXT);
        switchView.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(switchView, new LinearLayout.LayoutParams(-1, dp(29)));
        TextView description = text(detail, 9, MUTED);
        description.setPadding(0, 0, 0, dp(4));
        row.addView(description, new LinearLayout.LayoutParams(-1, dp(20)));
        return switchView;
    }

    private void applyStartupFlags() {
        String profile = preferences.getString("profile", "balanced");
        if ("quality".equals(profile)) applyProfile(0);
        else if ("fps".equals(profile)) applyProfile(2);
        else applyProfile(1);
        hudSwitch.setChecked(preferences.getBoolean("hud", false));
        particlesSwitch.setChecked(preferences.getBoolean("particles", true));
        animationsSwitch.setChecked(preferences.getBoolean("animations", false));
        focusSwitch.setChecked(preferences.getBoolean("focus", false));
    }

    private void applyProfile(int profile) {
        if (profile == 0) {
            particlesSwitch.setChecked(false);
            animationsSwitch.setChecked(false);
            profileLabel.setText("Perfil ativo: Qualidade");
            preferences.edit().putString("profile", "quality").apply();
        } else if (profile == 2) {
            particlesSwitch.setChecked(true);
            animationsSwitch.setChecked(true);
            profileLabel.setText("Perfil ativo: FPS Máximo");
            preferences.edit().putString("profile", "fps").apply();
        } else {
            particlesSwitch.setChecked(true);
            animationsSwitch.setChecked(false);
            profileLabel.setText("Perfil ativo: Balanceado");
            preferences.edit().putString("profile", "balanced").apply();
        }
    }

    private void resetDefaults() {
        preferences.edit().clear().apply();
        particlesSwitch.setChecked(true);
        animationsSwitch.setChecked(false);
        hudSwitch.setChecked(false);
        focusSwitch.setChecked(false);
        profileLabel.setText("Perfil ativo: Balanceado");
        applyFocus(false);
        updateHud();
    }

    private void applyFocus(boolean enabled) {
        if (bubble == null) return;
        try {
            WindowManager.LayoutParams current = (WindowManager.LayoutParams) bubble.getLayoutParams();
            if (enabled) current.flags |= WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON;
            else current.flags &= ~WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON;
            windowManager.updateViewLayout(bubble, current);
        } catch (Throwable ignored) { }
    }

    private void updateHud() {
        boolean enabled = hudSwitch != null && hudSwitch.isChecked();
        if (enabled && hudView == null) {
            hudView = text("ASTRA  •  " + profileName(), 11, TEXT);
            hudView.setPadding(dp(10), 0, dp(10), 0);
            hudView.setBackground(rounded(PANEL, 10));
            WindowManager.LayoutParams hudParams = params(-2, dp(32), Gravity.TOP | Gravity.LEFT);
            hudParams.x = dp(86);
            hudParams.y = dp(18);
            windowManager.addView(hudView, hudParams);
        } else if (!enabled && hudView != null) {
            removeView(hudView);
            hudView = null;
        } else if (enabled && hudView != null) {
            hudView.setText("ASTRA  •  " + profileName());
        }
    }

    private String profileName() {
        String profile = preferences.getString("profile", "balanced");
        if ("quality".equals(profile)) return "Qualidade";
        if ("fps".equals(profile)) return "FPS Máximo";
        return "Balanceado";
    }

    private void togglePanel() {
        if (panel == null) return;
        panelVisible = !panelVisible;
        panel.setVisibility(panelVisible ? View.VISIBLE : View.GONE);
        updateHud();
    }

    private void removeView(View view) {
        if (view == null || windowManager == null) return;
        try { windowManager.removeView(view); } catch (Throwable ignored) { }
    }
}
