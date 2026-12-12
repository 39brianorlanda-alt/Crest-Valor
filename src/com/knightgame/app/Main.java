package com.knightgame.app;

import com.knightgame.core.GameConfig;
import com.knightgame.core.GameEngine;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Disable DPI scaling artifacts so pixel art remains crisp on
        // Windows/Linux/macOS
        System.setProperty("sun.java2d.uiScale", "1.0");

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame(GameConfig.WINDOW_TITLE);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(true);

            GameEngine engine = new GameEngine();
            frame.setContentPane(engine);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            engine.startGameLoop();
        });
    }
}