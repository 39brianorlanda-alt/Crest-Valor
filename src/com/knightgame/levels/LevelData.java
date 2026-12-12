package com.knightgame.levels;

import com.knightgame.world.WorldMap;

public class LevelData {
    public final String name;
    public final WorldMap map;
    public final double parTimeSeconds;
    public final int sRankScore;
    public final int aRankScore;
    public final int bRankScore;

    public LevelData(String name, WorldMap map, double parTimeSeconds, int sRankScore, int aRankScore, int bRankScore) {
        this.name = name;
        this.map = map;
        this.parTimeSeconds = parTimeSeconds;
        this.sRankScore = sRankScore;
        this.aRankScore = aRankScore;
        this.bRankScore = bRankScore;
    }

    public String computeRank(int finalScore) {
        if (finalScore >= sRankScore)
            return "S";
        if (finalScore >= aRankScore)
            return "A";
        if (finalScore >= bRankScore)
            return "B";
        return "C";
    }
}