package com.exemplo.overlaycontrole;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.hardware.input.InputManager;
import android.os.IBinder;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

public class OverlayService extends Service implements InputManager.InputDeviceListener {
    private WindowManager janelas;
    private InputManager entradas;
    private TextView icone;

    @Override
    public void onCreate() {
        super.onCreate();
        NotificationChannel canal = new NotificationChannel(
                "overlay", "Overlay", NotificationManager.IMPORTANCE_LOW);
        getSystemService(NotificationManager.class).createNotificationChannel(canal);
        startForeground(1, new Notification.Builder(this, "overlay")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Overlay Controle ligado")
                .build());

        janelas = getSystemService(WindowManager.class);
        entradas = getSystemService(InputManager.class);

        icone = new TextView(this);
        icone.setTextSize(24);
        icone.setPadding(16, 8, 16, 8);
        icone.setBackgroundColor(0x88000000);

        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.END;
        p.alpha = 0.8f;
        janelas.addView(icone, p);

        entradas.registerInputDeviceListener(this, null);
        atualizar();
    }

    private void atualizar() {
        boolean controle = false, teclado = false;
        for (int id : entradas.getInputDeviceIds()) {
            InputDevice d = entradas.getInputDevice(id);
            if (d == null || d.isVirtual() || !d.isExternal()) continue;
            if (d.supportsSource(InputDevice.SOURCE_GAMEPAD)
                    || d.supportsSource(InputDevice.SOURCE_JOYSTICK)) controle = true;
            if (d.getKeyboardType() == InputDevice.KEYBOARD_TYPE_ALPHABETIC) teclado = true;
        }
        icone.setText((controle ? "\uD83C\uDFAE" : "") + (teclado ? "\u2328\uFE0F" : ""));
        icone.setVisibility(controle || teclado ? View.VISIBLE : View.GONE);
    }

    @Override public void onInputDeviceAdded(int id) { atualizar(); }
    @Override public void onInputDeviceRemoved(int id) { atualizar(); }
    @Override public void onInputDeviceChanged(int id) { atualizar(); }

    @Override
    public void onDestroy() {
        entradas.unregisterInputDeviceListener(this);
        janelas.removeView(icone);
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent i) { return null; }
}
