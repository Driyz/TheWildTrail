package com.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;

public class menuScreen implements Screen {
    private final androidGame game;
    private OrthographicCamera camera;
    private SpriteBatch batch;
    private Texture background;
    private Texture playButtonTouch;
    private Texture playButtonPos;
    private Vector3 touchPos;
    public menuScreen(androidGame game) {
        this.game = game;
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 1920, 1080);
        batch = new SpriteBatch();
        background = new Texture("menuScreen/menuBackground.png");
        playButtonTouch = new Texture("menuScreen/playButtonTouch.png");
        playButtonPos = new Texture("menuScreen/playButtonPos.png");
        touchPos = new Vector3();
    }
    public void render(float delta) {
        ScreenUtils.clear(0, 0, 0, 1);
        camera.update();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();

        batch.draw(background, 0, 0, 1920, 1080);
        batch.draw(playButtonPos, 1920f / 2 -1130f / 2, 1090f / 2 -444f / 2);
        touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.unproject(touchPos);
        if(touchPos.x > 1920 / 2f - 1000 / 2f &&
            touchPos.x < 1920 / 2f + 1000 / 2f &&
            touchPos.y > 1080 / 2f - 300 / 2f &&
            touchPos.y < 1080 / 2f + 300 / 2f) {
            batch.draw(playButtonTouch, 1920f / 2 -1090f / 2, 1080f / 2 -444f / 2);
        }
        batch.end();
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            Gdx.app.exit();
        }
        if(Gdx.input.justTouched()) {
            touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            camera.unproject(touchPos);
            if(touchPos.x > 1920 / 2f - 1000 / 2f &&
                touchPos.x < 1920 / 2f + 1000 / 2f &&
                touchPos.y > 1080 / 2f - 300 / 2f &&
                touchPos.y < 1080 / 2f + 300 / 2f) {
                game.setScreen(new menuLevels(game));
            }
        }

    }
    @Override public void resize(int width, int height) {}
    @Override public void show() {}
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void dispose() {
        background.dispose();
        playButtonPos.dispose();
        playButtonTouch.dispose();
        batch.dispose();
    }
}
