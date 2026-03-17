package com.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

public class Player {
    private float x, y;
    private float speed = 1000f;
    private final float scale = 4f;
    private Animation<TextureRegion> runAnimation;
    private Animation<TextureRegion> idleAnimation;
    private Animation<TextureRegion> jumpUpAnimation;
    private Animation<TextureRegion> fallAnimation;
    private Animation<TextureRegion> attackAnimation;
    private Animation<TextureRegion> deadAnimation;
    private TextureRegion currentFrame;
    private float runStateTime = 0f;
    private float jumpStateTime = 0f;
    private float attackStateTime = 0f;
    private float deadStateTime = 0f;
    private boolean facingRight = true;
    private boolean isOnGround;
    private boolean wasOnGround = false;
    private boolean deathShifted = false;
    private float velocityY;
    private final float gravity = -7000f;
    private final float jumpPower = 2500f;
    private final Rectangle bounds;
    private int maxHp = 100;
    private float hp = maxHp;
    private final float COLLIDER_WIDTH_FACTOR = 0.60f;
    private final float COLLIDER_HEIGHT_FACTOR = 0.85f;
    private float baseSpriteW;
    private float baseSpriteH;
    private float colliderW;
    private float colliderH;
    private float colliderOffsetY;
    private float colliderOffsetX;
    private Sound hitPlayerSound;
    private boolean isAttacking = false;

    // Ссылки на текстуры для очистки памяти
    private Texture runTex;
    private Texture idleTex;
    private Texture jumpTex;
    private Texture attackTex;
    private Texture deadTex;

    public Player(float startX, float startY) {
        this.x = startX;
        this.y = startY;

        runTex = new Texture("player/Run/runPlayer.png");
        idleTex = new Texture("player/Idle/idlePlayer.png");
        jumpTex = new Texture("player/jumpAll/jumpAll.png");
        attackTex = new Texture("player/AttackPlayer/attackPlayer.png");
        deadTex = new Texture("player/Dead/dead.png");

        hitPlayerSound = Gdx.audio.newSound(Gdx.files.internal("Sound/hitPlayerSound.mp3"));

        TextureRegion[][] runFramesTmp = TextureRegion.split(runTex, 80, 80);
        TextureRegion[][] idleFramesTmp = TextureRegion.split(idleTex, 64, 80);
        TextureRegion[][] jumpFramesTmp = TextureRegion.split(jumpTex, 64, 64);
        TextureRegion[][] attackFramesTmp = TextureRegion.split(attackTex, 96, 80);
        TextureRegion[][] deadFramesTmp = TextureRegion.split(deadTex, 80, 64);

        TextureRegion[] runFrames = new TextureRegion[8];
        TextureRegion[] idleFrames = new TextureRegion[4];
        TextureRegion[] jumpFrames = new TextureRegion[15];
        TextureRegion[] attackFrames = new TextureRegion[8];
        TextureRegion[] deadFrames = new TextureRegion[8];

        for (int i = 0; i < runFrames.length; i++) runFrames[i] = runFramesTmp[0][i];
        for (int i = 0; i < idleFrames.length; i++) idleFrames[i] = idleFramesTmp[0][i];
        for (int i = 0; i < jumpFrames.length; i++) jumpFrames[i] = jumpFramesTmp[0][i];
        for (int i = 0; i < attackFrames.length; i++) attackFrames[i] = attackFramesTmp[0][i];
        for (int i = 0; i < deadFrames.length; i++) deadFrames[i] = deadFramesTmp[0][i];

        TextureRegion[] jumpUpFrames = new TextureRegion[6];
        TextureRegion[] fallFrames = new TextureRegion[9];
        for (int i = 0; i < 6; i++) jumpUpFrames[i] = jumpFramesTmp[0][i];
        for (int i = 0; i < 9; i++) fallFrames[i] = jumpFramesTmp[0][i + 6];

        runAnimation = new Animation<>(0.08f, runFrames);
        idleAnimation = new Animation<>(0.13f, idleFrames);
        jumpUpAnimation = new Animation<>(0.08f, jumpUpFrames);
        fallAnimation = new Animation<>(0.08f, fallFrames);
        attackAnimation = new Animation<>(0.08f, attackFrames);
        deadAnimation = new Animation<>(0.1f, deadFrames);

        TextureRegion base = idleFrames[0];
        baseSpriteW = base.getRegionWidth() * scale;
        baseSpriteH = base.getRegionHeight() * scale - 70;

        colliderW = baseSpriteW * COLLIDER_WIDTH_FACTOR - 20;
        colliderH = baseSpriteH * COLLIDER_HEIGHT_FACTOR - 11;
        colliderOffsetY = (baseSpriteH - colliderH) / 2f;
        colliderOffsetX = (baseSpriteW - colliderW) / 2f;
        float bx = x + (baseSpriteW - colliderW) / 2f;
        float by = y + colliderOffsetY;
        bounds = new Rectangle(bx, by, colliderW, colliderH);
        currentFrame = base;
    }

