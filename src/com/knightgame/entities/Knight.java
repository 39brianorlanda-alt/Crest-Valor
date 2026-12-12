package com.knightgame.entities;

import com.knightgame.audio.SoundManager;
import com.knightgame.core.GameConfig;
import com.knightgame.core.InputHandler;
import com.knightgame.graphics.Animation;
import com.knightgame.graphics.AssetManager;
import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

public class Knight extends Entity {
    public enum State {
        IDLE, RUN, ROLL, HIT, DEATH
    }

    private State state = State.IDLE;
    private final Animation idleAnim;
    private final Animation runAnim;
    private final Animation rollAnim;
    private final Animation hitAnim;
    private final Animation deathAnim;

    public int hearts = GameConfig.MAX_HEARTS;
    public boolean onGround = false;
    private double coyoteTimer = 0;
    private double jumpBufferTimer = 0;

    // Roll & Power-up timers
    private double rollTimer = 0;
    private double rollCooldownTimer = 0;
    private double invulnTimer = 0;
    public double speedBoostTimer = 0;
    public boolean hasShield = false;

    public Knight(double x, double y, AssetManager assets) {
        super(x, y, 14, 20); // Tight forgiving hitbox
        idleAnim = new Animation(assets.knightIdle, 0.14, true, 0);
        runAnim = new Animation(assets.knightRun, 0.085, true, 0);
        rollAnim = new Animation(assets.knightRoll, GameConfig.ROLL_DURATION / 8.0, false, 0);
        hitAnim = new Animation(assets.knightHit, 0.09, false, 0);
        deathAnim = new Animation(assets.knightDeath, 0.16, false, 0);
    }

    public void handleInput(InputHandler input, SoundManager sound, double dt) {
        if (state == State.DEATH)
            return;

        if (invulnTimer > 0)
            invulnTimer -= dt;
        if (rollCooldownTimer > 0)
            rollCooldownTimer -= dt;
        if (speedBoostTimer > 0)
            speedBoostTimer -= dt;

        // Coyote & Jump Buffer
        if (onGround) {
            coyoteTimer = GameConfig.COYOTE_TIME;
        } else {
            coyoteTimer -= dt;
        }

        if (input.isJustPressed(KeyEvent.VK_SPACE, KeyEvent.VK_W, KeyEvent.VK_UP)) {
            jumpBufferTimer = GameConfig.JUMP_BUFFER_TIME;
        } else {
            jumpBufferTimer -= dt;
        }

        // Trigger Roll
        if (input.isJustPressed(KeyEvent.VK_SHIFT, KeyEvent.VK_K, KeyEvent.VK_X)
                && rollCooldownTimer <= 0 && state != State.ROLL) {
            state = State.ROLL;
            rollTimer = GameConfig.ROLL_DURATION;
            rollCooldownTimer = GameConfig.ROLL_COOLDOWN;
            rollAnim.reset();
            vx = (facingRight ? 1 : -1) * GameConfig.ROLL_SPEED;
            sound.playSfx("tap");
        }

        // Active Roll movement
        if (state == State.ROLL) {
            rollTimer -= dt;
            vx = (facingRight ? 1 : -1) * GameConfig.ROLL_SPEED;
            if (rollTimer <= 0) {
                state = onGround ? State.IDLE : State.RUN;
            }
            return;
        }

        // Horizontal Movement
        double moveDir = 0;
        if (input.isDown(KeyEvent.VK_A, KeyEvent.VK_LEFT))
            moveDir -= 1;
        if (input.isDown(KeyEvent.VK_D, KeyEvent.VK_RIGHT))
            moveDir += 1;

        double maxSpd = GameConfig.BASE_MAX_SPEED * (speedBoostTimer > 0 ? 1.32 : 1.0);
        double accel = onGround ? GameConfig.MOVE_ACCEL : GameConfig.AIR_ACCEL;

        if (moveDir != 0) {
            facingRight = moveDir > 0;
            vx += moveDir * accel * dt;
            if (Math.abs(vx) > maxSpd)
                vx = Math.signum(vx) * maxSpd;
        } else {
            double decel = GameConfig.MOVE_DECEL * dt;
            if (Math.abs(vx) <= decel)
                vx = 0;
            else
                vx -= Math.signum(vx) * decel;
        }

        // Jump execution
        if (jumpBufferTimer > 0 && coyoteTimer > 0) {
            vy = GameConfig.JUMP_VELOCITY;
            onGround = false;
            coyoteTimer = 0;
            jumpBufferTimer = 0;
            sound.playSfx("jump");
        }

        // Variable Jump Height
        if (input.isJustReleased(KeyEvent.VK_SPACE, KeyEvent.VK_W, KeyEvent.VK_UP) && vy < -80) {
            vy *= GameConfig.JUMP_CUT_MULTIPLIER;
        }
    }

    @Override
    public void update(double dt) {
        // Gravity
        vy += GameConfig.GRAVITY * dt;
        if (vy > GameConfig.MAX_FALL_SPEED)
            vy = GameConfig.MAX_FALL_SPEED;

        // State Selection
        if (state != State.DEATH && state != State.ROLL) {
            if (state == State.HIT && !hitAnim.isFinished()) {
                // Keep HIT animation playing briefly
            } else if (Math.abs(vx) > 12) {
                state = State.RUN;
            } else {
                state = State.IDLE;
            }
        }

        getCurrentAnimation().update(dt);
    }

    public boolean takeDamage(int amount, double knockbackDir, SoundManager sound) {
        if (state == State.DEATH || invulnTimer > 0 || state == State.ROLL)
            return false;

        if (hasShield) {
            hasShield = false;
            invulnTimer = 0.8;
            sound.playSfx("tap");
            return false;
        }

        hearts = Math.max(0, hearts - amount);
        invulnTimer = GameConfig.INVULN_DURATION;
        vx = knockbackDir * 145;
        vy = -195;
        sound.playSfx("hurt");

        if (hearts <= 0) {
            state = State.DEATH;
            deathAnim.reset();
        } else {
            state = State.HIT;
            hitAnim.reset();
        }
        return true;
    }

    public void killInstant(SoundManager sound) {
        if (state == State.DEATH)
            return;
        hearts = 0;
        state = State.DEATH;
        vx = 0;
        vy = -160;
        deathAnim.reset();
        sound.playSfx("hurt");
    }

    public boolean isDead() {
        return state == State.DEATH;
    }

    public boolean isDeathAnimFinished() {
        return state == State.DEATH && deathAnim.isFinished();
    }

    public boolean isRolling() {
        return state == State.ROLL;
    }

    private Animation getCurrentAnimation() {
        return switch (state) {
            case RUN -> runAnim;
            case ROLL -> rollAnim;
            case HIT -> hitAnim;
            case DEATH -> deathAnim;
            default -> idleAnim;
        };
    }

    @Override
    public void render(Graphics2D g, double camX, double camY) {
        Animation anim = getCurrentAnimation();
        BufferedImage frame = anim.getFrame(facingRight);

        Composite oldComp = g.getComposite();
        if (invulnTimer > 0 && state != State.DEATH && ((int) (invulnTimer * 18) % 2 == 0)) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        }

        int drawW = 28;
        int drawH = 28;
        int drawX = (int) Math.round(x - camX - (drawW - width) / 2.0);
        int drawY = (int) Math.round(y - camY - (drawH - height) + 2);

        g.drawImage(frame, drawX, drawY, drawW, drawH, null);
        g.setComposite(oldComp);
    }
}