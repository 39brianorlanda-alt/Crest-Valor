package com.knightgame.entities;

import com.knightgame.graphics.Animation;
import com.knightgame.graphics.AssetManager;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Collectible coin or mastery fruit using a single round-fruit design
 * (Column 0 across color variants), stray side-speck cleanup, controlled
 * 1-block pop settlement, and tight radial proximity pickup detection.
 */
public class Collectible extends Entity {
    public enum Kind {
        COIN,
        FRUIT_HEAL,
        FRUIT_SPEED,
        FRUIT_SHIELD,
        FRUIT_CHAIN
    }

    public final Kind kind;
    private Animation coinAnim;
    private BufferedImage staticSprite;
    private double bobTimer;

    private boolean poppingToSpot = false;
    private double targetY;
    private double pickupGraceTimer = 0.0;

    public Collectible(double x, double y, Kind kind, AssetManager assets) {
        this(x, y, kind, assets, false);
    }

    public Collectible(double x, double y, Kind kind, AssetManager assets, boolean poppedFromBlock) {
        super(x, y, 14, 14);
        this.kind = kind;
        this.targetY = y;
        this.bobTimer = (x * 0.05) % (Math.PI * 2);

        if (poppedFromBlock) {
            this.y = targetY + 6.0;
            this.vy = -58.0;
            this.poppingToSpot = true;
            this.pickupGraceTimer = 0.15;
        }

        if (kind == Kind.COIN) {
            this.coinAnim = new Animation(assets.coinFrames, 0.08, true, 0);
        } else {
            // Single design: Column 0 (round fruit) differentiated by color per power-up
            BufferedImage rawFruit = switch (kind) {
                case FRUIT_HEAL -> assets.fruitGrid[3][0];
                case FRUIT_SPEED -> assets.fruitGrid[0][0];
                case FRUIT_SHIELD -> assets.fruitGrid[1][0];
                default -> assets.fruitGrid[2][0];
            };
            this.staticSprite = isolateMainSprite(rawFruit);
        }
    }

    /**
     * Keeps only the largest connected non-transparent island so disconnected
     * side fragments/bars never render beside the fruit.
     */
    private BufferedImage isolateMainSprite(BufferedImage src) {
        if (src == null)
            return null;
        int w = src.getWidth();
        int h = src.getHeight();
        boolean[][] visited = new boolean[h][w];
        List<int[]> bestComponent = new ArrayList<>();

        int[] dx = { 1, -1, 0, 0 };
        int[] dy = { 0, 0, 1, -1 };

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int alpha = (src.getRGB(x, y) >>> 24) & 0xFF;
                if (alpha <= 15 || visited[y][x])
                    continue;

                List<int[]> comp = new ArrayList<>();
                Deque<int[]> queue = new ArrayDeque<>();
                visited[y][x] = true;
                queue.add(new int[] { x, y });

                while (!queue.isEmpty()) {
                    int[] cur = queue.poll();
                    comp.add(cur);
                    for (int d = 0; d < 4; d++) {
                        int nx = cur[0] + dx[d];
                        int ny = cur[1] + dy[d];
                        if (nx >= 0 && nx < w && ny >= 0 && ny < h && !visited[ny][nx]) {
                            int nAlpha = (src.getRGB(nx, ny) >>> 24) & 0xFF;
                            if (nAlpha > 15) {
                                visited[ny][nx] = true;
                                queue.add(new int[] { nx, ny });
                            }
                        }
                    }
                }

                if (comp.size() > bestComponent.size()) {
                    bestComponent = comp;
                }
            }
        }

        if (bestComponent.isEmpty())
            return src;

        BufferedImage clean = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int[] px : bestComponent) {
            clean.setRGB(px[0], px[1], src.getRGB(px[0], px[1]));
        }
        return clean;
    }

    public double getPickupRadius() {
        return (kind == Kind.COIN) ? 11.0 : 12.5;
    }

    public boolean canBeCollected(Knight knight) {
        if (!active || knight == null || knight.isDead() || pickupGraceTimer > 0.0) {
            return false;
        }
        double itemCenterX = x + width * 0.5;
        double itemCenterY = y + height * 0.5;
        double knightCenterX = knight.x + knight.width * 0.5;
        double knightCenterY = knight.y + knight.height * 0.55;

        double dx = knightCenterX - itemCenterX;
        double dy = knightCenterY - itemCenterY;
        double r = getPickupRadius();
        return (dx * dx + dy * dy) <= (r * r);
    }

    @Override
    public void update(double dt) {
        if (pickupGraceTimer > 0.0) {
            pickupGraceTimer = Math.max(0.0, pickupGraceTimer - dt);
        }
        if (poppingToSpot) {
            vy += 280.0 * dt;
            y += vy * dt;
            if (vy > 0 && y >= targetY) {
                y = targetY;
                vy = 0;
                poppingToSpot = false;
            }
        }
        bobTimer += dt * 4.0;
        if (coinAnim != null)
            coinAnim.update(dt);
    }

    @Override
    public void render(Graphics2D g, double camX, double camY) {
        if (!active)
            return;
        int bobOffset = poppingToSpot ? 0 : (int) Math.round(Math.sin(bobTimer) * 1.5);
        BufferedImage img = (coinAnim != null) ? coinAnim.getFrame(true) : staticSprite;
        if (img == null)
            return;

        Object prevInterp = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        int srcW = Math.max(1, img.getWidth());
        int srcH = Math.max(1, img.getHeight());
        double maxDim = (kind == Kind.COIN) ? 14.0 : 18.0;
        double scale = Math.min(maxDim / srcW, maxDim / srcH);
        int drawW = Math.max(1, (int) Math.round(srcW * scale));
        int drawH = Math.max(1, (int) Math.round(srcH * scale));

        int drawX = (int) Math.round(x - camX + (width - drawW) / 2.0);
        int drawY = (int) Math.round(y - camY + (height - drawH) / 2.0 + bobOffset);
        g.drawImage(img, drawX, drawY, drawW, drawH, null);

        if (prevInterp != null) {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, prevInterp);
        }
    }
}