package com.crossyroad;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class UIOverlay implements Disposable {
  private final Stage stage;
  private final Skin skin;
  private final Label scoreLabel;
  private final Table gameOverTable;
  private final TextButton restartButton;

  public UIOverlay() {
    stage = new Stage(new ScreenViewport());
    skin = UISkinFactory.createSkin();

    scoreLabel = new Label("Score: 0", skin);
    scoreLabel.setColor(Color.WHITE);

    Table root = new Table();
    root.setFillParent(true);
    root.top().left().pad(12f);
    root.add(scoreLabel);
    stage.addActor(root);

    gameOverTable = new Table();
    gameOverTable.setFillParent(true);
    gameOverTable.center();

    Label gameOverLabel = new Label("GAME OVER", skin);
    gameOverLabel.setColor(Color.WHITE);

    restartButton = new TextButton("Restart", skin);

    gameOverTable.add(gameOverLabel).pad(8f).row();
    gameOverTable.add(restartButton).pad(8f);
    gameOverTable.setVisible(false);

    stage.addActor(gameOverTable);
  }

  public void render(float delta, int score) {
    scoreLabel.setText("Score: " + score);
    stage.act(delta);
    stage.draw();
  }

  public void setInputProcessor() {
    Gdx.input.setInputProcessor(stage);
  }

  public void showGameOver(Runnable onRestart) {
    gameOverTable.setVisible(true);
    restartButton.clearListeners();
    restartButton.addListener(new ClickListener() {
      @Override
      public void clicked(InputEvent event, float x, float y) {
        gameOverTable.setVisible(false);
        onRestart.run();
      }
    });
  }

  public void reset() {
    gameOverTable.setVisible(false);
  }

  public void resize(int width, int height) {
    stage.getViewport().update(width, height, true);
  }

  @Override
  public void dispose() {
    stage.dispose();
    skin.dispose();
  }
}
