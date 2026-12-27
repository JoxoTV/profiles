package net.crossprofiles.core.ui;

import net.crossprofiles.core.shared.Pet;
import net.crossprofiles.core.shared.PetItem;
import net.crossprofiles.core.shared.PetKind;
import net.crossprofiles.core.ui.page.PetPicture;
import net.crossprofiles.core.ui.page.PetPicture.Pose;

/**
 * The small animal to the left of the name. From time to time it goes on a trip over the frame, and every kind does something else.
 * The trips lead over edges and free places, so no text and no button gets lost behind it.
 */
final class CardPet {

  /** Width and height on the card. One picture pixel of the animal is as big as one of the frame. */
  static final float SIZE = 16.0F;
  private static final float TRIP_SIZE = 24.0F;
  /** The first trip starts soon, and the others have a break between them. */
  private static final long FIRST_MS = 5_000L;
  private static final long PERIOD_MS = 34_000L;
  private static final long TRIP_MS = 15_000L;
  /** Upper edge of the beam at the top of the frame, and of the plate with the name. */
  private static final float BEAM = 17.0F;
  private static final float PLATE = 31.0F;
  /** Lower edge of the beam at the bottom. */
  private static final float FLOOR = 262.0F;

  private final Painter p;
  private final PetKind kind;
  private final Pet pet;
  private final float homeX;
  private final float homeY;
  /** Middle of the name, where the cat likes to sleep. */
  private final float name;
  private final long time;
  private float x;
  private float y;
  private Pose pose = Pose.IDLE;
  /** It gets bigger on a trip, unless the place there is small. Whatever hangs grows down instead of up. */
  private float size = SIZE;
  private boolean hangs;
  private float solid = 1.0F;

  private CardPet(Painter p, PetKind kind, Pet pet, float[] home, float name, long time) {
    this.p = p;
    this.kind = kind;
    this.pet = pet;
    this.homeX = home[0];
    this.homeY = home[1];
    this.name = name - SIZE / 2;
    this.time = time;
    this.x = this.homeX;
    this.y = this.homeY;
  }

  /**
   * @param home place next to the name
   * @param name middle of the name
   * @param since milliseconds since the card opened, or -1 if the animal stays at home
   */
  static void draw(Painter p, PetKind kind, Pet pet, float[] home, float name, boolean hovered, boolean moving, long time, long since) {
    CardPet card = new CardPet(p, kind, pet, home, name, time);
    long part = since < FIRST_MS ? -1 : (since - FIRST_MS) % PERIOD_MS;
    if (part >= 0 && part < TRIP_MS) {
      float t = (float) part / TRIP_MS;
      if (kind != PetKind.FROG && kind != PetKind.OCTOPUS) {
        card.size = SIZE + (TRIP_SIZE - SIZE) * Math.min(1.0F, Math.min(t, 1.0F - t) * 14.0F);
      }
      card.trip(t);
      return;
    }
    card.pose = !moving ? Pose.IDLE : hovered ? time / 240L % 2 == 0 ? Pose.HAPPY : Pose.IDLE : PetPicture.pose(kind, pet.mood, time);
    if (hovered && moving) {
      card.y -= (float) Math.abs(Math.sin(time / 150.0)) * 2.0F;
    }
    card.picture();
  }

  private void picture() {
    if (this.solid > 0.0F) {
      PetPicture.draw(this.p, this.kind, this.pet.stage(), this.pet.color, PetItem.of(this.pet.item), this.pose, this.x - (this.size - SIZE) / 2, this.y - (this.hangs ? 0 : this.size - SIZE), this.size / PetPicture.SIZE,
          Math.round(255 * Math.min(1.0F, this.solid)) << 24 | 0xFFFFFF);
    }
  }

  /** @param t how much of the trip is over, from 0 to 1 */
  private void trip(float t) {
    switch (this.kind) {
      case BEE -> this.bee(t);
      case DRAGON -> this.dragon(t);
      case FROG -> this.frog(t);
      case CAT -> this.cat(t);
      case FOX -> this.fox(t);
      case SNAIL -> this.snail(t);
      case OCTOPUS -> this.octopus(t);
      case GHOST -> this.ghost(t);
      case TURTLE -> this.turtle(t);
      case BAT -> this.bat(t);
    }
  }

