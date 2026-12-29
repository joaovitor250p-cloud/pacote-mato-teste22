package com.votox.botaoentrega;

import android.accessibilityservice.AccessibilityService;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.*;
import android.view.accessibility.*;
import android.widget.*;
import java.text.Normalizer;
import java.util.*;

public class BotaoService extends AccessibilityService {
    /** Para mudar as opções, edite esta lista. */
    static final String[] OPCOES = {"Portaria", "Escada", "Porta", "Garagem"};
    /** Lugares sem recebedor: o hub liberou qualquer número no NMA, com recebedor "Outros". */
    static final List<String> SEM_RECEBEDOR = Arrays.asList("Escada", "Porta", "Garagem");
    /** RG e CPF são sempre digitados pela pessoa. */
    static final String[] DOCUMENTO = {"rg", "cpf", "nma", "documento", "identidade"};
    static final String[] OBSERVACAO = {"observ", "coment", "remark"};
    static final String[] NOME = {"nome", "name", "receb", "entregue"};

    private WindowManager wm;
    private LinearLayout caixa, menu;
    private TextView aviso;
    private final Runnable esconder = () -> aviso.setVisibility(View.GONE);
    private WindowManager.LayoutParams lp;

    static BotaoService atual;

    static boolean visivel(android.content.Context c) {
        return c.getSharedPreferences("lapis", MODE_PRIVATE).getBoolean("visivel", true);
    }

    /** Mostra ou esconde o lápis sem desligar o serviço. */
    static void mostrar(android.content.Context c, boolean sim) {
        c.getSharedPreferences("lapis", MODE_PRIVATE).edit().putBoolean("visivel", sim).apply();
        if (atual == null) return;
        atual.remover();
        if (sim) atual.montar();
        if (MainActivity.aberta != null) MainActivity.aberta.atualizar();
    }

    @Override protected void onServiceConnected() {
        atual = this;
        remover();
        if (visivel(this)) montar();
        if (MainActivity.aberta != null) MainActivity.aberta.atualizar();
    }

