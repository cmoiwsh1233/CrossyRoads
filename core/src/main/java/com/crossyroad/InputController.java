package com.crossyroad;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

public class InputController {
  private int moveX;
  private int moveY;
  
  // Variables pour les controles tactiles
  private boolean touchDown = false;
  private float touchStartX;
  private float touchStartY;
  private static final float SWIPE_THRESHOLD = 30f; // Pixels minimum pour un swipe
  private static final float TAP_THRESHOLD = 15f;   // Distance max pour un tap

  public void poll() {
    moveX = 0;
    moveY = 0;

    // Controles clavier
    if (Gdx.input.isKeyJustPressed(Input.Keys.W) || Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
      moveY = 1;
    } else if (Gdx.input.isKeyJustPressed(Input.Keys.S) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
      moveY = -1;
    } else if (Gdx.input.isKeyJustPressed(Input.Keys.A) || Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) {
      moveX = -1;
    } else if (Gdx.input.isKeyJustPressed(Input.Keys.D) || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
      moveX = 1;
    }
    
    // Controles tactiles (swipe)
    if (Gdx.input.isTouched()) {
      if (!touchDown) {
        // Debut du toucher
        touchDown = true;
        touchStartX = Gdx.input.getX();
        touchStartY = Gdx.input.getY();
      }
    } else if (touchDown) {
      // Fin du toucher - calculer le swipe
      touchDown = false;
      float deltaX = Gdx.input.getX() - touchStartX;
      float deltaY = touchStartY - Gdx.input.getY(); // Y inverse en ecran
      
      float absDeltaX = Math.abs(deltaX);
      float absDeltaY = Math.abs(deltaY);
      
      // Verifier si c'est un tap (avancer par defaut)
      if (absDeltaX < TAP_THRESHOLD && absDeltaY < TAP_THRESHOLD) {
        moveY = 1; // Tap = avancer
      }
      // Sinon verifier si c'est un swipe valide
      else if (absDeltaX > SWIPE_THRESHOLD || absDeltaY > SWIPE_THRESHOLD) {
        if (absDeltaX > absDeltaY) {
          // Swipe horizontal
          moveX = deltaX > 0 ? 1 : -1;
        } else {
          // Swipe vertical
          moveY = deltaY > 0 ? 1 : -1;
        }
      }
    }
  }

  public void applyTo(Player player) {
    if (moveX != 0 || moveY != 0) {
      player.tryMove(moveX, moveY);
    }
  }
}
