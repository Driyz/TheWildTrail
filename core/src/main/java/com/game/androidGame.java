package com.game;

import com.badlogic.gdx.Game;

public class androidGame extends Game {

    @Override
    public void create() {
        setScreen(new menuScreen(this));
    }
}
