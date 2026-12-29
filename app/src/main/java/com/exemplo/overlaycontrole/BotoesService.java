package com.exemplo.overlaycontrole;

import android.accessibilityservice.AccessibilityService;
import android.graphics.PixelFormat;
import android.hardware.input.InputManager;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

public class BotoesService extends AccessibilityService implements InputManager.InputDeviceListener {
    private PainelView painel;
    private InputManager entradas;

    @Override
    protected void onServiceConnected() {
        painel = new PainelView(this);
        float d = getResources().getDisplayMetrics().density;
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                (int) (240 * d), (int) (88 * d),
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.BOTTOM | Gravity.END;
        p.alpha = 0.8f;
        getSystemService(WindowManager.class).addView(painel, p);
        entradas = getSystemService(InputManager.class);
        entradas.registerInputDeviceListener(this, null);
        atualizar();
    }

    private void atualizar() {
        boolean controle = false, teclado = false;
        for (int id : entradas.getInputDeviceIds()) {
            InputDevice d = entradas.getInputDevice(id);
            if (d == null || d.isVirtual() || !d.isExternal()) continue;
            if (d.getKeyboardType() == InputDevice.KEYBOARD_TYPE_ALPHABETIC) teclado = true;
            if ((d.supportsSource(InputDevice.SOURCE_GAMEPAD)
                    || d.supportsSource(InputDevice.SOURCE_JOYSTICK))) {
                controle = true;
                painel.modelo(d);
            }
        }
        painel.soltarTudo();
        if (!controle && teclado) painel.teclado();
        painel.setVisibility(controle || teclado ? View.VISIBLE : View.GONE);
    }

    @Override
    protected boolean onKeyEvent(KeyEvent e) {
        InputDevice d = e.getDevice();
        boolean doControle = d != null && d.supportsSource(InputDevice.SOURCE_GAMEPAD);
        int k = e.getKeyCode();
        boolean direcional = k >= KeyEvent.KEYCODE_DPAD_UP && k <= KeyEvent.KEYCODE_DPAD_RIGHT;
        if (painel != null && doControle && (KeyEvent.isGamepadButton(k) || direcional)) {
            painel.modelo(d);
            painel.tecla(e.getKeyCode(), e.getAction() == KeyEvent.ACTION_DOWN);
        }
        boolean doTeclado = !doControle && d != null && d.isExternal()
                && d.getKeyboardType() == InputDevice.KEYBOARD_TYPE_ALPHABETIC;
        if (painel != null && doTeclado) {
            painel.teclado();
            painel.tecla(k, e.getAction() == KeyEvent.ACTION_DOWN);
        }
        return false; // deixa o botão chegar normalmente no jogo
    }

    @Override public void onInputDeviceAdded(int id) { atualizar(); }
    @Override public void onInputDeviceRemoved(int id) { atualizar(); }
    @Override public void onInputDeviceChanged(int id) { atualizar(); }
    @Override public void onAccessibilityEvent(AccessibilityEvent e) {}
    @Override public void onInterrupt() {}

    @Override
    public void onDestroy() {
        if (painel != null) {
            entradas.unregisterInputDeviceListener(this);
            getSystemService(WindowManager.class).removeView(painel);
        }
        super.onDestroy();
    }
}
