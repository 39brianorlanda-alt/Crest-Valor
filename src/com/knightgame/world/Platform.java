package com.knightgame.world;

import com.knightgame.graphics.AssetManager;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class Platform {
    public final double x, y;
    public final int width, height;
    public final int colorIndex; // 0=green, 1=tan, 2=yellow, 3=blue

    public Platform(double x, double y, int width, int colorIndex) {
        this.x = x;
        this.y = y;
        this.width = Math.max(32, width);
        this.height = 14;
        this.colorIndex = Math.max(0, Math.min(3, colorIndex));
    }

    public Rectangle getBounds() {
        return new Rectangle((int) Math.round(x), (int) Math.round(y), width, height);
    }

    public void render(Graphics2D g, AssetManager assets, double camX, double camY) {
        int sx = (int) Math.round(x - camX);
        int sy = (int) Math.round(y - camY);
        g.drawImage(assets.platforms[colorIndex][1], sx, sy, width, 16, null);
    }
}