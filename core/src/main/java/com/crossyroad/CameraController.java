package com.crossyroad;

import com.badlogic.gdx.graphics.OrthographicCamera;

public class CameraController {
  private float targetY;

  public void update(OrthographicCamera camera, float playerY, float viewHeight) {
    float desired = playerY + viewHeight * 0.25f;
    if (desired > targetY) {
      targetY = desired;
    }
    camera.position.y = targetY;
    camera.update();
  }

  public void reset(float playerY, float viewHeight) {
    targetY = playerY + viewHeight * 0.25f;
  }

  public float getTargetY() {
    return targetY;
  }
}
