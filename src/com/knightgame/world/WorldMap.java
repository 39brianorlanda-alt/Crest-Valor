package com.knightgame.world;

import com.knightgame.entities.Collectible;
import com.knightgame.entities.Entity;
import com.knightgame.entities.Slime;
import com.knightgame.graphics.AssetManager;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class WorldMap {
    public static final class Prop {
        public final int x, y, w, h, kind;

        public Prop(int x, int y, int w, int h, int kind) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.kind = kind;
        }
    }

    public final int cols;
    public final int rows;
    public final int biomeIndex;
    public final TileType[][] tiles;
    public final List<Platform> platforms = new ArrayList<>();
    public final List<InteractiveBlock> blocks = new ArrayList<>();
    public final List<Collectible> collectibles = new ArrayList<>();
    public final List<Slime> slimes = new ArrayList<>();
    public final List<Prop> props = new ArrayList<>();

    public double spawnX = 32;
    public double spawnY = 256;
    public final Rectangle goalBanner = new Rectangle(1500, 240, 22, 48);
    private double flagAnimTime = 0.0;

    public WorldMap(int cols, int rows, int biomeIndex) {
        this.cols = cols;
        this.rows = rows;
        this.biomeIndex = biomeIndex;
        this.tiles = new TileType[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                tiles[r][c] = TileType.EMPTY;
            }
        }
    }

    public int getPixelWidth() {
        return cols * 16;
    }

    public int getPixelHeight() {
        return rows * 16;
    }

    public int getRemainingSlimeCount() {
        int count = 0;
        for (Slime s : slimes) {
            if (s != null && s.active) {
                count++;
            }
        }
        return count;
    }

    public boolean isSolidAtPixel(int px, int py) {
        int col = px / 16;
        int row = py / 16;
        if (col < 0 || col >= cols || row < 0)
            return false;
        if (row >= rows)
            return false;
        TileType t = tiles[row][col];
        if (t == TileType.SOLID_TOP || t == TileType.SOLID_FILL)
            return true;

        for (InteractiveBlock b : blocks) {
            if (b.active && b.col == col && b.row == row) {
                return true;
            }
        }
        return false;
    }

    public boolean collidesVertical(double x, double nextY, int w, int h, boolean movingDown) {
        int left = (int) Math.floor(x + 2);
        int right = (int) Math.floor(x + w - 3);
        int probeY = movingDown ? (int) Math.floor(nextY + h) : (int) Math.floor(nextY);

        for (int checkX = left; checkX <= right; checkX += 6) {
            if (isSolidAtPixel(checkX, probeY))
                return true;
        }
        if (isSolidAtPixel(right, probeY))
            return true;

        if (movingDown) {
            int prevBottom = (int) Math.floor(nextY + h - 8);
            for (Platform p : platforms) {
                if (right >= p.x + 2 && left <= p.x + p.width - 2) {
                    if (prevBottom <= p.y + 4 && probeY >= p.y) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean isOnSolidGround(Entity entity) {
        if (entity == null)
            return false;
        int left = (int) Math.floor(entity.x + 2);
        int right = (int) Math.floor(entity.x + entity.width - 2);
        int footY = (int) Math.floor(entity.y + entity.height + 2);

        for (int checkX = left; checkX <= right; checkX += 4) {
            if (isSolidAtPixel(checkX, footY))
                return true;
        }
        if (isSolidAtPixel(right, footY))
            return true;

        for (Platform p : platforms) {
            if (right >= p.x + 2 && left <= p.x + p.width - 2) {
                if (Math.abs(footY - p.y) <= 4) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isHazardAt(Rectangle r) {
        int c0 = Math.max(0, r.x / 16);
        int c1 = Math.min(cols - 1, (r.x + r.width) / 16);
        int r0 = Math.max(0, r.y / 16);
        int r1 = Math.min(rows - 1, (r.y + r.height) / 16);

        for (int row = r0; row <= r1; row++) {
            for (int col = c0; col <= c1; col++) {
                if (tiles[row][col] == TileType.HAZARD_WATER) {
                    return true;
                }
            }
        }
        return false;
    }

    public void render(Graphics2D g, AssetManager assets, int camX, int camY, int viewW, int viewH,
            boolean goalLocked) {
        flagAnimTime += 0.08;

        int cStart = Math.max(0, camX / 16 - 1);
        int cEnd = Math.min(cols - 1, (camX + viewW) / 16 + 2);
        int rStart = Math.max(0, camY / 16 - 1);
        int rEnd = Math.min(rows - 1, (camY + viewH) / 16 + 2);

        int topIdx = switch (biomeIndex) {
            case 1 -> 2;
            case 3 -> 4;
            default -> 0;
        };
        int dirtIdx = switch (biomeIndex) {
            case 1 -> 2;
            case 3 -> 4;
            default -> 0;
        };

        for (int r = rStart; r <= rEnd; r++) {
            for (int c = cStart; c <= cEnd; c++) {
                int sx = c * 16 - camX;
                int sy = r * 16 - camY;
                TileType t = tiles[r][c];
                if (t == TileType.SOLID_TOP) {
                    g.drawImage(assets.terrainTop[topIdx], sx, sy, 16, 16, null);
                } else if (t == TileType.SOLID_FILL) {
                    g.drawImage(assets.terrainDirt[dirtIdx], sx, sy, 16, 16, null);
                } else if (t == TileType.HAZARD_WATER) {
                    boolean topWater = (r == 0) || (tiles[r - 1][c] != TileType.HAZARD_WATER);
                    g.drawImage(topWater ? assets.waterTop : assets.waterDeep, sx, sy, 16, 16, null);
                }
            }
        }

        // Ground-aligned props: p.y represents the supporting ground/surface Y
        for (Prop p : props) {
            int sx = p.x - camX;
            if (sx + p.w < -32 || sx > viewW + 32)
                continue;
            switch (p.kind) {
                case 0 -> {
                    BufferedImage tree = assets.treeGreen;
                    int sy = p.y - tree.getHeight() - camY;
                    g.drawImage(tree, sx, sy, tree.getWidth(), tree.getHeight(), null);
                }
                case 1 -> {
                    BufferedImage palm = assets.palmTree;
                    int sy = p.y - palm.getHeight() - camY;
                    g.drawImage(palm, sx, sy, palm.getWidth(), palm.getHeight(), null);
                }
                case 2 -> g.drawImage(assets.signTile, sx, p.y - 16 - camY, 16, 16, null);
                case 3 -> g.drawImage(assets.fenceTile, sx, p.y - 16 - camY, 16, 16, null);
                case 4 -> g.drawImage(assets.mushroomRed, sx, p.y - 16 - camY, 16, 16, null);
                case 5 -> g.drawImage(assets.pumpkinProp, sx, p.y - 16 - camY, 16, 16, null);
                default -> {
                }
            }
        }

        for (Platform plat : platforms) {
            plat.render(g, assets, camX, camY);
        }

        for (InteractiveBlock b : blocks) {
            if (!b.active)
                continue;
            int sx = b.col * 16 - camX;
            int sy = (int) Math.round(b.row * 16 + b.bumpOffset) - camY;
            BufferedImage sprite = switch (b.kind) {
                case QUESTION -> b.used ? assets.blockUsed : assets.blockQuestion;
                case EXCLAMATION -> b.used ? assets.blockUsed : assets.blockExclamation;
                case CRATE -> assets.crateTile;
            };
            g.drawImage(sprite, sx, sy, 16, 16, null);
        }

        renderGoalBanner(g, camX, camY, goalLocked);
    }

    private void renderGoalBanner(Graphics2D g, int camX, int camY, boolean locked) {
        int gx = goalBanner.x - camX;
        int gy = goalBanner.y - camY;
        int gh = goalBanner.height;

        g.setColor(new Color(22, 26, 36));
        g.fillRect(gx - 3, gy + gh - 6, 12, 6);
        g.setColor(new Color(98, 108, 124));
        g.fillRect(gx - 2, gy + gh - 5, 10, 4);

        int poleX = gx + 1;
        g.setColor(new Color(18, 22, 30));
        g.fillRect(poleX - 1, gy, 5, gh - 5);
        g.setColor(new Color(215, 222, 232));
        g.fillRect(poleX, gy + 1, 3, gh - 7);

        g.setColor(locked ? new Color(165, 175, 190) : new Color(250, 200, 55));
        g.fillRect(poleX - 1, gy - 3, 5, 4);

        int wave = locked ? 0 : (int) Math.round(Math.sin(flagAnimTime) * 2.0);
        int waveMid = locked ? 0 : (int) Math.round(Math.cos(flagAnimTime) * 1.5);
        int fx = poleX + 3;
        int fy = gy + 3;

        Polygon bannerOutline = new Polygon(
                new int[] { fx - 1, fx + 19, fx + 15, fx + 19, fx - 1 },
                new int[] { fy - 1, fy + 1 + wave, fy + 8 + waveMid, fy + 15 + wave, fy + 16 },
                5);
        g.setColor(new Color(18, 20, 28));
        g.fillPolygon(bannerOutline);

        Polygon crimsonCloth = new Polygon(
                new int[] { fx, fx + 17, fx + 13, fx + 17, fx },
                new int[] { fy, fy + 2 + wave, fy + 8 + waveMid, fy + 14 + wave, fy + 15 },
                5);
        g.setColor(locked ? new Color(110, 120, 138) : new Color(196, 38, 52));
        g.fillPolygon(crimsonCloth);

        g.setColor(locked ? new Color(195, 205, 220) : new Color(248, 198, 58));
        g.setStroke(new BasicStroke(1.2f));
        g.drawLine(fx + 1, fy + 1, fx + 15, fy + 2 + wave);
        g.drawLine(fx + 1, fy + 14, fx + 15, fy + 13 + wave);
        g.fillRect(fx + 5, fy + 6 + (wave / 2), 4, 4);
    }
}