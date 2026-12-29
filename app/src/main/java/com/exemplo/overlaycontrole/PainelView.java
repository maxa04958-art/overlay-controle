package com.exemplo.overlaycontrole;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.View;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Desenha o painel numa grade de 300 x 110 e acende o que estiver apertado. */
public class PainelView extends View {
    private final Paint tinta = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Set<Integer> apertados = new HashSet<>();

    public static final int XBOX = 0, PLAYSTATION = 1, NINTENDO = 2, GAMECUBE = 3, JOYCON = 4, TECLADO = 5;
    private int tipo = XBOX;

    private boolean oitoBitDo;
    private String outro = "";

    public PainelView(Context c) { super(c); }

    public void teclado() {
        tipo = TECLADO;
        invalidate();
    }

    public void modelo(InputDevice d) {
        int marca = d.getVendorId();
        oitoBitDo = marca == 0x2dc8 || d.getName().toLowerCase(Locale.ROOT).contains("8bitdo");
        if (d.getName().toLowerCase(Locale.ROOT).contains("gamecube")
                || (marca == 0x057e && d.getProductId() == 0x0337)) tipo = GAMECUBE;
        else if (d.getName().contains("Joy-Con") || (marca == 0x057e
                && (d.getProductId() == 0x2006 || d.getProductId() == 0x2007))) tipo = JOYCON;
        else if (marca == 0x054c) tipo = PLAYSTATION;
        else if (marca == 0x057e) tipo = NINTENDO;
        else tipo = XBOX;
        invalidate();
    }

    public void tecla(int codigo, boolean apertada) {
        if (apertada) apertados.add(codigo); else apertados.remove(codigo);
        // mostra o nome de botoes que o painel ainda nao desenha, para mapear depois
        boolean desenhado = (codigo >= KeyEvent.KEYCODE_DPAD_UP && codigo <= KeyEvent.KEYCODE_DPAD_RIGHT)
                || (codigo >= KeyEvent.KEYCODE_BUTTON_A && codigo <= KeyEvent.KEYCODE_BUTTON_SELECT);
        if (apertada && !desenhado && tipo != TECLADO) outro = KeyEvent.keyCodeToString(codigo).replace("KEYCODE_", "");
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
        if (tipo == TECLADO) desenharTeclado(c);
        else if (tipo == GAMECUBE) gamecube(c);
        else comum(c);
    }

    private void chave(Canvas c, float x, float y, float largura, String nome, int... codigos) {
        estilo(0xFFFFFFFF, codigos);
        c.drawRoundRect(x, y, x + largura, y + 20, 3, 3, tinta);
        boolean aceso = false;
        for (int k : codigos) aceso |= apertados.contains(k);
        tinta.setStyle(Paint.Style.FILL);
        tinta.setColor(aceso ? 0xFF000000 : 0xFFFFFFFF);
        tinta.setTextAlign(Paint.Align.CENTER);
        tinta.setTextSize(9);
        c.drawText(nome, x + largura / 2, y + 13, tinta);
    }

    /** So teclas comuns de jogo, para nao exibir tudo o que e digitado. */
    private void desenharTeclado(Canvas c) {
        chave(c, 8, 8, 26, "Esc", KeyEvent.KEYCODE_ESCAPE);
        String[] numeros = {"1", "2", "3", "4"};
        for (int i = 0; i < 4; i++) {
            chave(c, 40 + i * 26, 8, 22, numeros[i], KeyEvent.KEYCODE_1 + i);
        }
        chave(c, 8, 32, 30, "Tab", KeyEvent.KEYCODE_TAB);
        chave(c, 42, 32, 22, "Q", KeyEvent.KEYCODE_Q);
        chave(c, 68, 32, 22, "W", KeyEvent.KEYCODE_W);
        chave(c, 94, 32, 22, "E", KeyEvent.KEYCODE_E);
        chave(c, 120, 32, 22, "R", KeyEvent.KEYCODE_R);
        chave(c, 8, 56, 38, "Shift", KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.KEYCODE_SHIFT_RIGHT);
        chave(c, 50, 56, 22, "A", KeyEvent.KEYCODE_A);
        chave(c, 76, 56, 22, "S", KeyEvent.KEYCODE_S);
        chave(c, 102, 56, 22, "D", KeyEvent.KEYCODE_D);
        chave(c, 128, 56, 22, "F", KeyEvent.KEYCODE_F);
        chave(c, 8, 80, 38, "Ctrl", KeyEvent.KEYCODE_CTRL_LEFT, KeyEvent.KEYCODE_CTRL_RIGHT);
        chave(c, 50, 80, 120, "Espa\u00e7o", KeyEvent.KEYCODE_SPACE);

        chave(c, 236, 56, 22, "\u2191", KeyEvent.KEYCODE_DPAD_UP);
        chave(c, 210, 80, 22, "\u2190", KeyEvent.KEYCODE_DPAD_LEFT);
        chave(c, 236, 80, 22, "\u2193", KeyEvent.KEYCODE_DPAD_DOWN);
        chave(c, 262, 80, 22, "\u2192", KeyEvent.KEYCODE_DPAD_RIGHT);
        chave(c, 236, 8, 48, "Enter", KeyEvent.KEYCODE_ENTER);
    }

