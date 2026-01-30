package com.crossyroad;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class GameScreen extends ScreenAdapter {
  public static final float TILE_SIZE = 1f;
  public static final float VIEW_WIDTH = 9f;
  public static final float VIEW_HEIGHT = 16f;

  private final CrossyRoadGame game;
  private final OrthographicCamera camera;
  private final Viewport viewport;
  private final ShapeRenderer shapes;

  private final LaneManager laneManager;
  private final Player player;
  private final CollisionSystem collisionSystem;
  private final InputController inputController;
  private final CameraController cameraController;
  private final UIOverlay ui;

  private boolean gameOver;
  private int scoreLines;
  private int bestLine;
  
  // Variables pour effets visuels
  private float deathFlashTimer = 0f;
  private boolean showDeathFlash = false;

  public GameScreen(CrossyRoadGame game) {
    this.game = game;
    this.camera = new OrthographicCamera();
    this.viewport = new FitViewport(VIEW_WIDTH, VIEW_HEIGHT, camera);
    this.shapes = new ShapeRenderer();

    long seed = System.currentTimeMillis();
    this.laneManager = new LaneManager(seed);
    this.player = new Player(0, 0);
    this.collisionSystem = new CollisionSystem();
    this.inputController = new InputController();
    this.cameraController = new CameraController();
    this.ui = new UIOverlay();

    resetWorld();
  }

  private void resetWorld() {
    gameOver = false;
    scoreLines = 0;
    bestLine = 0;
    showDeathFlash = false;
    deathFlashTimer = 0f;

    laneManager.reset();
    player.reset(0, 0);

    cameraController.reset(player.getWorldY(), VIEW_HEIGHT);
    camera.position.set(0, cameraController.getTargetY(), 0);
    camera.update();

    ui.reset();
  }

  @Override
  public void render(float delta) {
    float dt = Math.min(delta, 1f / 30f);

    if (!gameOver) {
      update(dt);
    }
    
    // Effet de flash lors de la mort
    if (showDeathFlash) {
      deathFlashTimer += dt;
      if (deathFlashTimer > 0.15f) {
        showDeathFlash = false;
      }
    }

    // Couleur de fond avec leger degrade vers le haut
    Color bg = UISkinFactory.BACKGROUND;
    Gdx.gl.glClearColor(bg.r, bg.g, bg.b, 1f);
    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

    viewport.apply();
    shapes.setProjectionMatrix(camera.combined);

    shapes.begin(ShapeRenderer.ShapeType.Filled);
    laneManager.render(shapes, camera, VIEW_WIDTH, VIEW_HEIGHT);
    player.render(shapes);
    shapes.end();
    
    // Overlay rouge lors de la mort
    if (showDeathFlash) {
      Gdx.gl.glEnable(GL20.GL_BLEND);
      shapes.begin(ShapeRenderer.ShapeType.Filled);
      float alpha = (1f - deathFlashTimer / 0.15f) * 0.4f;
      shapes.setColor(1f, 0f, 0f, alpha);
      float halfW = VIEW_WIDTH / 2f + 1f;
      float halfH = VIEW_HEIGHT / 2f + 1f;
      shapes.rect(camera.position.x - halfW, camera.position.y - halfH, halfW * 2, halfH * 2);
      shapes.end();
    }

    ui.render(delta, scoreLines);
  }

  @Override
  public void show() {
    ui.setInputProcessor();
  }

  private void update(float dt) {
    inputController.poll();
    inputController.applyTo(player);

    int laneY = player.getLaneY();
    laneManager.ensureLanesAround(laneY, VIEW_HEIGHT);
    laneManager.update(dt, camera.position.x, VIEW_WIDTH);

    player.update(dt);
    
    // Mise a jour du systeme de collision (pour la periode de grace)
    collisionSystem.update(dt);

    CollisionResult result = collisionSystem.check(player, laneManager);
    if (result.onLog) {
      player.applyConveyor(result.conveyorSpeed, dt);
    }

    if (result.dead) {
      onGameOver();
      return;
    }

    cameraController.update(camera, player.getWorldY(), VIEW_HEIGHT);

    // Zone de mort en bas de l'ecran (avec marge)
    float bottomLimit = camera.position.y - VIEW_HEIGHT / 2f + 1.5f;
    if (player.getWorldY() < bottomLimit) {
      onGameOver();
      return;
    }

    // Limites laterales
    float halfWidth = VIEW_WIDTH / 2f;
    if (player.getWorldX() < -halfWidth - 0.8f || player.getWorldX() > halfWidth + 0.8f) {
      onGameOver();
      return;
    }

    bestLine = Math.max(bestLine, laneY);
    scoreLines = Math.max(0, bestLine);
  }

  private void onGameOver() {
    if (gameOver) return;
    gameOver = true;
    showDeathFlash = true;
    deathFlashTimer = 0f;
    ui.showGameOver(() -> resetWorld());
  }

  @Override
  public void resize(int width, int height) {
    viewport.update(width, height, true);
    ui.resize(width, height);
  }

  @Override
  public void dispose() {
    shapes.dispose();
    ui.dispose();
  }
}
