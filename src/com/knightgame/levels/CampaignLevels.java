package com.knightgame.levels;

import com.knightgame.entities.Collectible;
import com.knightgame.entities.Slime;
import com.knightgame.graphics.AssetManager;
import com.knightgame.world.InteractiveBlock;
import com.knightgame.world.Platform;
import com.knightgame.world.TileType;
import com.knightgame.world.WorldMap;

public final class CampaignLevels {
    private CampaignLevels() {
    }

    public static final int TOTAL_STAGES = 3;

    public static LevelData buildStage(int index, AssetManager assets) {
        return switch (index) {
            case 0 -> buildStage1(assets);
            case 1 -> buildStage2(assets);
            default -> buildStage3(assets);
        };
    }

    private static void fillGround(WorldMap map, int cStart, int cEnd, int topRow) {
        for (int c = cStart; c <= Math.min(cEnd, map.cols - 1); c++) {
            map.tiles[topRow][c] = TileType.SOLID_TOP;
            for (int r = topRow + 1; r < map.rows; r++) {
                map.tiles[r][c] = TileType.SOLID_FILL;
            }
        }
    }

    private static void fillWater(WorldMap map, int cStart, int cEnd, int topRow) {
        for (int c = cStart; c <= Math.min(cEnd, map.cols - 1); c++) {
            for (int r = topRow; r < map.rows; r++) {
                map.tiles[r][c] = TileType.HAZARD_WATER;
            }
        }
    }

    private static LevelData buildStage1(AssetManager assets) {
        WorldMap map = new WorldMap(110, 24, 0);
        int ground = 19;
        fillGround(map, 0, 24, ground);
        fillWater(map, 25, 29, ground + 1);
        fillGround(map, 30, 56, ground);
        fillWater(map, 57, 62, ground + 1);
        fillGround(map, 63, 109, ground);

        // 2-tile speedrun step-ups (19 -> 17)
        fillGround(map, 40, 48, 17);
        fillGround(map, 74, 84, 17);

        map.platforms.add(new Platform(25 * 16, 17 * 16, 64, 0));
        map.platforms.add(new Platform(33 * 16, 16 * 16, 64, 0));
        map.platforms.add(new Platform(57 * 16, 17 * 16, 80, 2));
        map.platforms.add(new Platform(68 * 16, 17 * 16, 64, 0));
        map.platforms.add(new Platform(87 * 16, 16 * 16, 80, 1));

        // Well-spaced interactive blocks with clear surrounding room
        map.blocks.add(new InteractiveBlock(11, 16, InteractiveBlock.Kind.QUESTION));
        map.blocks.add(new InteractiveBlock(15, 16, InteractiveBlock.Kind.EXCLAMATION));
        map.blocks.add(new InteractiveBlock(19, 18, InteractiveBlock.Kind.CRATE));
        map.blocks.add(new InteractiveBlock(44, 14, InteractiveBlock.Kind.QUESTION));
        map.blocks.add(new InteractiveBlock(79, 14, InteractiveBlock.Kind.EXCLAMATION));

        // Ground & platform collectibles placed cleanly 1 tile above supporting surface
        for (int i = 0; i < 4; i++) {
            map.collectibles.add(new Collectible((7 + i * 2) * 16, (ground - 1) * 16, Collectible.Kind.COIN, assets));
        }
        map.collectibles.add(new Collectible(26 * 16, 17 * 16 - 14, Collectible.Kind.FRUIT_SPEED, assets));
        for (int i = 0; i < 4; i++) {
            map.collectibles.add(new Collectible((41 + i * 2) * 16, (17 - 1) * 16, Collectible.Kind.COIN, assets));
        }
        map.collectibles.add(new Collectible(59 * 16, 17 * 16 - 14, Collectible.Kind.FRUIT_CHAIN, assets));
        for (int i = 0; i < 4; i++) {
            map.collectibles.add(new Collectible((75 + i * 2) * 16, (17 - 1) * 16, Collectible.Kind.COIN, assets));
        }
        map.collectibles.add(new Collectible(89 * 16, 16 * 16 - 14, Collectible.Kind.FRUIT_HEAL, assets));

        map.slimes.add(new Slime(22 * 16, 17 * 16, Slime.Variant.GREEN, assets));
        map.slimes.add(new Slime(36 * 16, 17 * 16, Slime.Variant.GREEN, assets));
        map.slimes.add(new Slime(53 * 16, 17 * 16, Slime.Variant.PURPLE, assets));
        map.slimes.add(new Slime(71 * 16, 17 * 16, Slime.Variant.GREEN, assets));
        map.slimes.add(new Slime(97 * 16, 17 * 16, Slime.Variant.PURPLE, assets));

        // Props anchored flush on surfaceY (ground * 16) and clear of blocks
        map.props.add(new WorldMap.Prop(4 * 16, ground * 16, 16, 48, 0));
        map.props.add(new WorldMap.Prop(6 * 16, ground * 16, 16, 16, 4));
        map.props.add(new WorldMap.Prop(31 * 16, ground * 16, 16, 16, 2));
        map.props.add(new WorldMap.Prop(65 * 16, ground * 16, 16, 16, 3));

        map.spawnX = 3 * 16;
        map.spawnY = (ground - 2) * 16;
        map.goalBanner.setLocation(104 * 16, (ground - 3) * 16);

        return new LevelData("STAGE 1: EMERALD GATE", map, 34.0, 5200, 3800, 2400);
    }

