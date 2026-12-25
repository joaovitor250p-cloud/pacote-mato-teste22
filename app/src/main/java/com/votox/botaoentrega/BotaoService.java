package com.votox.botaoentrega;

import android.accessibilityservice.AccessibilityService;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Bundle;
import android.text.InputType;
import android.view.*;
import android.view.accessibility.*;
import android.widget.*;
import java.text.Normalizer;
import java.util.*;

public class BotaoService extends AccessibilityService {
    /** Para mudar as opções, edite esta lista. */
    static final String[] OPCOES = {"Portaria", "Escada", "Porta", "Garagem"};
    /** Campo de documento de pessoa nunca recebe número aleatório. */
    static final String[] DOCUMENTO = {"rg", "cpf", "documento", "identidade"};

    private WindowManager wm;
    private LinearLayout caixa, menu;
    private TextView aviso;
    private final Runnable esconder = () -> aviso.setVisibility(View.GONE);
    private WindowManager.LayoutParams lp;

    @Override protected void onServiceConnected() {
        remover();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        lp = new WindowManager.LayoutParams(-2, -2,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.x = 20; lp.y = 400;
        caixa = new LinearLayout(this);
        caixa.setOrientation(LinearLayout.VERTICAL);
        Button bolinha = botao("Entrega");
        caixa.addView(bolinha);
        menu = new LinearLayout(this);
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.setVisibility(View.GONE);
        for (String o : OPCOES) {
            Button b = botao(o);
            b.setOnClickListener(v -> { menu.setVisibility(View.GONE); preencher(o); });
            menu.addView(b);
        }
        caixa.addView(menu);
        aviso = new TextView(this);
        aviso.setTextColor(Color.WHITE);
        aviso.setBackgroundColor(Color.rgb(40, 40, 40));
        aviso.setPadding(24, 16, 24, 16);
        aviso.setMaxWidth((int) (240 * getResources().getDisplayMetrics().density));
        aviso.setVisibility(View.GONE);
        caixa.addView(aviso);
        bolinha.setOnClickListener(v ->
                menu.setVisibility(menu.getVisibility() == View.GONE ? View.VISIBLE : View.GONE));
        arrastar(bolinha);
        wm.addView(caixa, lp);
    }

    private Button botao(String texto) {
        Button b = new Button(this);
        b.setText(texto);
        b.setTextColor(Color.WHITE);
        b.setBackgroundColor(Color.rgb(200, 60, 20));
        return b;
    }

    private void arrastar(View v) {
        final float[] ini = new float[4];
        final int folga = ViewConfiguration.get(this).getScaledTouchSlop();
        v.setOnTouchListener((x, e) -> {
            float dx = e.getRawX() - ini[0], dy = e.getRawY() - ini[1];
            switch (e.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    ini[0] = e.getRawX(); ini[1] = e.getRawY(); ini[2] = lp.x; ini[3] = lp.y;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (Math.hypot(dx, dy) > folga) {
                        lp.x = (int) (ini[2] + dx); lp.y = (int) (ini[3] + dy);
                        wm.updateViewLayout(caixa, lp);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    if (Math.hypot(dx, dy) <= folga) x.performClick();
                    return true;
            }
            return false;
        });
    }

    private void preencher(String local) {
        List<AccessibilityNodeInfo> campos = new ArrayList<>();
        List<String> rotulos = new ArrayList<>();
        // Tocar no botão pode tirar o "ativo" da tela de trás, então não dependemos disso:
        // usa a janela de app com foco e, se não houver, a que está mais na frente.
        AccessibilityWindowInfo tela = null;
        for (AccessibilityWindowInfo w : getWindows()) {
            if (w.getType() != AccessibilityWindowInfo.TYPE_APPLICATION) continue;
            if (tela == null || (w.isFocused() && !tela.isFocused())
                    || (w.isFocused() == tela.isFocused() && w.getLayer() > tela.getLayer())) tela = w;
        }
        AccessibilityNodeInfo raiz = tela == null ? null : tela.getRoot();
        if (raiz != null) coletar(raiz, campos, rotulos, new String[]{""});
        if (campos.isEmpty()) {
            avisar(raiz == null ? "Não consegui ler esta tela" : "Não achei campos nesta tela");
            return;
        }
        // Primeiro reconhece pelo texto do campo; o que sobrar vai pela ordem da tela.
        AccessibilityNodeInfo[] alvo = new AccessibilityNodeInfo[3];
        String[][] chaves = {
                {"observ", "coment", "remark", "note"},
                {"numero", "number"},
                {"nome", "name", "receb", "entregue", "quem"}};
        int[] posicao = {2, 1, 0};
        List<AccessibilityNodeInfo> livres = new ArrayList<>();
        boolean temDocumento = false;
        for (int i = 0; i < campos.size(); i++) {
            AccessibilityNodeInfo c = campos.get(i);
            if (contem(rotulos.get(i), DOCUMENTO)) { temDocumento = true; continue; }
            boolean achou = false;
            for (int k = 0; k < 3 && !achou; k++) {
                if (alvo[posicao[k]] == null && contem(rotulos.get(i), chaves[k])) {
                    alvo[posicao[k]] = c; achou = true;
                }
            }
            if (!achou && alvo[1] == null
                    && (c.getInputType() & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_NUMBER) {
                alvo[1] = c; achou = true;
            }
            if (!achou) livres.add(c);
        }
        if (campos.size() == 3 && !temDocumento)
            for (int i = 0; i < 3 && !livres.isEmpty(); i++) if (alvo[i] == null) alvo[i] = livres.remove(0);

        String numero = String.valueOf(1000000 + new Random().nextInt(9000000));
        String[] valores = {local, numero, local};
        String[] nomes = {"nome", "número", "observação"};
        StringBuilder falta = new StringBuilder();
        for (int i = 0; i < 3; i++)
            if (alvo[i] == null || !escrever(alvo[i], valores[i]))
                falta.append(falta.length() > 0 ? ", " : "").append(nomes[i]);
        String msg = falta.length() == 0 ? "Preenchido: " + local : "Não preencheu: " + falta;
        if (temDocumento) msg += ". Campo de documento: digite você.";
        avisar(msg + " (campos na tela: " + campos.size() + ")");
    }

    /** Aviso dentro do próprio botão: o Android pode esconder o Toast de um serviço. */
    private void avisar(String msg) {
        aviso.setText(msg);
        aviso.setVisibility(View.VISIBLE);
        aviso.removeCallbacks(esconder);
        aviso.postDelayed(esconder, 6000);
    }

    private void coletar(AccessibilityNodeInfo n, List<AccessibilityNodeInfo> campos,
                         List<String> rotulos, String[] ultimo) {
        if (n.isEditable() && n.isVisibleToUser()) {
            String id = txt(n.getViewIdResourceName());
            id = id.substring(id.indexOf('/') + 1).replace('_', ' ');
            campos.add(n);
            rotulos.add(txt(n.getHintText()) + " " + txt(n.getContentDescription()) + " " + id + " " + ultimo[0]);
            ultimo[0] = "";
            return;
        }
        if (n.getText() != null && n.getText().length() > 1) ultimo[0] = n.getText().toString();
        for (int i = 0; i < n.getChildCount(); i++) {
            AccessibilityNodeInfo f = n.getChild(i);
            if (f != null) coletar(f, campos, rotulos, ultimo);
        }
    }

    private static String txt(CharSequence s) { return s == null ? "" : s.toString(); }

    private static boolean contem(String s, String[] chaves) {
        String limpo = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
        for (String c : chaves)
            if (c.length() <= 3 ? limpo.matches("(?s).*\\b" + c + "\\b.*") : limpo.contains(c)) return true;
        return false;
    }

    private boolean escrever(AccessibilityNodeInfo n, String valor) {
        Bundle b = new Bundle();
        b.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, valor);
        return n.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, b);
    }

    private void remover() { if (caixa != null) { wm.removeView(caixa); caixa = null; } }
    @Override public void onDestroy() { remover(); super.onDestroy(); }
    @Override public void onAccessibilityEvent(AccessibilityEvent e) {}
    @Override public void onInterrupt() {}
}
