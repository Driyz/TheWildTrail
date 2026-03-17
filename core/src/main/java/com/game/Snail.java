package com.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class Snail {
    private float x, y;
    private final float scale = 4f;
    private float walkSpeed;
    private float attackSpeed;
    private Animation<TextureRegion> runAnimation;
    private Animation<TextureRegion> idleAnimation;
    private Animation<TextureRegion> walkAnimation;
    private Animation<TextureRegion> hitAnimation;
    private Animation<TextureRegion> deadAnimation;
    private TextureRegion currentFrame;
    private float animTime = 0f;
    private boolean facingRight = true;
    private final Rectangle bounds;
    private float hitTimer = 0f;
    private float hitDuration = 0.15f;
    private int maxHp;
    private int hp;
    private float aggroRange = 950f;
    private float attackCooldown = 4f;
    private float attackTimer = 0f;
    private float monsterTimer;
    private float baseSpriteW;
    private float baseSpriteH;
    private float colliderW;
    private float colliderH;
    private float colliderOffsetY;
    private float COLLIDER_WIDTH_FACTOR = 0.8f;
    private float COLLIDER_HEIGHT_FACTOR = 0.8f;
    private int contactDamage;
    private int attackDamage;
    private boolean isCharging = false;
    private float chargeTimer = 0f;
    private boolean chargeDealtDamage = false;
    private boolean deadAnimationSnail = false;
    private boolean hitAnimationSnail = false;
    private float attackRange = 50f;
    private float chargeDuration = 0.8f;
    private float contactCooldown = 1.3f;
    private float contactTimer = 0f;
    private float sleepTimerMonsters = 2f;
    private float attackBeeSnailTimer = 0f;
    private float attackBeeSnailCooldown = 2f;
    private float chargeDirection = 1f;
    private boolean hasPatrolBounds = false;
    private float patrolMinX = Float.NEGATIVE_INFINITY;
    private float patrolMaxX = Float.POSITIVE_INFINITY;
    private Texture walkTex;
    private Texture runTex;
    private Texture idleTex;
    private Texture hitTex;
    private Texture deadTex;
    private Sound hitSnailSound;
    private Sound attackSnailSound;
    private Sound deadSnailSound;

    public Snail(float startX, float startY, String textureFolder, int maxHp, int contactDamage, int attackDamage, float walkSpeed, float attackSpeed, boolean deadAnimationSnail, boolean hitAnimationSnail) {
        this.x = startX;
        this.y = startY;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.contactDamage = contactDamage;
        this.attackDamage = attackDamage;
        this.walkSpeed = walkSpeed;
        this.attackSpeed = attackSpeed;

        walkTex = new Texture(Gdx.files.internal(textureFolder + "/walkSnail.png"));
        runTex  = new Texture(Gdx.files.internal(textureFolder + "/HideSnail.png"));
        idleTex  = new Texture(Gdx.files.internal(textureFolder + "/idleSnail.png"));
        hitTex  = new Texture(Gdx.files.internal(textureFolder + "/hitSnail.png"));
        deadTex = new Texture(Gdx.files.internal(textureFolder + "/DeadSnail.png"));

        hitSnailSound = Gdx.audio.newSound(Gdx.files.internal("Sound/hitBoatSound.mp3"));
        attackSnailSound = Gdx.audio.newSound(Gdx.files.internal("Sound/attackSnailSound.mp3"));
        deadSnailSound = Gdx.audio.newSound(Gdx.files.internal("Sound/deadSnailSound.mp3"));

        TextureRegion[][] runFramesTmp  = TextureRegion.split(runTex, 48, 32);
        TextureRegion[][] walkFramesTmp = TextureRegion.split(walkTex, 48, 32);
        TextureRegion[][] idleFramesTmp = TextureRegion.split(idleTex, 48, 32);
        TextureRegion[][] hitFramesTmp  = TextureRegion.split(hitTex, 48, 32);
        TextureRegion[][] deadFramesTmp = TextureRegion.split(deadTex, 48, 32);

        runAnimation  = new Animation<>(0.1f, runFramesTmp[0]);
        walkAnimation = new Animation<>(0.10f, walkFramesTmp[0]);
        idleAnimation = new Animation<>(0.12f, idleFramesTmp[0]);
        hitAnimation  = new Animation<>(0.06f, hitFramesTmp[0]);
        deadAnimation = new Animation<>(0.15f, deadFramesTmp[0]);

        TextureRegion base = idleFramesTmp[0][0];
        baseSpriteW = base.getRegionWidth() * scale;
        baseSpriteH = base.getRegionHeight() * scale;
        colliderW = baseSpriteW * COLLIDER_WIDTH_FACTOR;
        colliderH = baseSpriteH * COLLIDER_HEIGHT_FACTOR;
        colliderOffsetY = (baseSpriteH - colliderH) / 2f;
        bounds = new Rectangle(x + (baseSpriteW - colliderW) / 2f, y + colliderOffsetY, colliderW, colliderH);
        currentFrame = base;
    }

    public Snail(float startX, float startY, String textureFolder, int maxHp, int contactDamage, int attackDamage, float walkSpeed, float attackSpeed, float patrolMinX, float patrolMaxX, boolean deadAnimationSnail, boolean hitAnimationSnail) {
        this(startX, startY, textureFolder, maxHp, contactDamage, attackDamage, walkSpeed, attackSpeed, deadAnimationSnail, hitAnimationSnail);
        this.hasPatrolBounds = true;
        this.patrolMinX = patrolMinX;
        this.patrolMaxX = patrolMaxX;
        if (this.x < patrolMinX) this.x = patrolMinX;
        if (this.x > patrolMaxX) this.x = patrolMaxX;
        bounds.setPosition(this.x, this.y);
    }

    public Rectangle getBounds() { return bounds; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public void setHp(int hp) { this.hp = hp; }

    public void takeDamage(int amount) {
        if (amount <= 0 || hp <= 0) return;
        hp -= amount;
        if (hp <= 0) {
            hp = 0;
            deadAnimationSnail = true;
            animTime = 0f;
            if (deadSnailSound != null) deadSnailSound.play();
        } else {
            hitAnimationSnail = true;
            hitTimer = 0f;
            if (hitSnailSound != null) hitSnailSound.play();
        }
    }

    public boolean isDeadAnimationFinished() {
        return deadAnimationSnail && deadAnimation.isAnimationFinished(animTime);
    }

    public boolean isAlive() { return hp > 0; }

    public void update(float delta, Player player, Array<Rectangle> collisionRects) {
        if (hp <= 0) {
            animTime += delta;
            currentFrame = deadAnimation.getKeyFrame(animTime, false);
            return;
        }

        attackTimer -= delta; if (attackTimer < 0f) attackTimer = 0f;
        contactTimer -= delta; if (contactTimer < 0f) contactTimer = 0f;
        attackBeeSnailTimer -= delta; if (attackBeeSnailTimer < 0f) attackBeeSnailTimer = 0f;

        float dx = player.getX() - this.x;
        float distX = Math.abs(dx);
        boolean inAggro = distX <= aggroRange;

        if (isCharging) {
            if (attackBeeSnailTimer <= 0f) {
                attackBeeSnailTimer = attackBeeSnailCooldown;
                if (attackSnailSound != null) attackSnailSound.play();
            }
            x += chargeDirection * attackSpeed * delta;
            chargeTimer -= delta;
            if (!chargeDealtDamage && Math.abs(player.getX() - this.x) <= attackRange) {
                if (player.getBounds().y <= bounds.y + bounds.height * 0.75f) {
                    player.takeDamage(attackDamage);
                    chargeDealtDamage = true;
                }
            }
            if (chargeTimer <= 0f) { isCharging = false; attackTimer = attackCooldown; }
            updateAnimationState(true, delta, true);
        } else if (inAggro) {
            monsterTimer += delta;
            if (monsterTimer >= sleepTimerMonsters) {
                float mv = walkSpeed * delta;
                if (dx > 0) { x += mv; facingRight = true; }
                else { x -= mv; facingRight = false; }
                if (attackTimer <= 0f) {
                    isCharging = true; chargeTimer = chargeDuration; chargeDealtDamage = false;
                    chargeDirection = (dx > 0) ? 1f : -1f; facingRight = chargeDirection > 0;
                }
                updateAnimationState(true, delta, false);
                if (bounds.overlaps(player.getBounds()) && contactTimer <= 0f) {
                    player.takeDamage(contactDamage);
                    contactTimer = contactCooldown;
                }
            }
        } else {
            updateAnimationState(false, delta, false);
        }

        if (hitAnimationSnail) {
            hitTimer += delta;
            if (hitTimer >= hitDuration) hitAnimationSnail = false;
        }

        for (Rectangle rect : collisionRects) {
            if (bounds.overlaps(rect)) {
                if (bounds.y <= rect.y + rect.height) {
                    y = rect.y + rect.height;
                }
            }
        }

        if (hasPatrolBounds) {
            if (x < patrolMinX) { x = patrolMinX; isCharging = false; facingRight = true; }
            else if (x > patrolMaxX) { x = patrolMaxX; isCharging = false; facingRight = false; }
        }
        bounds.setPosition(x + 20, y - 30);
    }

    private void updateAnimationState(boolean isMoving, float delta, boolean isChargingNow) {
        animTime += delta;
        if (hitAnimationSnail) {
            currentFrame = hitAnimation.getKeyFrame(animTime, false);
        } else if (isChargingNow) {
            currentFrame = runAnimation.getKeyFrame(animTime, true);
        } else if (isMoving) {
            currentFrame = walkAnimation.getKeyFrame(animTime, true);
        } else {
            currentFrame = idleAnimation.getKeyFrame(animTime, true);
        }
    }

    public void render(SpriteBatch batch) {
        TextureRegion frame = new TextureRegion(currentFrame);
        if (!facingRight && frame.isFlipX()) frame.flip(true, false);
        if (facingRight && !frame.isFlipX()) frame.flip(true, false);
        float drawY = y + bounds.height - (frame.getRegionHeight() * scale);
        batch.draw(frame, x, drawY, frame.getRegionWidth() * scale, frame.getRegionHeight() * scale);
    }

    public void dispose() {
        if (walkTex != null) walkTex.dispose();
        if (runTex != null) runTex.dispose();
        if (idleTex != null) idleTex.dispose();
        if (hitTex != null) hitTex.dispose();
        if (deadTex != null) deadTex.dispose();
        if (hitSnailSound != null) hitSnailSound.dispose();
        if (attackSnailSound != null) attackSnailSound.dispose();
        if (deadSnailSound != null) deadSnailSound.dispose();
    }

    public void setDeadAnimationSnail(boolean v) {
        if (v && !this.deadAnimationSnail) {
            this.deadAnimationSnail = true;
            this.animTime = 0f;
            this.hitAnimationSnail = false;
        }
    }

    public void setHitAnimationSnail(boolean value) {
        if (hp > 0) {
            this.hitAnimationSnail = value;
            if (value) hitTimer = 0f;
        }
    }
}
