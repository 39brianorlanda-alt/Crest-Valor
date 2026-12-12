package com.knightgame.core;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.Set;

public class InputHandler extends KeyAdapter {
    private final Set<Integer> heldKeys = new HashSet<>();
    private final Set<Integer> justPressedKeys = new HashSet<>();
    private final Set<Integer> justReleasedKeys = new HashSet<>();

    public int mouseX = 0;
    public int mouseY = 0;
    public boolean mouseClicked = false;

    public final MouseAdapter mouseAdapter = new MouseAdapter() {
        @Override
        public void mouseMoved(MouseEvent e) {
            mouseX = e.getX();
            mouseY = e.getY();
        }

        @Override
        public void mouseDragged(MouseEvent e) {
            mouseX = e.getX();
            mouseY = e.getY();
        }

        @Override
        public void mousePressed(MouseEvent e) {
            mouseX = e.getX();
            mouseY = e.getY();
            mouseClicked = true;
        }
    };

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (!heldKeys.contains(code)) {
            justPressedKeys.add(code);
        }
        heldKeys.add(code);
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        heldKeys.remove(code);
        justReleasedKeys.add(code);
    }

    public boolean isDown(int... codes) {
        for (int c : codes) {
            if (heldKeys.contains(c))
                return true;
        }
        return false;
    }

    public boolean isJustPressed(int... codes) {
        for (int c : codes) {
            if (justPressedKeys.contains(c))
                return true;
        }
        return false;
    }

    public boolean isJustReleased(int... codes) {
        for (int c : codes) {
            if (justReleasedKeys.contains(c))
                return true;
        }
        return false;
    }

    public void endFrame() {
        justPressedKeys.clear();
        justReleasedKeys.clear();
        mouseClicked = false;
    }
}