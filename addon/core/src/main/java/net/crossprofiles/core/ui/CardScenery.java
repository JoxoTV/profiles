package net.crossprofiles.core.ui;

/**
 * The landscape inside of a frame. It has three layers that move a little with the mouse, the near ones more than the far ones,
 * and in front of them everything flies that belongs to the place: petals, snow, bubbles, or sparks.
 */
final class CardScenery {

  /** Upper left corner and size of a layer. The same numbers live in Frames and CardScenes in tools/art. */
  private static final float LEFT = 28.0F;
  private static final float TOP = 15.0F;
  private static final float WIDE = 382.0F;
  private static final float HIGH = 250.0F;
  /** The part that is visible. It ends below the wood of the frame, so there never is an edge. */
  private static final float[] INSIDE = {41, 22, 356, 236};
  private static final String[] LAYERS = {"far", "middle", "near"};
  /** How far a layer goes to the side at most. */
  private static final float[] REACH = {2.0F, 5.0F, 10.0F};
  private static final float FLAT = 0.55F;

  /** Where the landscape looks right now, from -1 to 1. It follows the mouse softly. */
  private float lookX;
  private float lookY;
  private long before;
  private Painter p;
  private long time;

  void draw(Painter painter, ProfileView.Scene scene, String frame) {
    this.p = painter;
    this.time = scene.animations ? scene.time : 0L;
    this.look(scene);
    this.p.pushClip(INSIDE[0], INSIDE[1], INSIDE[2], INSIDE[3]);
    for (int i = 0; i < LAYERS.length; i++) {
      this.p.texture(ShopArt.scene(frame, LAYERS[i]), LEFT - this.lookX * REACH[i], TOP - this.lookY * REACH[i] * FLAT, WIDE, HIGH);
      if (i == 0) {
        this.behind(frame);
      }
    }
    if (scene.animations) {
      this.weather(frame, scene.calm);
    }
    this.p.popClip();
  }

  private void look(ProfileView.Scene scene) {
    float wantedX = 0.0F;
    float wantedY = 0.0F;
    if (scene.depth && scene.animations && scene.mouseX > -100.0F && scene.mouseX != -1.0F) {
      wantedX = Math.max(-1.0F, Math.min(1.0F, (scene.mouseX - GuiSlots.CANVAS_W / 2) / (GuiSlots.CANVAS_W / 2)));
      wantedY = Math.max(-1.0F, Math.min(1.0F, (scene.mouseY - GuiSlots.CANVAS_H / 2) / (GuiSlots.CANVAS_H / 2)));
    }
    float passed = this.before == 0L ? 1.0F : Math.min(1.0F, Math.max(0L, scene.time - this.before) / 260.0F);
    this.before = scene.time;
    this.lookX += (wantedX - this.lookX) * passed;
    this.lookY += (wantedY - this.lookY) * passed;
  }

  private static int alpha(int color, float solid) {
    return Math.round(255 * Math.max(0.0F, Math.min(1.0F, solid))) << 24 | color & 0xFFFFFF;
  }

  /** Runs from 0 to 1 again and again. Every {@code i} has its own beat. */
  private float run(int i, float pace) {
    float place = this.time / pace + i * 0.618F;
    return place - (float) Math.floor(place);
  }

  private static float spread(int i, int step) {
    return Math.floorMod(i * step + 13, 356);
  }

  // --- between the far layer and the others ---

  private void behind(String frame) {
    switch (frame) {
      case "ocean" -> {
        // Small fish in the distance.
        for (int i = 0; i < 9; i++) {
          boolean right = i % 2 == 0;
          float way = this.run(i, 26_000 + i * 3_100);
          float x = 41 + (right ? way : 1 - way) * 380 - 12;
          float y = 60 + i * 41 % 118 + (float) Math.sin(this.time / 700.0 + i) * 3;
          int color = i % 3 == 0 ? 0xB0FFC878 : i % 3 == 1 ? 0xA078D8E8 : 0xA0F090A8;
          this.p.rect(x, y, 6, 3, color);
          this.p.rect(x + 1, y - 1, 4, 5, color);
          this.p.rect(right ? x - 2 : x + 6, y - 1, 2, 2, color);
          this.p.rect(right ? x - 2 : x + 6, y + 2, 2, 2, color);
          this.p.rect(right ? x + 4 : x + 1, y, 1, 1, 0xC0101820);
        }
      }
      case "starry_sky", "planets", "the_end", "snow", "eclipse", "fireworks" -> {
        for (int i = 0; i < 26; i++) {
          float light = (float) Math.sin(this.time / 420.0 + i * 2.1);
          if (light > 0) {
            float x = 41 + spread(i, 97);
            float y = 24 + i * 53 % 96;
            this.p.rect(x, y, 1, 1, alpha(0xFFFFFF, light));
            if (i % 6 == 0) {
              this.p.rect(x - 1, y, 3, 1, alpha(0xD0E0FF, light * 0.6F));
              this.p.rect(x, y - 1, 1, 3, alpha(0xD0E0FF, light * 0.6F));
            }
          }
        }
        this.shootingStar();
      }
      default -> {
      }
    }
  }

  private void shootingStar() {
    long turn = this.time / 9_000L;
    float part = this.time % 9_000L / 1_100.0F;
    if (this.time == 0L || part > 1.0F) {
      return;
    }
    float x = 90 + turn * 71 % 220 + part * 90;
    float y = 28 + turn * 37 % 40 + part * 38;
    for (int i = 0; i < 14; i++) {
      this.p.rect(x - i * 2.3F, y - i, 2, 1, alpha(i < 3 ? 0xFFFFFF : 0xB0D0FF, (1 - i / 14.0F) * (1 - part)));
    }
  }

