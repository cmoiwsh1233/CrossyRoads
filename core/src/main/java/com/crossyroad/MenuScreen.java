package com.crossyroad;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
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
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class MenuScreen extends ScreenAdapter {
  private final CrossyRoadGame game;
  private final Stage stage;
  private final Skin skin;
  private final ShapeRenderer shapes;
  private float animTimer = 0f;

  public MenuScreen(CrossyRoadGame game) {
    this.game = game;
    this.stage = new Stage(new ScreenViewport());
    this.skin = UISkinFactory.createSkin();
    this.shapes = new ShapeRenderer();

    buildUi();
  }

  private void buildUi() {
    Table root = new Table();
    root.setFillParent(true);
    root.center().pad(32f);

    // Titre avec style arcade
    Label title = new Label("CROSSY ROAD", skin, "title");
    Label subtitle = new Label("L I T E", skin);
    subtitle.setColor(UISkinFactory.PRIMARY);

    // Boutons stylises
    TextButton play = new TextButton("JOUER", skin);
    TextButton settings = new TextButton("OPTIONS", skin);
    TextButton howTo = new TextButton("COMMENT JOUER", skin);

    // Animation d'entree
    root.getColor().a = 0f;
    root.addAction(Actions.fadeIn(0.5f));

    play.addListener(new ClickListener() {
      @Override
      public void clicked(InputEvent event, float x, float y) {
        stage.addAction(Actions.sequence(
          Actions.fadeOut(0.3f),
          Actions.run(() -> game.showGame())
        ));
      }
    });

    settings.addListener(new ClickListener() {
      @Override
      public void clicked(InputEvent event, float x, float y) {
        game.showInfo("OPTIONS", 
          "Audio: Bientot disponible\n\n" +
          "Difficulte: Adaptative\n\n" +
          "Controles: WASD / Fleches");
      }
    });

    howTo.addListener(new ClickListener() {
      @Override
      public void clicked(InputEvent event, float x, float y) {
        game.showInfo("COMMENT JOUER",
          "DEPLACEMENT\n" +
          "Fleches ou WASD pour sauter\n\n" +
          "OBJECTIF\n" +
          "Avance le plus loin possible!\n\n" +
          "DANGERS\n" +
          "- Evite les voitures\n" +
          "- Saute sur les troncs pour traverser l'eau\n" +
          "- Ne reste pas derriere la camera!");
      }
    });

    // Layout
    root.add(title).padBottom(4f).row();
    root.add(subtitle).padBottom(48f).row();
    root.add(play).width(280f).height(56f).pad(8f).row();
    root.add(settings).width(280f).height(56f).pad(8f).row();
    root.add(howTo).width(280f).height(56f).pad(8f).row();

    stage.addActor(root);
  }

  @Override
  public void show() {
    Gdx.input.setInputProcessor(stage);
  }

  @Override
  public void render(float delta) {
    animTimer += delta;
    
    // Fond avec degrade subtil
    Color bg = UISkinFactory.BACKGROUND;
    Gdx.gl.glClearColor(bg.r, bg.g, bg.b, 1f);
    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    
    // Dessiner des elements decoratifs animes
    shapes.begin(ShapeRenderer.ShapeType.Filled);
    drawDecorativeElements();
    shapes.end();
    
    stage.act(delta);
    stage.draw();
  }
  
  private void drawDecorativeElements() {
    float w = Gdx.graphics.getWidth();
    float h = Gdx.graphics.getHeight();
    
    // Bandes de route decoratives en bas
    shapes.setColor(0.15f, 0.15f, 0.17f, 1f);
    shapes.rect(0, 0, w, h * 0.15f);
    
    // Lignes de route animees
    shapes.setColor(1f, 1f, 1f, 0.3f);
    float lineOffset = (animTimer * 100f) % 80f;
    for (int i = -1; i < w / 80 + 2; i++) {
      float x = i * 80f + lineOffset;
      shapes.rect(x, h * 0.07f, 40f, 6f);
    }
    
    // Herbe en haut
    shapes.setColor(UISkinFactory.PRIMARY.r * 0.6f, UISkinFactory.PRIMARY.g * 0.6f, UISkinFactory.PRIMARY.b * 0.6f, 1f);
    shapes.rect(0, h * 0.85f, w, h * 0.15f);
    
    // Petits carres decoratifs (arbres simplifies)
    shapes.setColor(0.1f, 0.4f, 0.15f, 1f);
    for (int i = 0; i < 8; i++) {
      float x = (i * w / 8f) + (float)Math.sin(animTimer + i) * 5f;
      shapes.rect(x, h * 0.87f, 20f, 30f);
    }
  }

  @Override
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
