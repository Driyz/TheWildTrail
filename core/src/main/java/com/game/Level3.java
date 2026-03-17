package com.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.Application;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class Level3 implements Screen {
    private OrthographicCamera camera;
    private final androidGame game;
    private SpriteBatch batch;
    private Player player;
    private TiledMap map;
    private float contactTimer = 0f;
    private OrthogonalTiledMapRenderer mapRenderer;
    private Array<Rectangle> collisionRectangles;
    private Array<Polygon> collisionPolygons;
    private Array<Rectangle> collisionRectanglesStop;
    private Array<Rectangle> collisionRectanglesStopY;
    private Array<Rectangle> thornsRectangles;
    private Animation<TextureRegion> portalAnimation;
    private float worldWidth;
    private float worldHeight;
    private float minX = 0;
    private float maxX;
    private final float worldScale = 4f;
    private Texture pixel;
    private BitmapFont font;
    private OrthographicCamera hudCamera;
    private float playerHurtTimer = 0f;
    private Rectangle attackRect = new Rectangle();
    private float attackCooldown = 0.35f;
    private float contactCooldownThorns = 0.5f;
    private float attackTimer = 0f;
    private final int meleeDamage = 20;
    private Array<Snail> snails;
    private Array<Bee> bees;
    private Array<Minotaur> minotaurs;
    private boolean gameOverStarted = false;
    private float gameOverTimer = 0f;
    private float portalX = 107 * 16 * 4f;
    private float portalY = 50f;
    private float portalTargetHeight = 60f * 4;
    private final float GAME_OVER_DELAY = 0.9f;
    private ShapeRenderer debugSR;
    private boolean debugDraw = false;
    private boolean winTriggered = false;
    private boolean level2GameOver = false;
    private Texture portal;
    private Texture hpMinotaur;
    private Texture minotaur;
    private float portalStateTime;
    private float runSoundTimer = 0f;
    private float runSoundCooldown = 0.33f;
    private float cameraMinX;
    private float cameraMaxX;
    private Sound runDirt;
    private Sound sword;
    private Sound jump;
    private Sound death;
    private Sound portalSound;
    private Sound hitPlayerSound;
    private Sound deadBee;
    private Sound deadSnailSound;
    private Music beeMusic;
    private Music woodMusic;
    private Stage uiStage;
    private boolean leftPressed = false;
    private boolean rightPressed = false;
    private boolean aBtnPressed = false;
    private boolean enterPressed = false;

    public Level3(androidGame game) {
        this.game = game;
        create();
    }

    public void create() {
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 1920, 1080);
        batch = new SpriteBatch();
        debugSR = new ShapeRenderer();

        map = new TmxMapLoader().load("level3/level3.tmx");
        portal = new Texture("level1/portal.png");
        hpMinotaur = new Texture("Minotaur/hpMinotaur/hpMinotaur.png");
        minotaur = new Texture("Minotaur/hpMinotaur/Minotaur.png");

        portal.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        TextureRegion[][] portalFramesTmx = TextureRegion.split(portal, 308, 258);
        TextureRegion[] portalFrames = new TextureRegion[5];
        for (int i = 0; i < portalFrames.length; i++) portalFrames[i] = portalFramesTmx[0][i];
        portalAnimation = new Animation<>(0.3f, portalFrames);

        runDirt = Gdx.audio.newSound(Gdx.files.internal("Sound/walkLevel2Sound.ogg"));
        sword = Gdx.audio.newSound(Gdx.files.internal("Sound/sword.mp3"));
        jump = Gdx.audio.newSound(Gdx.files.internal("Sound/jump.mp3"));
        death = Gdx.audio.newSound(Gdx.files.internal("Sound/death.mp3"));
        portalSound = Gdx.audio.newSound(Gdx.files.internal("Sound/portalSound.mp3"));
        hitPlayerSound = Gdx.audio.newSound(Gdx.files.internal("Sound/hitPlayerSound.mp3"));
        beeMusic = Gdx.audio.newMusic(Gdx.files.internal("Sound/Boss.mp3"));
        woodMusic = Gdx.audio.newMusic(Gdx.files.internal("Sound/woodMusic.mp3"));
        woodMusic.setLooping(true);
        woodMusic.play();
        deadBee = Gdx.audio.newSound(Gdx.files.internal("Sound/DeadMinotaur.mp3"));

        mapRenderer = new OrthogonalTiledMapRenderer(map, worldScale);
        player = new Player(100, 3000);

        snails = new Array<>();
        bees = new Array<>();
        minotaurs = new Array<>();
        player.setMaxHp(200);
        player.setHp(200f);

        minotaurs.add(new Minotaur(1380 * 4f,
            145,
            "Minotaur",
            600,
            40,
            100,
            180f,
            1800f,
            1380 * 4f - 28f * 16 * 4,
            1380 * 4f + 15f * 16 * 4
            ));

        collisionRectangles = new Array<>();
        collisionPolygons = new Array<>();
        collisionRectanglesStop = new Array<>();
        collisionRectanglesStopY = new Array<>();
        thornsRectangles = new Array<>();

        loadMapLayers();
        int mapWidth = map.getProperties().get("width", Integer.class);
        int tileWidth = map.getProperties().get("tilewidth", Integer.class);
        worldWidth = mapWidth * tileWidth * worldScale;
        maxX = 47 * 16 * 4;

        int mapHeight = map.getProperties().get("height", Integer.class);
        int tileHeight = map.getProperties().get("tileheight", Integer.class);
        worldHeight = mapHeight * tileHeight * worldScale;

        hudCamera = new OrthographicCamera();
        hudCamera.setToOrtho(false, 1920, 1080);

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(1, 1, 1, 1);
        pixmap.fill();
        pixel = new Texture(pixmap);
        pixmap.dispose();

        font = new BitmapFont();
        font.getData().setScale(2f);

        if (Gdx.app.getType() == Application.ApplicationType.Android) {
            createMobileControls();
        }

        cameraMinX = camera.viewportWidth / 2f;
        cameraMaxX = 36 * 16 * 4f;
    }

    private void loadMapLayers() {
        MapLayer polygonLayer = map.getLayers().get("polygon");
        if (polygonLayer != null) {
            for (MapObject object : polygonLayer.getObjects()) {
                if (object instanceof RectangleMapObject) {
                    Rectangle rect = ((RectangleMapObject) object).getRectangle();
                    rect.set(rect.x * worldScale, rect.y * worldScale, rect.width * worldScale, rect.height * worldScale);
                    collisionRectangles.add(rect);
                }
                if (object instanceof PolygonMapObject) {
                    Polygon polygon = ((PolygonMapObject) object).getPolygon();
                    polygon.setPosition(polygon.getX() * worldScale, polygon.getY() * worldScale);
                    polygon.setScale(worldScale, worldScale);
                    collisionPolygons.add(polygon);
                }
            }
        }

        MapLayer groundLayer = map.getLayers().get("blockCollision");
        if (groundLayer != null) {
            for (MapObject object : groundLayer.getObjects()) {
                if (object instanceof RectangleMapObject) {
                    Rectangle rect = ((RectangleMapObject) object).getRectangle();
                    rect.set(rect.x * worldScale, rect.y * worldScale, rect.width * worldScale, rect.height * worldScale);
                    collisionRectangles.add(rect);
                }
            }
        }

        MapLayer stopLayer = map.getLayers().get("stopCollision");
        if (stopLayer != null) {
            for (MapObject object : stopLayer.getObjects()) {
                if (object instanceof RectangleMapObject) {
                    Rectangle rect = ((RectangleMapObject) object).getRectangle();
                    rect.set(rect.x * worldScale, rect.y * worldScale, rect.width * worldScale, rect.height * worldScale);
                    collisionRectanglesStop.add(rect);
                }
            }
        }

        MapLayer stopYLayer = map.getLayers().get("stopCollisionY");
        if (stopYLayer != null) {
            for (MapObject object : stopYLayer.getObjects()) {
                if (object instanceof RectangleMapObject) {
                    Rectangle rect = ((RectangleMapObject) object).getRectangle();
                    rect.set(rect.x * worldScale, rect.y * worldScale, rect.width * worldScale, rect.height * worldScale);
                    collisionRectanglesStopY.add(rect);
                }
            }
        }

        MapLayer thornsLayer = map.getLayers().get("thorns");
        if (thornsLayer != null) {
            for (MapObject object : thornsLayer.getObjects()) {
                if (object instanceof RectangleMapObject) {
                    Rectangle rect = ((RectangleMapObject) object).getRectangle();
                    rect.set(rect.x * worldScale, rect.y * worldScale, rect.width * worldScale, rect.height * worldScale);
                    thornsRectangles.add(rect);
                }
            }
        }
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0, 0, 0, 1);

        attackTimer -= delta; if (attackTimer < 0f) attackTimer = 0f;
        playerHurtTimer -= delta; if (playerHurtTimer < 0f) playerHurtTimer = 0f;
        runSoundTimer -= delta; if (runSoundTimer < 0f) runSoundTimer = 0f;
        contactTimer -= delta; if (contactTimer < 0f) contactTimer = 0f;

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) Gdx.app.exit();

        if (gameOverStarted) {
            gameOverTimer += delta;
            player.updateAnimation(delta, false);
        } else {
            boolean isMoving = false;
            float oldX = player.getX();

            if (Gdx.input.isKeyPressed(Input.Keys.D) || rightPressed) { player.moveRight(delta); isMoving = true; }
            if (Gdx.input.isKeyPressed(Input.Keys.A) || leftPressed) { player.moveLeft(delta); isMoving = true; }

            for (Rectangle rect : collisionRectanglesStop) {
                if (player.getBounds().overlaps(rect)) {
                    player.setX(oldX);
                    player.updateBoundsFromFrame();
                    break;
                }
            }

            player.setOnGround(false);
            player.updatePhysics(delta);
            player.clampPosition(minX, maxX);
            player.setY(MathUtils.clamp(player.getY(), -200, worldHeight - player.getHeight()));

            for (Rectangle rect : collisionRectangles) {
                if (player.getBounds().overlaps(rect) && player.getVelocityY() <= 0f) {
                    player.setY(rect.y + rect.height - player.getColliderOffsetY() + 0.001f);
                    player.setVelocityY(0f);
                    player.setOnGround(true);
                    player.updateBoundsFromFrame();
                    if (isMoving && runSoundTimer <= 0f) {
                        runSoundTimer = runSoundCooldown;
                        runDirt.play();
                    }
                    break;
                }
            }

            for (Rectangle rect : collisionRectanglesStopY) {
                if (player.getBounds().overlaps(rect) && player.getVelocityY() > 0) {
                    player.setY(rect.y - player.getBounds().height - player.getColliderOffsetY() - 0.01f);
                    player.setVelocityY(0f);
                    player.updateBoundsFromFrame();
                    break;
                }
            }

            for (Rectangle rect : thornsRectangles) {
                if (player.getBounds().overlaps(rect) && contactTimer <= 0) {
                    player.takeDamage(10);
                    contactTimer = contactCooldownThorns;
                    break;
                }
            }

            handleSlopes();

            for (Minotaur b : minotaurs) b.update(delta, player, collisionRectangles);


            for (int i = minotaurs.size - 1; i >= 0; i--) {
                if (!minotaurs.get(i).isAlive()) {
                    deadBee.play();
                    minotaurs.removeIndex(i);
                }
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && player.isOnGround()) {
                jump.play();
                player.jump();
            }

            // Управление атакой и флагом анимации
            boolean attackingNow = false;
            if (Gdx.app.getType() == Application.ApplicationType.Android) {
                if (aBtnPressed) {
                    attackingNow = true;
                    if (attackTimer <= 0f) performAttack();
                }
            } else {
                if (Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
                    attackingNow = true;
                    if (attackTimer <= 0f) performAttack();
                }
            }
            player.setAttacking(attackingNow);
            player.updateAnimation(delta, isMoving);
        }

        camera.position.x = MathUtils.clamp(player.getX() + player.getWidth() / 2f, cameraMinX, cameraMaxX);
        camera.position.y = 540;
        camera.update();
        mapRenderer.setView(camera);
        mapRenderer.render();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        drawPortal(delta);

        for (Minotaur b : minotaurs) {
            b.render(batch);
        }
        player.render(batch);
        batch.end();

        if (debugDraw) {
            debugSR.setProjectionMatrix(camera.combined);
            debugSR.begin(ShapeRenderer.ShapeType.Line);
            debugSR.setColor(Color.RED);
            debugSR.rect(player.getBounds().x, player.getBounds().y, player.getBounds().width, player.getBounds().height);
            for (Minotaur b : minotaurs) {
                debugSR.setColor(Color.ORANGE);
                debugSR.rect(b.getBounds().x, b.getBounds().y, b.getBounds().width, b.getBounds().height);
            }
            for (Rectangle r : collisionRectanglesStop) debugSR.rect(r.x, r.y, r.width, r.height);
            debugSR.end();
        }

        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();
        drawPlayerHp();

        float barWidth = 676f, barHeight = 57f, barOffsetY = 8f;
        float barX = 1920 / 2f - 676 / 2f;
        float barY = 14 * 16 * 4f + 3;
        batch.setColor(0f, 0f, 0f, 0f);
        batch.draw(pixel, barX, barY, barWidth, barHeight);
        batch.setColor(0.5f, 0f, 0f, 1f);
        for (Minotaur m : minotaurs) {
            batch.draw(pixel, barX, barY, barWidth * ((float)m.getHp()/m.getMaxHp()), barHeight);
        }
        batch.setColor(1, 1, 1, 1);

        batch.draw(hpMinotaur, 1920 / 2f - 750 / 2f, 12 * 16 * 4f);
        batch.draw(minotaur, 1920 / 2f - 750 / 2f, 12 * 16 * 4f);
        batch.end();

        checkFkeys();

        if (!gameOverStarted && player.getHp() <= 0) {
            gameOverStarted = true;
            woodMusic.stop();
            beeMusic.stop();
            death.play();
        }

        handleWinCondition(delta);

        if (gameOverStarted && gameOverTimer >= GAME_OVER_DELAY) {
            triggerGameOver();
        }

        if (uiStage != null) {
            uiStage.act(delta);
            uiStage.draw();
        }
        player.setY(MathUtils.clamp(player.getY(), -200, worldHeight - player.getHeight()));

        if (player.getX() >= 2840 && player.getX() <= 2864 + 500 && player.getY() <= 6 * 16 * 4 && Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || enterPressed) {
            beeMusic.setLooping(true);
            woodMusic.stop();
            beeMusic.play();
            player.setX(1064 * 4);
            minX = 63 * 4 * 16;
            maxX = 109 * 4 * 16f;
            cameraMinX = 63 * 4 * 16 + 15 * 16 * 4;
            cameraMaxX = 98 * 4 * 16f;
        }
    }

    private void performAttack() {
        attackTimer = attackCooldown;
        sword.play();
        Rectangle p = player.getBounds();
        float reach = 200f;
        float ah = p.height * 0.6f;
        float ay = p.y + (p.height - ah) / 2f;
        float ax = player.isFacingRight() ? p.x + p.width : p.x - reach;
        attackRect.set(ax, ay, reach, ah);

        for (Minotaur b : minotaurs) {
            if (attackRect.overlaps(b.getBounds())) {
                b.takeDamage(meleeDamage);
                b.setHitAnimationBoar(true);
            }
        }
    }

    private void drawPlayerHp() {
        float hudX = 20f, hudY = 100f, pBarW = 300f, pBarH = 40f;
        batch.setColor(0.6f, 0f, 0f, 1f);
        batch.draw(pixel, hudX, hudY - pBarH, pBarW, pBarH);
        batch.setColor(0f, 0.8f, 0f, 1f);
        batch.draw(pixel, hudX, hudY - pBarH, pBarW * ((float)player.getHp()/player.getMaxHp()), pBarH);
        batch.setColor(1, 1, 1, 1);
        font.draw(batch, "HP: " + player.getHp() + " / " + player.getMaxHp(), hudX + 6f, hudY - 8f);
    }

    private void drawPortal(float delta) {
        if (minotaurs.size == 0) {
            portalStateTime += delta;
            TextureRegion frame = portalAnimation.getKeyFrame(portalStateTime, true);
            float scale = portalTargetHeight / 258f;
            batch.draw(frame, portalX, portalY, 315f * scale, portalTargetHeight);
        }
    }

    private void handleWinCondition(float delta) {
        if (minotaurs.size == 0 && !winTriggered) {
            if (player.getX() >= 100 * 16 * 4f && player.getY() >= 30 && (Gdx.input.isKeyPressed(Input.Keys.ENTER) || enterPressed)) {
                woodMusic.stop();
                beeMusic.stop();
                winTriggered = true;
                portalSound.play();
                captureAndSetWinScreen();
            }
        }
    }

    private void captureAndSetWinScreen() {
        FrameBuffer fbo = new FrameBuffer(Pixmap.Format.RGBA8888, Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), false);
        fbo.begin();
        Gdx.gl.glClearColor(0,0,0,0);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        mapRenderer.setView(camera);
        mapRenderer.render();
        fbo.end();
        TextureRegion bg = new TextureRegion(fbo.getColorBufferTexture());
        bg.flip(false, true);
        game.setScreen(new menuWin(game, bg, fbo, true));
    }

    private void triggerGameOver() {
        beeMusic.stop();
        woodMusic.stop();
        FrameBuffer fbo = new FrameBuffer(Pixmap.Format.RGBA8888, Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), false);
        fbo.begin();
        Gdx.gl.glClearColor(0, 0, 0, 0);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        mapRenderer.setView(camera);
        mapRenderer.render();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (Snail b : snails) b.render(batch);
        for (Bee b : bees) b.render(batch);
        for (Minotaur b : minotaurs) b.render(batch);
        player.render(batch);
        batch.end();
        fbo.end();
        TextureRegion bg = new TextureRegion(fbo.getColorBufferTexture());
        bg.flip(false, true);
        game.setScreen(new gameOverScreen(game, bg, fbo, false, false, true));
    }

    private void checkFkeys() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.F1)) { beeMusic.stop(); woodMusic.stop(); game.setScreen(new Level3(game)); }
        if (Gdx.input.isKeyJustPressed(Input.Keys.F3)) debugDraw = !debugDraw;
        if (Gdx.input.isKeyJustPressed(Input.Keys.F9)) {
            for (Snail b : snails) b.takeDamage(1000);
            for (Bee b : bees) b.takeDamage(1000);
            for (Minotaur b : minotaurs) b.takeDamage(1000);
        }
    }

    private void handleSlopes() {
        float playerX = player.getX() + player.getWidth() / 2f;
        for (Polygon polygon : collisionPolygons) {
            float[] vertices = polygon.getTransformedVertices();
            if (vertices.length < 4) continue;
            float x1 = vertices[0], y1 = vertices[1], x2 = vertices[2], y2 = vertices[3];
            if (playerX >= Math.min(x1, x2) && playerX <= Math.max(x1, x2) && player.getVelocityY() <= 0) {
                float groundY = ((y2 - y1) / (x2 - x1)) * playerX + (y1 - ((y2 - y1) / (x2 - x1)) * x1);
                if (Math.abs(player.getY() - groundY) <= 50f) {
                    player.setY(groundY - player.getColliderOffsetY() + 0.001f);
                    player.setVelocityY(0f);
                    player.setOnGround(true);
                    player.updateBoundsFromFrame();
                }
            }
        }
    }

    private void createMobileControls() {
        uiStage = new Stage(new ScreenViewport());
        Pixmap pm = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        pm.setColor(0, 0, 0, 0.5f); pm.fillCircle(32, 32, 30);
        Texture btnTex = new Texture(pm); pm.dispose();
        TextureRegionDrawable drawable = new TextureRegionDrawable(new TextureRegion(btnTex));
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.up = drawable; style.down = drawable; style.font = new BitmapFont();
        style.font.getData().setScale(2f);
        TextButton lBtn = new TextButton("L", style);
        TextButton rBtn = new TextButton("R", style);
        TextButton jBtn = new TextButton("J", style);
        TextButton aBtn = new TextButton("A", style);
        TextButton eBtn = new TextButton("E", style);

        lBtn.addListener(new InputListener(){
            public boolean touchDown(InputEvent e, float x, float y, int p, int b) { leftPressed = true; return true; }
            public void touchUp(InputEvent e, float x, float y, int p, int b) { leftPressed = false; }
        });
        rBtn.addListener(new InputListener(){
            public boolean touchDown(InputEvent e, float x, float y, int p, int b) { rightPressed = true; return true; }
            public void touchUp(InputEvent e, float x, float y, int p, int b) { rightPressed = false; }
        });
        jBtn.addListener(new ClickListener(){ public void clicked(InputEvent e, float x, float y) { if (player.isOnGround()) player.jump(); } });

        aBtn.addListener(new InputListener(){
            public boolean touchDown(InputEvent e, float x, float y, int p, int b) { aBtnPressed = true; return true; }
            public void touchUp(InputEvent e, float x, float y, int p, int b) { aBtnPressed = false; }
        });

        eBtn.addListener(new InputListener() {
            public boolean touchDown(InputEvent e, float x, float y, int p, int b) { enterPressed = true; return true; }
            public void touchUp(InputEvent e, float x, float y, int p, int b) { enterPressed = false; }
        });

        Table table = new Table(); table.setFillParent(true);
        Table leftSide = new Table(); leftSide.add(lBtn).size(300).pad(20);
        leftSide.add(rBtn).size(300).pad(20);
        table.add(leftSide).expand().bottom().left().pad(50);
        Table rightSide = new Table(); rightSide.add(jBtn).size(300).pad(20);
        rightSide.add(aBtn).size(300).pad(20);
        table.add(rightSide).expand().bottom().right().pad(50, 0, 50, -800);
        Table topSide = new Table(); topSide.add(eBtn).size(150).pad(20);
        table.add(topSide).expand().top().right().pad(50);
        uiStage.addActor(table);
        Gdx.input.setInputProcessor(uiStage);
    }

    @Override public void dispose() {
        if (player != null) player.dispose();
        if (snails != null) for (Snail s : snails) s.dispose();
        if (bees != null) for (Bee b : bees) b.dispose();
        if (minotaurs != null) for (Minotaur b : minotaurs) b.dispose();
        if (batch != null) batch.dispose();
        if (map != null) map.dispose();
        if (mapRenderer != null) mapRenderer.dispose();
        if (pixel != null) pixel.dispose();
        if (font != null) font.dispose();
        if (portal != null) portal.dispose();
        if (debugSR != null) debugSR.dispose();
        if (uiStage != null) uiStage.dispose();
        if (runDirt != null) runDirt.dispose();
        if (sword != null) sword.dispose();
        if (jump != null) jump.dispose();
        if (death != null) death.dispose();
        if (portalSound != null) portalSound.dispose();
        if (hitPlayerSound != null) hitPlayerSound.dispose();
        if (beeMusic != null) beeMusic.stop(); if (beeMusic != null) beeMusic.dispose();
        if (deadBee != null) deadBee.dispose();
        if (deadSnailSound != null) deadSnailSound.dispose();
        if (woodMusic != null) woodMusic.dispose();
    }

    @Override public void show() {}
    @Override public void resize(int w, int h) { if (uiStage != null) uiStage.getViewport().update(w, h, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
