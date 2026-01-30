package com.crossyroad;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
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
  private final ShapeRenderer shapes;

  public InfoScreen(CrossyRoadGame game, String titleText, String bodyText) {
    this.game = game;
    this.stage = new Stage(new ScreenViewport());
    this.skin = UISkinFactory.createSkin();
    this.shapes = new ShapeRenderer();

    buildUi(titleText, bodyText);
  }

  private void buildUi(String titleText, String bodyText) {
    Table root = new Table();
    root.setFillParent(true);
    root.center().pad(32f);

    // Titre avec style
    Label title = new Label(titleText, skin, "title");

    // Corps du texte
    Label body = new Label(bodyText, skin);
    body.setWrap(true);
    body.setAlignment(Align.left);
    body.setColor(new Color(0.85f, 0.85f, 0.85f, 1f));

    // Bouton retour stylise
    TextButton back = new TextButton("RETOUR", skin);
    back.addListener(new ClickListener() {
      @Override
      public void clicked(InputEvent event, float x, float y) {
        stage.addAction(Actions.sequence(
          Actions.fadeOut(0.2f),
          Actions.run(() -> game.showMenu())
        ));
      }
    });

    // Animation d'entree
    root.getColor().a = 0f;
    root.addAction(Actions.fadeIn(0.3f));

    // Layout avec espacement ameliore
    root.add(title).padBottom(32f).row();
    root.add(body).width(350f).padBottom(32f).row();
    root.add(back).width(220f).height(50f);

    stage.addActor(root);
  }

  @Override
  public void show() {
    Gdx.input.setInputProcessor(stage);
  }

  @Override
  public void render(float delta) {
    Color bg = UISkinFactory.BACKGROUND;
    Gdx.gl.glClearColor(bg.r, bg.g, bg.b, 1f);
    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    
    // Element decoratif en bas
    float w = Gdx.graphics.getWidth();
    float h = Gdx.graphics.getHeight();
    
    shapes.begin(ShapeRenderer.ShapeType.Filled);
    // Bande decorative
    shapes.setColor(UISkinFactory.PRIMARY.r * 0.3f, UISkinFactory.PRIMARY.g * 0.3f, UISkinFactory.PRIMARY.b * 0.3f, 1f);
    shapes.rect(0, 0, w, h * 0.05f);
    shapes.rect(0, h * 0.95f, w, h * 0.05f);
    shapes.end();
    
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
    shapes.dispose();
  }
}
