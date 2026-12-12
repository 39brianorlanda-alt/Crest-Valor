package com.knightgame.entities;

import java.awt.Graphics2D;
import java.awt.Rectangle;

public abstract class Entity {
    public double x, y;
    public double vx, vy;
    public int width, height;
    public boolean facingRight = true;
    public boolean active = true;

    public Entity(double x, double y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) Math.round(x), (int) Math.round(y), width, height);
    }

    public abstract void update(double dt);

    public abstract void render(Graphics2D g, double camX, double camY);
}