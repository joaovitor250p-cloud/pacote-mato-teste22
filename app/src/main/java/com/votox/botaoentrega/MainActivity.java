package com.votox.botaoentrega;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.widget.*;

/** Liga, mostra e esconde o lápis, e tem uma tela de teste parecida com a da entrega. */
public class MainActivity extends Activity {
    static MainActivity aberta;
    private Button lapis;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(48, 48, 48, 48);
        texto(l, "Versão 1.4", 14);
        lapis = new Button(this);
        lapis.setOnClickListener(v -> {
            if (BotaoService.atual == null) {
                BotaoService.mostrar(this, true);
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            } else BotaoService.mostrar(this, !BotaoService.visivel(this));
            atualizar();
        });
        l.addView(lapis);
        texto(l, "Tela de teste", 20);
        texto(l, "Nome do recebedor", 16);
        texto(l, "*", 16);
        campo(l, "Nome", InputType.TYPE_CLASS_TEXT);
        for (String t : new String[]{"Tipo de Documento", "RG", "CPF", "Número do Documento"}) texto(l, t, 16);
        campo(l, "Por favor informe o RG", InputType.TYPE_CLASS_TEXT);
        for (String t : new String[]{"RG incorreto", "Foto (2 Fotos são necessárias)", "Observação", "0/100"}) texto(l, t, 16);
        campo(l, "Insira o número de documento do recebedor. Insira observações se possuir.",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        ScrollView s = new ScrollView(this);
        s.addView(l);
        setContentView(s);
        aberta = this;
    }

    @Override protected void onDestroy() { if (aberta == this) aberta = null; super.onDestroy(); }

    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); atualizar(); }

    void atualizar() {
        lapis.setText(BotaoService.atual == null ? "Ligar o lápis" : BotaoService.visivel(this) ? "Esconder lápis" : "Mostrar lápis");
    }

    private void texto(LinearLayout l, String t, int tam) {
        TextView v = new TextView(this);
        v.setText(t);
        v.setTextSize(tam);
        l.addView(v);
    }

    private void campo(LinearLayout l, String dica, int tipo) {
        EditText e = new EditText(this);
        e.setHint(dica);
        e.setInputType(tipo);
        l.addView(e);
    }
}
