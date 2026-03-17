package com.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class Bee {
    private float x, y;
    private final float scale = 4f;
    private float hitTimer = 0f;
    private float hitDuration = 0.05f * 4f;
    private boolean hitAnimationBee;
    private float walkSpeed;
    private float attackSpeed;
    private Animation<TextureRegion> runAnimation;
    private Animation<TextureRegion> idleAnimation;
    private Animation<TextureRegion> walkAnimation;
    private Animation<TextureRegion> hitAnimation;
    private TextureRegion currentFrame;
    private float animTime = 0f;
    private final Rectangle bounds;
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
    private float COLLIDER_WIDTH_FACTOR = 0.6f;
    private float COLLIDER_HEIGHT_FACTOR = 0.6f;
    private int contactDamage;
    private int attackDamage;
    private float chargeTimer = 0f;
    private boolean isCharging = false;
    private boolean facingRight = true;
    private boolean chargeDealtDamage = false;
    private boolean hasPatrolBounds = false;
    private float attackRange = 50f;
    private float chargeDuration = 0.8f;
    private float contactCooldown = 1.3f;
    private float contactTimer = 0f;
    private float chargeDirection = 1f;
    private float sleepTimerMonsters = 2f;
    private float patrolMinX = Float.NEGATIVE_INFINITY;
    private float patrolMaxX = Float.POSITIVE_INFINITY;
    private float patrolMinY = Float.NEGATIVE_INFINITY;
    private float patrolMaxY = Float.POSITIVE_INFINITY;
    private float attackBeeSoundTimer = 0f;
    private float attackBeeSoundCooldown = 2f;
    private Texture walkTex;
    private Texture runTex;
    private Texture idleTex;
    private Texture hitTex;
    private Sound hitBeeSound;
    private Sound attackBeeSound;
    public Bee(float startX,
                 float startY,
                 String textureFolder,
                 int maxHp,
                 int contactDamage,
                 int attackDamage,
                 float walkSpeed,
                 float attackSpeed,
               boolean hitAnimationBee
    ) {

        this.x = startX;
        this.y = startY;

        this.maxHp = maxHp;
        this.hp = maxHp;

        this.contactDamage = contactDamage;
        this.attackDamage = attackDamage;
        this.walkSpeed = walkSpeed;
        this.attackSpeed = attackSpeed;
        this.hitAnimationBee = hitAnimationBee;

        walkTex = new Texture(Gdx.files.internal(textureFolder + "/beeWalk.png"));
        runTex  = new Texture(Gdx.files.internal(textureFolder + "/beeAttack.png"));
        idleTex  = new Texture(Gdx.files.internal(textureFolder + "/beeWalk.png"));
        hitTex  = new Texture(Gdx.files.internal(textureFolder + "/beeHitWight.png"));

        hitBeeSound = Gdx.audio.newSound(Gdx.files.internal("Sound/hitBoatSound.mp3"));
        attackBeeSound = Gdx.audio.newSound(Gdx.files.internal("Sound/attackBeeSound.mp3"));

        TextureRegion[][] runFramesTmp  = TextureRegion.split(runTex, 64, 64);
        TextureRegion[][] walkFramesTmp = TextureRegion.split(walkTex, 64, 64);
        TextureRegion[][] idleFramesTmp = TextureRegion.split(idleTex, 64, 64);
        TextureRegion[][] hitFramesTmp  = TextureRegion.split(hitTex, 64, 64);

        TextureRegion[] runFrames  = new TextureRegion[runFramesTmp[0].length];
        TextureRegion[] walkFrames = new TextureRegion[walkFramesTmp[0].length];
        TextureRegion[] idleFrames = new TextureRegion[idleFramesTmp[0].length];
        TextureRegion[] hitFrames  = new TextureRegion[hitFramesTmp[0].length];

        System.arraycopy(runFramesTmp[0], 0, runFrames, 0, runFrames.length);
        System.arraycopy(walkFramesTmp[0], 0, walkFrames, 0, walkFrames.length);
        System.arraycopy(idleFramesTmp[0], 0, idleFrames, 0, idleFrames.length);
        System.arraycopy(hitFramesTmp[0], 0, hitFrames, 0, hitFrames.length);

        runAnimation  = new Animation<>(0.06f, runFrames);
        walkAnimation = new Animation<>(0.1f, walkFrames);
        idleAnimation = new Animation<>(0.2f, idleFrames);
        hitAnimation  = new Animation<>(0.05f, hitFrames);

        currentFrame = idleFrames[0];
        TextureRegion base = idleFrames[0];
        baseSpriteW = base.getRegionWidth() * scale;
        baseSpriteH = base.getRegionHeight() * scale;

        colliderW = baseSpriteW * COLLIDER_WIDTH_FACTOR;
        colliderH = baseSpriteH * COLLIDER_HEIGHT_FACTOR;
        colliderOffsetY = (baseSpriteH - colliderH) / 2f;

        float bx = x + (baseSpriteW - colliderW) / 2f;
        float by = y + colliderOffsetY;

        bounds = new Rectangle(bx + 50, by - 40, colliderW, colliderH);
        currentFrame = base;
    }
    public Bee(float startX,
                 float startY,
                 String textureFolder,
                 int maxHp,
                 int contactDamage,
                 int attackDamage,
                 float walkSpeed,
                 float attackSpeed,
                 float patrolMinX,
                 float patrolMaxX,
                 float patrolMaxY,
                 float patrolMinY,
                 boolean hitAnimationBee) {

        this(startX, startY, textureFolder, maxHp, contactDamage, attackDamage, walkSpeed, attackSpeed, hitAnimationBee);

        this.hasPatrolBounds = true;
        this.patrolMinX = patrolMinX;
        this.patrolMaxX = patrolMaxX;
        this.patrolMinY = patrolMinY;
        this.patrolMaxY = patrolMaxY;

        if (this.x < patrolMinX) this.x = patrolMinX;
        if (this.x > patrolMaxX) this.x = patrolMaxX;
        if (this.y > patrolMinY) this.y = patrolMinY;
        if (this.y > patrolMaxY) this.y = patrolMaxY;
        bounds.setPosition(this.x + 50, this.y);
    }
    public Rectangle getBounds() { return bounds; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public void setHp(int hp) {
        this.hp = hp;
    }
    public void setHitAnimationBee(boolean v) {
        this.hitAnimationBee = v;
        if (v) {
            hitTimer = 0f;
        }
    }
    public void takeDamage(int amount) {
        if (amount <= 0) return;
        hitBeeSound.play();
        hp -= amount;
        currentFrame = hitAnimation.getKeyFrame(animTime, true);
    }
    public boolean isAlive() { return hp > 0; }

    public void update(float delta, Player player, Array<Rectangle> collisionRects) {
        attackTimer -= delta; if (attackTimer < 0f) attackTimer = 0f;
        contactTimer -= delta; if (contactTimer < 0f) contactTimer = 0f;
        attackBeeSoundTimer -= delta; if (attackBeeSoundTimer < 0f) attackBeeSoundTimer = 0f;

        if (!player.isAlive() || !this.isAlive()) {
            updateAnimationState(false, delta, false);
            return;
        }
        if (hitAnimationBee) {
            hitTimer += delta;
            if (hitTimer >= hitDuration) {
                hitAnimationBee = false;
            }
        }
        float dx = player.getX() - this.x;
        float dy = player.getY() - this.y;
        float distX = Math.abs(dx);
        boolean inAggro = distX <= aggroRange;

        if (isCharging) {
            if (attackBeeSoundTimer <= 0f) {
                attackBeeSoundTimer = attackBeeSoundCooldown;
                attackBeeSound.play();
            }
            float mv = attackSpeed * delta;
            x += chargeDirection * mv;

            chargeTimer -= delta;

            if (!chargeDealtDamage && Math.abs(player.getX() - this.x) <= attackRange) {
                Rectangle pRect = player.getBounds();

                float playerTop = pRect.y + pRect.height;
                float playerBottom = pRect.y;
                float beeTop = this.bounds.y + this.bounds.height;
                float beeBottom = this.bounds.y;

                float tol = this.bounds.height * 0.25f;

                boolean verticalOverlap = (playerTop >= beeBottom + tol) && (playerBottom <= beeTop - tol);

                if (verticalOverlap) {
                    player.takeDamage(attackDamage);
                    chargeDealtDamage = true;
                }
            }

            if (chargeTimer <= 0f) {
                isCharging = false;
                chargeDealtDamage = false;
                attackTimer = attackCooldown;
            }

            updateAnimationState(true, delta, true);

        } else if (inAggro) {
            monsterTimer += delta;
            if (monsterTimer >= sleepTimerMonsters) {
                float mv = walkSpeed * delta;
                if (dx > 0) { x += mv; facingRight = true;}
                else        { x -= mv; facingRight = false;}

                if (dy > 0) {
                    y += mv;
                } else {
                    y -= mv;
                }

                if (attackTimer <= 0f) {
                    isCharging = true;
                    chargeTimer = chargeDuration;
                    chargeDealtDamage = false;

                    chargeDirection = (dx > 0) ? 1f : -1f;
                    facingRight = chargeDirection > 0;
                }

                updateAnimationState(true, delta, false);

                Rectangle pRect = player.getBounds();
                if (bounds.overlaps(pRect)) {
                    boolean falling = player.getVelocityY() < 0f;
                    boolean aboveEnough = pRect.y > (this.bounds.y + this.bounds.height * 0.45f);
                    if (!(falling && aboveEnough)) {
                        if (contactTimer <= 0f) {
                            player.takeDamage(contactDamage);
                            contactTimer = contactCooldown;
                        }
                    }
                }
            }

        } else {
            updateAnimationState(false, delta, false);
        }
        bounds.setPosition(x + 50, y);

        for (Rectangle rect : collisionRects) {
            if (bounds.overlaps(rect)) {
                if (bounds.y <= rect.y + rect.height && bounds.y + bounds.height >= rect.y) {
                    bounds.y = rect.y + rect.height;
                    this.y = bounds.y;
                }
            }
        }

        if (hasPatrolBounds) {
            if (x < patrolMinX) {
                x = patrolMinX;
                if (isCharging) {
                    isCharging = false;
                    chargeDealtDamage = false;
                    attackTimer = attackCooldown;
                }
                facingRight = true;
                bounds.setPosition(x + 50, y - 40);
            } else if (x > patrolMaxX) {
                x = patrolMaxX;
                if (isCharging) {
                    isCharging = false;
                    chargeDealtDamage = false;
                    attackTimer = attackCooldown;
                }
                facingRight = false;
                bounds.setPosition(x + 50, y - 40);
            }
        }

        bounds.setPosition(x + 50, y - 40);
    }

    private void updateAnimationState(boolean isMoving, float delta, boolean isChargingNow) {
        animTime += delta;
        if (isChargingNow) currentFrame = runAnimation.getKeyFrame(animTime, true);
        else if (isMoving) currentFrame = walkAnimation.getKeyFrame(animTime, true);
        else currentFrame = idleAnimation.getKeyFrame(animTime, true);
        if (hitAnimationBee) currentFrame = hitAnimation.getKeyFrame(animTime, true);
    }

    public void render(SpriteBatch batch) {
        TextureRegion frame = new TextureRegion(currentFrame);
        if (!facingRight && frame.isFlipX()) frame.flip(true, false);
        if (facingRight && !frame.isFlipX()) frame.flip(true, false);

        float drawY = y + bounds.height - (frame.getRegionHeight() * scale);

        batch.draw(frame,
            x,
            drawY,
            frame.getRegionWidth() * scale,
            frame.getRegionHeight() * scale);
    }

    public void clampPosition(float minX, float maxX) {
        if (x < minX) x = minX;
        if (x > maxX) x = maxX;
        bounds.setPosition(x + 50, y - 40);
    }

    public void dispose() {
        if (walkTex != null) walkTex.dispose();
        if (runTex  != null) runTex.dispose();
        if (idleTex != null) idleTex.dispose();
        if (hitTex  != null) hitTex.dispose();
        if (hitBeeSound != null) hitBeeSound.dispose();
        if (attackBeeSound != null) attackBeeSound.dispose();
    }
}
