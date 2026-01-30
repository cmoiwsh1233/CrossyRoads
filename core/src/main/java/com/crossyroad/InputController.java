package com.crossyroad;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

public class InputController {
  private int moveX;
  private int moveY;

  public void poll() {
    moveX = 0;
    moveY = 0;

    if (Gdx.input.isKeyJustPressed(Input.Keys.W) || Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
      moveY = 1;
    } else if (Gdx.input.isKeyJustPressed(Input.Keys.S) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
      moveY = -1;
    } else if (Gdx.input.isKeyJustPressed(Input.Keys.A) || Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) {
      moveX = -1;
    } else if (Gdx.input.isKeyJustPressed(Input.Keys.D) || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
      moveX = 1;
    }
  }

  public void applyTo(Player player) {
    if (moveX != 0 || moveY != 0) {
      player.tryMove(moveX, moveY);
    }
  }
}
