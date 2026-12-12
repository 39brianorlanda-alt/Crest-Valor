package com.knightgame.world;

import com.knightgame.graphics.AssetManager;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class InteractiveBlock {
    public enum Kind {
        QUESTION, EXCLAMATION, CRATE
    }

    public final int col, row;
    public final Kind kind;
    public boolean active = true;
    public boolean used = false;
    public double bumpOffset = 0;

    public InteractiveBlock(int col, int row, Kind kind) {
        this.col = col;
        this.row = row;
        this.kind = kind;
    }

    public Rectangle getBounds() {
        return new Rectangle(col * 16, row * 16, 16, 16);
    }

    public void update(double dt) {
        if (bumpOffset < 0) {
            bumpOffset = Math.min(0, bumpOffset + 32 * dt);
        }
    }

    public void render(Graphics2D g, AssetManager assets, double camX, double camY) {
        if (!active)
            return;
        BufferedImage img;
        if (kind == Kind.CRATE) {
            img = assets.crateTile;
        } else if (used) {
            img = assets.blockUsed;
        } else {
            img = (kind == Kind.QUESTION) ? assets.blockQuestion : assets.blockExclamation;
        }
        int sx = (int) Math.round(col * 16 - camX);
        int sy = (int) Math.round(row * 16 - camY + bumpOffset);
        g.drawImage(img, sx, sy, 16, 16, null);
    }
}