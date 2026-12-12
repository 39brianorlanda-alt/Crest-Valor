package com.knightgame.graphics;

import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Safe sprite-sheet reader and slicer with bounds clamping, optional
 * transparent-margin
 * trimming (without dropping valid sprite parts), and horizontal flip support.
 */
public class SpriteSheet {
    private final BufferedImage sheet;

    public SpriteSheet(String path, int fallbackW, int fallbackH) {
        BufferedImage loaded = null;
        try {
            File f = new File(path);
            if (f.exists()) {
                loaded = ImageIO.read(f);
            } else {
                System.err.println("[SpriteSheet] Missing file: " + path);
            }
        } catch (Exception e) {
            System.err.println("[SpriteSheet] Failed to load " + path + ": " + e.getMessage());
        }
        if (loaded == null) {
            loaded = new BufferedImage(Math.max(16, fallbackW), Math.max(16, fallbackH), BufferedImage.TYPE_INT_ARGB);
        }
        this.sheet = loaded;
    }

    public int getWidth() {
        return sheet.getWidth();
    }

    public int getHeight() {
        return sheet.getHeight();
    }

    public BufferedImage getSubImage(int x, int y, int w, int h) {
        return getSubImage(x, y, w, h, false);
    }

    /**
     * Extracts a sub-image clamped to sheet bounds. When trimTransparentMargins is
     * true,
     * crops tightly to the bounding box of all non-transparent pixels in the cell
     * so outer
     * cell padding is removed while preserving every intact frond, leaf, or stem.
     */
    public BufferedImage getSubImage(int x, int y, int w, int h, boolean trimTransparentMargins) {
        int safeX = Math.max(0, Math.min(x, sheet.getWidth() - 1));
        int safeY = Math.max(0, Math.min(y, sheet.getHeight() - 1));
        int safeW = Math.max(1, Math.min(w, sheet.getWidth() - safeX));
        int safeH = Math.max(1, Math.min(h, sheet.getHeight() - safeY));

        BufferedImage raw = sheet.getSubimage(safeX, safeY, safeW, safeH);
        BufferedImage copy = new BufferedImage(safeW, safeH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = copy.createGraphics();
        g.drawImage(raw, 0, 0, null);
        g.dispose();

        if (!trimTransparentMargins) {
            return copy;
        }
        return cropOpaqueBounds(copy);
    }

    private BufferedImage cropOpaqueBounds(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        int minX = w, minY = h, maxX = -1, maxY = -1;

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int alpha = (img.getRGB(x, y) >>> 24) & 0xFF;
                if (alpha > 15) {
                    if (x < minX)
                        minX = x;
                    if (y < minY)
                        minY = y;
                    if (x > maxX)
                        maxX = x;
                    if (y > maxY)
                        maxY = y;
                }
            }
        }

        if (maxX < minX || maxY < minY) {
            return img;
        }

        int cw = maxX - minX + 1;
        int ch = maxY - minY + 1;
        BufferedImage trimmed = new BufferedImage(cw, ch, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = trimmed.createGraphics();
        g.drawImage(img.getSubimage(minX, minY, cw, ch), 0, 0, null);
        g.dispose();
        return trimmed;
    }

    public BufferedImage[] sliceRow(int startCol, int row, int count, int cellW, int cellH) {
        BufferedImage[] frames = new BufferedImage[Math.max(1, count)];
        for (int i = 0; i < frames.length; i++) {
            int px = (startCol + i) * cellW;
            int py = row * cellH;
            frames[i] = getSubImage(px, py, cellW, cellH, false);
        }
        return frames;
    }

    public static BufferedImage flipHorizontal(BufferedImage src) {
        BufferedImage dst = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = dst.createGraphics();
        AffineTransform tx = AffineTransform.getScaleInstance(-1, 1);
        tx.translate(-src.getWidth(), 0);
        g.drawImage(src, tx, null);
        g.dispose();
        return dst;
    }
}