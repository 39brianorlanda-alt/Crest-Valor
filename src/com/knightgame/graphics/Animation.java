package com.knightgame.graphics;

import java.awt.image.BufferedImage;

public class Animation {
    private final BufferedImage[] rightFrames;
    private final BufferedImage[] leftFrames;
    private final double frameDuration;
    private final boolean loop;
    private final int anchorOffsetY;

    private double timer = 0;
    private int currentFrame = 0;
    private boolean finished = false;

    public Animation(BufferedImage[] frames, double frameDuration, boolean loop, int anchorOffsetY) {
        this.rightFrames = frames;
        this.leftFrames = new BufferedImage[frames.length];
        for (int i = 0; i < frames.length; i++) {
            this.leftFrames[i] = SpriteSheet.flipHorizontal(frames[i]);
        }
        this.frameDuration = Math.max(0.01, frameDuration);
        this.loop = loop;
        this.anchorOffsetY = anchorOffsetY;
    }

    public void reset() {
        timer = 0;
        currentFrame = 0;
        finished = false;
    }

    public void update(double dt) {
        if (finished || rightFrames.length <= 1)
            return;
        timer += dt;
        while (timer >= frameDuration) {
            timer -= frameDuration;
            currentFrame++;
            if (currentFrame >= rightFrames.length) {
                if (loop) {
                    currentFrame = 0;
                } else {
                    currentFrame = rightFrames.length - 1;
                    finished = true;
                    break;
                }
            }
        }
    }

    public BufferedImage getFrame(boolean facingRight) {
        return facingRight ? rightFrames[currentFrame] : leftFrames[currentFrame];
    }

    public int getAnchorOffsetY() {
        return anchorOffsetY;
    }

    public boolean isFinished() {
        return finished;
    }

    public int getCurrentFrameIndex() {
        return currentFrame;
    }
}