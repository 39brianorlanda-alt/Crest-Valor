package com.knightgame.ui;

import com.knightgame.core.GameConfig;
import com.knightgame.core.SaveManager;
import com.knightgame.entities.Knight;
import com.knightgame.levels.CampaignLevels;
import com.knightgame.levels.LevelData;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class UIRenderer {
    public static class UIButton {
        public final String id;
        public final String label;
        public final Rectangle rect;
        public boolean hovered = false;

        public UIButton(String id, String label, int x, int y, int w, int h) {
            this.id = id;
            this.label = label;
            this.rect = new Rectangle(x, y, w, h);
        }
    }

    private final List<UIButton> activeButtons = new ArrayList<>();

    private final Font titleFont = new Font("Monospaced", Font.BOLD, 24);
    private final Font subTitleFont = new Font("Monospaced", Font.BOLD, 13);
    private final Font hudFont = new Font("Monospaced", Font.BOLD, 11);
    private final Font smallFont = new Font("Monospaced", Font.PLAIN, 10);

    public List<UIButton> getActiveButtons() {
        return activeButtons;
    }

    public void renderHUD(Graphics2D g, Knight knight, LevelData level, int score, int coins, int fruits,
            int chainCount, double chainTimer, double elapsedTime, boolean isRemix, int remixWave,
            int remainingMobs, String goalNoticeText) {
        // Top translucent bar
        g.setColor(new Color(14, 18, 28, 195));
        g.fillRect(0, 0, GameConfig.INTERNAL_WIDTH, 28);
        g.setColor(new Color(70, 88, 120));
        g.drawLine(0, 28, GameConfig.INTERNAL_WIDTH, 28);

        // Hearts
        for (int i = 0; i < GameConfig.MAX_HEARTS; i++) {
            int hx = 10 + i * 14;
            int hy = 8;
            g.setColor(i < knight.hearts ? new Color(230, 58, 72) : new Color(55, 60, 75));
            g.fillRect(hx, hy + 2, 10, 7);
            g.fillRect(hx + 1, hy, 3, 2);
            g.fillRect(hx + 6, hy, 3, 2);
            g.fillRect(hx + 2, hy + 9, 6, 2);
            g.fillRect(hx + 4, hy + 11, 2, 1);
        }

        // Shield / Speed indicators
        int statusX = 88;
        if (knight.hasShield) {
            g.setColor(new Color(95, 200, 255));
            g.fillRoundRect(statusX, 7, 44, 14, 4, 4);
            g.setColor(Color.BLACK);
            g.setFont(smallFont);
            g.drawString("SHIELD", statusX + 4, 17);
            statusX += 48;
        }
        if (knight.speedBoostTimer > 0) {
            g.setColor(new Color(110, 235, 120));
            g.fillRoundRect(statusX, 7, 42, 14, 4, 4);
            g.setColor(Color.BLACK);
            g.setFont(smallFont);
            g.drawString("HASTE", statusX + 5, 17);
        }

        // Center: Stage / Wave & Speedrun Timer
        g.setFont(hudFont);
        g.setColor(new Color(235, 240, 250));
        String stageLabel = isRemix ? ("REMIX WAVE " + remixWave) : level.name;
        drawCenteredText(g, stageLabel, GameConfig.INTERNAL_WIDTH / 2, 12);

        String timerStr = String.format("TIME %05.2fs  (PAR %.0fs)", elapsedTime, level.parTimeSeconds);
        g.setFont(smallFont);
        g.setColor(elapsedTime <= level.parTimeSeconds ? new Color(120, 245, 155) : new Color(255, 185, 95));
        drawCenteredText(g, timerStr, GameConfig.INTERNAL_WIDTH / 2, 24);

        // Right: Score, Chain Multiplier & Coins/Fruits
        g.setFont(hudFont);
        g.setColor(new Color(255, 215, 75));
        String scoreText = String.format("SCORE %06d", score);
        g.drawString(scoreText, GameConfig.INTERNAL_WIDTH - 115, 12);

        g.setFont(smallFont);
        g.setColor(new Color(200, 215, 235));
        g.drawString("C:" + coins + "  F:" + fruits, GameConfig.INTERNAL_WIDTH - 115, 24);

        // Remaining mobs badge (required in Campaign, optional in Remix)
        g.setFont(smallFont);
        String mobBadge = isRemix
                ? ("MOBS: " + remainingMobs + " (OPTIONAL)")
                : ("MOBS LEFT: " + remainingMobs + (remainingMobs == 0 ? " [OPEN]" : ""));
        int badgeW = g.getFontMetrics().stringWidth(mobBadge) + 12;
        g.setColor(new Color(14, 18, 28, 200));
        g.fillRoundRect(10, 34, badgeW, 16, 4, 4);
        g.setColor(isRemix
                ? new Color(175, 195, 225)
                : (remainingMobs == 0 ? new Color(120, 245, 155) : new Color(255, 195, 65)));
        g.drawRoundRect(10, 34, badgeW, 16, 4, 4);
        g.drawString(mobBadge, 16, 45);

        // Campaign warning banner if touching goal while mobs remain
        if (!isRemix && goalNoticeText != null && !goalNoticeText.isEmpty()) {
            g.setFont(hudFont);
            FontMetrics fm = g.getFontMetrics();
            int boxW = fm.stringWidth(goalNoticeText) + 22;
            int boxX = (GameConfig.INTERNAL_WIDTH - boxW) / 2;
            int boxY = 56;

            g.setColor(new Color(22, 16, 20, 225));
            g.fillRoundRect(boxX, boxY, boxW, 22, 6, 6);
            g.setColor(new Color(245, 95, 95));
            g.drawRoundRect(boxX, boxY, boxW, 22, 6, 6);

            g.setColor(new Color(255, 210, 210));
            drawCenteredText(g, goalNoticeText, GameConfig.INTERNAL_WIDTH / 2, boxY + 15);
        }

        // Active Combo Chain Pill
        if (chainCount > 1 && chainTimer > 0) {
            int barW = 94;
            int bx = GameConfig.INTERNAL_WIDTH - barW - 10;
            int by = 34;
            g.setColor(new Color(20, 26, 40, 210));
            g.fillRoundRect(bx, by, barW, 20, 6, 6);
            g.setColor(new Color(255, 195, 50));
            g.drawRoundRect(bx, by, barW, 20, 6, 6);

            g.setFont(hudFont);
            g.drawString("CHAIN x" + chainCount, bx + 8, by + 13);

            int fillW = (int) ((barW - 8) * Math.max(0, Math.min(1.0, chainTimer / GameConfig.CHAIN_WINDOW)));
            g.setColor(new Color(255, 120, 50));
            g.fillRect(bx + 4, by + 16, fillW, 2);
        }
    }

    public void renderMainMenu(Graphics2D g, SaveManager save, boolean muted) {
        activeButtons.clear();
        drawBackdrop(g, 230);

        g.setFont(titleFont);
        g.setColor(new Color(255, 215, 80));
        drawCenteredText(g, "CREST & VALOR", GameConfig.INTERNAL_WIDTH / 2, 62);

        g.setFont(smallFont);
        g.setColor(new Color(175, 195, 225));
        drawCenteredText(g, "CHAIN PICKUPS • DODGE SLIMES • CHASE S-RANKS", GameConfig.INTERNAL_WIDTH / 2, 80);

        int bw = 190;
        int bh = 26;
        int bx = (GameConfig.INTERNAL_WIDTH - bw) / 2;

        activeButtons.add(new UIButton("PLAY_CAMPAIGN", "PLAY CAMPAIGN", bx, 108, bw, bh));
        activeButtons.add(new UIButton("STAGE_SELECT", "STAGE SELECT & RANKS", bx, 140, bw, bh));
        activeButtons.add(new UIButton("PLAY_REMIX", "REMIX / ENDLESS MODE", bx, 172, bw, bh));
        activeButtons.add(new UIButton("CONTROLS", "CONTROLS & MASTERY", bx, 204, bw, bh));
        activeButtons.add(new UIButton("TOGGLE_AUDIO", "AUDIO: " + (muted ? "MUTED" : "ON"), bx, 236, bw, bh));

        drawButtons(g);

        g.setFont(smallFont);
        g.setColor(new Color(145, 165, 195));
        String bestRemix = "REMIX RECORD: " + save.getBestRemixScore() + " PTS (WAVE " + save.getBestRemixWave() + ")";
        drawCenteredText(g, bestRemix, GameConfig.INTERNAL_WIDTH / 2, 290);
    }

    public void renderStageSelect(Graphics2D g, SaveManager save) {
        activeButtons.clear();
        drawBackdrop(g, 235);

        g.setFont(subTitleFont);
        g.setColor(new Color(255, 215, 80));
        drawCenteredText(g, "SELECT STAGE — PERSONAL RECORDS", GameConfig.INTERNAL_WIDTH / 2, 48);

        int cardW = 176;
        int cardH = 148;
        int gap = 16;
        int startX = (GameConfig.INTERNAL_WIDTH - (cardW * 3 + gap * 2)) / 2;

        String[] names = { "1. EMERALD GATE", "2. AMBER CANYON", "3. FROST CITADEL" };
        for (int i = 0; i < CampaignLevels.TOTAL_STAGES; i++) {
            int cx = startX + i * (cardW + gap);
            int cy = 74;
            g.setColor(new Color(24, 32, 48));
            g.fillRoundRect(cx, cy, cardW, cardH, 8, 8);
            g.setColor(new Color(90, 115, 155));
            g.drawRoundRect(cx, cy, cardW, cardH, 8, 8);

            g.setFont(hudFont);
            g.setColor(Color.WHITE);
            drawCenteredText(g, names[i], cx + cardW / 2, cy + 20);

            String rank = save.getBestRank(i);
            g.setFont(titleFont);
            g.setColor(getRankColor(rank));
            drawCenteredText(g, "RANK " + rank, cx + cardW / 2, cy + 56);

            g.setFont(smallFont);
            g.setColor(new Color(190, 205, 230));
            drawCenteredText(g, "BEST SCORE: " + save.getBestScore(i), cx + cardW / 2, cy + 82);
            double t = save.getBestTime(i);
            String timeStr = (t >= 9000) ? "--.--s" : String.format("%.2fs", t);
            drawCenteredText(g, "BEST TIME: " + timeStr, cx + cardW / 2, cy + 98);

            activeButtons
                    .add(new UIButton("START_STAGE_" + i, "PLAY STAGE " + (i + 1), cx + 18, cy + 114, cardW - 36, 24));
        }

        activeButtons
                .add(new UIButton("BACK_MENU", "BACK TO MENU", (GameConfig.INTERNAL_WIDTH - 150) / 2, 246, 150, 26));
        drawButtons(g);
    }

    public void renderControlsScreen(Graphics2D g) {
        activeButtons.clear();
        drawBackdrop(g, 235);

        g.setFont(subTitleFont);
        g.setColor(new Color(255, 215, 80));
        drawCenteredText(g, "CONTROLS & MASTERY RULES", GameConfig.INTERNAL_WIDTH / 2, 42);

        g.setFont(smallFont);
        g.setColor(new Color(220, 230, 245));
        String[] lines = {
                "MOVE: A / D or LEFT / RIGHT ARROWS",
                "JUMP: SPACE / W / UP (Hold for higher jump; Coyote Time enabled)",
                "DODGE ROLL: SHIFT / K / X (Grants invulnerability & smashes crates)",
                "COMBAT: Stomp slimes from above or roll safely past attacks",
                "CAMPAIGN GOAL: Defeat all slimes before entering the goal banner",
                "REMIX MODE: Speedrun & collect coins—reach goal anytime (slimes optional)",
                "FRUITS: Red = +1 Heart | Green = Haste | Purple = Shield | Gold = +2 Chain",
                "S-RANK: Chain pickups, take zero damage, and beat the Par Time!"
        };
        for (int i = 0; i < lines.length; i++) {
            drawCenteredText(g, lines[i], GameConfig.INTERNAL_WIDTH / 2, 70 + i * 20);
        }

        activeButtons
                .add(new UIButton("BACK_MENU", "BACK TO MENU", (GameConfig.INTERNAL_WIDTH - 150) / 2, 252, 150, 26));
        drawButtons(g);
    }

    public void renderPauseOverlay(Graphics2D g, boolean muted) {
        activeButtons.clear();
        drawBackdrop(g, 185);

        g.setFont(titleFont);
        g.setColor(new Color(255, 215, 80));
        drawCenteredText(g, "PAUSED", GameConfig.INTERNAL_WIDTH / 2, 86);

        int bw = 180;
        int bx = (GameConfig.INTERNAL_WIDTH - bw) / 2;
        activeButtons.add(new UIButton("RESUME", "RESUME (ESC)", bx, 116, bw, 26));
        activeButtons.add(new UIButton("RESTART", "RESTART RUN (R)", bx, 148, bw, 26));
        activeButtons.add(new UIButton("TOGGLE_AUDIO", "AUDIO: " + (muted ? "MUTED" : "ON"), bx, 180, bw, 26));
        activeButtons.add(new UIButton("BACK_MENU", "MAIN MENU", bx, 212, bw, 26));
        drawButtons(g);
    }

    public void renderStageClearOverlay(Graphics2D g, LevelData level, int baseScore, int speedBonus, int noHitBonus,
            int finalScore, double clearTime, String rank, boolean newRecord,
            boolean isRemix, boolean hasNextStage) {
        activeButtons.clear();
        drawBackdrop(g, 210);

        int cardW = 340;
        int cardH = 228;
        int cx = (GameConfig.INTERNAL_WIDTH - cardW) / 2;
        int cy = 44;

        g.setColor(new Color(20, 26, 40));
        g.fillRoundRect(cx, cy, cardW, cardH, 10, 10);
        g.setColor(getRankColor(rank));
        g.drawRoundRect(cx, cy, cardW, cardH, 10, 10);

        g.setFont(subTitleFont);
        g.setColor(Color.WHITE);
        drawCenteredText(g, level.name + " CLEARED!", GameConfig.INTERNAL_WIDTH / 2, cy + 22);

        g.setFont(titleFont);
        g.setColor(getRankColor(rank));
        drawCenteredText(g, "RANK: " + rank + (newRecord ? "  [NEW BEST!]" : ""), GameConfig.INTERNAL_WIDTH / 2,
                cy + 52);

        g.setFont(smallFont);
        g.setColor(new Color(215, 225, 240));
        drawCenteredText(g, String.format("CLEAR TIME: %.2fs  (PAR: %.0fs)", clearTime, level.parTimeSeconds),
                GameConfig.INTERNAL_WIDTH / 2, cy + 76);
        drawCenteredText(g, "PICKUP & COMBO SCORE: +" + baseScore, GameConfig.INTERNAL_WIDTH / 2, cy + 96);
        drawCenteredText(g, "SPEEDRUN BONUS: +" + speedBonus, GameConfig.INTERNAL_WIDTH / 2, cy + 112);
        drawCenteredText(g, "DAMAGE CONTROL BONUS: +" + noHitBonus, GameConfig.INTERNAL_WIDTH / 2, cy + 128);

        g.setFont(hudFont);
        g.setColor(new Color(255, 215, 80));
        drawCenteredText(g, "FINAL SCORE: " + finalScore, GameConfig.INTERNAL_WIDTH / 2, cy + 152);

        if (isRemix) {
            activeButtons.add(new UIButton("NEXT_REMIX", "NEXT WAVE", cx + 22, cy + 174, 140, 28));
            activeButtons.add(new UIButton("BACK_MENU", "MAIN MENU", cx + 178, cy + 174, 140, 28));
        } else {
            activeButtons.add(new UIButton("RESTART", "RETRY RANK", cx + 16, cy + 174, 98, 28));
            if (hasNextStage) {
                activeButtons.add(new UIButton("NEXT_STAGE", "NEXT STAGE", cx + 121, cy + 174, 98, 28));
            }
            activeButtons.add(new UIButton("BACK_MENU", "MENU", cx + 226, cy + 174, 98, 28));
        }
        drawButtons(g);
    }

    public void renderGameOverOverlay(Graphics2D g, int score, boolean isRemix, int remixWave) {
        activeButtons.clear();
        drawBackdrop(g, 210);

        g.setFont(titleFont);
        g.setColor(new Color(235, 70, 80));
        drawCenteredText(g, "FALLEN IN BATTLE", GameConfig.INTERNAL_WIDTH / 2, 92);

        g.setFont(hudFont);
        g.setColor(Color.WHITE);
        String msg = isRemix ? ("REACHED WAVE " + remixWave + " • SCORE: " + score) : ("RUN SCORE: " + score);
        drawCenteredText(g, msg, GameConfig.INTERNAL_WIDTH / 2, 124);

        int bw = 180;
        int bx = (GameConfig.INTERNAL_WIDTH - bw) / 2;
        activeButtons.add(new UIButton("RESTART", "TRY AGAIN (R)", bx, 152, bw, 28));
        activeButtons.add(new UIButton("BACK_MENU", "MAIN MENU", bx, 188, bw, 28));
        drawButtons(g);
    }

    private void drawBackdrop(Graphics2D g, int alpha) {
        g.setColor(new Color(10, 14, 22, alpha));
        g.fillRect(0, 0, GameConfig.INTERNAL_WIDTH, GameConfig.INTERNAL_HEIGHT);
    }

    private void drawButtons(Graphics2D g) {
        g.setFont(hudFont);
        for (UIButton b : activeButtons) {
            g.setColor(b.hovered ? new Color(56, 82, 128) : new Color(28, 38, 58));
            g.fillRoundRect(b.rect.x, b.rect.y, b.rect.width, b.rect.height, 6, 6);
            g.setColor(b.hovered ? new Color(255, 215, 80) : new Color(110, 135, 175));
            g.drawRoundRect(b.rect.x, b.rect.y, b.rect.width, b.rect.height, 6, 6);

            g.setColor(b.hovered ? new Color(255, 230, 120) : Color.WHITE);
            drawCenteredText(g, b.label, b.rect.x + b.rect.width / 2, b.rect.y + (b.rect.height / 2) + 4);
        }
    }

    private Color getRankColor(String rank) {
        return switch (rank) {
            case "S" -> new Color(255, 215, 65);
            case "A" -> new Color(95, 235, 145);
            case "B" -> new Color(95, 195, 255);
            case "C" -> new Color(215, 165, 115);
            default -> new Color(150, 160, 180);
        };
    }

    private void drawCenteredText(Graphics2D g, String text, int cx, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, cx - fm.stringWidth(text) / 2, y);
    }
}