    public float getColliderOffsetY() { return colliderOffsetY; }
    public float getColliderOffsetX() {return colliderOffsetX; }
    public Rectangle getBounds() { return bounds; }
    public float getX() { return x; }
    public float getY() { return y; }
    public float getVelocityY() { return velocityY; }
    public void setY(float y) { this.y = y; }
    public void setX(float x) { this.x = x; }
    public void setVelocityY(float v) { this.velocityY = v; }
    public void setOnGround(boolean v) { this.isOnGround = v; }
    public boolean isOnGround() { return isOnGround; }
    public int getHp() { return (int)hp; }
    public void setHp(float h) { this.hp = h;}
    public int getMaxHp() { return maxHp; }
    public boolean isFacingRight() { return facingRight; }
    public void setMaxHp(float maxHp) { this.maxHp = (int)maxHp; }

    public void setAttacking(boolean attacking) { this.isAttacking = attacking; }

    public void updateBoundsFromFrame() {
        float bx = x + (baseSpriteW - colliderW) / 2f;
        float by = y + colliderOffsetY;
        bounds.set(bx, by, colliderW, colliderH);
    }

    private void onLand() {
        jumpStateTime = 0f;
        attackStateTime = 0f;
        runStateTime = 0f;
    }
    public void updatePhysics(float delta) {
        if (!isOnGround) velocityY += gravity * delta;
        y += velocityY * delta;
        updateBoundsFromFrame();
    }

    public void moveRight(float delta) {
        x += speed * delta;
        facingRight = true;
        updateBoundsFromFrame();
    }

    public void moveLeft(float delta) {
        x -= speed * delta;
        facingRight = false;
        updateBoundsFromFrame();
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public float getWidth() {
        return baseSpriteW;
    }

    public float getHeight() {
        return baseSpriteH;
    }
    public void updateAnimation(float delta, boolean isMoving) {
        if (isOnGround && !wasOnGround) {
            onLand();
        }

        if (isOnGround) {
            jumpStateTime = 0f;
            runStateTime += delta;

            if (isMoving) {
                currentFrame = runAnimation.getKeyFrame(runStateTime, true);
            } else {
                currentFrame = idleAnimation.getKeyFrame(runStateTime, true);
            }
        } else {
            jumpStateTime += delta;
            if (velocityY > 0) {
                currentFrame = jumpUpAnimation.getKeyFrame(jumpStateTime, false);
            } else {
                currentFrame = fallAnimation.getKeyFrame(jumpStateTime, true);
            }
        }

        // Анимация атаки управляется флагом isAttacking
        if (isAttacking && hp > 0) {
            attackStateTime += delta;
            currentFrame = attackAnimation.getKeyFrame(attackStateTime, true);
        } else {
            attackStateTime = 0f;
        }

        if (hp <= 0f) {
            if (!deathShifted) {
                y -= 0f;
                x -= 32f;
                updateBoundsFromFrame();
                deathShifted = true;
            }
            deadStateTime += delta;
            currentFrame = deadAnimation.getKeyFrame(deadStateTime, false);
        }

        wasOnGround = isOnGround;
    }

    public void jump() {
        if (isOnGround) {
            velocityY = jumpPower;
            isOnGround = false;
            jumpStateTime = 0f;
        }
    }

    public void takeDamage(int amount) {
        if (amount <= 0) return;
        hp -= amount;
        hitPlayerSound.play();
        if (hp < 0) hp = 0;
    }

    public void heal(int amount) {
        if (amount <= 0) return;
        hp += amount;
        if (hp > maxHp) hp = maxHp;
    }

    public void clampPosition(float minX, float maxX) {
        if (x < minX) x = minX;
        if (x > maxX) x = maxX;
    }

    public void render(SpriteBatch batch) {
        if (currentFrame == null) return;

        TextureRegion drawFrame = new TextureRegion(currentFrame);

        boolean shouldFlip = !facingRight;
        if (drawFrame.isFlipX() != shouldFlip) {
            drawFrame.flip(true, false);
        }

        float spriteW = drawFrame.getRegionWidth() * scale;
        float spriteH = drawFrame.getRegionHeight() * scale;

        float drawY = y - colliderOffsetY;

        float drawX;

        if (shouldFlip) {
            drawX = x + getWidth() - spriteW;
        } else {
            drawX = x;
        }

        batch.draw(drawFrame, drawX, drawY - 15f, spriteW, spriteH);
        if (y <= 0) {
            hp = 0;
        }
    }

    public void dispose() {
        if (runTex != null) runTex.dispose();
        if (idleTex != null) idleTex.dispose();
        if (jumpTex != null) jumpTex.dispose();
        if (attackTex != null) attackTex.dispose();
        if (deadTex != null) deadTex.dispose();
        if (hitPlayerSound != null) hitPlayerSound.dispose();
    }
}
