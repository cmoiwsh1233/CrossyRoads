package com.crossyroad;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntMap;
import java.util.Random;

public class LaneManager {
  private static final int START_BEHIND = 6;
  private static final int START_AHEAD = 22;

  private final Random rng;
  private final IntMap<Lane> lanesByY = new IntMap<>();
  private final Array<Lane> lanes = new Array<>();

  private int minY;
  private int maxY;
  private LaneType lastType = LaneType.GRASS;
  private int sameTypeCount = 0;

  public LaneManager(long seed) {
    this.rng = new Random(seed);
  }

  public void reset() {
    lanes.clear();
    lanesByY.clear();
    minY = 0;
    maxY = 0;
    lastType = LaneType.GRASS;
    sameTypeCount = 0;

    for (int y = -START_BEHIND; y <= START_AHEAD; y++) {
      addLane(generateLane(y));
    }
    minY = -START_BEHIND;
    maxY = START_AHEAD;
  }

  public void ensureLanesAround(int playerY, float viewHeight) {
    int neededAhead = playerY + START_AHEAD;
    int neededBehind = playerY - START_BEHIND;

    while (maxY < neededAhead) {
      maxY++;
      addLane(generateLane(maxY));
    }

    while (minY > neededBehind) {
      minY--;
      addLane(generateLane(minY));
    }

    int removeBelow = playerY - START_BEHIND - 6;
    int removeAbove = playerY + START_AHEAD + 6;

    for (int i = lanes.size - 1; i >= 0; i--) {
      Lane lane = lanes.get(i);
      if (lane.getGridY() < removeBelow || lane.getGridY() > removeAbove) {
        lanesByY.remove(lane.getGridY());
        lanes.removeIndex(i);
      }
    }
  }

  public void update(float dt, float cameraX, float viewWidth) {
    float minX = cameraX - viewWidth / 2f - 2f;
    float maxX = cameraX + viewWidth / 2f + 2f;
    for (int i = 0; i < lanes.size; i++) {
      lanes.get(i).update(dt, minX, maxX);
    }
  }

  public void render(com.badlogic.gdx.graphics.glutils.ShapeRenderer shapes, com.badlogic.gdx.graphics.OrthographicCamera camera, float viewWidth, float viewHeight) {
    float minX = camera.position.x - viewWidth / 2f - 1f;
    float maxX = camera.position.x + viewWidth / 2f + 1f;
    float minYView = camera.position.y - viewHeight / 2f - 1f;
    float maxYView = camera.position.y + viewHeight / 2f + 1f;

    for (int i = 0; i < lanes.size; i++) {
      Lane lane = lanes.get(i);
      if (lane.getGridY() < minYView || lane.getGridY() > maxYView) continue;
      lane.render(shapes, minX, maxX);
    }
  }

  public Lane getLaneAt(int gridY) {
    return lanesByY.get(gridY);
  }

  private void addLane(Lane lane) {
    lanes.add(lane);
    lanesByY.put(lane.getGridY(), lane);
  }

  private Lane generateLane(int gridY) {
    LaneType type = pickLaneType(gridY);

    float difficulty = MathUtils.clamp(gridY * 0.02f, 0f, 2.5f);
    float speedBase = 1.5f + difficulty;
    float speed = (rng.nextBoolean() ? 1f : -1f) * (speedBase + rng.nextFloat());

    Lane lane = new Lane(gridY, type, speed);

    if (type == LaneType.ROAD) {
      int count = 2 + rng.nextInt(3);
      for (int i = 0; i < count; i++) {
        float width = 1.2f + rng.nextFloat() * 1.2f;
        float x = rngRange(-5f, 5f);
        lane.addObstacle(new Vehicle(x, gridY, width, 0.7f, speed));
      }
    } else if (type == LaneType.RIVER) {
      int count = 2 + rng.nextInt(2);
      for (int i = 0; i < count; i++) {
        float width = 1.6f + rng.nextFloat() * 1.4f;
        float x = rngRange(-5f, 5f);
        lane.addObstacle(new Log(x, gridY, width, 0.6f, speed * 0.8f));
      }
    }

    return lane;
  }

  private LaneType pickLaneType(int gridY) {
    if (gridY <= 1) return LaneType.GRASS;

    float roll = rng.nextFloat();
    LaneType next;

    if (roll < 0.5f) {
      next = LaneType.GRASS;
    } else if (roll < 0.8f) {
      next = LaneType.ROAD;
    } else {
      next = LaneType.RIVER;
    }

    if (next == lastType) {
      sameTypeCount++;
      if (sameTypeCount >= 3) {
        next = (next == LaneType.GRASS) ? LaneType.ROAD : LaneType.GRASS;
        sameTypeCount = 0;
      }
    } else {
      sameTypeCount = 0;
    }

    lastType = next;
    return next;
  }

  private float rngRange(float min, float max) {
    return min + rng.nextFloat() * (max - min);
  }
}
