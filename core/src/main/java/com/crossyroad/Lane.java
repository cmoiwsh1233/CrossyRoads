package com.crossyroad;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;

public class Lane {
  private final int gridY;
  private final LaneType type;
  private final Array<Obstacle> obstacles = new Array<>();
  private final float speed;

  public Lane(int gridY, LaneType type, float speed) {
    this.gridY = gridY;
    this.type = type;
    this.speed = speed;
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
    if (type == LaneType.GRASS) {
      shapes.setColor(0.2f, 0.55f, 0.2f, 1f);
    } else if (type == LaneType.ROAD) {
      shapes.setColor(0.2f, 0.2f, 0.22f, 1f);
    } else {
      shapes.setColor(0.1f, 0.3f, 0.6f, 1f);
    }

    shapes.rect(minX, gridY - 0.5f, maxX - minX, 1f);

    for (int i = 0; i < obstacles.size; i++) {
      Obstacle o = obstacles.get(i);
      if (o instanceof Vehicle) {
        shapes.setColor(0.85f, 0.2f, 0.2f, 1f);
      } else {
        shapes.setColor(0.55f, 0.35f, 0.2f, 1f);
      }
      shapes.rect(o.getBounds().x, o.getBounds().y, o.getBounds().width, o.getBounds().height);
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
}
