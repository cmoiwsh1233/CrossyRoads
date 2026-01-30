package com.crossyroad;

import com.badlogic.gdx.math.Rectangle;

public abstract class Obstacle {
  protected float x;
  protected float y;
  protected float width;
  protected float height;
  protected float speed;

  protected final Rectangle bounds = new Rectangle();

  protected Obstacle(float x, float y, float width, float height, float speed) {
    this.x = x;
    this.y = y;
    this.width = width;
    this.height = height;
    this.speed = speed;
    updateBounds();
  }

  public void update(float dt) {
    x += speed * dt;
    updateBounds();
  }

  public Rectangle getBounds() {
    return bounds;
  }

  public float getSpeed() {
    return speed;
  }

  protected void updateBounds() {
    bounds.set(x - width / 2f, y - height / 2f, width, height);
  }

  public void wrap(float minX, float maxX) {
    if (speed > 0 && x - width / 2f > maxX) {
      x = minX - width / 2f;
    } else if (speed < 0 && x + width / 2f < minX) {
      x = maxX + width / 2f;
    }
    updateBounds();
  }
}
