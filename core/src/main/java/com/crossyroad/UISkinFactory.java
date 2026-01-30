package com.crossyroad;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;

public final class UISkinFactory {
  // Palette de couleurs arcade
  public static final Color PRIMARY = new Color(0.2f, 0.8f, 0.4f, 1f);      // Vert arcade
  public static final Color PRIMARY_DARK = new Color(0.15f, 0.6f, 0.3f, 1f);
  public static final Color ACCENT = new Color(1f, 0.85f, 0.2f, 1f);        // Jaune dore
  public static final Color DANGER = new Color(0.95f, 0.3f, 0.25f, 1f);     // Rouge vif
  public static final Color WATER = new Color(0.2f, 0.5f, 0.85f, 1f);       // Bleu eau
  public static final Color BACKGROUND = new Color(0.08f, 0.12f, 0.16f, 1f);
  
  private UISkinFactory() {}

  public static Skin createSkin() {
    Skin skin = new Skin();
    
    // Police plus grande et lisible
    BitmapFont font = new BitmapFont();
    font.getData().setScale(1.5f);
    skin.add("default-font", font);
    
    // Police pour les titres
    BitmapFont titleFont = new BitmapFont();
    titleFont.getData().setScale(2.5f);
    skin.add("title-font", titleFont);
    
    // Police pour le score
    BitmapFont scoreFont = new BitmapFont();
    scoreFont.getData().setScale(2f);
    skin.add("score-font", scoreFont);

    // Bouton avec coins arrondis simules
    Pixmap buttonPixmap = new Pixmap(64, 32, Pixmap.Format.RGBA8888);
    buttonPixmap.setColor(PRIMARY);
    buttonPixmap.fill();
    // Bordure plus claire
    buttonPixmap.setColor(PRIMARY.r + 0.1f, PRIMARY.g + 0.1f, PRIMARY.b + 0.1f, 1f);
    buttonPixmap.drawRectangle(0, 0, 64, 32);
    Texture buttonUp = new Texture(buttonPixmap);
    skin.add("button-up", buttonUp);

    buttonPixmap.setColor(PRIMARY_DARK);
    buttonPixmap.fill();
    buttonPixmap.setColor(PRIMARY_DARK.r + 0.1f, PRIMARY_DARK.g + 0.1f, PRIMARY_DARK.b + 0.1f, 1f);
    buttonPixmap.drawRectangle(0, 0, 64, 32);
    Texture buttonDown = new Texture(buttonPixmap);
    skin.add("button-down", buttonDown);
    
    // Bouton hover
    buttonPixmap.setColor(PRIMARY.r + 0.15f, PRIMARY.g + 0.1f, PRIMARY.b + 0.1f, 1f);
    buttonPixmap.fill();
    Texture buttonOver = new Texture(buttonPixmap);
    skin.add("button-over", buttonOver);
    
    buttonPixmap.dispose();

    // Style label par defaut
    Label.LabelStyle labelStyle = new Label.LabelStyle();
    labelStyle.font = font;
    labelStyle.fontColor = Color.WHITE;
    skin.add("default", labelStyle);
    
    // Style label titre
    Label.LabelStyle titleStyle = new Label.LabelStyle();
    titleStyle.font = titleFont;
    titleStyle.fontColor = ACCENT;
    skin.add("title", titleStyle);
    
    // Style label score
    Label.LabelStyle scoreStyle = new Label.LabelStyle();
    scoreStyle.font = scoreFont;
    scoreStyle.fontColor = Color.WHITE;
    skin.add("score", scoreStyle);

    // Style bouton avec couleurs
    TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
    buttonStyle.up = skin.newDrawable("button-up");
    buttonStyle.down = skin.newDrawable("button-down");
    buttonStyle.over = skin.newDrawable("button-over");
    buttonStyle.font = font;
    buttonStyle.fontColor = Color.WHITE;
    buttonStyle.downFontColor = new Color(0.9f, 0.9f, 0.9f, 1f);
    skin.add("default", buttonStyle);

    return skin;
  }
}
