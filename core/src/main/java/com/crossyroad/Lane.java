package com.crossyroad;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;

public class Lane {
  private final int gridY;
  private final LaneType type;
  private final Array<Obstacle> obstacles = new Array<>();
  private final float speed;
  private final int variant; // Pour la variete visuelle

  // Couleurs ameliorees
  private static final Color GRASS_LIGHT = new Color(0.35f, 0.7f, 0.3f, 1f);
  private static final Color GRASS_DARK = new Color(0.25f, 0.55f, 0.22f, 1f);
  private static final Color ROAD_MAIN = new Color(0.22f, 0.22f, 0.25f, 1f);
  private static final Color ROAD_STRIPE = new Color(1f, 1f, 1f, 0.4f);
  private static final Color WATER_LIGHT = new Color(0.25f, 0.55f, 0.9f, 1f);
  private static final Color WATER_DARK = new Color(0.15f, 0.4f, 0.75f, 1f);
  
  // Couleurs pour vehicules varies
  private static final Color[] VEHICLE_COLORS = {
    new Color(0.9f, 0.25f, 0.2f, 1f),   // Rouge
    new Color(0.2f, 0.5f, 0.9f, 1f),    // Bleu
    new Color(0.95f, 0.8f, 0.2f, 1f),   // Jaune
    new Color(0.9f, 0.9f, 0.9f, 1f),    // Blanc
    new Color(0.15f, 0.15f, 0.18f, 1f), // Noir
    new Color(0.2f, 0.75f, 0.4f, 1f),   // Vert
  };
  
  private static final Color LOG_MAIN = new Color(0.55f, 0.35f, 0.2f, 1f);
  private static final Color LOG_DARK = new Color(0.4f, 0.25f, 0.15f, 1f);

  public Lane(int gridY, LaneType type, float speed, int variant) {
    this.gridY = gridY;
    this.type = type;
    this.speed = speed;
    this.variant = variant;
  }
  
  public Lane(int gridY, LaneType type, float speed) {
    this(gridY, type, speed, 0);
  }

  public void addObstacle(Obstacle obstacle) {
    obstacles.add(obstacle);
  }

  public void update(float dt, float minX, float maxX) {
    for (int i = 0; i < obstacles.size; i++) {
      Obstacle o = obstacles.get(i);
      o.update(dt);
      o.wrap(minX, maxX);
    }
  }

  public void render(ShapeRenderer shapes, float minX, float maxX) {
    // Fond de la lane
    if (type == LaneType.GRASS) {
      // Alternance de tons d'herbe
      shapes.setColor(gridY % 2 == 0 ? GRASS_LIGHT : GRASS_DARK);
      shapes.rect(minX, gridY - 0.5f, maxX - minX, 1f);
      
      // Petits details d'herbe
      shapes.setColor(GRASS_DARK.r - 0.05f, GRASS_DARK.g + 0.1f, GRASS_DARK.b - 0.05f, 0.5f);
      for (float x = minX; x < maxX; x += 1.5f) {
        float offset = (gridY * 0.7f + x * 0.3f) % 0.5f;
        shapes.rect(x + offset, gridY - 0.3f, 0.1f, 0.2f);
      }
      
    } else if (type == LaneType.ROAD) {
      // Route principale
      shapes.setColor(ROAD_MAIN);
      shapes.rect(minX, gridY - 0.5f, maxX - minX, 1f);
      
      // Bordures de route
      shapes.setColor(0.3f, 0.3f, 0.32f, 1f);
      shapes.rect(minX, gridY - 0.5f, maxX - minX, 0.05f);
      shapes.rect(minX, gridY + 0.45f, maxX - minX, 0.05f);
      
      // Lignes centrales pointillees
      shapes.setColor(ROAD_STRIPE);
      for (float x = minX; x < maxX; x += 0.8f) {
        shapes.rect(x, gridY - 0.03f, 0.4f, 0.06f);
      }
      
    } else { // RIVER
      // Eau avec effet de vagues
      shapes.setColor(gridY % 2 == 0 ? WATER_LIGHT : WATER_DARK);
      shapes.rect(minX, gridY - 0.5f, maxX - minX, 1f);
      
      // Reflets sur l'eau
      shapes.setColor(1f, 1f, 1f, 0.1f);
      for (float x = minX; x < maxX; x += 2f) {
        float waveOffset = (float)Math.sin((gridY + x) * 0.5f) * 0.1f;
        shapes.rect(x + waveOffset, gridY - 0.1f, 0.6f, 0.05f);
      }
    }

    // Rendu des obstacles
    for (int i = 0; i < obstacles.size; i++) {
      Obstacle o = obstacles.get(i);
      renderObstacle(shapes, o, i);
    }
  }
  
  private void renderObstacle(ShapeRenderer shapes, Obstacle o, int index) {
    float x = o.getBounds().x;
    float y = o.getBounds().y;
    float w = o.getBounds().width;
    float h = o.getBounds().height;
    
    if (o instanceof Vehicle) {
      // Couleur du vehicule basee sur l'index
      Color vehicleColor = VEHICLE_COLORS[(index + variant) % VEHICLE_COLORS.length];
      
      // Corps principal du vehicule
      shapes.setColor(vehicleColor);
      shapes.rect(x, y, w, h);
      
      // Toit/cabine (plus fonce)
      shapes.setColor(vehicleColor.r * 0.7f, vehicleColor.g * 0.7f, vehicleColor.b * 0.7f, 1f);
      shapes.rect(x + w * 0.2f, y + h * 0.15f, w * 0.4f, h * 0.7f);
      
      // Fenetres
      shapes.setColor(0.6f, 0.8f, 0.95f, 0.8f);
      shapes.rect(x + w * 0.25f, y + h * 0.25f, w * 0.3f, h * 0.5f);
      
      // Roues
      shapes.setColor(0.1f, 0.1f, 0.1f, 1f);
      shapes.rect(x + w * 0.1f, y - 0.05f, w * 0.15f, 0.1f);
      shapes.rect(x + w * 0.75f, y - 0.05f, w * 0.15f, 0.1f);
      
    } else { // Log
      // Corps principal du tronc
      shapes.setColor(LOG_MAIN);
      shapes.rect(x, y, w, h);
      
      // Ecorce (details)
      shapes.setColor(LOG_DARK);
      shapes.rect(x, y, w * 0.08f, h);
      shapes.rect(x + w * 0.92f, y, w * 0.08f, h);
      
      // Anneaux du bois
      shapes.setColor(LOG_DARK.r + 0.1f, LOG_DARK.g + 0.05f, LOG_DARK.b, 0.6f);
      for (float rx = x + w * 0.2f; rx < x + w * 0.8f; rx += w * 0.25f) {
        shapes.rect(rx, y + h * 0.2f, 0.05f, h * 0.6f);
      }
    }
  }

  public LaneType getType() {
    return type;
  }

  public int getGridY() {
    return gridY;
  }

  public Array<Obstacle> getObstacles() {
    return obstacles;
  }

  public float getSpeed() {
    return speed;
  }
  
  public int getVariant() {
    return variant;
  }
}