    private static LevelData buildStage2(AssetManager assets) {
        WorldMap map = new WorldMap(125, 24, 1);
        int ground = 19;
        fillGround(map, 0, 18, ground);
        fillWater(map, 19, 24, ground + 1);
        fillGround(map, 25, 48, ground);
        fillWater(map, 49, 57, ground + 1);
        fillGround(map, 58, 88, ground);
        fillWater(map, 89, 95, ground + 1);
        fillGround(map, 96, 124, ground);

        fillGround(map, 32, 42, 17);
        fillGround(map, 67, 79, 17);

        map.platforms.add(new Platform(20 * 16, 17 * 16, 64, 1));
        map.platforms.add(new Platform(50 * 16, 17 * 16, 64, 2));
        map.platforms.add(new Platform(54 * 16, 16 * 16, 64, 2));
        map.platforms.add(new Platform(62 * 16, 17 * 16, 64, 1));
        map.platforms.add(new Platform(90 * 16, 17 * 16, 80, 1));

        map.blocks.add(new InteractiveBlock(13, 16, InteractiveBlock.Kind.QUESTION));
        map.blocks.add(new InteractiveBlock(37, 14, InteractiveBlock.Kind.EXCLAMATION));
        map.blocks.add(new InteractiveBlock(72, 14, InteractiveBlock.Kind.QUESTION));
        map.blocks.add(new InteractiveBlock(84, 18, InteractiveBlock.Kind.CRATE));

        for (int i = 0; i < 5; i++) {
            map.collectibles.add(new Collectible((7 + i * 2) * 16, (ground - 1) * 16, Collectible.Kind.COIN, assets));
        }
        map.collectibles.add(new Collectible(21 * 16, 17 * 16 - 14, Collectible.Kind.FRUIT_SHIELD, assets));
        map.collectibles.add(new Collectible(55 * 16, 16 * 16 - 14, Collectible.Kind.FRUIT_CHAIN, assets));
        for (int i = 0; i < 5; i++) {
            map.collectibles.add(new Collectible((68 + i * 2) * 16, (17 - 1) * 16, Collectible.Kind.COIN, assets));
        }
        map.collectibles.add(new Collectible(91 * 16, 17 * 16 - 14, Collectible.Kind.FRUIT_SPEED, assets));

        map.slimes.add(new Slime(16 * 16, 17 * 16, Slime.Variant.GREEN, assets));
        map.slimes.add(new Slime(29 * 16, 17 * 16, Slime.Variant.PURPLE, assets));
        map.slimes.add(new Slime(45 * 16, 17 * 16, Slime.Variant.GREEN, assets));
        map.slimes.add(new Slime(64 * 16, 17 * 16, Slime.Variant.PURPLE, assets));
        map.slimes.add(new Slime(86 * 16, 17 * 16, Slime.Variant.PURPLE, assets));
        map.slimes.add(new Slime(108 * 16, 17 * 16, Slime.Variant.PURPLE, assets));

        // Ground-anchored palm trees away from blocks
        map.props.add(new WorldMap.Prop(5 * 16, ground * 16, 48, 48, 1));
        map.props.add(new WorldMap.Prop(33 * 16, 17 * 16, 48, 48, 1));

        map.spawnX = 3 * 16;
        map.spawnY = (ground - 2) * 16;
        map.goalBanner.setLocation(119 * 16, (ground - 3) * 16);

        return new LevelData("STAGE 2: AMBER CANYON", map, 40.0, 6400, 4600, 3000);
    }

