package com.crossyroad;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class CollisionSystem {
  
  // Delai de grace pour les rivières (evite la mort instantanee)
  private float riverGraceTimer = 0f;
  private static final float RIVER_GRACE_PERIOD = 0.15f;
  
  public void update(float dt) {
    if (riverGraceTimer > 0) {
      riverGraceTimer -= dt;
    }
  }
  
  public void resetGrace() {
    riverGraceTimer = RIVER_GRACE_PERIOD;
  }
  
  public CollisionResult check(Player player, LaneManager lanes) {
    CollisionResult result = new CollisionResult();
    int laneY = player.getLaneY();
    Lane lane = lanes.getLaneAt(laneY);
    if (lane == null) return result;

    Rectangle playerBounds = player.getBounds();

    if (lane.getType() == LaneType.ROAD) {
      Array<Obstacle> obstacles = lane.getObstacles();
      for (int i = 0; i < obstacles.size; i++) {
        Rectangle obstacleBounds = obstacles.get(i).getBounds();
        // Hitbox legerement reduite pour plus de fairness
        float shrink = 0.1f;
        Rectangle shrunkPlayer = new Rectangle(
          playerBounds.x + shrink, 
          playerBounds.y + shrink,
          playerBounds.width - shrink * 2,
          playerBounds.height - shrink * 2
        );
        if (shrunkPlayer.overlaps(obstacleBounds)) {
          result.dead = true;
          return result;
        }
      }
    } else if (lane.getType() == LaneType.RIVER) {
      // Pendant le saut, le joueur est en securite
      if (player.isMoving()) {
        resetGrace();
        return result;
      }
      
      Array<Obstacle> obstacles = lane.getObstacles();
      
      // Verifier si le joueur est sur un tronc
      for (int i = 0; i < obstacles.size; i++) {
        Obstacle o = obstacles.get(i);
        Rectangle logBounds = o.getBounds();
        
        // Hitbox elargie pour les troncs (plus facile d'atterrir dessus)
        float expand = 0.15f;
        Rectangle expandedLog = new Rectangle(
          logBounds.x - expand,
          logBounds.y - expand,
          logBounds.width + expand * 2,
          logBounds.height + expand * 2
        );
        
        if (playerBounds.overlaps(expandedLog)) {
          result.onLog = true;
          result.conveyorSpeed = o.getSpeed();
          return result;
        }
      }
      
      // Le joueur n'est pas sur un tronc - verifier la periode de grace
      if (riverGraceTimer <= 0) {
        result.dead = true;
      }
    }

    return result;
  }
}