    private void montar() {
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        lp = new WindowManager.LayoutParams(-2, -2,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        lp.setTitle("LapisEntrega");
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.x = 0; lp.y = 400; // lado esquerdo
        caixa = new LinearLayout(this);
        caixa.setOrientation(LinearLayout.VERTICAL);
        ImageView lapis = new ImageView(this);
        lapis.setImageResource(android.R.drawable.ic_menu_edit);
        lapis.setColorFilter(Color.WHITE);
        lapis.setContentDescription("Abrir opções de entrega");
        lapis.setPadding(dp(12), dp(12), dp(12), dp(12));
        lapis.setBackground(fundo(Color.rgb(200, 60, 20), 26));
        caixa.addView(lapis, new LinearLayout.LayoutParams(dp(52), dp(52)));
        // O "papel" que desce embaixo do lápis, já com todas as opções.
        menu = new LinearLayout(this);
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.setBackground(fundo(Color.rgb(255, 253, 245), 10));
        menu.setVisibility(View.GONE);
        for (String o : OPCOES) {
            TextView t = new TextView(this);
            t.setText(o);
            t.setTextSize(18);
            t.setTextColor(Color.rgb(40, 40, 40));
            t.setGravity(Gravity.CENTER_VERTICAL);
            t.setPadding(dp(20), 0, dp(20), 0);
            t.setOnClickListener(v -> { menu.setVisibility(View.GONE); preencher(o); });
            menu.addView(t, new LinearLayout.LayoutParams(dp(150), dp(52)));
        }
        TextView sair = new TextView(this);
        sair.setText("Esconder lápis");
        sair.setTextSize(15);
        sair.setTextColor(Color.rgb(180, 40, 20));
        sair.setGravity(Gravity.CENTER_VERTICAL);
        sair.setPadding(dp(20), 0, dp(20), 0);
        sair.setOnClickListener(v -> {
            Toast.makeText(this, "Para voltar, abra o Botão Entrega ou use o atalho no painel rápido", Toast.LENGTH_LONG).show();
            mostrar(this, false);
        });
        menu.addView(sair, new LinearLayout.LayoutParams(dp(150), dp(52)));
        LinearLayout.LayoutParams folha = new LinearLayout.LayoutParams(-2, -2);
        folha.topMargin = dp(6);
        caixa.addView(menu, folha);
        aviso = new TextView(this);
        aviso.setTextColor(Color.WHITE);
        aviso.setBackgroundColor(Color.rgb(40, 40, 40));
        aviso.setPadding(24, 16, 24, 16);
        aviso.setVisibility(View.GONE);
        caixa.addView(aviso, new LinearLayout.LayoutParams(dp(240), -2));
        lapis.setOnClickListener(v -> {
            if (menu.getVisibility() == View.VISIBLE) { menu.setVisibility(View.GONE); return; }
            aviso.setVisibility(View.GONE);
            menu.setVisibility(View.VISIBLE);
            menu.setPivotY(0);
            menu.setScaleY(0f);
            menu.animate().scaleY(1f).setDuration(160).start();
        });
        arrastar(lapis);
        wm.addView(caixa, lp);
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private GradientDrawable fundo(int cor, int raio) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(cor);
        g.setCornerRadius(dp(raio));
        g.setStroke(dp(1), Color.rgb(160, 160, 160));
        return g;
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
        marcados.setLength(0);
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
        // 0 nome, 1 observação. A observação vem primeiro porque, na SPX, a dica dela cita "documento".
        AccessibilityNodeInfo[] alvo = new AccessibilityNodeInfo[2];
        AccessibilityNodeInfo documento = null, focado = null;
        for (int volta = 0; volta < 2; volta++) for (int i = 0; i < campos.size(); i++) {
            AccessibilityNodeInfo c = campos.get(i);
            if (c.isVisibleToUser() != (volta == 0)) continue;
            String rot = rotulos.get(i);
            if (contem(rot, OBSERVACAO)) { if (alvo[1] == null) alvo[1] = c; }
            else if (contem(rot, DOCUMENTO)) { if (documento == null) documento = c; }
            else if (contem(rot, NOME)) { if (alvo[0] == null) alvo[0] = c; }
            else if (c.isFocused()) focado = c;
        }
        if (alvo[0] == null && alvo[1] == null) alvo[0] = focado;

        // Só no NMA (pela dica do próprio campo), só com "Outros" e só em lugar sem recebedor.
        boolean vazio = documento != null && (documento.isShowingHintText() || txt(documento.getText()).isEmpty());
        String dica = documento == null ? "" : txt(documento.getHintText()) + " " + txt(documento.getContentDescription())
                + (documento.isShowingHintText() ? " " + txt(documento.getText()) : "");
        // Se o campo não trouxer a dica, vale o tipo de documento que está marcado na tela.
        if (!contem(dica, new String[]{"nma", "rg", "cpf"})) dica = marcados.toString();
        boolean nma = contem(dica, new String[]{"nma"}) && !contem(dica, new String[]{"rg", "cpf"});
        boolean outros = false;
        for (String t : rotulos) if (contem(t, new String[]{"recebedor"}) && contem(t, new String[]{"outro", "outra"})) outros = true;
        boolean lugar = SEM_RECEBEDOR.contains(local);
        // Número que o próprio app já tinha posto: mantém se ainda vale, apaga se o caso mudou.
        boolean doApp = !vazio && documento != null && getSharedPreferences("numeros", MODE_PRIVATE).contains(txt(documento.getText()));
        boolean pode = nma && outros && lugar;
        if (doApp && !pode) { escrever(documento, ""); vazio = true; }
        boolean numerou = pode && (doApp || (vazio && escrever(documento, numeroNovo())));
        String[] valores = {local, numerou ? local + ", sem recebedor no local. NMA sem documento." : local};

        String[] nomes = {"nome", "observação"};
        StringBuilder feito = new StringBuilder();
        for (int i = 0; i < 2; i++)
            if (alvo[i] != null && escrever(alvo[i], valores[i]))
                feito.append(feito.length() > 0 ? " e " : "").append(nomes[i]);
        String msg = feito.length() == 0 ? "Não reconheci os campos (" + campos.size() + " na tela)" : "Preenchi: " + feito;
        if (numerou) msg += " e NMA";
        // Deixa o cursor pronto no documento, se ainda estiver vazio.
        if (vazio && !numerou) {
            documento.performAction(AccessibilityNodeInfo.ACTION_FOCUS);
            documento.performAction(AccessibilityNodeInfo.ACTION_CLICK);
        }
        if (vazio && !numerou) msg += !lugar || (!nma && contem(dica, new String[]{"rg", "cpf"})) ? ". Agora digite o documento."
                : ". Número não saiu: " + (nma ? "" : "não vi o NMA marcado. ") + (outros ? "" : "não vi Outros no recebedor.");
        avisar(msg);
    }

    /** Sete dígitos que este celular ainda não usou. */
    private String numeroNovo() {
        android.content.SharedPreferences sp = getSharedPreferences("numeros", MODE_PRIVATE);
        Random sorte = new Random();
        String n;
        do n = String.valueOf(1000000 + sorte.nextInt(9000000)); while (sp.contains(n));
        sp.edit().putBoolean(n, true).apply();
        return n;
    }

    /** Aviso dentro do próprio botão: o Android pode esconder o Toast de um serviço. */
    private void avisar(String msg) {
        aviso.setText(msg);
        aviso.setVisibility(View.VISIBLE);
        aviso.removeCallbacks(esconder);
        aviso.postDelayed(esconder, 15000);
    }

    private final StringBuilder marcados = new StringBuilder();

    private static void textos(AccessibilityNodeInfo n, StringBuilder s) {
        s.append(" ").append(txt(n.getText())).append(" ").append(txt(n.getContentDescription()));
        for (int i = 0; i < n.getChildCount(); i++) if (n.getChild(i) != null) textos(n.getChild(i), s);
    }

    private void coletar(AccessibilityNodeInfo n, List<AccessibilityNodeInfo> campos,
                         List<String> rotulos, String[] ultimo) {
        if (n.isEditable()) {
            String id = txt(n.getViewIdResourceName());
            id = id.substring(id.indexOf('/') + 1).replace('_', ' ');
            campos.add(n);
            rotulos.add(txt(n.getHintText()) + " " + txt(n.getContentDescription()) + " " + id + " " + ultimo[0]);
            ultimo[0] = "";
            return;
        }
        // Junta todos os textos desde o campo anterior: entre o título e o campo pode haver "*" ou "0/100".
        if (n.isSelected() || n.isChecked()) textos(n, marcados);
        if (n.getText() != null && n.getText().length() > 1) ultimo[0] += " " + n.getText();
        else if (n.getContentDescription() != null) ultimo[0] += " " + n.getContentDescription();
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
    @Override public void onDestroy() { remover(); if (atual == this) atual = null; super.onDestroy(); }
    @Override public void onAccessibilityEvent(AccessibilityEvent e) {}
    @Override public void onInterrupt() {}
}