    private static LevelData buildStage3(AssetManager assets) {
        WorldMap map = new WorldMap(140, 24, 3);
        int ground = 19;
        fillGround(map, 0, 16, ground);
        fillWater(map, 17, 24, ground + 1);
        fillGround(map, 25, 44, ground);
        fillWater(map, 45, 54, ground + 1);
        fillGround(map, 55, 78, ground);
        fillWater(map, 79, 90, ground + 1);
        fillGround(map, 91, 139, ground);

        fillGround(map, 30, 39, 17);
        fillGround(map, 61, 72, 17);
        fillGround(map, 102, 116, 17);

        map.platforms.add(new Platform(18 * 16, 17 * 16, 64, 3));
        map.platforms.add(new Platform(46 * 16, 17 * 16, 64, 3));
        map.platforms.add(new Platform(51 * 16, 16 * 16, 64, 3));
        map.platforms.add(new Platform(80 * 16, 17 * 16, 64, 3));
        map.platforms.add(new Platform(85 * 16, 16 * 16, 64, 2));
        map.platforms.add(new Platform(96 * 16, 17 * 16, 64, 3));

        map.blocks.add(new InteractiveBlock(11, 16, InteractiveBlock.Kind.EXCLAMATION));
        map.blocks.add(new InteractiveBlock(34, 14, InteractiveBlock.Kind.QUESTION));
        map.blocks.add(new InteractiveBlock(66, 14, InteractiveBlock.Kind.EXCLAMATION));
        map.blocks.add(new InteractiveBlock(108, 14, InteractiveBlock.Kind.QUESTION));

        for (int i = 0; i < 5; i++) {
            map.collectibles.add(new Collectible((6 + i * 2) * 16, (ground - 1) * 16, Collectible.Kind.COIN, assets));
        }
        map.collectibles.add(new Collectible(19 * 16, 17 * 16 - 14, Collectible.Kind.FRUIT_SPEED, assets));
        map.collectibles.add(new Collectible(52 * 16, 16 * 16 - 14, Collectible.Kind.FRUIT_SHIELD, assets));
        map.collectibles.add(new Collectible(86 * 16, 16 * 16 - 14, Collectible.Kind.FRUIT_CHAIN, assets));
        for (int i = 0; i < 5; i++) {
            map.collectibles.add(new Collectible((103 + i * 2) * 16, (17 - 1) * 16, Collectible.Kind.COIN, assets));
        }
        map.collectibles.add(new Collectible(122 * 16, (ground - 1) * 16, Collectible.Kind.FRUIT_HEAL, assets));

        map.slimes.add(new Slime(15 * 16, 17 * 16, Slime.Variant.PURPLE, assets));
        map.slimes.add(new Slime(28 * 16, 17 * 16, Slime.Variant.PURPLE, assets));
        map.slimes.add(new Slime(42 * 16, 17 * 16, Slime.Variant.GREEN, assets));
        map.slimes.add(new Slime(59 * 16, 17 * 16, Slime.Variant.PURPLE, assets));
        map.slimes.add(new Slime(75 * 16, 17 * 16, Slime.Variant.PURPLE, assets));
        map.slimes.add(new Slime(99 * 16, 17 * 16, Slime.Variant.PURPLE, assets));
        map.slimes.add(new Slime(128 * 16, 17 * 16, Slime.Variant.PURPLE, assets));

        map.spawnX = 3 * 16;
        map.spawnY = (ground - 2) * 16;
        map.goalBanner.setLocation(134 * 16, (ground - 3) * 16);

        return new LevelData("STAGE 3: FROST CITADEL", map, 46.0, 7800, 5600, 3800);
    }
}