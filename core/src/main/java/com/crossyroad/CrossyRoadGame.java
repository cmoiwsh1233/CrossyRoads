package com.crossyroad;

import com.badlogic.gdx.Game;

public class CrossyRoadGame extends Game {
  @Override
  public void create() {
    showMenu();
  }

  public void showMenu() {
    setScreen(new MenuScreen(this));
  }

  public void showGame() {
    setScreen(new GameScreen(this));
  }

  public void showInfo(String title, String body) {
    setScreen(new InfoScreen(this, title, body));
  }
}
