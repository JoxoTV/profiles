package net.crossprofiles.core.ui.page;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.crossprofiles.core.shared.Pet;
import net.crossprofiles.core.shared.PetItem;
import net.crossprofiles.core.shared.PetKind;
import net.crossprofiles.core.ui.Painter;

/** Draws an animal with its color, its stage, and the thing that it wears. The mood decides what it does while nobody looks after it. */
public final class PetPicture {

  /** Pictures of an animal, in the order of its sheet. The last three belong to what only this kind can do. */
  public enum Pose {
    IDLE,
    BREATH,
    BLINK,
    SLEEP,
    HAPPY,
    ACT,
    ACT_MORE,
    ACT_MOST
  }

  /** Width and height of a picture. */
  public static final float SIZE = 48.0F;
  private static final int STAGES = Pet.Stage.values().length;
  /** One thing to do takes this long. */
  private static final long TURN_MS = 5_200L;
  private static final long BREATH_MS = 620L;
  private static final Map<PetKind, Painter.Sheet> SHEETS = new EnumMap<>(PetKind.class);
  private static final Map<PetKind, Painter.Sheet> ITEMS = new EnumMap<>(PetKind.class);
  /** Five numbers for every picture: the head, the neck, and whether nothing fits on it right now. Every animal has a line for each stage. */
  private static final Map<String, List<int[]>> PLACES = places();
  private static final int NUMBERS = 5;

  static {
    for (PetKind kind : PetKind.values()) {
      SHEETS.put(kind, new Painter.Sheet("pet_" + kind.key() + ".png", Pose.values().length, STAGES * kind.colors().size(), 48, 48));
      ITEMS.put(kind, new Painter.Sheet("pet_items_" + kind.key() + ".png", PetItem.values().length, STAGES, 48, 48));
    }
  }

  private PetPicture() {
  }

  private static Map<String, List<int[]>> places() {
    Map<String, List<int[]>> places = new HashMap<>();
    try (InputStream stream = PetPicture.class.getResourceAsStream("/assets/profiles/pets.txt")) {
      if (stream != null) {
        for (String line : new String(stream.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
          String[] parts = line.trim().split(" ");
          int[] numbers = new int[parts.length - 1];
          for (int i = 0; i < numbers.length; i++) {
            numbers[i] = Integer.parseInt(parts[i + 1]);
          }
          places.computeIfAbsent(parts[0], ignored -> new ArrayList<>()).add(numbers);
        }
      }
    } catch (IOException ignored) {
      // Without the places, the things stay where they are.
    }
    return places;
  }

  /** What an animal does at this moment. Every animal has its own rhythm. */
  public static Pose pose(PetKind kind, String mood, long time) {
    long own = time + kind.ordinal() * 1_730L;
    long turn = own / TURN_MS;
    long part = own % TURN_MS;
    int chance = (int) Math.floorMod(turn * 7_919L + kind.ordinal() * 31L, 10L);
    boolean acts = switch (mood) {
      case "playful" -> chance < 5;
      case "sleepy" -> chance < 1;
      case "curious", "brave" -> chance < 4;
      case "shy" -> chance < 3;
      default -> chance < 2;
    };
    boolean sleeps = switch (mood) {
      case "sleepy" -> chance > 3;
      case "cozy" -> chance > 6;
      case "playful", "brave" -> false;
      default -> chance == 9;
    };
    if (sleeps) {
      return Pose.SLEEP;
    }
    if (acts && part < 2_100L) {
      return mood.equals("playful") && chance % 2 == 0 ? part / 260L % 2 == 0 ? Pose.HAPPY : Pose.IDLE : act(part);
    }
    if (own % 3_300L < 130L) {
      return Pose.BLINK;
    }
    return own / BREATH_MS % 2 == 0 ? Pose.IDLE : Pose.BREATH;
  }

  /** The three pictures forth and back. */
  public static Pose act(long part) {
    long step = part / 300L;
    return switch ((int) Math.min(6L, step)) {
      case 0, 6 -> Pose.ACT;
      case 1, 5 -> Pose.ACT_MORE;
      default -> Pose.ACT_MOST;
    };
  }

  public static void draw(Painter p, PetKind kind, Pet pet, Pose pose, float x, float y, float scale) {
    draw(p, kind, pet.stage(), pet.color, PetItem.of(pet.item), pose, x, y, scale, 0xFFFFFFFF);
  }

  /** @param x left edge of the picture, whose animal stands in the middle and at the bottom */
  public static void draw(Painter p, PetKind kind, Pet.Stage stage, String color, PetItem item, Pose pose, float x, float y, float scale, int tint) {
    int row = Math.max(0, kind.colors().indexOf(color)) * STAGES + stage.ordinal();
    int[] still = place(kind, stage, Pose.IDLE);
    int[] now = place(kind, stage, pose);
    boolean shows = item != null && item.fits(kind) && now[4] == 0;
    if (shows && item == PetItem.WINGS) {
      wear(p, kind, stage, item, x, y, scale, now[2] - still[2], now[3] - still[3], tint);
    }
    p.part(SHEETS.get(kind), pose.ordinal(), row, x, y, scale, tint);
    if (shows && item != PetItem.WINGS) {
      boolean neck = item == PetItem.SCARF;
      wear(p, kind, stage, item, x, y, scale, neck ? now[2] - still[2] : now[0] - still[0], neck ? now[3] - still[3] : now[1] - still[1], tint);
    }
  }

  private static void wear(Painter p, PetKind kind, Pet.Stage stage, PetItem item, float x, float y, float scale, int dx, int dy, int tint) {
    p.part(ITEMS.get(kind), item.ordinal(), stage.ordinal(), x + dx * scale, y + dy * scale, scale, tint);
  }

  private static int[] place(PetKind kind, Pet.Stage stage, Pose pose) {
    List<int[]> stages = PLACES.get(kind.key());
    int from = pose.ordinal() * NUMBERS;
    return stages == null ? new int[] {24, 10, 24, 24, 0} : Arrays.copyOfRange(stages.get(stage.ordinal()), from, from + NUMBERS);
  }
}
