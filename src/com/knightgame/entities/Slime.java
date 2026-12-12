package com.knightgame.entities;

import com.knightgame.graphics.Animation;
import com.knightgame.graphics.AssetManager;
import com.knightgame.world.WorldMap;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class Slime extends Entity {
    public enum Variant {
        GREEN, PURPLE
    }

    public final Variant variant;
    private final Animation anim;
    public int hp;
    private final double patrolSpeed;
    private double hopTimer = 0;

    public Slime(double x, double y, Variant variant, AssetManager assets) {
        super(x, y, 16, 14);
        this.variant = variant;
        if (variant == Variant.GREEN) {
            this.anim = new Animation(assets.greenSlimeFrames, 0.11, true, 0);
            this.hp = 1;
            this.patrolSpeed = 42.0;
        } else {
            this.anim = new Animation(assets.purpleSlimeFrames, 0.08, true, 0);
            this.hp = 2;
            this.patrolSpeed = 72.0;
        }
        this.vx = patrolSpeed;
    }

    public void updateAI(double dt, WorldMap world) {
        if (!active)
            return;

        vy += 980.0 * dt;
        if (vy > 420)
            vy = 420;

        // Purple slimes perform periodic energetic hops
        if (variant == Variant.PURPLE) {
            hopTimer += dt;
            if (hopTimer >= 1.6 && world.isOnSolidGround(this)) {
                vy = -210;
                hopTimer = 0;
            }
        }

        // Horizontal patrol + edge/wall turnaround
        double nextX = x + vx * dt;
        int checkX = (int) (vx > 0 ? nextX + width + 2 : nextX - 2);
        int footY = (int) (y + height + 3);
        int midY = (int) (y + height / 2.0);

        boolean wallAhead = world.isSolidAtPixel(checkX, midY);
        boolean cliffAhead = world.isOnSolidGround(this) && !world.isSolidAtPixel(checkX, footY);

        if (wallAhead || cliffAhead) {
            vx = -vx;
        } else {
            x = nextX;
        }
        facingRight = vx >= 0;

        // Vertical collision
        double nextY = y + vy * dt;
        if (vy > 0 && world.collidesVertical(x, nextY, width, height, true)) {
            y = Math.floor((nextY + height) / 16.0) * 16.0 - height;
            vy = 0;
        } else {
            y = nextY;
        }

        if (y > world.getPixelHeight() + 64) {
            active = false;
        }

        anim.update(dt);
    }

    @Override
    public void update(double dt) {
        anim.update(dt);
    }

    @Override
    public void render(Graphics2D g, double camX, double camY) {
        if (!active)
            return;
        BufferedImage frame = anim.getFrame(facingRight);
        int drawW = 24;
        int drawH = 24;
        int drawX = (int) Math.round(x - camX - (drawW - width) / 2.0);
        int drawY = (int) Math.round(y - camY - (drawH - height) + 2);
        g.drawImage(frame, drawX, drawY, drawW, drawH, null);
    }
}