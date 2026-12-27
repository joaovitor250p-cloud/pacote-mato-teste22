package com.votox.botaoentrega;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/** Atalho no painel rápido (o que desce do topo) para mostrar ou esconder o lápis. */
public class AtalhoService extends TileService {
    @Override public void onStartListening() { pintar(); }
    @Override public void onClick() { BotaoService.mostrar(this, !BotaoService.visivel(this)); pintar(); }

    private void pintar() {
        Tile t = getQsTile();
        if (t == null) return;
        boolean ligado = BotaoService.atual != null && BotaoService.visivel(this);
        t.setState(ligado ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        t.updateTile();
    }
}
