package com.knightgame.graphics;

import com.knightgame.core.GameConfig;
import java.awt.image.BufferedImage;

/**
 * Loads and slices sprite sheets cleanly for KnightMasteryPlatformer.
 */
public class AssetManager {
    public final BufferedImage[] knightIdle;
    public final BufferedImage[] knightRun;
    public final BufferedImage[] knightRoll;
    public final BufferedImage[] knightHit;
    public final BufferedImage[] knightDeath;

    public final BufferedImage[] greenSlimeFrames;
    public final BufferedImage[] purpleSlimeFrames;

    public final BufferedImage[] coinFrames;
    public final BufferedImage[][] fruitGrid; // [row 0..3][col 0..2]

    public final BufferedImage[][] platforms;

    public final BufferedImage[] terrainTop;
    public final BufferedImage[] terrainDirt;
    public final BufferedImage blockQuestion;
    public final BufferedImage blockExclamation;
    public final BufferedImage blockUsed;
    public final BufferedImage crateTile;
    public final BufferedImage signTile;
    public final BufferedImage fenceTile;
    public final BufferedImage treeGreen;
    public final BufferedImage palmTree;
    public final BufferedImage mushroomRed;
    public final BufferedImage pumpkinProp;
    public final BufferedImage potionBlue;
    public final BufferedImage potionRed;
    public final BufferedImage waterTop;
    public final BufferedImage waterDeep;

