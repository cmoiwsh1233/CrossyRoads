package com.crossyroad;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Player {
  private static final float SIZE = 0.8f;
  private static final float MOVE_DURATION = 0.1f;
  private static final float HOP_HEIGHT = 0.3f;

  // Couleurs du poulet
  private static final Color BODY_COLOR = new Color(1f, 0.95f, 0.85f, 1f);
  private static final Color BEAK_COLOR = new Color(1f, 0.6f, 0.2f, 1f);
  private static final Color COMB_COLOR = new Color(0.9f, 0.2f, 0.15f, 1f);
  private static final Color EYE_COLOR = new Color(0.1f, 0.1f, 0.1f, 1f);
  private static final Color FEET_COLOR = new Color(1f, 0.6f, 0.2f, 1f);

  private int gridX;
  private int gridY;
  private float worldX;
  private float worldY;
  private float visualY; // Pour l'animation de saut
  private int lastMoveDir = 0; // -1 gauche, 0 devant, 1 droite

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
    this.visualY = y;
    this.moving = false;
    this.moveTimer = 0f;
    this.lastMoveDir = 0;
    updateBounds();
  }

  public void update(float dt) {
    if (!moving) {
      visualY = worldY;
      return;
    }

    moveTimer += dt;
    float t = MathUtils.clamp(moveTimer / MOVE_DURATION, 0f, 1f);
    worldX = MathUtils.lerp(start.x, target.x, t);
    worldY = MathUtils.lerp(start.y, target.y, t);
    
    // Arc de saut parabolique
    float hopProgress = (float) Math.sin(t * Math.PI);
    visualY = worldY + hopProgress * HOP_HEIGHT;

    if (t >= 1f) {
      moving = false;
      worldX = target.x;
      worldY = target.y;
      visualY = worldY;
      updateBounds();
    }
  }

  public void render(ShapeRenderer shapes) {
    float x = worldX;
    float y = visualY;
    float scale = moving ? 1f + (float)Math.sin(moveTimer / MOVE_DURATION * Math.PI) * 0.1f : 1f;
    float s = SIZE * scale;
    
    // Ombre au sol
    shapes.setColor(0f, 0f, 0f, 0.3f);
    float shadowScale = 1f - (visualY - worldY) * 0.5f;
    shapes.ellipse(x - s * 0.35f * shadowScale, worldY - s * 0.45f, s * 0.7f * shadowScale, s * 0.25f);
    
    // Pattes
    shapes.setColor(FEET_COLOR);
    float feetSpread = moving ? 0.15f : 0.1f;
    shapes.rect(x - s * 0.2f - feetSpread, y - s * 0.5f, s * 0.12f, s * 0.2f);
    shapes.rect(x + s * 0.08f + feetSpread, y - s * 0.5f, s * 0.12f, s * 0.2f);
    
    // Corps principal (forme arrondie simulee)
    shapes.setColor(BODY_COLOR);
    shapes.rect(x - s * 0.35f, y - s * 0.35f, s * 0.7f, s * 0.65f);
    // Partie superieure arrondie
    shapes.ellipse(x - s * 0.35f, y + s * 0.1f, s * 0.7f, s * 0.4f);
    // Partie inferieure
    shapes.ellipse(x - s * 0.3f, y - s * 0.4f, s * 0.6f, s * 0.3f);
    
    // Queue
    shapes.setColor(BODY_COLOR.r - 0.05f, BODY_COLOR.g - 0.05f, BODY_COLOR.b - 0.1f, 1f);
    shapes.rect(x + s * 0.2f, y + s * 0.05f, s * 0.2f, s * 0.25f);
    
    // Aile
    shapes.setColor(BODY_COLOR.r - 0.08f, BODY_COLOR.g - 0.08f, BODY_COLOR.b - 0.12f, 1f);
    float wingY = y - s * 0.05f + (moving ? (float)Math.sin(moveTimer * 30f) * 0.05f : 0);
    if (lastMoveDir <= 0) {
      shapes.ellipse(x - s * 0.15f, wingY, s * 0.35f, s * 0.25f);
    }
    if (lastMoveDir >= 0) {
      shapes.ellipse(x - s * 0.2f, wingY, s * 0.35f, s * 0.25f);
    }
    
    // Crete (sur la tete)
    shapes.setColor(COMB_COLOR);
    shapes.rect(x - s * 0.05f, y + s * 0.35f, s * 0.15f, s * 0.18f);
    shapes.rect(x - s * 0.15f, y + s * 0.32f, s * 0.12f, s * 0.14f);
    shapes.rect(x + s * 0.05f, y + s * 0.32f, s * 0.12f, s * 0.14f);
    
    // Bec
    shapes.setColor(BEAK_COLOR);
    float beakX = lastMoveDir < 0 ? x - s * 0.4f : (lastMoveDir > 0 ? x + s * 0.25f : x - s * 0.08f);
    float beakW = lastMoveDir == 0 ? s * 0.16f : s * 0.2f;
    shapes.rect(beakX, y + s * 0.1f, beakW, s * 0.12f);
    
    // Yeux
    shapes.setColor(EYE_COLOR);
    if (lastMoveDir <= 0) {
      shapes.circle(x - s * 0.15f, y + s * 0.22f, s * 0.06f);
    }
    if (lastMoveDir >= 0) {
      shapes.circle(x + s * 0.15f, y + s * 0.22f, s * 0.06f);
    }
    // Reflet dans l'oeil
    shapes.setColor(1f, 1f, 1f, 0.8f);
    if (lastMoveDir <= 0) {
      shapes.circle(x - s * 0.13f, y + s * 0.24f, s * 0.02f);
    }
    if (lastMoveDir >= 0) {
      shapes.circle(x + s * 0.17f, y + s * 0.24f, s * 0.02f);
    }
  }

  public void tryMove(int dx, int dy) {
    if (moving) return;
    if (dx == 0 && dy == 0) return;

    gridX += dx;
    gridY += dy;
    
    // Memoriser la direction pour l'orientation du personnage
    if (dx != 0) lastMoveDir = dx;
    else if (dy != 0) lastMoveDir = 0;

    start.set(worldX, worldY);
    target.set(gridX, gridY);
    moveTimer = 0f;
    moving = true;
  }

  public void applyConveyor(float speed, float dt) {
    if (moving) return;
    worldX += speed * dt;
    // Synchroniser gridX avec la position reelle
    gridX = Math.round(worldX);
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