  /** Follows points with their times. Between two of them, it starts and stops softly. */
  private void along(float t, float[]... points) {
    for (int i = 1; i < points.length; i++) {
      if (t <= points[i][0] || i == points.length - 1) {
        float part = Math.max(0.0F, Math.min(1.0F, (t - points[i - 1][0]) / (points[i][0] - points[i - 1][0])));
        float soft = part * part * (3.0F - 2.0F * part);
        this.x = points[i - 1][1] + (points[i][1] - points[i - 1][1]) * soft;
        this.y = points[i - 1][2] + (points[i][2] - points[i - 1][2]) * soft;
        return;
      }
    }
  }

  /** Jump over a gap. The higher it is, the further the way. */
  private void hop(float part, float fromX, float fromY, float toX, float toY, float height) {
    this.x = fromX + (toX - fromX) * part;
    this.y = fromY + (toY - fromY) * part - (float) Math.sin(part * Math.PI) * height;
  }

  private static float part(float t, float from, float to) {
    return Math.max(0.0F, Math.min(1.0F, (t - from) / (to - from)));
  }

  private float[] home(float t) {
    return new float[] {t, this.homeX, this.homeY};
  }

  private Pose steps(long pace) {
    return this.time / pace % 2 == 0 ? Pose.IDLE : Pose.BREATH;
  }

  // --- what every kind does ---

  /** Flies around above the card and lands again. */
  private void bee(float t) {
    this.along(t, this.home(0), new float[] {.1F, this.homeX + 4, 6}, new float[] {.28F, 160, -3}, new float[] {.42F, 262, 5}, new float[] {.55F, 384, -2},
        new float[] {.64F, 408, 40}, new float[] {.74F, 330, 1}, new float[] {.9F, this.homeX + 14, 3}, this.home(1));
    float wild = Math.min(1.0F, Math.min(t, 1.0F - t) * 12.0F);
    this.x += (float) Math.sin(this.time / 210.0) * 5 * wild;
    this.y += (float) Math.sin(this.time / 130.0) * 3 * wild;
    this.pose = this.steps(80);
    for (int i = 1; i < 7; i++) {
      this.p.rect(this.x + 8 - (float) Math.sin((this.time - i * 90) / 210.0) * 5 - i * 3 * (t < .55F ? 1 : -1), this.y + 9 + (float) Math.sin((this.time - i * 110) / 130.0) * 2, 1, 1,
          Math.round(150 * wild * (1 - i / 7.0F)) << 24 | 0xFFE89C);
    }
    this.picture();
  }

  /** Flies to the edge of the frame, sleeps there, and wakes up with a little fire. */
  private void dragon(float t) {
    this.along(t, this.home(0), new float[] {.08F, this.homeX + 16, 0}, new float[] {.2F, 236, BEAM - 15}, new float[] {.84F, 236, BEAM - 15}, new float[] {.94F, this.homeX + 14, 0}, this.home(1));
    if (t < .2F || t > .84F) {
      this.pose = this.time / 170 % 2 == 0 ? Pose.HAPPY : Pose.IDLE;
    } else if (t < .68F) {
      this.pose = Pose.SLEEP;
      for (int i = 0; i < 3; i++) {
        float up = (this.time / 18 + i * 34) % 102 / 102.0F;
        this.p.text("z", this.x + 13 + up * 5, this.y - 1 - up * 11, Math.round(220 * (1 - up)) << 24 | 0xE8F0FF, 0.67F);
      }
    } else {
      this.pose = PetPicture.act(Math.round((t - .68F) * TRIP_MS));
      for (int i = 0; i < 9 && t > .72F && t < .82F; i++) {
        float away = (this.time / 7 + i * 13) % 100 / 100.0F;
        this.p.rect(this.x + 7 - away * 17 * (i % 3 - 1), this.y + 11 + away * 3 - i % 2, 2 - away, 2 - away, Math.round(255 * (1 - away)) << 24 | (i % 2 == 0 ? 0xFFB03C : 0xFF6A2C));
      }
    }
    this.picture();
  }

  /** Hops from badge to badge. It lands below them, so they stay visible. */
  private void frog(float t) {
    float ground = 138;
    float[] stops = {50, 63, 76, 89, 76, 63, 50};
    if (t < .1F) {
      this.hop(part(t, 0, .1F), this.homeX, this.homeY, stops[0], ground, 14);
      this.pose = Pose.HAPPY;
    } else if (t > .9F) {
      this.hop(part(t, .9F, 1), stops[stops.length - 1], ground, this.homeX, this.homeY, 14);
      this.pose = Pose.HAPPY;
    } else {
      float place = part(t, .1F, .9F) * stops.length;
      int stop = Math.min(stops.length - 1, (int) place);
      float rest = place - stop;
      this.x = stops[stop];
      this.y = ground;
      if (rest > .7F && stop < stops.length - 1) {
        this.hop(part(rest, .7F, 1), stops[stop], ground, stops[stop + 1], ground, 12);
        this.pose = Pose.HAPPY;
      } else {
        this.pose = stop == 3 ? PetPicture.act(Math.round(rest / .7F * 2_100)) : this.steps(420);
      }
    }
    this.picture();
  }

