package com.votox.botaoentrega;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.widget.*;

/** Tela de teste com os três campos e atalho para ligar o botão. */
public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(48, 48, 48, 48);
        TextView t = new TextView(this);
        t.setTextSize(16);
        t.setText("Versão 1.2\n\n1. Toque em Ligar botão e ative o Botão Entrega.\n2. Volte aqui, toque no lápis e escolha uma opção.\n3. Veja se os três campos foram preenchidos.");
        l.addView(t);
        Button ligar = new Button(this);
        ligar.setText("Ligar botão");
        ligar.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        l.addView(ligar);
        campo(l, "Nome", InputType.TYPE_CLASS_TEXT);
        campo(l, "Número", InputType.TYPE_CLASS_NUMBER);
        // Só para o teste automático: joga a observação para baixo, fora da vista.
        if (getIntent().getBooleanExtra("longe", false)) l.addView(new Space(this), 1, 2500);
        campo(l, "Observação", InputType.TYPE_CLASS_TEXT);
        ScrollView s = new ScrollView(this);
        s.addView(l);
        setContentView(s);
    }
    private void campo(LinearLayout l, String dica, int tipo) {
        EditText e = new EditText(this);
        e.setHint(dica);
        e.setInputType(tipo);
        l.addView(e);
    }
}
