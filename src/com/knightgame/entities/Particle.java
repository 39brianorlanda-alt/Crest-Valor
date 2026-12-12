package com.knightgame.entities;

import java.awt.Color;
import java.awt.Graphics2D;

public class Particle {
    public double x, y, vx, vy;
    public double life, maxLife;
    public Color color;
    public int size;

    public Particle(double x, double y, double vx, double vy, double life, Color color, int size) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.life = life;
        this.maxLife = life;
        this.color = color;
        this.size = size;
    }

    public boolean update(double dt) {
        x += vx * dt;
        y += vy * dt;
        vy += 260.0 * dt;
        life -= dt;
        return life > 0;
    }

    public void render(Graphics2D g, double camX, double camY) {
        int alpha = (int) Math.max(0, Math.min(255, (life / maxLife) * 255));
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
        g.fillRect((int) Math.round(x - camX), (int) Math.round(y - camY), size, size);
    }
}