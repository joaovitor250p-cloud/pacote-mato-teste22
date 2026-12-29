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
        texto(l, "Versão 1.6", 14);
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
        String rec = getIntent().getStringExtra("rec"), doc = getIntent().getStringExtra("doc");
        texto(l, "Tipo de Recebedor", 16);
        Button bRec = new Button(this);
        bRec.setText(rec == null ? "Outros" : rec);
        bRec.setOnClickListener(v -> bRec.setText("Outros".contentEquals(bRec.getText()) ? "Comprador" : "Outros"));
        l.addView(bRec);
        texto(l, "Nome do recebedor", 16);
        texto(l, "*", 16);
        campo(l, "Nome", InputType.TYPE_CLASS_TEXT);
        for (String t : new String[]{"Tipo de Documento", "RG", "CPF", "NMA"}) texto(l, t, 16);
        Button bDoc = new Button(this);
        l.addView(bDoc);
        texto(l, "Número do Documento", 16);
        EditText num = campo(l, "Por favor informe o " + (doc == null ? "NMA" : doc), InputType.TYPE_CLASS_TEXT);
        bDoc.setText("Trocar RG / NMA");
        bDoc.setOnClickListener(v -> num.setHint(num.getHint().toString().endsWith("NMA") ? "Por favor informe o RG" : "Por favor informe o NMA"));
        for (String t : new String[]{"Foto (2 Fotos são necessárias)", "Observação", "0/100"}) texto(l, t, 16);
        campo(l, "Insira o número de documento do recebedor. Insira observações se possuir.",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        ScrollView s = new ScrollView(this);
        s.addView(l);
        // Só para o teste automático: tela sem dica no campo, com o tipo marcado e o recebedor só na descrição.
        if (getIntent().getBooleanExtra("cru", false)) {
            num.setHint("");
            bRec.setContentDescription(bRec.getText());
            bRec.setText("");
            for (int i = 0; i < l.getChildCount(); i++)
                if (l.getChildAt(i) instanceof TextView && (doc == null ? "NMA" : doc).contentEquals(((TextView) l.getChildAt(i)).getText()))
                    l.getChildAt(i).setSelected(true);
        }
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

    private EditText campo(LinearLayout l, String dica, int tipo) {
        EditText e = new EditText(this);
        e.setHint(dica);
        e.setInputType(tipo);
        l.addView(e);
        return e;
    }
}