  /** Curls up on top of the name. */
  private void cat(float t) {
    float top = PLATE - SIZE;
    this.along(t, this.home(0), new float[] {.05F, this.homeX + 3, top}, new float[] {.16F, this.name, top}, new float[] {.88F, this.name, top}, new float[] {.96F, this.homeX + 2, top}, this.home(1));
    this.pose = t < .16F || t > .88F ? this.steps(130) : t < .2F ? Pose.ACT : t < .78F ? Pose.SLEEP : t < .84F ? Pose.ACT_MOST : Pose.HAPPY;
    if (this.pose == Pose.SLEEP) {
      for (int i = 0; i < 2; i++) {
        float up = (this.time / 22 + i * 60) % 120 / 120.0F;
        this.p.text("z", this.x + 13 + up * 4, this.y + 4 - up * 11, Math.round(220 * (1 - up)) << 24 | 0xFFFFFF, 0.67F);
      }
    }
    this.picture();
  }

  /** Hides behind the card and looks out at other places. */
  private void fox(float t) {
    float up = BEAM - 15;
    if (t < .16F || t > .84F) {
      if (t < .5F) {
        this.along(t, this.home(0), new float[] {.05F, this.homeX + 8, up}, new float[] {.16F, 62, up});
      } else {
        this.along(t, new float[] {.84F, 176, up}, new float[] {.95F, this.homeX + 8, up}, this.home(1));
      }
      this.pose = this.steps(110);
      this.picture();
      return;
    }
    // Only what is above the beam is visible.
    float[] places = {62, 392, 262, 176};
    float place = part(t, .16F, .84F) * places.length;
    int spot = Math.min(places.length - 1, (int) place);
    float rest = place - spot;
    float deep = spot == 0 ? 1 - part(rest, .05F, .3F) : (float) Math.sin(part(rest, .15F, .95F) * Math.PI) * (spot == 3 && rest > .55F ? 1.6F : .72F);
    if (spot == 0) {
      deep = rest < .3F ? deep : 0;
    }
    if (spot == 3 && rest > .55F) {
      deep = 1;
    }
    this.x = places[spot];
    this.y = BEAM + 1 - 16 * Math.min(1, deep);
    this.pose = this.time / 300 % 5 == 0 ? Pose.BLINK : rest > .6F ? Pose.ACT_MORE : Pose.IDLE;
    this.p.pushClip(-20, -30, 480, BEAM + 30);
    this.picture();
    this.p.popClip();
  }

  /** Crawls over the frame and leaves a line of shiny pixels. */
  private void snail(float t) {
    float from = 330;
    float right = this.homeX + 2;
    float way = part(t, .1F, .93F);
    if (t < .1F) {
      this.shell(t / .1F, from, BEAM - 15);
      return;
    }
    if (t > .93F) {
      this.hop(part(t, .93F, 1), right, BEAM - 15, this.homeX, this.homeY, 3);
    } else {
      this.x = from - (from - right) * way;
      this.y = BEAM - 15;
    }
    for (int i = 0; i < 46; i++) {
      float at = this.x + 15 + i * 4;
      if (at < from + 14) {
        float light = (1 - i / 46.0F) * (.55F + .45F * (float) Math.sin(this.time / 260.0 + i * 1.9));
        this.p.rect(at, BEAM - (i % 3 == 0 ? 1 : 0), i % 4 == 0 ? 2 : 1, 1, Math.round(230 * Math.max(0, light)) << 24 | (i % 2 == 0 ? 0xD8FAFF : 0xFFF4C0));
      }
    }
    this.pose = this.time / 1_100 % 6 == 5 ? Pose.BLINK : this.steps(420);
    this.picture();
  }

  /** Goes into its shell at home and comes out somewhere else. */
  private void shell(float part, float toX, float toY) {
    if (part >= .5F) {
      this.x = toX;
      this.y = toY;
    }
    this.solid = Math.abs(part - .5F) * 2.4F;
    this.pose = Pose.ACT_MORE;
    this.picture();
  }

