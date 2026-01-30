package com.crossyroad;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;

public class CameraController {
  private float targetY;
  private float currentY;
  private static final float FOLLOW_SPEED = 5f;      // Vitesse de suivi de la camera
  private static final float PLAYER_OFFSET = 0.3f;   // Position du joueur dans l'ecran (30% depuis le bas)

  public void update(OrthographicCamera camera, float playerY, float viewHeight) {
    float desired = playerY + viewHeight * PLAYER_OFFSET;
    
    // La camera ne recule jamais, seulement avance
    if (desired > targetY) {
      targetY = desired;
    }
    
    // Interpolation douce vers la position cible
    float dt = com.badlogic.gdx.Gdx.graphics.getDeltaTime();
    currentY = MathUtils.lerp(currentY, targetY, FOLLOW_SPEED * dt);
    
    // Eviter les micro-mouvements
    if (Math.abs(currentY - targetY) < 0.01f) {
      currentY = targetY;
    }
    
    camera.position.y = currentY;
    camera.update();
  }

  public void reset(float playerY, float viewHeight) {
    targetY = playerY + viewHeight * PLAYER_OFFSET;
    currentY = targetY;
  }

  public float getTargetY() {
    return targetY;
  }
}
