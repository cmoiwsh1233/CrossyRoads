package com.crossyroad;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Player {
  private static final float SIZE = 0.8f;
  private static final float MOVE_DURATION = 0.12f;

  private int gridX;
  private int gridY;
  private float worldX;
  private float worldY;

  private boolean moving;
  private float moveTimer;
  private final Vector2 start = new Vector2();
  private final Vector2 target = new Vector2();

  private final Rectangle bounds = new Rectangle();

  public Player(int gridX, int gridY) {
    reset(gridX, gridY);
  }

  public void reset(int x, int y) {
    this.gridX = x;
    this.gridY = y;
    this.worldX = x;
    this.worldY = y;
    this.moving = false;
    this.moveTimer = 0f;
    updateBounds();
  }

  public void update(float dt) {
    if (!moving) return;

    moveTimer += dt;
    float t = MathUtils.clamp(moveTimer / MOVE_DURATION, 0f, 1f);
    worldX = MathUtils.lerp(start.x, target.x, t);
    worldY = MathUtils.lerp(start.y, target.y, t);

    if (t >= 1f) {
      moving = false;
      worldX = target.x;
      worldY = target.y;
      updateBounds();
    }
  }

  public void render(ShapeRenderer shapes) {
    shapes.setColor(0.95f, 0.9f, 0.25f, 1f);
    shapes.rect(worldX - SIZE / 2f, worldY - SIZE / 2f, SIZE, SIZE);
  }

  public void tryMove(int dx, int dy) {
    if (moving) return;
    if (dx == 0 && dy == 0) return;

    gridX += dx;
    gridY += dy;

    start.set(worldX, worldY);
    target.set(gridX, gridY);
    moveTimer = 0f;
    moving = true;
  }

  public void applyConveyor(float speed, float dt) {
    if (moving) return;
    worldX += speed * dt;
    updateBounds();
  }

  private void updateBounds() {
    bounds.set(worldX - SIZE / 2f, worldY - SIZE / 2f, SIZE, SIZE);
  }

  public Rectangle getBounds() {
    if (moving) {
      bounds.set(worldX - SIZE / 2f, worldY - SIZE / 2f, SIZE, SIZE);
    }
    return bounds;
  }

  public int getGridX() {
    return gridX;
  }

  public int getGridY() {
    return gridY;
  }

  public int getLaneY() {
    return MathUtils.floor(worldY + 0.5f);
  }

  public float getWorldX() {
    return worldX;
  }

  public float getWorldY() {
    return worldY;
  }

  public boolean isMoving() {
    return moving;
  }
}