  /** Sits below the badges, holds their box with its arms, and lets bubbles rise. */
  private void octopus(float t) {
    float x = 73;
    float y = 137;
    if (t < .09F || t > .91F) {
      boolean there = t > .045F && t < .955F;
      this.x = there ? x : this.homeX;
      this.y = there ? y : this.homeY;
      this.solid = Math.min(1, Math.abs((t < .5F ? t : 1 - t) - .045F) * 26);
    } else {
      this.x = x + (float) Math.sin(this.time / 900.0) * 9;
      this.y = y + (float) Math.sin(this.time / 500.0);
    }
    this.pose = this.time / 700 % 4 == 3 ? Pose.ACT_MORE : this.time / 350 % 2 == 0 ? Pose.ACT : Pose.HAPPY;
    this.picture();
    for (int i = 0; i < 6; i++) {
      float up = (this.time / 26 + i * 37) % 150 / 150.0F;
      float left = 48 + i * 71 % 62 + (float) Math.sin(this.time / 300.0 + i) * 2;
      float size = 2 + i % 2;
      int color = Math.round(210 * Math.min(1, t * 8) * Math.min(1, (1 - t) * 8) * (1 - up)) << 24;
      this.p.rect(left, 152 - up * 24, size, 1, color | 0xC8F0FF);
      this.p.rect(left, 152 - up * 24 + size, size, 1, color | 0x78C0F0);
      this.p.rect(left - 1, 152 - up * 24 + 1, 1, size - 1, color | 0xA0DCFF);
      this.p.rect(left + size, 152 - up * 24 + 1, 1, size - 1, color | 0xA0DCFF);
    }
  }

  /** Dissolves and shows up at other places around the card. */
  private void ghost(float t) {
    float[][] places = {{this.homeX, this.homeY}, {12, 74}, {410, 112}, {300, 0}, {this.homeX, this.homeY}};
    float place = t * places.length;
    int spot = Math.min(places.length - 1, (int) place);
    float rest = place - spot;
    this.x = places[spot][0] + (float) Math.sin(this.time / 600.0) * (spot % 4 == 0 ? 0 : 3);
    this.y = places[spot][1] + (float) Math.sin(this.time / 430.0) * (spot % 4 == 0 ? 0 : 3);
    float gone = spot == 0 ? 1 - rest : spot == places.length - 1 ? rest : Math.min(rest, 1 - rest) * 2.4F;
    this.pose = gone < .16F ? Pose.ACT_MOST : gone < .36F ? Pose.ACT_MORE : rest > .4F && rest < .6F && spot % 4 != 0 ? Pose.ACT : this.steps(620);
    this.solid = Math.min(1, gone * 6);
    this.picture();
  }

  /** Walks along the plate with the name, slowly, and takes a break in its shell. */
  private void turtle(float t) {
    float from = 270;
    float top = PLATE - SIZE;
    if (t < .1F) {
      this.shell(t / .1F, from, top);
      return;
    }
    if (t > .95F) {
      this.hop(part(t, .95F, 1), this.homeX + 2, top, this.homeX, this.homeY, 3);
      this.pose = Pose.IDLE;
    } else if (t > .48F && t < .6F) {
      this.x = from - (from - this.homeX - 2) * .5F;
      this.y = top;
      this.pose = t < .5F || t > .58F ? Pose.ACT_MORE : Pose.ACT_MOST;
    } else {
      float way = t < .5F ? part(t, .1F, .48F) * .5F : .5F + part(t, .6F, .95F) * .5F;
      this.x = from - (from - this.homeX - 2) * way;
      this.y = top;
      this.pose = this.steps(300);
    }
    this.picture();
  }

  /** Flies around the card in a wide arc and hangs below it with its head down. */
  private void bat(float t) {
    this.along(t, this.home(0), new float[] {.05F, this.homeX - 20, 4}, new float[] {.12F, 14, 66}, new float[] {.2F, 12, 190}, new float[] {.27F, 90, FLOOR + 6}, new float[] {.33F, 211, FLOOR},
        new float[] {.72F, 211, FLOOR}, new float[] {.8F, 350, FLOOR + 5}, new float[] {.86F, 414, 180}, new float[] {.92F, 410, 40}, new float[] {.96F, 250, 0}, this.home(1));
    if (t > .33F && t < .72F) {
      this.hangs = true;
      this.pose = this.time / 1_300 % 5 == 4 ? Pose.ACT_MORE : t < .6F ? Pose.SLEEP : Pose.ACT;
      this.x += (float) Math.sin(this.time / 700.0);
    } else {
      this.pose = this.steps(90);
      this.y += (float) Math.sin(this.time / 120.0) * 2 * Math.min(1, Math.min(t, 1 - t) * 14);
    }
    this.picture();
  }
}
