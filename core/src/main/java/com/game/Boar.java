package com.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class Boar {
    private float x, y;
    private final float scale = 4f;
    private float walkSpeed;
    private float attackSpeed;
    private Animation<TextureRegion> runAnimation;
    private Animation<TextureRegion> idleAnimation;
    private Animation<TextureRegion> walkAnimation;
    private Animation<TextureRegion> hitAnimation;
    private TextureRegion currentFrame;
    private float animTime = 0f;
    private float chargeDirection = 1f;
    private boolean hitAnimationBoar = false;
    private boolean facingRight = true;
    private final Rectangle bounds;
    private float hitDuration = 0.08f * 4;
    private int maxHp;
    private int hp;
    private float aggroRange = 950f;
    private float attackCooldown = 4f;
    private float attackTimer = 0f;
    private float monsterTimer;
    private float hitTimer = 0f;
    private int contactDamage;
    private int attackDamage;
    private boolean isCharging = false;
    private float chargeTimer = 0f;
    private float attackSoundTimer = 0f;
    private float attackSoundCooldown = 1f;
    private boolean chargeDealtDamage = false;
    private float attackRange = 50f;
    private float chargeDuration = 0.8f;
    private float contactCooldown = 1.3f;
    private float contactTimer = 0f;
    private float sleepTimerMonsters = 1f;
    private boolean hasPatrolBounds = false;
    private float patrolMinX = Float.NEGATIVE_INFINITY;
    private float patrolMaxX = Float.POSITIVE_INFINITY;
    private Texture walkTex;
    private Texture runTex;
    private Texture idleTex;
    private Texture hitTex;
    private Sound attackBoar;
    private Sound hitBoarSound;
    public Boar(float startX,
                float startY,
                String textureFolder,
                int maxHp,
                int contactDamage,
                int attackDamage,
                float walkSpeed,
                float attackSpeed) {

        this.x = startX;
        this.y = startY;

        this.maxHp = maxHp;
        this.hp = maxHp;

        this.contactDamage = contactDamage;
        this.attackDamage = attackDamage;
        this.walkSpeed = walkSpeed;
        this.attackSpeed = attackSpeed;

        walkTex = new Texture(Gdx.files.internal(textureFolder + "/Walk/walkBoar.png"));
        runTex  = new Texture(Gdx.files.internal(textureFolder + "/Run/runBoar.png"));
        idleTex = new Texture(Gdx.files.internal(textureFolder + "/Idle/idleBoar.png"));
        hitTex  = new Texture(Gdx.files.internal(textureFolder + "/Hit/hitBoar.png"));

        attackBoar = Gdx.audio.newSound(Gdx.files.internal("Sound/attackBoar.mp3"));
        hitBoarSound = Gdx.audio.newSound(Gdx.files.internal("Sound/hitBoatSound.mp3"));

        TextureRegion[][] runFramesTmp  = TextureRegion.split(runTex, 48, 32);
        TextureRegion[][] walkFramesTmp = TextureRegion.split(walkTex, 48, 32);
        TextureRegion[][] idleFramesTmp = TextureRegion.split(idleTex, 48, 32);
        TextureRegion[][] hitFramesTmp  = TextureRegion.split(hitTex, 48, 32);

        TextureRegion[] runFrames  = new TextureRegion[runFramesTmp[0].length];
        TextureRegion[] walkFrames = new TextureRegion[walkFramesTmp[0].length];
        TextureRegion[] idleFrames = new TextureRegion[idleFramesTmp[0].length];
        TextureRegion[] hitFrames  = new TextureRegion[hitFramesTmp[0].length];

        System.arraycopy(runFramesTmp[0], 0, runFrames, 0, runFrames.length);
        System.arraycopy(walkFramesTmp[0], 0, walkFrames, 0, walkFrames.length);
        System.arraycopy(idleFramesTmp[0], 0, idleFrames, 0, idleFrames.length);
        System.arraycopy(hitFramesTmp[0], 0, hitFrames, 0, hitFrames.length);

        runAnimation  = new Animation<>(0.06f, runFrames);
        walkAnimation = new Animation<>(0.10f, walkFrames);
        idleAnimation = new Animation<>(0.12f, idleFrames);
        hitAnimation  = new Animation<>(0.08f, hitFrames);

        currentFrame = idleFrames[0];

        bounds = new Rectangle(x, y, 48 * scale, 32 * scale);
    }
    public Boar(float startX,
                float startY,
                String textureFolder,
                int maxHp,
                int contactDamage,
                int attackDamage,
                float walkSpeed,
                float attackSpeed,
                float patrolMinX,
                float patrolMaxX) {

        this(startX, startY, textureFolder, maxHp, contactDamage, attackDamage, walkSpeed, attackSpeed);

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
    public void setHp(int hp) {
        this.hp = hp;
    }
    public void setHitAnimationBoar(boolean v) {
        if (v) {
            this.animTime = 0f;
            this.hitAnimationBoar = true;
        }
    }

    public void takeDamage(int amount) {
        if (amount <= 0) return;
        hp -= amount;
        hitBoarSound.play();
        currentFrame = hitAnimation.getKeyFrame(animTime, true);
    }

    public boolean isAlive() { return hp > 0; }

    public void update(float delta, Player player, Array<Rectangle> collisionRects) {
        attackTimer -= delta; if (attackTimer < 0f) attackTimer = 0f;
        contactTimer -= delta; if (contactTimer < 0f) contactTimer = 0f;
        attackSoundTimer -= delta; if (attackSoundTimer < 0f) attackSoundTimer = 0f;

        if (!player.isAlive() || !this.isAlive()) {
            updateAnimationState(false, delta, false);
            return;
        }
        if (hitAnimationBoar) {
            hitTimer += delta;
            if (hitTimer >= hitDuration) {
                hitAnimationBoar = false;
                hitTimer = 0f;
            }
        }
        float dx = player.getX() - this.x;
        float distX = Math.abs(dx);
        boolean inAggro = distX <= aggroRange;

        if (isCharging) {
            float mv = attackSpeed * delta;
            x += chargeDirection * mv;
            if (attackSoundTimer <= 0f) {
                attackSoundTimer = attackSoundCooldown;
                attackBoar.play();
            }
            chargeTimer -= delta;

            if (!chargeDealtDamage && Math.abs(player.getX() - this.x) <= attackRange) {
                Rectangle pRect = player.getBounds();
                float playerBottom = pRect.y;
                float boarTop = this.bounds.y + this.bounds.height;
                float verticalTolerance = this.bounds.height * 0.25f;
                if (playerBottom <= boarTop - verticalTolerance) {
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
                if (dx > 0) {
                    x += mv;
                    facingRight = true;
                }
                else {
                    x -= mv;
                    facingRight = false;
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

        bounds.setPosition(x, y);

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
                bounds.setPosition(x, y);
            } else if (x > patrolMaxX) {
                x = patrolMaxX;
                if (isCharging) {
                    isCharging = false;
                    chargeDealtDamage = false;
                    attackTimer = attackCooldown;
                }
                facingRight = false;
                bounds.setPosition(x, y);
            }
        }

        bounds.setPosition(x, y);
    }

    private void updateAnimationState(boolean isMoving, float delta, boolean isChargingNow) {
        animTime += delta;
        if (hitAnimationBoar) {
            currentFrame = hitAnimation.getKeyFrame(animTime, false);
            return;
        }
        if (isChargingNow) currentFrame = runAnimation.getKeyFrame(animTime, true);
        else if (isMoving) currentFrame = walkAnimation.getKeyFrame(animTime, true);
        else currentFrame = idleAnimation.getKeyFrame(animTime, true);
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
        bounds.setPosition(x, y);
    }

    public void dispose() {
        if (walkTex != null) walkTex.dispose();
        if (runTex  != null) runTex.dispose();
        if (idleTex != null) idleTex.dispose();
        if (hitTex  != null) hitTex.dispose();
    }
}
