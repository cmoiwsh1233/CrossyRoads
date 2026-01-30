package com.crossyroad;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;

public final class UISkinFactory {
  private UISkinFactory() {}

  public static Skin createSkin() {
    Skin skin = new Skin();
    BitmapFont font = new BitmapFont();
    skin.add("default-font", font);

    Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
    pixmap.setColor(0.2f, 0.2f, 0.2f, 1f);
    pixmap.fill();
    Texture bg = new Texture(pixmap);
    skin.add("button-up", bg);

    pixmap.setColor(0.4f, 0.4f, 0.4f, 1f);
    pixmap.fill();
    Texture bgDown = new Texture(pixmap);
    skin.add("button-down", bgDown);
    pixmap.dispose();

    Label.LabelStyle labelStyle = new Label.LabelStyle();
    labelStyle.font = font;
    skin.add("default", labelStyle);

    TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
    buttonStyle.up = skin.newDrawable("button-up");
    buttonStyle.down = skin.newDrawable("button-down");
    buttonStyle.font = font;
    skin.add("default", buttonStyle);

    return skin;
  }
}