    private void botao(Canvas c, float x, float y, float raio, int cor, String letra, int codigo) {
        estilo(cor, codigo);
        c.drawCircle(x, y, raio, tinta);
        tinta.setStyle(Paint.Style.FILL);
        tinta.setColor(apertados.contains(codigo) ? 0xFF000000 : cor);
        tinta.setTextAlign(Paint.Align.CENTER);
        tinta.setTextSize(raio * 1.3f);
        c.drawText(letra, x, y + raio * 0.45f, tinta);
    }

    private void barra(Canvas c, float x, int codigo) {
        estilo(0xFFFFFFFF, codigo);
        c.drawRoundRect(x, 10, x + 44, 22, 4, 4, tinta);
    }

    private void extra(Canvas c, float x, String nome, int codigo) {
        estilo(0xFFB070F0, codigo);
        c.drawRoundRect(x, 10, x + 32, 22, 4, 4, tinta);
        tinta.setStyle(Paint.Style.FILL);
        tinta.setColor(0xFFFFFFFF);
        tinta.setTextAlign(Paint.Align.CENTER);
        tinta.setTextSize(9);
        c.drawText(nome, x + 16, 19, tinta);
    }

    private void seta(Canvas c, float x, float y, int codigo) {
        estilo(0xFFFFFFFF, codigo);
        c.drawRect(x - 6, y - 6, x + 6, y + 6, tinta);
    }

    /** Layout para Xbox, PlayStation, Nintendo e controles genericos. */
    private void comum(Canvas c) {
        barra(c, 12, KeyEvent.KEYCODE_BUTTON_L2);
        barra(c, 62, KeyEvent.KEYCODE_BUTTON_L1);
        barra(c, 194, KeyEvent.KEYCODE_BUTTON_R1);
        barra(c, 244, KeyEvent.KEYCODE_BUTTON_R2);

        botao(c, 34, 66, 20, 0xFFFFFFFF, "L", KeyEvent.KEYCODE_BUTTON_THUMBL);
        seta(c, 90, 52, KeyEvent.KEYCODE_DPAD_UP);
        seta(c, 90, 80, KeyEvent.KEYCODE_DPAD_DOWN);
        seta(c, 76, 66, KeyEvent.KEYCODE_DPAD_LEFT);
        seta(c, 104, 66, KeyEvent.KEYCODE_DPAD_RIGHT);
        botao(c, 182, 80, 20, 0xFFFFFFFF, "R", KeyEvent.KEYCODE_BUTTON_THUMBR);
        botao(c, 131, 45, 8, 0xFFFFFFFF, "-", KeyEvent.KEYCODE_BUTTON_SELECT);
        botao(c, 157, 45, 8, 0xFFFFFFFF, "+", KeyEvent.KEYCODE_BUTTON_START);

        if (oitoBitDo) {
            extra(c, 114, "L4", KeyEvent.KEYCODE_BUTTON_C);
            extra(c, 154, "R4", KeyEvent.KEYCODE_BUTTON_Z);
        }
        tinta.setStyle(Paint.Style.FILL);
        tinta.setColor(0xFFFFFFFF);
        tinta.setTextAlign(Paint.Align.CENTER);
        tinta.setTextSize(9);
        c.drawText(outro, 144, 104, tinta);

        if (tipo == JOYCON) {
            // faixas azul (esquerdo) e vermelha (direito)
            tinta.setStyle(Paint.Style.FILL);
            tinta.setColor(0xFF00C3E3);
            c.drawRect(0, 0, 5, 110, tinta);
            tinta.setColor(0xFFFF4554);
            c.drawRect(295, 0, 300, 110, tinta);
        }

        // ordem: baixo, direita, esquerda, cima
        String[] l = {"A", "B", "X", "Y"};
        int[] cor = {0xFF40C080, 0xFFF05A40, 0xFF4090F0, 0xFFFFE640};
        if (tipo == PLAYSTATION) {
            l = new String[]{"\u2715", "\u25CB", "\u25A1", "\u25B3"};
            cor = new int[]{0xFF70A0F0, 0xFFF06060, 0xFFE080C0, 0xFF50D0A0};
        } else if (tipo == NINTENDO || tipo == JOYCON) {
            l = new String[]{"B", "A", "Y", "X"};
            cor = new int[]{0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF};
        }
        botao(c, 250, 87, 11, cor[0], l[0], KeyEvent.KEYCODE_BUTTON_A);
        botao(c, 272, 66, 11, cor[1], l[1], KeyEvent.KEYCODE_BUTTON_B);
        botao(c, 228, 66, 11, cor[2], l[2], KeyEvent.KEYCODE_BUTTON_X);
        botao(c, 250, 45, 11, cor[3], l[3], KeyEvent.KEYCODE_BUTTON_Y);
    }

    private void gamecube(Canvas c) {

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
