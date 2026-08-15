package com.astra.client;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Astra Client Companion. It stays separate from the licensed Minecraft APK and
 * provides an Android overlay with Astra identity and client preferences.
 */
public final class MainActivity extends Activity {
    private static final int PURPLE = Color.rgb(168, 85, 247);
    private static final int VIOLET = Color.rgb(123, 63, 242);
    private static final int DARK = Color.rgb(18, 10, 36);
    private static final int CARD = Color.rgb(39, 24, 72);
    private static final int TEXT = Color.rgb(248, 245, 255);
    private static final int MUTED = Color.rgb(193, 175, 222);

    private TextView status;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setTitle("Astra Client");
        buildInterface();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatus();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable rounded(int color, float radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private GradientDrawable markBackground() {
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[] { DARK, VIOLET, PURPLE });
        drawable.setCornerRadius(dp(24));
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

    private Button button(String value, int background) {
        Button view = new Button(this);
        view.setText(value);
        view.setTextSize(13);
        view.setTextColor(TEXT);
        view.setAllCaps(false);
        view.setBackground(rounded(background, 14));
        return view;
    }

    private void buildInterface() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(24), dp(28), dp(24), dp(24));
        root.setBackgroundColor(DARK);

        TextView mark = text("A", 60, TEXT);
        mark.setGravity(Gravity.CENTER);
        mark.setTypeface(Typeface.DEFAULT_BOLD);
        mark.setBackground(markBackground());
        LinearLayout.LayoutParams markParams = new LinearLayout.LayoutParams(dp(104), dp(104));
        markParams.setMargins(0, 0, 0, dp(18));
        root.addView(mark, markParams);

        TextView title = text("ASTRA CLIENT", 24, TEXT);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(38)));

        TextView subtitle = text("Performance companion para Minecraft Bedrock", 13, MUTED);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle, new LinearLayout.LayoutParams(-1, dp(38)));

        status = text("", 12, MUTED);
        status.setGravity(Gravity.CENTER);
        status.setPadding(dp(14), 0, dp(14), 0);
        status.setBackground(rounded(CARD, 12));
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(-1, dp(52));
        statusParams.setMargins(0, dp(20), 0, dp(14));
        root.addView(status, statusParams);

        Button permission = button("Ativar bolha flutuante", PURPLE);
        permission.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) { requestOverlayPermission(); }
        });
        root.addView(permission, new LinearLayout.LayoutParams(-1, dp(52)));

        Button start = button("Iniciar Astra sobre o Minecraft", VIOLET);
        start.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) { startAstraAndMinecraft(); }
        });
        LinearLayout.LayoutParams startParams = new LinearLayout.LayoutParams(-1, dp(52));
        startParams.setMargins(0, dp(10), 0, 0);
        root.addView(start, startParams);

        Button stop = button("Desativar bolha", CARD);
        stop.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) { stopService(new Intent(MainActivity.this, AstraOverlayService.class)); updateStatus(); }
        });
        LinearLayout.LayoutParams stopParams = new LinearLayout.LayoutParams(-1, dp(48));
        stopParams.setMargins(0, dp(10), 0, 0);
        root.addView(stop, stopParams);

        Button updater = button("Abrir Astra Updater", CARD);
        updater.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) { openUpdater(); }
        });
        LinearLayout.LayoutParams updaterParams = new LinearLayout.LayoutParams(-1, dp(48));
        updaterParams.setMargins(0, dp(10), 0, 0);
        root.addView(updater, updaterParams);

        TextView note = text("O Astra não substitui nem altera o APK oficial. As opções do menu são preferências da camada Astra; ajustes internos de FPS, partículas e renderização dependem do suporte da versão do Bedrock.", 11, MUTED);
        note.setGravity(Gravity.CENTER);
        note.setPadding(dp(8), dp(14), dp(8), 0);
        root.addView(note, new LinearLayout.LayoutParams(-1, dp(76)));

        setContentView(root);
    }

    private void requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            try {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            } catch (Throwable error) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION));
            }
        } else {
            startAstraAndMinecraft();
        }
    }

    private boolean overlayAllowed() {
        return Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this);
    }

    private void startAstraAndMinecraft() {
        if (!overlayAllowed()) {
            requestOverlayPermission();
            return;
        }
        try {
            Intent service = new Intent(this, AstraOverlayService.class);
            startService(service);
        } catch (Throwable error) {
            Toast.makeText(this, "Não foi possível iniciar a bolha Astra.", Toast.LENGTH_LONG).show();
        }
        Intent minecraft = getPackageManager().getLaunchIntentForPackage("com.mojang.minecraftpe");
        if (minecraft != null) {
            minecraft.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(minecraft);
            Toast.makeText(this, "Astra ativo. Arraste a bolha A para abrir o menu.", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Instale primeiro sua cópia oficial/licenciada do Minecraft Bedrock.", Toast.LENGTH_LONG).show();
        }
        updateStatus();
    }

    private void openUpdater() {
        Intent intent = getPackageManager().getLaunchIntentForPackage("com.astra.updater");
        if (intent != null) {
            startActivity(intent);
        } else {
            Toast.makeText(this, "Instale o Astra Updater pelo repositório do projeto.", Toast.LENGTH_LONG).show();
        }
    }

    private void updateStatus() {
        if (status == null) return;
        if (!overlayAllowed()) {
            status.setText("Permissão de sobreposição ainda não concedida.");
        } else if (AstraOverlayService.isRunning()) {
            status.setText("Astra ativo. A bolha pode aparecer sobre o Minecraft.");
        } else {
            status.setText("Pronto. O jogo oficial continua separado do Astra.");
        }
    }
}
