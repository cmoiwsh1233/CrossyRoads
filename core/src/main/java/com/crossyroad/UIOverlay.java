package com.crossyroad;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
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
  private final Label highScoreLabel;
  private final Table gameOverTable;
  private final Table scorePanel;
  private final TextButton restartButton;
  private final TextButton menuButton;
  private final Label finalScoreLabel;
  private final ShapeRenderer shapes;
  
  private int highScore = 0;
  private int displayedScore = 0;
  private int targetScore = 0;
  private float scoreAnimTimer = 0f;

  public UIOverlay() {
    stage = new Stage(new ScreenViewport());
    skin = UISkinFactory.createSkin();
    shapes = new ShapeRenderer();

    // Panel de score en haut
    scorePanel = new Table();
    scorePanel.setFillParent(true);
    scorePanel.top().pad(16f);
    
    // Score avec style ameliore
    scoreLabel = new Label("0", skin, "score");
    highScoreLabel = new Label("BEST: 0", skin);
    highScoreLabel.setColor(UISkinFactory.ACCENT);
    
    Table scoreContainer = new Table();
    scoreContainer.add(scoreLabel).row();
    scoreContainer.add(highScoreLabel).padTop(4f);
    
    scorePanel.add(scoreContainer);
    stage.addActor(scorePanel);

    // Ecran Game Over
    gameOverTable = new Table();
    gameOverTable.setFillParent(true);
    gameOverTable.center();

    Label gameOverLabel = new Label("GAME OVER", skin, "title");
    gameOverLabel.setColor(UISkinFactory.DANGER);
    
    finalScoreLabel = new Label("Score: 0", skin, "score");
    
    restartButton = new TextButton("REJOUER", skin);
    menuButton = new TextButton("MENU", skin);

    // Layout du game over
    Table buttonRow = new Table();
    buttonRow.add(restartButton).width(180f).height(50f).pad(8f);
    buttonRow.add(menuButton).width(180f).height(50f).pad(8f);

    gameOverTable.add(gameOverLabel).padBottom(24f).row();
    gameOverTable.add(finalScoreLabel).padBottom(32f).row();
    gameOverTable.add(buttonRow);
    gameOverTable.setVisible(false);
    gameOverTable.getColor().a = 0f;

    stage.addActor(gameOverTable);
  }

  public void render(float delta, int score) {
    targetScore = score;
    
    // Animation fluide du score
    if (displayedScore < targetScore) {
      scoreAnimTimer += delta * 10f;
      displayedScore = Math.min(displayedScore + Math.max(1, (int)(scoreAnimTimer)), targetScore);
      if (displayedScore >= targetScore) {
        scoreAnimTimer = 0f;
      }
    }
    
    scoreLabel.setText(String.valueOf(displayedScore));
    
    // Mise a jour du high score
    if (score > highScore) {
      highScore = score;
      highScoreLabel.setText("BEST: " + highScore);
    }
    
    stage.act(delta);
    stage.draw();
  }

  public void setInputProcessor() {
    Gdx.input.setInputProcessor(stage);
  }

  public void showGameOver(Runnable onRestart) {
    finalScoreLabel.setText("Score: " + targetScore);
    
    gameOverTable.setVisible(true);
    gameOverTable.clearActions();
    gameOverTable.addAction(Actions.fadeIn(0.4f));
    
    restartButton.clearListeners();
    restartButton.addListener(new ClickListener() {
      @Override
      public void clicked(InputEvent event, float x, float y) {
        gameOverTable.addAction(Actions.sequence(
          Actions.fadeOut(0.2f),
          Actions.run(() -> {
            gameOverTable.setVisible(false);
            onRestart.run();
          })
        ));
      }
    });
    
    menuButton.clearListeners();
    menuButton.addListener(new ClickListener() {
      @Override
      public void clicked(InputEvent event, float x, float y) {
        // Le bouton menu ne fait rien pour l'instant
        // On pourrait ajouter game.showMenu() si on avait la reference
        gameOverTable.addAction(Actions.sequence(
          Actions.fadeOut(0.2f),
          Actions.run(() -> {
            gameOverTable.setVisible(false);
            onRestart.run();
          })
        ));
      }
    });
  }

  public void reset() {
    gameOverTable.setVisible(false);
    gameOverTable.getColor().a = 0f;
    displayedScore = 0;
    targetScore = 0;
    scoreAnimTimer = 0f;
  }

  public void resize(int width, int height) {
    stage.getViewport().update(width, height, true);
  }

  @Override
  public void dispose() {
    stage.dispose();
    skin.dispose();
    shapes.dispose();
  }
}
