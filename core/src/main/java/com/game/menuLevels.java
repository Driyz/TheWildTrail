package com.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;

public class menuLevels implements Screen {
    private androidGame game;
    private OrthographicCamera camera;
    private SpriteBatch batch;
    private Texture background;
    private Texture backButton;
    private Texture backButtonTouch;
    private Texture level1;
    private Texture level2;
    private Texture level3;
    private Texture level4;
    private Texture level5;
    private Texture level1Touch;
    private Texture level2Touch;
    private Texture level3Touch;
    private Texture level4Touch;
    private Texture level5Touch;
    private Vector3 touchPos;
    public menuLevels(androidGame game) {
        this.game = game;
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 1920, 1080);
        batch = new SpriteBatch();
        background = new Texture("menuLevels/menuBackgroundBlur.png");
        level1 = new Texture("menuLevels/buttonLevel1.png");
        level2 = new Texture("menuLevels/buttonLevel2.png");
        level3 = new Texture("menuLevels/buttonLevel3.png");
        level4 = new Texture("menuLevels/buttonLevel4.png");
        level5 = new Texture("menuLevels/buttonLevel5.png");
        backButton = new Texture("menuLevels/backButton.png");
        backButtonTouch = new Texture("menuLevels/backButtonTouch.png");
        level1Touch = new Texture("menuLevels/buttonLevel1Touch.png");
        level2Touch = new Texture("menuLevels/buttonLevel2Touch.png");
        level3Touch = new Texture("menuLevels/buttonLevel3Touch.png");
        level4Touch = new Texture("menuLevels/buttonLevel4Touch.png");
        level5Touch = new Texture("menuLevels/buttonLevel5Touch.png");
        touchPos = new Vector3();
    }
    public void render(float delta) {
        ScreenUtils.clear(0, 0, 0, 1);
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            Gdx.app.exit();
        }
        batch.begin();
        batch.draw(background, 0, 0, 1920, 1080);
        batch.draw(level1, 150, 605);
        batch.draw(level2, 680, 605);
        batch.draw(level3, 1250, 597);
        batch.draw(level4, 400, 175);
        batch.draw(level5, 950, 135);
        batch.draw(backButton, 20 , 20);
        touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.unproject(touchPos);
        if (touchPos.x > 20 &&
            touchPos.x < 520 &&
            touchPos.y > 20 &&
            touchPos.y < 180) {
            batch.draw(backButtonTouch, 9, 19);
        }
        if (touchPos.x > 150 &&
            touchPos.x < 650 &&
            touchPos.y > 605 &&
            touchPos.y < 959) {
            batch.draw(level1Touch, 150, 605);
        }
        if (touchPos.x > 680 &&
            touchPos.x < 1180 &&
            touchPos.y > 605 &&
            touchPos.y < 959) {
            batch.draw(level2Touch, 680, 605);
        }
        if (touchPos.x > 1250 &&
            touchPos.x < 1758 &&
            touchPos.y > 597 &&
            touchPos.y < 996) {
            batch.draw(level3Touch, 1250, 597);
        }
        if (touchPos.x > 400 &&
            touchPos.x < 932 &&
            touchPos.y > 179 &&
            touchPos.y < 520) {
            batch.draw(level4Touch, 400, 179);
        }
        if (touchPos.x > 950 &&
            touchPos.x < 1561 &&
            touchPos.y > 135 &&
            touchPos.y < 531) {
            batch.draw(level5Touch, 950, 135);
        }
        batch.end();

        if (Gdx.input.justTouched()) {
            touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            camera.unproject(touchPos);
            if (touchPos.x > 20 &&
               touchPos.x < 520 &&
               touchPos.y > 20 &&
               touchPos.y < 180) {
                game.setScreen(new menuScreen(game));
            }
        }
        if (Gdx.input.justTouched()) {
            touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            camera.unproject(touchPos);
            if (touchPos.x > 150 &&
                touchPos.x < 650 &&
                touchPos.y > 605 &&
                touchPos.y < 959) {
                game.setScreen(new Level1(game));
            }
        }
        if (Gdx.input.justTouched()) {
            touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            camera.unproject(touchPos);
            if (touchPos.x > 680 &&
                touchPos.x < 1180 &&
                touchPos.y > 605 &&
                touchPos.y < 959) {
                game.setScreen(new Level2(game));
            }
        }
        if (Gdx.input.justTouched()) {
            touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            camera.unproject(touchPos);
            if (touchPos.x > 1250 &&
                touchPos.x < 1758 &&
                touchPos.y > 597 &&
                touchPos.y < 996) {
                game.setScreen(new Level3(game));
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
        batch.dispose();
        backButton.dispose();
        backButtonTouch.dispose();
        level1.dispose();
        level2.dispose();
        level3.dispose();
        level4.dispose();
        level5.dispose();
        level1Touch.dispose();
        level2Touch.dispose();
        level3Touch.dispose();
    }
}
