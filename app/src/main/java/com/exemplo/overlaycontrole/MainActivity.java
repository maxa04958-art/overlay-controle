package com.exemplo.overlaycontrole;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout tela = new LinearLayout(this);
        tela.setOrientation(LinearLayout.VERTICAL);
        tela.setGravity(android.view.Gravity.CENTER);

        Button ligar = new Button(this);
        ligar.setText("Ligar overlay");
        ligar.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
                return;
            }
            startForegroundService(new Intent(this, OverlayService.class));
        });

        Button desligar = new Button(this);
        desligar.setText("Desligar");
        desligar.setOnClickListener(v -> stopService(new Intent(this, OverlayService.class)));

        Button botoes = new Button(this);
        botoes.setText("Ativar painel de botões");
        botoes.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        tela.addView(botoes);
        tela.addView(ligar);
        tela.addView(desligar);
        setContentView(tela);

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }
}
