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
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class InfoScreen extends ScreenAdapter {
  private final CrossyRoadGame game;
  private final Stage stage;
  private final Skin skin;

  public InfoScreen(CrossyRoadGame game, String titleText, String bodyText) {
    this.game = game;
    this.stage = new Stage(new ScreenViewport());
    this.skin = UISkinFactory.createSkin();

    buildUi(titleText, bodyText);
  }

  private void buildUi(String titleText, String bodyText) {
    Table root = new Table();
    root.setFillParent(true);
    root.center().pad(24f);

    Label title = new Label(titleText, skin);
    title.setColor(Color.WHITE);

    Label body = new Label(bodyText, skin);
    body.setWrap(true);
    body.setAlignment(Align.center);
    body.setColor(Color.LIGHT_GRAY);

    TextButton back = new TextButton("Retour", skin);
    back.addListener(new ClickListener() {
      @Override
      public void clicked(InputEvent event, float x, float y) {
        game.showMenu();
      }
    });

    root.add(title).padBottom(18f).row();
    root.add(body).width(300f).padBottom(18f).row();
    root.add(back).width(200f);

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
