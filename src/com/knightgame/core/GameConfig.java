package com.knightgame.core;

public final class GameConfig {
    private GameConfig() {
    }

    // Display & Pixel Scaling
    public static final String WINDOW_TITLE = "CREST & VALOR — Knight Speedrun Platformer";
    public static final int INTERNAL_WIDTH = 640;
    public static final int INTERNAL_HEIGHT = 360;
    public static final int DEFAULT_SCALE = 2; // 1280x720 window
    public static final int TILE_SIZE = 16;

    // Fixed Timestep (60 FPS)
    public static final int TARGET_FPS = 60;
    public static final double FIXED_DT = 1.0 / TARGET_FPS;

    // Physics & Tight Controls (tuned so 3-4 tile climbs are comfortably reachable)
    public static final double GRAVITY = 1220.0;
    public static final double MAX_FALL_SPEED = 540.0;
    public static final double MOVE_ACCEL = 1900.0;
    public static final double MOVE_DECEL = 2250.0;
    public static final double AIR_ACCEL = 1450.0;
    public static final double BASE_MAX_SPEED = 162.0;
    public static final double JUMP_VELOCITY = -415.0; // ~70.5px apex (~4.4 tiles)
    public static final double JUMP_CUT_MULTIPLIER = 0.50;
    public static final double COYOTE_TIME = 0.12; // 120ms grace after leaving ledge
    public static final double JUMP_BUFFER_TIME = 0.13; // 130ms pre-land jump buffer

    // Roll Mechanics
    public static final double ROLL_SPEED = 295.0;
    public static final double ROLL_DURATION = 0.28;
    public static final double ROLL_COOLDOWN = 0.60;

    // Combat & Player Stats
    public static final int MAX_HEARTS = 5;
    public static final double INVULN_DURATION = 1.15;

    // Mastery & Chain System
    public static final double CHAIN_WINDOW = 3.2;
    public static final int COIN_BASE_SCORE = 100;
    public static final int FRUIT_BASE_SCORE = 250;
    public static final int SLIME_BASE_SCORE = 300;
    public static final int BLOCK_BASE_SCORE = 150;

    // Asset Directory
    public static final String ASSETS_DIR = "assets/";
    public static final String SAVE_FILE = "save_data.properties";
}