package com.knightgame.core;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class SaveManager {
    private final Properties props = new Properties();

    public SaveManager() {
        load();
    }

    public void load() {
        File file = new File(GameConfig.SAVE_FILE);
        if (!file.exists())
            return;
        try (FileInputStream fis = new FileInputStream(file)) {
            props.load(fis);
        } catch (IOException ignored) {
        }
    }

    public void save() {
        try (FileOutputStream fos = new FileOutputStream(GameConfig.SAVE_FILE)) {
            props.store(fos, "Crest & Valor - Personal Records");
        } catch (IOException ignored) {
        }
    }

    public String getBestRank(int stageIndex) {
        return props.getProperty("stage_" + stageIndex + "_rank", "-");
    }

    public int getBestScore(int stageIndex) {
        return Integer.parseInt(props.getProperty("stage_" + stageIndex + "_score", "0"));
    }

    public double getBestTime(int stageIndex) {
        return Double.parseDouble(props.getProperty("stage_" + stageIndex + "_time", "9999.0"));
    }

    public int getBestRemixScore() {
        return Integer.parseInt(props.getProperty("remix_best_score", "0"));
    }

    public int getBestRemixWave() {
        return Integer.parseInt(props.getProperty("remix_best_wave", "0"));
    }

    public boolean recordStageResult(int stageIndex, int score, double timeSeconds, String rank) {
        boolean isNewRecord = false;
        if (score > getBestScore(stageIndex)) {
            props.setProperty("stage_" + stageIndex + "_score", String.valueOf(score));
            isNewRecord = true;
        }
        if (timeSeconds < getBestTime(stageIndex)) {
            props.setProperty("stage_" + stageIndex + "_time", String.format("%.2f", timeSeconds));
            isNewRecord = true;
        }
        if (rankValue(rank) > rankValue(getBestRank(stageIndex))) {
            props.setProperty("stage_" + stageIndex + "_rank", rank);
            isNewRecord = true;
        }
        if (isNewRecord)
            save();
        return isNewRecord;
    }

    public boolean recordRemixResult(int score, int wave) {
        boolean isNewRecord = false;
        if (score > getBestRemixScore()) {
            props.setProperty("remix_best_score", String.valueOf(score));
            isNewRecord = true;
        }
        if (wave > getBestRemixWave()) {
            props.setProperty("remix_best_wave", String.valueOf(wave));
            isNewRecord = true;
        }
        if (isNewRecord)
            save();
        return isNewRecord;
    }

    private int rankValue(String r) {
        return switch (r) {
            case "S" -> 4;
            case "A" -> 3;
            case "B" -> 2;
            case "C" -> 1;
            default -> 0;
        };
    }
}