package com.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.math.Vector3;

public class gameOverScreen implements Screen {
    private final androidGame game;
    private SpriteBatch batch;
    private OrthographicCamera screenCamera;
    private OrthographicCamera hudCamera;
    private TextureRegion background;
    private FrameBuffer fbo;
    private Texture blackTexture;
    private Texture gameOver;
    private Texture menuButton;
    private Texture menuButtonTouch;
    private Texture restartButton;
    private Texture restartButtonTouch;
    private Vector3 touchPos;
    private boolean l1GameOver;
    private boolean l2GameOver;
    private boolean l3GameOver;

    public gameOverScreen(androidGame game, TextureRegion background, FrameBuffer fbo, boolean level1GameOver, boolean level2GameOver, boolean level3GameOver) {
        this.game = game;
        this.background = background;
        this.fbo = fbo;

        l1GameOver = level1GameOver;
        l2GameOver = level2GameOver;
        l3GameOver = level3GameOver;
        batch = new SpriteBatch();
        touchPos = new Vector3();
        screenCamera = new OrthographicCamera();
        screenCamera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        screenCamera.update();

        hudCamera = new OrthographicCamera();
        hudCamera.setToOrtho(false, 1920, 1080);
        hudCamera.update();

        Pixmap p = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        p.setColor(1, 1, 1, 1);
        p.fill();
        blackTexture = new Texture(p);
        p.dispose();

        gameOver = new Texture("gameOverScreen/gameOver.png");
        menuButton = new Texture("gameOverScreen/menuButton.png");
        menuButtonTouch = new Texture("gameOverScreen/menuButtonTouch.png");
        restartButton = new Texture("gameOverScreen/restartButton.png");
        restartButtonTouch = new Texture("gameOverScreen/restartButtonTouch.png");
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        int w = Gdx.graphics.getWidth();
        int h = Gdx.graphics.getHeight();
        if (screenCamera.viewportWidth != w || screenCamera.viewportHeight != h) {
            screenCamera.setToOrtho(false, w, h);
            screenCamera.update();
        }

        batch.setProjectionMatrix(screenCamera.combined);
        batch.begin();
        batch.draw(background, 0, 0, w, h);
        batch.setColor(0f, 0f, 0f, 0.55f);
        batch.draw(blackTexture, 0, 0, w, h);
        batch.setColor(1f, 1f, 1f, 1f);
        batch.end();

        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();

        float btnW = 1163f;
        float btnX = (1920f - btnW) * 0.5f;
        float btnY = 530;

        batch.draw(gameOver, btnX, btnY);
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            Gdx.app.exit();
        }
        batch.end();

        batch.begin();
        batch.draw(menuButton, 1920f / 2 -774f / 2, 25);
        batch.draw(restartButton, 1920f / 2 -774f / 2, 280);
        touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        hudCamera.unproject(touchPos);
        if (touchPos.x > 800 &&
            touchPos.x < 1920f / 2 + 835f &&
            touchPos.y > 25 &&
            touchPos.y < 255) {
            batch.draw(menuButtonTouch, 1920f / 2 -835f / 2, 22);
        }

        if (touchPos.x > 800 &&
            touchPos.x < 1920f / 2 + 835f &&
            touchPos.y > 300 &&
            touchPos.y < 525) {
            batch.draw(restartButtonTouch, 1920f / 2 -790f / 2, 269);
        }
        batch.end();

        if (Gdx.input.justTouched()) {
            touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            hudCamera.unproject(touchPos);
            if (touchPos.x > 800 &&
                touchPos.x < 1920f / 2 + 835f &&
                touchPos.y > 25 &&
                touchPos.y < 255) {
                game.setScreen(new menuScreen(game));
            }
        }

        if (Gdx.input.justTouched()) {
            touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            hudCamera.unproject(touchPos);
            if (touchPos.x > 800 &&
                touchPos.x < 1920f / 2 + 835f &&
                touchPos.y > 300 &&
                touchPos.y < 525) {
                if (l1GameOver) {
                    game.setScreen(new Level1(game));
                } else if (l2GameOver) {
                    game.setScreen(new Level2(game));
                } else if (l3GameOver) {
                    game.setScreen(new Level3(game));
                }
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        screenCamera.setToOrtho(false, width, height);
        screenCamera.update();
    }

    @Override
    public void dispose() {
        if (blackTexture != null) blackTexture.dispose();
        if (gameOver != null) gameOver.dispose();
        if (batch != null) batch.dispose();
        if (fbo != null) {
            fbo.dispose();
            fbo = null;
        }
        if (menuButton != null) menuButton.dispose();
        if (menuButtonTouch != null) menuButtonTouch.dispose();
        if (restartButton != null) restartButton.dispose();
        if (restartButtonTouch != null) restartButtonTouch.dispose();
    }

    @Override public void show() {}
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
}
