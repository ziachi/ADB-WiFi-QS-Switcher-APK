package com.ziachi.adbtile;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.drawable.Icon;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.widget.Toast;

public class AdbTileService extends TileService {

    @Override
    public void onStartListening() {
        updateTile();
    }

    @Override
    public void onTileAdded() {
        updateTile();
    }

    @Override
    public void onClick() {
        if (checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS)
                != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Permission missing. Open the ADB WiFi QS Switcher app.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        boolean target = !AdbWifi.isEnabled(this);
        boolean ok = AdbWifi.setEnabled(this, target);
        if (!ok) {
            Toast.makeText(this, "Failed to change wireless debugging", Toast.LENGTH_SHORT).show();
            return;
        }

        updateTile();
        Toast.makeText(this, target ? "Wireless debugging ON" : "Wireless debugging OFF",
                Toast.LENGTH_SHORT).show();
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        boolean on = AdbWifi.isEnabled(this);
        tile.setState(on ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setLabel(getString(R.string.tile_label));
        try {
            tile.setIcon(Icon.createWithResource(this, R.drawable.ic_tile));
        } catch (Exception ignored) {
        }
        tile.updateTile();
    }
}
