package com.exemplo.overlaycontrole;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.KeyEvent;
import android.view.View;
import java.util.HashSet;
import java.util.Set;

/** Desenha o painel numa grade de 300 x 110 e acende o que estiver apertado. */
public class PainelView extends View {
    private final Paint tinta = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Set<Integer> apertados = new HashSet<>();

    public PainelView(Context c) { super(c); }

    public void tecla(int codigo, boolean apertada) {
        if (apertada) apertados.add(codigo); else apertados.remove(codigo);
        invalidate();
    }

    public void soltarTudo() {
        apertados.clear();
        invalidate();
    }

    private void estilo(int cor, int... codigos) {
        boolean aceso = false;
        for (int k : codigos) aceso |= apertados.contains(k);
        tinta.setColor(cor);
        tinta.setStyle(aceso ? Paint.Style.FILL_AND_STROKE : Paint.Style.STROKE);
        tinta.setStrokeWidth(2);
    }

    private void octogono(Canvas c, float x, float y, int cor) {
        Path p = new Path();
        for (int i = 0; i < 8; i++) {
            double a = Math.PI / 4 * i;
            float px = x + (float) (32 * Math.cos(a)), py = y + (float) (32 * Math.sin(a));
            if (i == 0) p.moveTo(px, py); else p.lineTo(px, py);
        }
        p.close();
        estilo(cor);
        c.drawPath(p, tinta);
        tinta.setStyle(Paint.Style.FILL);
        c.drawCircle(x, y, 13, tinta);
    }

    @Override
    protected void onDraw(Canvas c) {
        c.scale(getWidth() / 300f, getHeight() / 110f);
        c.drawColor(0xCC000000);

        estilo(0xFFFFFFFF, KeyEvent.KEYCODE_BUTTON_L1, KeyEvent.KEYCODE_BUTTON_L2);
        c.drawRect(14, 10, 80, 20, tinta);
        estilo(0xFFFFFFFF, KeyEvent.KEYCODE_BUTTON_R2);
        c.drawRect(100, 10, 166, 20, tinta);

        octogono(c, 47, 66, 0xFFFFFFFF);
        octogono(c, 133, 66, 0xFFFFE640);

        estilo(0xFFFFFFFF, KeyEvent.KEYCODE_BUTTON_START);
        c.drawCircle(186, 52, 8, tinta);
        estilo(0xFFF05A40, KeyEvent.KEYCODE_BUTTON_B);
        c.drawCircle(202, 85, 11, tinta);
        estilo(0xFF40C080, KeyEvent.KEYCODE_BUTTON_A);
        c.drawCircle(235, 66, 19, tinta);
        estilo(0xFFFFFFFF, KeyEvent.KEYCODE_BUTTON_Y);
        c.drawRoundRect(214, 24, 250, 38, 7, 7, tinta);
        estilo(0xFFFFFFFF, KeyEvent.KEYCODE_BUTTON_X);
        c.drawRoundRect(264, 50, 278, 86, 7, 7, tinta);
        estilo(0xFFB070F0, KeyEvent.KEYCODE_BUTTON_R1);
        c.drawRoundRect(258, 18, 290, 27, 4, 4, tinta);
    }
}
