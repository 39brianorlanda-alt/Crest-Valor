package com.knightgame.core;

import com.knightgame.audio.SoundManager;
import com.knightgame.entities.*;
import com.knightgame.graphics.AssetManager;
import com.knightgame.levels.CampaignLevels;
import com.knightgame.levels.LevelData;
import com.knightgame.levels.RemixGenerator;
import com.knightgame.ui.UIRenderer;
import com.knightgame.world.InteractiveBlock;
import com.knightgame.world.WorldMap;

import javax.swing.JPanel;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class GameEngine extends JPanel implements Runnable {
    public enum GameState {
        MENU, STAGE_SELECT, CONTROLS, PLAYING, PAUSED, STAGE_CLEAR, GAME_OVER
    }

    private GameState gameState = GameState.MENU;
    private final Object bufferLock = new Object();
    private final BufferedImage backBuffer;
    private final InputHandler input;
    private final AssetManager assets;
    private final SoundManager sound;
    private final SaveManager saveManager;
    private final UIRenderer ui;

    private Thread loopThread;
    private volatile boolean running = false;

    // Active Session State
    private boolean isRemixMode = false;
    private int currentStageIndex = 0;
    private int remixWave = 1;
    private long remixSeed = System.currentTimeMillis();
    private LevelData currentLevel;
    private Knight knight;
    private final List<Particle> particles = new ArrayList<>();

    // Camera
    private double camX = 0;
    private double camY = 0;

    // Mastery & Scoring State
    private int score = 0;
    private int coinsCollected = 0;
    private int fruitsCollected = 0;
    private int damageTakenCount = 0;
    private int chainCount = 0;
    private double chainTimer = 0;
    private double elapsedTime = 0;
    private String lastHoveredButtonId = null;

    // Campaign Goal Block Notice
    private String goalNoticeText = null;
    private double goalNoticeTimer = 0.0;
    private double goalNoticeCooldown = 0.0;

    // Stage Clear Breakdown
    private int lastSpeedBonus = 0;
    private int lastNoHitBonus = 0;
    private int lastFinalScore = 0;
    private String lastRank = "C";
    private boolean lastWasNewRecord = false;

    public GameEngine() {
        setPreferredSize(new Dimension(
                GameConfig.INTERNAL_WIDTH * GameConfig.DEFAULT_SCALE,
                GameConfig.INTERNAL_HEIGHT * GameConfig.DEFAULT_SCALE));
        setFocusable(true);
        setDoubleBuffered(true);
        setBackground(new Color(14, 18, 28));

        this.backBuffer = new BufferedImage(GameConfig.INTERNAL_WIDTH, GameConfig.INTERNAL_HEIGHT,
                BufferedImage.TYPE_INT_ARGB);
        this.input = new InputHandler();
        this.assets = new AssetManager();
        this.sound = new SoundManager();
        this.saveManager = new SaveManager();
        this.ui = new UIRenderer();

        addKeyListener(input);
        addMouseListener(input.mouseAdapter);
        addMouseMotionListener(input.mouseAdapter);

        sound.startMusic();
    }

    public void startGameLoop() {
        if (running)
            return;
        running = true;
        loopThread = new Thread(this, "KnightGameLoop");
        loopThread.start();
    }

    @Override
    public void run() {
        long lastNano = System.nanoTime();
        long lastFrameRenderNano = System.nanoTime();
        long frameIntervalNano = 1_000_000_000L / GameConfig.TARGET_FPS;
        double accumulator = 0.0;

        while (running) {
            long now = System.nanoTime();
            double frameTime = Math.min(0.05, (now - lastNano) / 1_000_000_000.0);
            lastNano = now;
            accumulator += frameTime;

            while (accumulator >= GameConfig.FIXED_DT) {
                update(GameConfig.FIXED_DT);
                input.endFrame();
                accumulator -= GameConfig.FIXED_DT;
            }

            if (now - lastFrameRenderNano >= frameIntervalNano) {
                lastFrameRenderNano = now - ((now - lastFrameRenderNano) % frameIntervalNano);
                renderToBuffer();
                paintImmediately(0, 0, getWidth(), getHeight());
                Toolkit.getDefaultToolkit().sync();
            } else {
                long sleepMillis = (frameIntervalNano - (now - lastFrameRenderNano)) / 1_000_000L;
                if (sleepMillis > 1) {
                    try {
                        Thread.sleep(Math.min(5, sleepMillis - 1));
                    } catch (InterruptedException ignored) {
                    }
                }
            }
        }
    }

    private void startCampaignStage(int stageIndex) {
        isRemixMode = false;
        currentStageIndex = stageIndex;
        currentLevel = CampaignLevels.buildStage(stageIndex, assets);
        resetRunEntities(true);
        gameState = GameState.PLAYING;
        sound.startMusic();
    }

    private void startRemixWave(int wave, boolean resetCumulativeScore) {
        isRemixMode = true;
        remixWave = wave;
        if (wave == 1)
            remixSeed = System.currentTimeMillis();
        currentLevel = RemixGenerator.generateWave(wave, remixSeed, assets);
        resetRunEntities(resetCumulativeScore);
        gameState = GameState.PLAYING;
        sound.startMusic();
    }

    private void resetRunEntities(boolean resetScore) {
        WorldMap map = currentLevel.map;
        knight = new Knight(map.spawnX, map.spawnY, assets);
        particles.clear();
        camX = Math.max(0, knight.x - GameConfig.INTERNAL_WIDTH * 0.35);
        camY = 0;

        if (resetScore) {
            score = 0;
            coinsCollected = 0;
            fruitsCollected = 0;
        }
        damageTakenCount = 0;
        chainCount = 0;
        chainTimer = 0;
        elapsedTime = 0;
        goalNoticeText = null;
        goalNoticeTimer = 0.0;
        goalNoticeCooldown = 0.0;
    }

    private void update(double dt) {
        handleUIInteraction();

        if (gameState == GameState.PLAYING) {
            if (input.isJustPressed(KeyEvent.VK_ESCAPE, KeyEvent.VK_P)) {
                gameState = GameState.PAUSED;
                sound.playSfx("tap");
                return;
            }
            if (input.isJustPressed(KeyEvent.VK_R)) {
                sound.playSfx("tap");
                if (isRemixMode)
                    startRemixWave(1, true);
                else
                    startCampaignStage(currentStageIndex);
                return;
            }
            updateGameplay(dt);
        } else if (gameState == GameState.PAUSED) {
            if (input.isJustPressed(KeyEvent.VK_ESCAPE, KeyEvent.VK_P)) {
                gameState = GameState.PLAYING;
                sound.playSfx("tap");
            }
        } else if (gameState == GameState.GAME_OVER) {
            if (input.isJustPressed(KeyEvent.VK_R)) {
                sound.playSfx("tap");
                if (isRemixMode)
                    startRemixWave(1, true);
                else
                    startCampaignStage(currentStageIndex);
            }
        }
    }

    private void handleUIInteraction() {
        if (gameState == GameState.PLAYING) {
            lastHoveredButtonId = null;
            return;
        }

        double scaleX = (double) GameConfig.INTERNAL_WIDTH / Math.max(1, getWidth());
        double scaleY = (double) GameConfig.INTERNAL_HEIGHT / Math.max(1, getHeight());
        int mx = (int) (input.mouseX * scaleX);
        int my = (int) (input.mouseY * scaleY);

        String currentlyHoveredId = null;
        for (UIRenderer.UIButton btn : ui.getActiveButtons()) {
            btn.hovered = btn.rect.contains(mx, my);
            if (btn.hovered) {
                currentlyHoveredId = btn.id;
            }
            if (btn.hovered && input.mouseClicked) {
                sound.playSfx("tap");
                triggerButtonAction(btn.id);
                lastHoveredButtonId = currentlyHoveredId;
                return;
            }
        }

        if (currentlyHoveredId != null && !currentlyHoveredId.equals(lastHoveredButtonId)) {
            sound.playSfx("tap");
        }
        lastHoveredButtonId = currentlyHoveredId;
    }

    private void triggerButtonAction(String id) {
        switch (id) {
            case "PLAY_CAMPAIGN" -> startCampaignStage(0);
            case "STAGE_SELECT" -> gameState = GameState.STAGE_SELECT;
            case "PLAY_REMIX" -> startRemixWave(1, true);
            case "CONTROLS" -> gameState = GameState.CONTROLS;
            case "TOGGLE_AUDIO" -> sound.toggleMute();
            case "BACK_MENU" -> gameState = GameState.MENU;
            case "RESUME" -> gameState = GameState.PLAYING;
            case "RESTART" -> {
                if (isRemixMode)
                    startRemixWave(1, true);
                else
                    startCampaignStage(currentStageIndex);
            }
            case "NEXT_STAGE" -> startCampaignStage((currentStageIndex + 1) % CampaignLevels.TOTAL_STAGES);
            case "NEXT_REMIX" -> startRemixWave(remixWave + 1, false);
            default -> {
                if (id.startsWith("START_STAGE_")) {
                    int idx = Integer.parseInt(id.substring("START_STAGE_".length()));
                    startCampaignStage(idx);
                }
            }
        }
    }

    private void updateGameplay(double dt) {
        WorldMap map = currentLevel.map;

        if (goalNoticeTimer > 0) {
            goalNoticeTimer = Math.max(0.0, goalNoticeTimer - dt);
            if (goalNoticeTimer == 0) {
                goalNoticeText = null;
            }
        }
        if (goalNoticeCooldown > 0) {
            goalNoticeCooldown = Math.max(0.0, goalNoticeCooldown - dt);
        }

        if (!knight.isDead()) {
            elapsedTime += dt;
            if (chainTimer > 0) {
                chainTimer -= dt;
                if (chainTimer <= 0)
                    chainCount = 0;
            }
        }

        knight.handleInput(input, sound, dt);
        knight.update(dt);
        moveAndCollideKnight(map, dt);

        if (knight.isDead()) {
            if (knight.isDeathAnimFinished()) {
                if (isRemixMode)
                    saveManager.recordRemixResult(score, remixWave);
                gameState = GameState.GAME_OVER;
            }
            updateParticles(dt);
            return;
        }

        if (map.isHazardAt(knight.getBounds()) || knight.y > map.getPixelHeight() + 24) {
            knight.killInstant(sound);
            spawnBurst(knight.x + 7, knight.y + 10, new Color(90, 190, 255), 14);
            return;
        }

        for (InteractiveBlock block : map.blocks) {
            block.update(dt);
            if (!block.active)
                continue;
            Rectangle bRect = block.getBounds();
            Rectangle kRect = knight.getBounds();

            if (block.kind == InteractiveBlock.Kind.CRATE && knight.isRolling() && kRect.intersects(bRect)) {
                block.active = false;
                sound.playSfx("explosion");
                awardChainPoints(GameConfig.BLOCK_BASE_SCORE);
                spawnBurst(bRect.x + 8, bRect.y + 8, new Color(185, 130, 75), 12);
            }
        }

        Rectangle kBounds = knight.getBounds();
        for (Collectible item : map.collectibles) {
            if (!item.active)
                continue;
            item.update(dt);
            if (item.canBeCollected(knight)) {
                item.active = false;
                if (item.kind == Collectible.Kind.COIN) {
                    coinsCollected++;
                    sound.playSfx("coin");
                    awardChainPoints(GameConfig.COIN_BASE_SCORE);
                    spawnBurst(item.x + 7, item.y + 7, new Color(255, 220, 60), 8);
                } else {
                    fruitsCollected++;
                    sound.playSfx("power_up");
                    applyFruitEffect(item.kind);
                    awardChainPoints(GameConfig.FRUIT_BASE_SCORE);
                    spawnBurst(item.x + 7, item.y + 7, new Color(120, 255, 145), 12);
                }
            }
        }

        for (Slime slime : map.slimes) {
            if (!slime.active)
                continue;
            slime.updateAI(dt, map);

            Rectangle sBounds = slime.getBounds();
            if (kBounds.intersects(sBounds)) {
                boolean stompFromAbove = knight.vy > 0
                        && (knight.y + knight.height - 6) <= (slime.y + slime.height * 0.55);
                if (stompFromAbove) {
                    slime.hp--;
                    knight.vy = -275;
                    if (slime.hp <= 0) {
                        slime.active = false;
                        sound.playSfx("explosion");
                        awardChainPoints(GameConfig.SLIME_BASE_SCORE);
                        spawnBurst(slime.x + 8, slime.y + 8,
                                slime.variant == Slime.Variant.GREEN ? new Color(110, 230, 80)
                                        : new Color(195, 95, 235),
                                16);
                    } else {
                        sound.playSfx("tap");
                        spawnBurst(slime.x + 8, slime.y + 8, Color.WHITE, 8);
                    }
                } else if (!knight.isRolling()) {
                    double dir = (knight.x < slime.x) ? -1 : 1;
                    if (knight.takeDamage(1, dir, sound)) {
                        damageTakenCount++;
                        chainCount = 0;
                        chainTimer = 0;
                        spawnBurst(knight.x + 7, knight.y + 10, new Color(235, 65, 75), 10);
                    }
                }
            }
        }

        int remainingMobs = map.getRemainingSlimeCount();
        if (kBounds.intersects(map.goalBanner)) {
            if (!isRemixMode && remainingMobs > 0) {
                goalNoticeText = "DEFEAT ALL MOBS FIRST! (" + remainingMobs + " LEFT)";
                goalNoticeTimer = 1.6;
                if (goalNoticeCooldown <= 0) {
                    sound.playSfx("tap");
                    goalNoticeCooldown = 0.75;
                }
            } else {
                completeStage();
            }
        }

        double targetCamX = knight.x - GameConfig.INTERNAL_WIDTH * 0.36;
        targetCamX = Math.max(0, Math.min(map.getPixelWidth() - GameConfig.INTERNAL_WIDTH, targetCamX));
        camX += (targetCamX - camX) * Math.min(1.0, dt * 10.0);

        updateParticles(dt);
    }

    private void moveAndCollideKnight(WorldMap map, double dt) {
        double nextX = knight.x + knight.vx * dt;
        nextX = Math.max(0, Math.min(map.getPixelWidth() - knight.width, nextX));
        int checkEdgeX = (int) (knight.vx > 0 ? nextX + knight.width : nextX);
        int topY = (int) (knight.y + 2);
        int botY = (int) (knight.y + knight.height - 2);

        if (map.isSolidAtPixel(checkEdgeX, topY) || map.isSolidAtPixel(checkEdgeX, botY)) {
            knight.vx = 0;
        } else {
            knight.x = nextX;
        }

        double nextY = knight.y + knight.vy * dt;
        if (knight.vy >= 0) {
            if (map.collidesVertical(knight.x, nextY, knight.width, knight.height, true)) {
                knight.y = Math.floor((nextY + knight.height) / 16.0) * 16.0 - knight.height;
                knight.vy = 0;
                knight.onGround = true;
            } else {
                knight.y = nextY;
                knight.onGround = false;
            }
        } else {
            knight.onGround = false;
            if (map.collidesVertical(knight.x, nextY, knight.width, knight.height, false)) {
                int headX = (int) (knight.x + knight.width / 2.0);
                int headY = (int) Math.floor(nextY);
                bonkInteractiveBlock(map, headX / 16, headY / 16);
                knight.vy = 0;
            } else {
                knight.y = nextY;
            }
        }
    }

    private void bonkInteractiveBlock(WorldMap map, int col, int row) {
        for (InteractiveBlock b : map.blocks) {
            if (b.active && b.col == col && b.row == row && !b.used && b.kind != InteractiveBlock.Kind.CRATE) {
                b.used = true;
                b.bumpOffset = -5;
                sound.playSfx("power_up");
                Collectible.Kind drop = (b.kind == InteractiveBlock.Kind.QUESTION)
                        ? Collectible.Kind.COIN
                        : Collectible.Kind.FRUIT_CHAIN;
                int spawnX = col * 16 + 1;
                int spawnY = (row - 1) * 16;
                map.collectibles.add(new Collectible(spawnX, spawnY, drop, assets, true));
                awardChainPoints(GameConfig.BLOCK_BASE_SCORE);
                spawnBurst(col * 16 + 8, row * 16, new Color(255, 215, 75), 10);
            }
        }
    }

    private void applyFruitEffect(Collectible.Kind kind) {
        switch (kind) {
            case FRUIT_HEAL -> knight.hearts = Math.min(GameConfig.MAX_HEARTS, knight.hearts + 1);
            case FRUIT_SPEED -> knight.speedBoostTimer = 6.0;
            case FRUIT_SHIELD -> knight.hasShield = true;
            case FRUIT_CHAIN -> chainCount += 2;
            default -> {
            }
        }
    }

    private void awardChainPoints(int basePoints) {
        chainCount++;
        chainTimer = GameConfig.CHAIN_WINDOW;
        double multiplier = 1.0 + Math.min(3.0, (chainCount - 1) * 0.25);
        score += (int) Math.round(basePoints * multiplier);
    }

    private void completeStage() {
        sound.playSfx("power_up");
        double timeSaved = Math.max(0, currentLevel.parTimeSeconds - elapsedTime);
        lastSpeedBonus = (int) Math.round(timeSaved * 65.0);
        lastNoHitBonus = (damageTakenCount == 0) ? 1000 : Math.max(0, 400 - damageTakenCount * 200);
        lastFinalScore = score + lastSpeedBonus + lastNoHitBonus;
        score = lastFinalScore;
        lastRank = currentLevel.computeRank(lastFinalScore);

        if (isRemixMode) {
            lastWasNewRecord = saveManager.recordRemixResult(lastFinalScore, remixWave);
        } else {
            lastWasNewRecord = saveManager.recordStageResult(currentStageIndex, lastFinalScore, elapsedTime, lastRank);
        }
        gameState = GameState.STAGE_CLEAR;
    }

    private void spawnBurst(double x, double y, Color color, int count) {
        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2 * i) / count;
            double spd = 35 + Math.random() * 85;
            particles.add(new Particle(x, y, Math.cos(angle) * spd, Math.sin(angle) * spd - 45, 0.38, color, 2));
        }
    }

    private void updateParticles(double dt) {
        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            if (!it.next().update(dt))
                it.remove();
        }
    }

    private void renderToBuffer() {
        synchronized (bufferLock) {
            Graphics2D g = backBuffer.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);

            int biome = (currentLevel != null) ? currentLevel.map.biomeIndex : 0;
            Color skyTop = switch (biome) {
                case 1 -> new Color(58, 92, 148);
                case 3 -> new Color(28, 46, 78);
                default -> new Color(46, 108, 168);
            };
            Color skyBot = switch (biome) {
                case 1 -> new Color(210, 170, 120);
                case 3 -> new Color(115, 165, 205);
                default -> new Color(135, 198, 228);
            };
            GradientPaint gp = new GradientPaint(0, 0, skyTop, 0, GameConfig.INTERNAL_HEIGHT, skyBot);
            g.setPaint(gp);
            g.fillRect(0, 0, GameConfig.INTERNAL_WIDTH, GameConfig.INTERNAL_HEIGHT);

            int snappedCamX = (int) Math.round(camX);
            int snappedCamY = (int) Math.round(camY);

            if (currentLevel != null && (gameState == GameState.PLAYING || gameState == GameState.PAUSED
                    || gameState == GameState.STAGE_CLEAR || gameState == GameState.GAME_OVER)) {
                WorldMap map = currentLevel.map;
                int remainingMobs = map.getRemainingSlimeCount();
                boolean goalLocked = !isRemixMode && remainingMobs > 0;

                map.render(g, assets, snappedCamX, snappedCamY, GameConfig.INTERNAL_WIDTH, GameConfig.INTERNAL_HEIGHT,
                        goalLocked);

                for (Collectible c : map.collectibles)
                    c.render(g, snappedCamX, snappedCamY);
                for (Slime s : map.slimes)
                    s.render(g, snappedCamX, snappedCamY);
                if (knight != null)
                    knight.render(g, snappedCamX, snappedCamY);
                for (Particle p : particles)
                    p.render(g, snappedCamX, snappedCamY);

                ui.renderHUD(g, knight, currentLevel, score, coinsCollected, fruitsCollected,
                        chainCount, chainTimer, elapsedTime, isRemixMode, remixWave,
                        remainingMobs, goalNoticeText);
            }

            switch (gameState) {
                case MENU -> ui.renderMainMenu(g, saveManager, sound.isMuted());
                case STAGE_SELECT -> ui.renderStageSelect(g, saveManager);
                case CONTROLS -> ui.renderControlsScreen(g);
                case PAUSED -> ui.renderPauseOverlay(g, sound.isMuted());
                case STAGE_CLEAR -> ui.renderStageClearOverlay(
                        g, currentLevel, score - lastSpeedBonus - lastNoHitBonus,
                        lastSpeedBonus, lastNoHitBonus, lastFinalScore, elapsedTime,
                        lastRank, lastWasNewRecord, isRemixMode, currentStageIndex + 1 < CampaignLevels.TOTAL_STAGES);
                case GAME_OVER -> ui.renderGameOverOverlay(g, score, isRemixMode, remixWave);
                default -> {
                }
            }

            g.dispose();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        synchronized (bufferLock) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(backBuffer, 0, 0, getWidth(), getHeight(), null);
        }
    }
}