package com.crossyroad;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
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

  public MenuScreen(CrossyRoadGame game) {
    this.game = game;
    this.stage = new Stage(new ScreenViewport());
    this.skin = UISkinFactory.createSkin();

    buildUi();
  }

  private void buildUi() {
    Table root = new Table();
    root.setFillParent(true);
    root.center().pad(24f);

    Label title = new Label("Crossy Road Lite", skin);
    title.setColor(Color.WHITE);

    TextButton play = new TextButton("Jouer", skin);
    TextButton settings = new TextButton("Settings", skin);
    TextButton howTo = new TextButton("Comment Jouer", skin);

    play.addListener(new ClickListener() {
      @Override
      public void clicked(InputEvent event, float x, float y) {
        game.showGame();
      }
    });

    settings.addListener(new ClickListener() {
      @Override
      public void clicked(InputEvent event, float x, float y) {
        game.showInfo("Settings", "Options a venir: audio, difficulty, controles.");
      }
    });

    howTo.addListener(new ClickListener() {
      @Override
      public void clicked(InputEvent event, float x, float y) {
        game.showInfo("Comment Jouer",
          "- Fleches/WASD: bouger par saut.\n" +
          "- Evite les voitures.\n" +
          "- Traverse les rivieres sur les troncs.\n" +
          "- Ne reste pas trop derriere la camera.");
      }
    });

    root.add(title).padBottom(18f).row();
    root.add(play).width(220f).pad(6f).row();
    root.add(settings).width(220f).pad(6f).row();
    root.add(howTo).width(220f).pad(6f).row();

    stage.addActor(root);
  }

  @Override
  public void show() {
    Gdx.input.setInputProcessor(stage);
  }

  @Override
  public void render(float delta) {
    Gdx.gl.glClearColor(0.08f, 0.1f, 0.12f, 1f);
    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    stage.act(delta);
    stage.draw();
  }

  @Override
  public void resize(int width, int height) {
    stage.getViewport().update(width, height, true);
  }

  @Override
  public void dispose() {
    stage.dispose();
    skin.dispose();
  }
}