    public AssetManager() {
        String dir = GameConfig.ASSETS_DIR;

        // 1. KNIGHT.PNG
        SpriteSheet knightSheet = new SpriteSheet(dir + "knight.png", 256, 256);
        int kCell = Math.max(16, knightSheet.getWidth() / 8);
        knightIdle = knightSheet.sliceRow(0, 0, 4, kCell, kCell);
        knightRun = sliceKnightRun(knightSheet, kCell);
        knightRoll = sliceKnightRoll(knightSheet, kCell);
        knightHit = sliceKnightRowByLabelOrIndex(knightSheet, kCell, 3, 4);
        knightDeath = sliceKnightRowByLabelOrIndex(knightSheet, kCell, 4, 4);

        // 2. SLIMES
        SpriteSheet greenSheet = new SpriteSheet(dir + "slime_green.png", 96, 72);
        int sW = Math.max(16, greenSheet.getWidth() / 4);
        int sH = Math.max(16, greenSheet.getHeight() / 3);
        greenSlimeFrames = new BufferedImage[] {
                greenSheet.getSubImage(0, 0, sW, sH),
                greenSheet.getSubImage(sW, 0, sW, sH),
                greenSheet.getSubImage(sW * 2, 0, sW, sH),
                greenSheet.getSubImage(sW * 3, 0, sW, sH),
                greenSheet.getSubImage(0, sH, sW, sH),
                greenSheet.getSubImage(sW, sH, sW, sH),
                greenSheet.getSubImage(sW * 2, sH, sW, sH),
                greenSheet.getSubImage(sW * 3, sH, sW, sH)
        };

        SpriteSheet purpleSheet = new SpriteSheet(dir + "slime_purple.png", 96, 72);
        purpleSlimeFrames = new BufferedImage[] {
                purpleSheet.getSubImage(0, 0, sW, sH),
                purpleSheet.getSubImage(sW, 0, sW, sH),
                purpleSheet.getSubImage(sW * 2, 0, sW, sH),
                purpleSheet.getSubImage(sW * 3, 0, sW, sH),
                purpleSheet.getSubImage(0, sH, sW, sH),
                purpleSheet.getSubImage(sW, sH, sW, sH),
                purpleSheet.getSubImage(sW * 2, sH, sW, sH),
                purpleSheet.getSubImage(sW * 3, sH, sW, sH)
        };

        // 3. COIN.PNG
        SpriteSheet coinSheet = new SpriteSheet(dir + "coin.png", 192, 16);
        int coinH = Math.max(1, coinSheet.getHeight());
        int coinW = coinSheet.getWidth();
        int coinCount = Math.max(1, Math.round((float) coinW / coinH));
        coinFrames = new BufferedImage[coinCount];
        for (int i = 0; i < coinCount; i++) {
            int x0 = (i * coinW) / coinCount;
            int x1 = ((i + 1) * coinW) / coinCount;
            coinFrames[i] = coinSheet.getSubImage(x0, 0, Math.max(1, x1 - x0), coinH, false);
        }

        // 4. FRUIT.PNG (4 rows x 3 cols — exact grid cells without slicing off leaves)
        SpriteSheet fruitSheet = new SpriteSheet(dir + "fruit.png", 48, 64);
        int fW = fruitSheet.getWidth();
        int fH = fruitSheet.getHeight();
        fruitGrid = new BufferedImage[4][3];
        for (int r = 0; r < 4; r++) {
            int y0 = (r * fH) / 4;
            int y1 = ((r + 1) * fH) / 4;
            for (int c = 0; c < 3; c++) {
                int x0 = (c * fW) / 3;
                int x1 = ((c + 1) * fW) / 3;
                fruitGrid[r][c] = fruitSheet.getSubImage(x0, y0, Math.max(1, x1 - x0), Math.max(1, y1 - y0), false);
            }
        }

        // 5. PLATFORMS.PNG
        SpriteSheet platSheet = new SpriteSheet(dir + "platforms.png", 64, 64);
        int pRowH = Math.max(12, platSheet.getHeight() / 4);
        int pCapW = Math.max(12, platSheet.getWidth() / 4);
        platforms = new BufferedImage[4][2];
        for (int r = 0; r < 4; r++) {
            platforms[r][0] = platSheet.getSubImage(0, r * pRowH, pCapW, pRowH);
            platforms[r][1] = platSheet.getSubImage(pCapW, r * pRowH, platSheet.getWidth() - pCapW, pRowH);
        }

        // 6. WORLD_TILESET.PNG
        SpriteSheet worldSheet = new SpriteSheet(dir + "world_tileset.png", 256, 256);
        terrainTop = new BufferedImage[] {
                worldSheet.getSubImage(0 * 16, 0 * 16, 16, 16),
                worldSheet.getSubImage(2 * 16, 0 * 16, 16, 16),
                worldSheet.getSubImage(4 * 16, 0 * 16, 16, 16),
                worldSheet.getSubImage(6 * 16, 0 * 16, 16, 16),
                worldSheet.getSubImage(8 * 16, 0 * 16, 16, 16)
        };
        terrainDirt = new BufferedImage[] {
                worldSheet.getSubImage(0 * 16, 1 * 16, 16, 16),
                worldSheet.getSubImage(2 * 16, 1 * 16, 16, 16),
                worldSheet.getSubImage(4 * 16, 1 * 16, 16, 16),
                worldSheet.getSubImage(6 * 16, 1 * 16, 16, 16),
                worldSheet.getSubImage(8 * 16, 1 * 16, 16, 16)
        };
        blockQuestion = worldSheet.getSubImage(0 * 16, 2 * 16, 16, 16);
        blockExclamation = worldSheet.getSubImage(1 * 16, 2 * 16, 16, 16);
        blockUsed = worldSheet.getSubImage(2 * 16, 2 * 16, 16, 16);
        crateTile = worldSheet.getSubImage(7 * 16, 3 * 16, 16, 16);
        signTile = worldSheet.getSubImage(8 * 16, 3 * 16, 16, 16);
        fenceTile = worldSheet.getSubImage(9 * 16, 3 * 16, 16, 16);

        treeGreen = worldSheet.getSubImage(0 * 16, 3 * 16, 16, 48, true);
        palmTree = worldSheet.getSubImage(2 * 16, 4 * 16, 48, 48, true);

        mushroomRed = worldSheet.getSubImage(7 * 16, 5 * 16, 16, 16, true);
        pumpkinProp = worldSheet.getSubImage(4 * 16, 8 * 16, 16, 16, true);
        potionBlue = worldSheet.getSubImage(0 * 16, 8 * 16, 16, 16, true);
        potionRed = worldSheet.getSubImage(1 * 16, 8 * 16, 16, 16, true);
        waterTop = worldSheet.getSubImage(0 * 16, 10 * 16, 16, 16);
        waterDeep = worldSheet.getSubImage(0 * 16, 11 * 16, 16, 16);
    }

    private BufferedImage[] sliceKnightRun(SpriteSheet sheet, int cell) {
        int rows = Math.max(1, sheet.getHeight() / cell);
        int runRow = (rows >= 7) ? 2 : 1;
        return sheet.sliceRow(0, runRow, 8, cell, cell);
    }

    private BufferedImage[] sliceKnightRoll(SpriteSheet sheet, int cell) {
        int rows = Math.max(1, sheet.getHeight() / cell);
        int rollRow = (rows >= 7) ? 5 : 2;
        return sheet.sliceRow(0, rollRow, 8, cell, cell);
    }

    private BufferedImage[] sliceKnightRowByLabelOrIndex(SpriteSheet sheet, int cell, int compactRow, int count) {
        int rows = Math.max(1, sheet.getHeight() / cell);
        int targetRow = (rows >= 7) ? (compactRow + 3) : compactRow;
        return sheet.sliceRow(0, targetRow, count, cell, cell);
    }
}