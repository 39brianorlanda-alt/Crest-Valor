package com.knightgame.levels;

import com.knightgame.entities.Collectible;
import com.knightgame.entities.Slime;
import com.knightgame.graphics.AssetManager;
import com.knightgame.world.InteractiveBlock;
import com.knightgame.world.Platform;
import com.knightgame.world.TileType;
import com.knightgame.world.WorldMap;
import java.util.Random;

/**
 * Generates reachable speedrun Remix waves with ground-level coin lines,
 * accessible fruits, stepping platforms across gaps, and clear block spacing.
 */
public final class RemixGenerator {
    private RemixGenerator() {
    }

    public static LevelData generateWave(int waveNumber, long seed, AssetManager assets) {
        Random rng = new Random(seed + waveNumber * 9973L);
        int cols = 95 + Math.min(60, waveNumber * 12);
        int rows = 24;
        int biome = waveNumber % 4;
        WorldMap map = new WorldMap(cols, rows, biome);

        int baseGround = 19;
        int prevTop = baseGround;
        int cursor = 0;

        for (int c = 0; c < 14; c++) {
            setGroundCol(map, c, baseGround);
        }
        cursor = 14;

        while (cursor < cols - 15) {
            boolean makeGap = rng.nextDouble() < Math.min(0.36, 0.22 + waveNumber * 0.025);
            if (makeGap) {
                int gapLen = 3 + rng.nextInt(2); // 3 to 4 tiles
                int gapStartCol = cursor;
                for (int g = 0; g < gapLen && cursor < cols - 13; g++, cursor++) {
                    for (int r = baseGround + 1; r < rows; r++) {
                        map.tiles[r][cursor] = TileType.HAZARD_WATER;
                    }
                }
                int platX = gapStartCol * 16 + 4;
                int platY = (prevTop - 1) * 16;
                map.platforms.add(new Platform(platX, platY, 64, biome));
                map.collectibles.add(new Collectible(platX + 24, platY - 14, Collectible.Kind.COIN, assets));
            } else {
                int segLen = 12 + rng.nextInt(6);
                int deltaRow = rng.nextInt(3) - 1;
                int segTop = Math.max(baseGround - 2, Math.min(baseGround, prevTop + deltaRow));
                prevTop = segTop;

                for (int s = 0; s < segLen && cursor < cols - 12; s++, cursor++) {
                    setGroundCol(map, cursor, segTop);
                }

                int segStartCol = cursor - segLen;
                // Coins 1 tile above the segment surface
                for (int i = 1; i <= 4; i++) {
                    int coinCol = Math.min(cursor - 2, segStartCol + i * 2);
                    map.collectibles
                            .add(new Collectible(coinCol * 16, (segTop - 1) * 16, Collectible.Kind.COIN, assets));
                }

                // Fruit placed cleanly 1 tile above surface at start of segment
                if (rng.nextDouble() < 0.45) {
                    Collectible.Kind[] fruits = {
                            Collectible.Kind.FRUIT_CHAIN,
                            Collectible.Kind.FRUIT_SPEED,
                            Collectible.Kind.FRUIT_SHIELD,
                            Collectible.Kind.FRUIT_HEAL
                    };
                    map.collectibles.add(new Collectible(
                            (segStartCol + 1) * 16,
                            (segTop - 1) * 16 - 14,
                            fruits[rng.nextInt(fruits.length)],
                            assets));
                }

                // Block separated horizontally from pickups & slimes
                int blockCol = Math.min(cursor - 3, segStartCol + 5);
                if (rng.nextDouble() < 0.35) {
                    map.blocks.add(new InteractiveBlock(blockCol, segTop - 3,
                            rng.nextBoolean() ? InteractiveBlock.Kind.QUESTION : InteractiveBlock.Kind.EXCLAMATION));
                }

                int slimeCol = Math.min(cursor - 2, segStartCol + segLen - 2);
                double purpleChance = Math.min(0.65, 0.20 + waveNumber * 0.08);
                Slime.Variant var = (rng.nextDouble() < purpleChance) ? Slime.Variant.PURPLE : Slime.Variant.GREEN;
                map.slimes.add(new Slime(slimeCol * 16, (segTop - 2) * 16, var, assets));
            }
        }

        for (int c = cursor; c < cols; c++) {
            setGroundCol(map, c, baseGround);
        }

        map.spawnX = 3 * 16;
        map.spawnY = (baseGround - 2) * 16;
        map.goalBanner.setLocation((cols - 5) * 16, (baseGround - 3) * 16);

        double parTime = 28.0 + waveNumber * 4.0;
        int sScore = 4500 + waveNumber * 1200;
        return new LevelData("REMIX WAVE " + waveNumber, map, parTime, sScore, (int) (sScore * 0.72),
                (int) (sScore * 0.48));
    }

    private static void setGroundCol(WorldMap map, int c, int topRow) {
        map.tiles[topRow][c] = TileType.SOLID_TOP;
        for (int r = topRow + 1; r < map.rows; r++) {
            map.tiles[r][c] = TileType.SOLID_FILL;
        }
    }
}