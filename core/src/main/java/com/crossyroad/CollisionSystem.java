package com.crossyroad;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class CollisionSystem {
  public CollisionResult check(Player player, LaneManager lanes) {
    CollisionResult result = new CollisionResult();
    int laneY = player.getLaneY();
    Lane lane = lanes.getLaneAt(laneY);
    if (lane == null) return result;

    Rectangle playerBounds = player.getBounds();

    if (lane.getType() == LaneType.ROAD) {
      Array<Obstacle> obstacles = lane.getObstacles();
      for (int i = 0; i < obstacles.size; i++) {
        if (playerBounds.overlaps(obstacles.get(i).getBounds())) {
          result.dead = true;
          return result;
        }
      }
    } else if (lane.getType() == LaneType.RIVER) {
      if (player.isMoving()) {
        return result;
      }
      Array<Obstacle> obstacles = lane.getObstacles();
      for (int i = 0; i < obstacles.size; i++) {
        Obstacle o = obstacles.get(i);
        if (playerBounds.overlaps(o.getBounds())) {
          result.onLog = true;
          result.conveyorSpeed = o.getSpeed();
          return result;
        }
      }
      result.dead = true;
    }

    return result;
  }
}