  // --- in front ---

  private void weather(String frame, boolean calm) {
    int part = calm ? 3 : 1;
    switch (frame) {
      case "cherry_blossom" -> this.falling(34 / part, 8_500, 14, 2, 1, 0xFFB8D4, 0xFFE4EE, 0xF890B8);
      case "autumn" -> this.falling(28 / part, 9_000, 18, 3, 2, 0xE87C20, 0xD8502C, 0xF8B840);
      case "snow" -> this.falling(80 / part, 9_500, 9, 1, 1, 0xFFFFFF, 0xDCECFF, 0xFFFFFF);
      case "default_gray" -> this.falling(54 / part, 11_000, 8, 1, 1, 0xFFFFFF, 0xE4F0FF, 0xFFFFFF);
      case "nether" -> this.rising(46 / part, 7_000, 12, 0xFFB040, 0xFF6020, 0xFFE080);
      case "eclipse" -> this.rising(24 / part, 13_000, 7, 0xC8C8D8, 0x9090A4, 0xFFFFFF);
      case "the_end" -> this.rising(38 / part, 10_000, 10, 0xD890FF, 0xA050E0, 0xF4D8FF);
      case "honey_oak", "sunflower" -> this.rising(26 / part, 14_000, 16, 0xFFE89C, 0xFFD060, 0xFFFFE0);
      case "mossy_forest", "stone" -> this.fireflies(22 / part);
      case "ocean" -> this.bubbles(20 / part);
      case "desert" -> this.gusts(26 / part, 0xFFE0A0, 0xE8B468);
      case "wind" -> this.gusts(18 / part, 0xFFFFFF, 0xD0F0FF);
      case "fireworks" -> this.falling(26 / part, 6_500, 5, 1, 1, 0xFFE07A, 0xFF90C0, 0x90D0FF);
      default -> {
      }
    }
  }

  private void falling(int count, float pace, float sway, float wide, float high, int... colors) {
    for (int i = 0; i < count; i++) {
      float part = this.run(i, pace + i % 5 * 900);
      float x = INSIDE[0] + spread(i, 89) + (float) Math.sin(this.time / 900.0 + i * 1.3) * sway - part * 16;
      float y = INSIDE[1] - 4 + part * (INSIDE[3] + 8);
      boolean flat = (this.time / 260 + i) % 2 == 0;
      this.p.rect(x, y, wide > 1 && !flat ? high : wide, wide > 1 && !flat ? wide : high, alpha(colors[i % colors.length], i % 3 == 0 ? 0.65F : 0.95F));
    }
  }

  private void rising(int count, float pace, float sway, int... colors) {
    for (int i = 0; i < count; i++) {
      float part = this.run(i, pace + i % 7 * 700);
      float x = INSIDE[0] + spread(i, 71) + (float) Math.sin(this.time / 1_100.0 + i * 1.7) * sway;
      float y = INSIDE[1] + INSIDE[3] - part * (INSIDE[3] + 6);
      float size = i % 4 == 0 ? 2 : 1;
      this.p.rect(x, y, size, size, alpha(colors[i % colors.length], (float) Math.sin(part * Math.PI) * 0.95F));
    }
  }

  private void fireflies(int count) {
    for (int i = 0; i < count; i++) {
      double turn = this.time / (2_100.0 + i % 5 * 320) + i * 2.2;
      float light = (float) Math.sin(this.time / 500.0 + i * 1.9);
      if (light > 0) {
        float x = INSIDE[0] + spread(i, 83) + (float) Math.cos(turn) * 12;
        float y = 80 + i * 47 % 172 + (float) Math.sin(turn * 1.4) * 9;
        this.p.rect(x - 1, y, 3, 1, alpha(0xD8F878, light * 0.4F));
        this.p.rect(x, y - 1, 1, 3, alpha(0xD8F878, light * 0.4F));
        this.p.rect(x, y, 1, 1, alpha(0xFCFFD0, light));
      }
    }
  }

  private void bubbles(int count) {
    for (int i = 0; i < count; i++) {
      float part = this.run(i, 8_000 + i % 6 * 1_300);
      float size = 2 + i % 3;
      float x = INSIDE[0] + spread(i, 61) + (float) Math.sin(this.time / 600.0 + i) * 4;
      float y = INSIDE[1] + INSIDE[3] - part * (INSIDE[3] + 8);
      int rim = alpha(0xD8F8FF, 0.75F * (1 - part * 0.6F));
      this.p.rect(x + 1, y, size, 1, rim);
      this.p.rect(x + 1, y + size + 1, size, 1, rim);
      this.p.rect(x, y + 1, 1, size, rim);
      this.p.rect(x + size + 1, y + 1, 1, size, rim);
      this.p.rect(x + 1, y + 1, 1, 1, alpha(0xFFFFFF, 0.9F));
    }
  }

  private void gusts(int count, int bright, int dark) {
    for (int i = 0; i < count; i++) {
      float part = this.run(i, 5_200 + i % 5 * 800);
      float x = INSIDE[0] - 20 + part * (INSIDE[2] + 40);
      float y = 40 + i * 43 % 214 + (float) Math.sin(part * 9 + i) * 5;
      this.p.rect(x, y, 3 + i % 4 * 3, 1, alpha(i % 2 == 0 ? bright : dark, (float) Math.sin(part * Math.PI) * 0.7F));
    }
  }
}
