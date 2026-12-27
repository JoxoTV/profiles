package net.crossprofiles.core;

import net.crossprofiles.core.shared.Extras;
import net.crossprofiles.core.shared.Festival;
import net.crossprofiles.core.shared.Garden;
import net.crossprofiles.core.shared.Pet;
import net.crossprofiles.core.shared.PetKind;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import net.crossprofiles.core.client.CommentDate;
import net.crossprofiles.core.command.CommandSuggestions;
import net.crossprofiles.core.command.ProfileAction;
import net.crossprofiles.core.shared.Audience;
import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.BioSanitizer;
import net.crossprofiles.core.shared.Birthday;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.CommentEconomy;
import net.crossprofiles.core.shared.CommentText;
import net.crossprofiles.core.shared.Daily;
import net.crossprofiles.core.shared.DailyStreak;
import net.crossprofiles.core.shared.DailyTask;
import net.crossprofiles.core.shared.EmojiCatalog;
import net.crossprofiles.core.shared.IdleTimer;
import net.crossprofiles.core.shared.Milestones;
import net.crossprofiles.core.shared.Platform;
import net.crossprofiles.core.shared.PlayerNames;
import net.crossprofiles.core.shared.Presence;
import net.crossprofiles.core.shared.Present;
import net.crossprofiles.core.shared.ProfileModels.Profile;
import net.crossprofiles.core.shared.ProfileLinks;
import net.crossprofiles.core.shared.ProfileModels;
import net.crossprofiles.core.shared.RankCatalog;
import net.crossprofiles.core.shared.Season;
import net.crossprofiles.core.shared.Shop;
import net.crossprofiles.core.shared.ShopItem;
import net.crossprofiles.core.ui.BioLayout;
import net.crossprofiles.core.ui.CardSize;
import net.crossprofiles.core.ui.CommentOrder;
import net.crossprofiles.core.ui.GuiSlots;
import net.crossprofiles.core.ui.MenuItem;
import net.crossprofiles.core.ui.Painter;
import net.crossprofiles.core.ui.PlayerLookup;
import net.crossprofiles.core.ui.ProfileEditState;
import net.crossprofiles.core.ui.ProfilePalette;
import net.crossprofiles.core.ui.ShopArt;
import net.crossprofiles.core.ui.TextDraft;
import net.crossprofiles.core.ui.TextWrap;
import net.crossprofiles.core.ui.WindowSlots;

/**
 * Headless unit tests for validation, ranks, bio wrapping, comment economy,
 * streaks, and GUI slot math. These classes stay independent of LabyMod.
 */
public final class ProfilesUnitTests {

  private static int passed;

  public static void main(String[] args) {
    ranks();
    validation();
    bioWrapping();
    emojis();
    commentsAndEconomy();
    commentOrder();
    serverAddress();
    idleTimer();
    presence();
    platforms();
    daily();
    birthdays();
    seasons();
    languages();
    streaks();
    guiSlotsAndPalette();
    badges();
    textures();
    catalogs();
    shop();
    commandSuggestions();
    editState();
    playerLookup();
    festivals();
    pets();
    gardens();
    farm();
    extras();
    if (passed < 1) {
      throw new AssertionError("no checks ran");
    }
  }

  private static String step(String badge, ProfileModels.Profile profile) {
    BadgeCatalog.Step step = BadgeCatalog.step(badge, profile);
    return step.next() + " " + step.unit() + " " + step.reached() + "/" + step.goal() + " of " + step.before() + ", level " + step.level();
  }

  /** The three festivals find their days by themselves, and nobody gets coins twice. */
  private static void festivals() {
    LocalDate door = LocalDate.of(2026, 12, 10);
    check(Festival.CHRISTMAS.total() == 590 && Festival.NEW_YEAR.total() == 100 && Festival.EASTER.total() == 100, "coins of every festival");
    check(Festival.CHRISTMAS.reward(6) == 50 && Festival.CHRISTMAS.reward(24) == 100 && Festival.CHRISTMAS.reward(7) == 20, "Saint Nicholas and Christmas Eve bring more");
    check(Festival.on(LocalDate.of(2026, 12, 1)) == Festival.CHRISTMAS && Festival.on(LocalDate.of(2026, 12, 26)) == Festival.CHRISTMAS && Festival.on(LocalDate.of(2026, 12, 27)) == null, "Christmas is from December 1 to 26");
    check(Festival.on(LocalDate.of(2026, 12, 30)) == Festival.NEW_YEAR && Festival.on(LocalDate.of(2027, 1, 1)) == Festival.NEW_YEAR && Festival.on(LocalDate.of(2027, 1, 2)) == null, "New Year is from December 30 to January 1");
    check(Festival.on(LocalDate.of(2027, 3, 14)) == Festival.EASTER && Festival.on(LocalDate.of(2027, 3, 29)) == Festival.EASTER && Festival.on(LocalDate.of(2027, 3, 30)) == null, "Easter 2027 ends on March 29");
    check(Season.EASTER.nextEnd(LocalDate.of(2028, 1, 1)).equals(LocalDate.of(2028, 4, 17)) && Season.EASTER.nextEnd(LocalDate.of(2030, 1, 1)).equals(LocalDate.of(2030, 4, 22)), "Easter moves every year");
    check("new_year-2026".equals(Festival.NEW_YEAR.edition(LocalDate.of(2026, 12, 31), false)) && "new_year-2026".equals(Festival.NEW_YEAR.edition(LocalDate.of(2027, 1, 1), false)), "the turn of the year belongs to one edition");
    Map<String, List<Integer>> progress = new HashMap<>();
    check(Festival.CHRISTMAS.claim(progress, 11, door, false) == 0, "tomorrow's door is closed");
    check(Festival.CHRISTMAS.claim(progress, 6, door, false) == 50 && Festival.CHRISTMAS.claim(progress, 6, door, false) == 0, "every door opens once");
    check(Festival.CHRISTMAS.claim(progress, 3, LocalDate.of(2026, 12, 26), false) == 20 && Festival.CHRISTMAS.claim(progress, 3, LocalDate.of(2026, 12, 27), false) == 0, "missed doors open until December 26");
    check(Festival.CHRISTMAS.claim(progress, 6, LocalDate.of(2027, 12, 6), false) == 50, "next year, there is a new calendar");
    check(Festival.CHRISTMAS.claim(progress, 0, door, false) == 0 && Festival.CHRISTMAS.claim(progress, 25, door, false) == 0, "there are 24 doors");
    check(Festival.NEW_YEAR.claim(progress, 1, LocalDate.of(2026, 12, 30), false) == 100 && Festival.NEW_YEAR.claim(progress, 1, LocalDate.of(2027, 1, 1), false) == 0, "the reward of New Year comes once for all three days");
    check(Festival.NEW_YEAR.claim(progress, 1, LocalDate.of(2026, 12, 31), true) == 100 && Festival.NEW_YEAR.opened(progress, LocalDate.of(2026, 12, 31), false).size() == 1, "looking at a festival early changes nothing about the real one");
    check(Festival.typed("Weihnachten") == Festival.CHRISTMAS && Festival.typed("pâques") == Festival.EASTER && Festival.typed("silvester") == Festival.NEW_YEAR && Festival.typed("Alex") == null, "festivals in other languages");
    check(Festival.NEW_YEAR.items().size() == 3 && Festival.CHRISTMAS.items().size() == 1 && Festival.EASTER.items().size() == 1, "the things of every season belong to its festival");
    Set<String> words = new HashSet<>();
    for (Festival festival : Festival.values()) {
      for (String word : festival.words()) {
        check(words.add(word) && ProfileAction.of(word) == null, "no other command is called " + word);
      }
    }
  }

  /** Animals grow slowly, keep everything, and one after the other costs coins. */
  private static void pets() {
    Extras extras = new Extras();
    Extras.Turn turn = new Extras.Turn(LocalDate.of(2026, 12, 27), 5L, 900, false);
    check(extras.act("pet.get", "dragon", turn).coins() == 0 && "dragon".equals(extras.pet), "the first animal is free");
    check("already_owned".equals(extras.act("pet.get", "dragon", turn).error()) && "insufficient_coins".equals(extras.act("pet.get", "cat", turn).error()), "every kind once, and the next one costs coins");
    check(extras.act("pet.get", "snail", turn).coins() == -800 && "unknown_pet".equals(extras.act("pet.get", "cow", turn).error()), "a snail costs 800 coins");
    Pet snail = extras.pets.get("snail");
    extras.play(Pet.points(10));
    check(snail.level() == 10 && snail.stage() == Pet.Stage.YOUNG && snail.feats.contains("evolved") && extras.pets.get("dragon").xp == 0, "only the animal on the card learns");
    check(extras.act("pet.show", "dragon", turn).ok() && snail.level() == 10 && "not_owned".equals(extras.act("pet.show", "cat", turn).error()), "changing the animal keeps its level");
    check(extras.act("pet.show", "", turn).ok() && extras.pets.size() == 2, "the card can be without an animal");
    check(extras.act("pet.color", "snail:pink", turn).ok() && "pet_level".equals(extras.act("pet.color", "snail:gold", turn).error()) && "not_owned".equals(extras.act("pet.color", "snail:ice", turn).error()), "colors need their level");
    check(extras.act("pet.item", "snail:bow", turn).ok() && "pet_level".equals(extras.act("pet.item", "snail:crown", turn).error()) && extras.act("pet.item", "snail:", turn).ok(), "things to wear need their level");
    check(extras.act("pet.name", "snail:  Turbo   \u00a7c<b>1 ", turn).ok() && "Turbo cb1".equals(snail.name), "names have no formatting: " + snail.name);
    check("insult".equals(extras.act("pet.name", "snail:Hurensohn", turn).error()), "no insults as names");
    extras.act("pet.show", "snail", turn);
    extras.play(1_000_000);
    check(snail.level() == 50 && snail.progress() == 0 && snail.stage() == Pet.Stage.MASTER && snail.feats.contains("level_50"), "nothing comes after level 50");
    check(Pet.points(50) == 8330 && Pet.needed(1) == 26, "level 50 takes about 140 hours");
    Extras visitor = new Extras();
    extras.pet = "snail";
    check(visitor.stroke(extras, "a", turn.day()).ok() && visitor.stroke(extras, "a", turn.day()).ok() && visitor.stroke(extras, "a", turn.day()).ok(), "strokes three times");
    check("pet_happy".equals(visitor.stroke(extras, "a", turn.day()).error()) && visitor.stroke(extras, "a", turn.day().plusDays(1)).ok() && snail.strokes == 4, "tomorrow again");
    check(visitor.met.equals(List.of("snail")), "every kind counts once as met");
    for (PetKind kind : PetKind.values()) {
      check(kind.colors().size() == 5 && new HashSet<>(kind.colors()).size() == 5, kind + " has five colors");
    }
  }

  /** Plants grow all the time, and friends can help. */
  private static void gardens() {
    Extras owner = new Extras();
    LocalDate summer = LocalDate.of(2027, 7, 1);
    long start = 1_000_000_000L;
    Extras.Turn turn = new Extras.Turn(summer, start, 0, false);
    check(owner.act("garden.plant", "0:poppy", turn).ok() && owner.act("garden.plant", "12:oak", turn).ok() && owner.garden.money == 20, "flowers and trees have places, and the first ones are free");
    check("unknown_plant".equals(owner.act("garden.plant", "1:oak", turn).error()) && "unknown_plant".equals(owner.act("garden.plant", "99:poppy", turn).error()) && "plant_locked".equals(owner.act("garden.plant", "1:orchid", turn).error()), "wrong places and unknown flowers");
    check("place_closed".equals(owner.act("garden.plant", "4:poppy", turn).error()) && "place_closed".equals(owner.act("garden.plant", "16:poppy", turn).error()) && "place_taken".equals(owner.act("garden.plant", "0:daisy", turn).error()), "a place has to be free and open");
    check(owner.act("garden.water", "0", turn).ok() && "already_watered".equals(owner.act("garden.water", "0", turn).error()) && owner.garden.at(0).growth == 15, "once a day");
    check(owner.act("garden.water", "all", turn).ok() && owner.garden.at(12).growth == 15 && owner.garden.at(0).growth == 15 && "already_watered".equals(owner.act("garden.water", "all", turn).error()), "the can only waters what is dry");
    check("not_ripe".equals(owner.act("garden.harvest", "0", turn).error()) && "not_ripe".equals(owner.act("garden.harvest", "all", turn).error()) && "unknown_plant".equals(owner.act("garden.harvest", "1", turn).error()), "nothing is ripe yet");
    owner.play(45);
    check(owner.garden.at(0).ripe() && owner.garden.at(12).stage() == 1 && owner.garden.at(0).progress() == 1.0D, "a poppy blooms after an hour, a tree takes longer");
    owner.live(start + 180 * 360_000L + 5, summer);
    check(owner.garden.at(12).ripe() && owner.garden.time == start + 180 * 360_000L, "everything also grows while nobody plays");
    Extras friend = new Extras();
    check(friend.help(owner, "Alex", summer).ok() && "already_watered".equals(friend.help(owner, "Alex", summer).error()) && owner.garden.news && friend.garden.money == 20 + Garden.THANKS, "a friend helps once a day and gets something for it");
    for (int i = 0; i < 4; i++) {
      check(friend.help(owner, "Freund" + i, summer).ok(), "five friends a day");
    }
    check("garden_wet".equals(friend.help(owner, "Mia", summer).error()) && friend.help(owner, "Mia", summer.plusDays(1)).ok(), "too much water is too much");
    owner.closed = true;
    check("garden_closed".equals(friend.help(owner, "Zoe", summer.plusDays(2)).error()) && owner.visible().garden.plants.isEmpty(), "a closed garden stays private");
    owner.garden.care = 5000;
    owner.garden.money = 10_000;
    check(owner.gifts().isEmpty() && owner.act("garden.plant", "1:starflower", turn).ok(), "rare flowers");
    owner.play(600);
    check(owner.gifts().equals(List.of("butterflies")), "a rare flower in full bloom brings a decoration");
    check(owner.act("garden.harvest", "1", turn).ok() && owner.gifts().equals(List.of("butterflies")), "and it stays after the harvest");
    for (Garden.Seed seed : Garden.Seed.values()) {
      check(seed.gives() == null || Catalog.DECORATIONS.find(seed.gives()).grown(), seed + " brings something from the garden");
    }
    check("only_grown".equals(Shop.buy(Catalog.DECORATIONS, List.of(), 99_999, "vines").error()) && Present.of("decorations/vines") == null, "nobody can buy or give what grows");
    check(Catalog.DECORATIONS.forSale(List.of(), turn.day(), null).stream().noneMatch(ShopItem::grown), "and the shop does not show it");
  }

  /** Harvest, market, and everything that clovers buy. */
  private static void farm() {
    Extras farmer = new Extras();
    LocalDate summer = LocalDate.of(2027, 7, 1);
    Extras.Turn turn = new Extras.Turn(summer, 1_000L, 0, false);
    farmer.act("garden.plant", "0:poppy", turn);
    farmer.act("garden.plant", "1:wheat", turn);
    farmer.act("garden.plant", "12:oak", turn);
    farmer.play(240);
    check(farmer.act("garden.harvest", "all", turn).ok() && farmer.garden.barn.equals(Map.of("poppy", 5, "wheat", 5, "oak", 5)) && farmer.garden.at(0) == null && farmer.garden.at(12).stage() == 3, "everything goes into the barn, and only the tree stays");
    int before = farmer.garden.money;
    int worth = Garden.worth(Garden.Seed.POPPY, 5, summer);
    check(farmer.act("garden.sell", "poppy", turn).ok() && farmer.garden.money == before + worth && worth > 0 && !farmer.garden.barn.containsKey("poppy"), "the market pays with clovers");
    check(farmer.act("garden.sell", "all", turn).ok() && farmer.garden.barn.isEmpty() && "barn_empty".equals(farmer.act("garden.sell", "all", turn).error()), "and takes everything at once");
    check(farmer.act("garden.replant", "", turn).ok() && farmer.garden.at(0).seed.equals("poppy") && farmer.garden.at(1).seed.equals("wheat") && "unknown_plant".equals(farmer.act("garden.replant", "", turn).error()), "the same plants once more");
    farmer.garden.money = 100;
    check(farmer.garden.placePrice() == 10 && farmer.act("garden.buy", "place:4", turn).ok() && farmer.garden.money == 90 && farmer.garden.placePrice() == 24 && farmer.act("garden.plant", "4:daisy", turn).ok(), "a new bed");
    check("already_owned".equals(farmer.act("garden.buy", "place:4", turn).error()) && "already_owned".equals(farmer.act("garden.buy", "place:20", turn).error()) && "already_owned".equals(farmer.act("garden.buy", "place:x", turn).error()), "every bed only once, and only in own fields");
    check("not_enough_clover".equals(farmer.act("garden.buy", "field:", turn).error()) && "not_enough_clover".equals(farmer.act("garden.buy", "can:gold", turn).error()) && "not_owned".equals(farmer.act("garden.can", "gold", turn).error()), "expensive things have to wait");
    farmer.garden.money = 5_000;
    check(farmer.act("garden.buy", "field:", turn).ok() && farmer.garden.fields == 2 && farmer.act("garden.plant", "16:daisy", turn).ok() && farmer.garden.fieldPrice() == 4_000, "the greenhouse");
    check(farmer.act("garden.buy", "can:gold", turn).ok() && farmer.garden.can.equals("gold") && farmer.act("garden.can", "blue", turn).ok() && farmer.garden.can.equals("blue"), "a new can, and the old ones stay");
    check(farmer.act("garden.buy", "thing:gnome", turn).ok() && farmer.garden.things.equals(List.of("gnome")) && "already_owned".equals(farmer.act("garden.buy", "thing:gnome", turn).error()) && "unknown_action".equals(farmer.act("garden.buy", "quatsch:1", turn).error()), "something nice for the garden");
    farmer.act("garden.plant", "2:daisy", turn);
    farmer.live(1_000L, LocalDate.of(2027, 1, 5));
    farmer.garden.care = 9_999;
    farmer.garden.money = 9_999;
    farmer.act("garden.plant", "3:snowdrop", new Extras.Turn(LocalDate.of(2027, 1, 5), 1_000L, 0, false));
    farmer.play(10);
    check(farmer.garden.cold && farmer.garden.at(2).growth == 5 && farmer.garden.at(16).growth == 10 && farmer.garden.at(3).growth == 10, "in winter, everything outside is slower, but not in the greenhouse, and not what likes the cold");
    Set<Integer> rates = new HashSet<>();
    int last = -1;
    for (Garden.Seed seed : Garden.Seed.values()) {
      check(seed.value() * Garden.PIECES * 80 / 100 > seed.price() || seed.tree(), seed + " always brings more than its seeds cost");
      check(seed.ordinal() == 0 || seed == Garden.Seed.OAK || seed.price() >= last, "later seeds cost more");
      check(seed.from(4) == seed.time() && seed.from(1) > 0 && seed.time() < 700, seed + " gets ripe");
      last = seed.price();
      for (int day = 0; day < 20; day++) {
        rates.add(Garden.rate(seed, summer.plusDays(day)));
      }
    }
    check(rates.size() == 6 && Garden.Seed.values().length == 68, "the prices change from day to day");
  }

  /** The four new badges, the introduction, and the museum. */
  private static void extras() {
    Extras extras = new Extras();
    LocalDate day = LocalDate.of(2026, 12, 27);
    Extras.Turn turn = new Extras.Turn(day, 5L, 0, false);
    extras.wears("stone", "cat", day, true);
    check(extras.lookDays(day) == 1 && extras.lookDays(day.plusDays(29)) == 30 && extras.firstLookExact, "thirty days with the same look");
    extras.wears("stone", "cat", day.plusDays(20), false);
    check(extras.lookDays(day.plusDays(20)) == 21, "nothing has changed");
    extras.wears("stone", "halo", day.plusDays(21), false);
    check(extras.lookDays(day.plusDays(21)) == 1 && "stone/cat".equals(extras.firstLook), "a new look starts from the beginning, and the museum keeps the first one");
    for (String place : Extras.PLACES) {
      check(extras.act("place", place, turn).ok() && extras.act("place", place, turn).ok(), "seen " + place);
    }
    check(extras.act("tutorial", "", turn).ok() && !extras.act("place", "secret", turn).ok() && !extras.act("intro", "x", turn).ok() && extras.act("intro", "magic", turn).ok(), "known values only");
    BadgeCatalog.Goals goals = new BadgeCatalog.Goals();
    goals.add(extras, day.plusDays(50));
    goals.met = 5;
    check(BadgeCatalog.earned(goals).equals(List.of("frozen", "petfriend", "compass", "cozy")), "the four new badges: " + BadgeCatalog.earned(goals));
    goals.places = 13;
    goals.met = 4;
    goals.lookDays = 29;
    check(BadgeCatalog.earned(goals).equals(List.of("cozy")), "one is missing everywhere");
    extras.remember(7L, 1_000);
    extras.remember(9L, 0);
    check(extras.moments.get("coins_1000") == 7L && extras.moments.get("coins_10000") == null && extras.moments.get("tree") == null, "moments stay, and nothing is made up");
    check(Extras.clean(null).intro.equals(Extras.INTROS.get(0)), "old players start with the usual introduction");
  }

  private static void ranks() {
    check("OWNER".equals(RankCatalog.defaultRank("JoxoTV")), "JoxoTV defaults to OWNER");
    check("VIP+".equals(RankCatalog.defaultRank("Don Spero")), "Don Spero defaults to VIP+");
    check("VIP+".equals(RankCatalog.defaultRank("don_spero")), "underscored DonSpero defaults to VIP+");
    check("VIP+".equals(RankCatalog.defaultRank("DonSpettro")), "DonSpettro defaults to VIP+");
    check("MEMBER".equals(RankCatalog.defaultRank("Alice")), "unknown players default to MEMBER");
    check("OWNER".equals(RankCatalog.canonical("FOUNDER", "Alice")), "FOUNDER maps to OWNER");
    check("OWNER".equals(RankCatalog.canonical("ADMIN", "Alice")), "ADMIN maps to OWNER");
    check("VIP".equals(RankCatalog.canonical("UNTERSTUETZER", "Alice")), "legacy supporter maps to VIP");
    check("MEMBER".equals(RankCatalog.canonical("MITGLIED", "Alice")), "MITGLIED maps to MEMBER");
    check("OWNER".equals(RankCatalog.canonical("MEMBER", "JoxoTV")), "MEMBER still upgrades JoxoTV");
    check("VIP+".equals(RankCatalog.canonical("Mitglied", "DonSpero")), "legacy MEMBER still yields default VIP+");
    check(RankCatalog.isFounderAccount("JoxoTV") && RankCatalog.isFounderAccount("joxotv"), "JoxoTV can manage ranks");
    check(!RankCatalog.isFounderAccount("Alice") && !RankCatalog.isFounderAccount(null), "nobody else can manage ranks");
    check(!RankCatalog.isFounderAccount("Joxo_TV") && "MEMBER".equals(RankCatalog.defaultRank("Joxo_TV")), "a similar name is a different player");
    check("OWNER".equals(RankCatalog.canonical("ADMIN", "Alice")) && !RankCatalog.isFounderAccount("Alice"), "even the rank FOUNDER does not give the rights of JoxoTV");
    check("rank_founder.png".equals(RankCatalog.badgeFile("OWNER")), "owner shows the founder badge");
    check("rank_vipplus.png".equals(RankCatalog.badgeFile("VIP+")), "vip+ badge file");
    check("rank_member.png".equals(RankCatalog.badgeFile("unknown")), "unknown rank uses member badge");
    check("TEAM".equals(RankCatalog.canonical("team", "Alice")) && "rank_team.png".equals(RankCatalog.badgeFile("TEAM")), "team members have their own rank");
    check(!RankCatalog.isRank("King"), "unknown rank is rejected");
  }

  private static void validation() {
    check("kleiner_Dino".equals(PlayerNames.lookupName("@kleiner_Dino")), "leading @ is stripped");
    check("kleiner_Dino".equals(PlayerNames.lookupName("  @@kleiner_Dino  ")), "repeated @ and spaces are stripped");
    check("JoxoTV".equals(PlayerNames.lookupName("JoxoTV")), "plain names stay unchanged");
    check("".equals(PlayerNames.lookupName(null)), "null names become empty");

    String leftover = "Lokale " + "Vorschau – " + "starte das " + "Backend für Cross-Server-Profile.";
    check("".equals(BioSanitizer.clean(leftover)), "cached preview sentence becomes empty");
    check("".equals(BioSanitizer.clean("Noch keine " + "Beschreibung.")), "empty-bio caption is cleared");
    check("Hallo".equals(BioSanitizer.clean("Hallo")), "a real bio stays");
    check(BioSanitizer.isPlaceholder(""), "blank bio is a placeholder");
    check(!BioSanitizer.isPlaceholder("Hallo"), "real bio is not a placeholder");
    for (String insult : List.of("Du Hurensohn", "du bist ein ARSCHLOCH!", "4rschl0ch", "H u r e", "h.u.r.e", "huuuure", "Hure69", "hure123", "Idiot!", "Fick dich", "f1ck d1ch",
        "Mi$$geburt", "you are a b!tch", "motherfucker", "niggger", "Hundesöhne und Hundesohn", "NEGGER", "Neger", "n1gga", "N*gger", "h*re", "f*tze", "b*tch", "huso", "HDF du", "stfu", "Hurrensohn", "Hurensonn", "Arschlch", "fck you", "Spacko", "ass hole", "Dumme Sau", "du Opfer", "halt die Fresse", "Halt's Maul", "Verpiss dich!", "amk", "kurwa", "Sohn einer Hure", "Loser", "Schwachkopf", "Hur:heart:ensohn", "Vollidiot :happy:")) {
      check(BioSanitizer.clean(insult).equals(BioSanitizer.LOCKED), insult + " is locked");
    }
    for (String harmless : List.of("Marsch auf den Berg", "Barsch und Lachs", "Schlamperei im Haus", "Ich komme aus Nigeria", "spastische Spinalparalyse", "grass hole in the ground",
        "Klasse Analyse, Assistent!", "Fan von Johnny Depp", "Uhren sind toll", "Hurra, 1000 Level!", "He sniggered", "Scunthorpe United", "Ich baue gern und mag Pixel-Art :heart:", "Massage und Passage", "1337 Punkte", "Montenegro und Niger", "Negativ denken", "5 * 3 = 15", "*** Hallo ***", "* wichtig *", "Regenbogen", "Megger und Bagger", "Headshot HS",
        "Ich spiele auf Hypixel", "Der Neffe vom Jaeger", "Hundesport", "Hase und Igel", "nice builds", "Big fan of redstone", "Schule nervt", "Nordseekueste", "Fackeln", "Er flickt Netze", "I need a diamond hoe", "FCK Fan", "Ich bin Nigar", "fette Sauce", "dumme Frage", "Gruess deine Mutter", "Maine Coon", "Pute mit Reis", "Der Schwanz der Katze", "Ich bin schwul", "Ich bin gay und stolz",
        "Mein Opa ist Jude", "Bei uns wohnt eine Kuh", "halt dich fest", "Assistent", "Passat", "Klassik", "Ich bin behindert", "Nutella", "Penne mit Pesto", "Spaten", "Dickes Buch", "Hallo ihr Lieben")) {
      check(!BioSanitizer.clean(harmless).equals(BioSanitizer.LOCKED), harmless + " stays");
    }
    check(BioSanitizer.clean(BioSanitizer.LOCKED).equals(BioSanitizer.LOCKED), "a locked bio stays locked");

    check(ProfileModels.looksLikeUuid("11111111-1111-4111-8111-111111111111"), "dashed UUID is detected");
    check(ProfileModels.looksLikeUuid("11111111111141118111111111111111"), "plain UUID is detected");
    check(!ProfileModels.looksLikeUuid("Alice"), "player names are not UUIDs");
    check(ProfileModels.realUuid("11111111-1111-4111-8111-111111111111") != null, "version 4 UUID is accepted");
    check(ProfileModels.realUuid("11111111-1111-1111-8111-111111111111") == null, "non-v4 UUID is rejected");
    check(!ProfileModels.looksLikeUuid(null) && !ProfileModels.looksLikeUuid("1-1-1-1-1"), "short forms are not UUIDs");
    check(PlayerNames.isValid("kleiner_Dino") && !PlayerNames.isValid("bad-name") && !PlayerNames.isValid("this_name_is_too_long"), "only real player names are valid");
  }

  private static void emojis() {
    String happy = EmojiCatalog.encode(":happy:");
    check(happy.length() == 1 && EmojiCatalog.of(happy.charAt(0)).name().equals("happy"), "a name becomes one character");
    check(EmojiCatalog.encode("Hi :HAPPY::fire: um 12:30: :nope: :").equals("Hi " + happy + EmojiCatalog.encode(":fire:") + " um 12:30: :nope: :"), "only known names change");
    check(EmojiCatalog.encode("\uD83D\uDE04").equals(happy) && EmojiCatalog.encode("\u2764\uFE0F").equals(EmojiCatalog.encode(":heart:")), "pasted emojis change, too");
    check(BioSanitizer.clean("Hallo :smile:").equals("Hallo " + happy), "stored names become emojis");
    check(EmojiCatalog.of('a') == null && EmojiCatalog.of((char) (happy.charAt(0) + EmojiCatalog.all().size())) == null, "other characters are no emojis");
    Set<String> names = new HashSet<>();
    for (EmojiCatalog.Emoji emoji : EmojiCatalog.all()) {
      for (String name : emoji.names()) {
        check(names.add(name), name + " belongs to one emoji");
        check(EmojiCatalog.encode(":" + name + ":").equals(String.valueOf(emoji.sign())), name + " can be typed");
      }
    }
    check("ha".equals(EmojiCatalog.openName("Hi :Ha")) && "".equals(EmojiCatalog.openName(":")) && "".equals(EmojiCatalog.openName(happy + ":")), "a colon starts a name");
    check(EmojiCatalog.openName("Uhr:") == null && EmojiCatalog.openName("a : b") == null && EmojiCatalog.openName("a") == null, "a normal colon does not");

    ProfileEditState.Limits limits = new ProfileEditState.Limits(10, 10);
    ProfileEditState edit = new ProfileEditState();
    edit.startBio("Hi", 0L);
    edit.paste(" :Fir", limits);
    check(edit.emojis.size() == 1 && edit.emojis.get(0).name().equals("fire"), "the picker shows what fits");
    edit.pickEmoji(0, limits);
    check(edit.bioDraft.equals("Hi " + EmojiCatalog.encode(":fire:")) && edit.emojis.isEmpty(), "a choice replaces the typed name and closes the picker");
    edit.backspace();
    check(edit.bioDraft.equals("Hi "), "one key press removes an emoji");
    edit.toggleEmojis();
    for (int i = 0; i < 20; i++) {
      edit.pickEmoji(0, limits);
    }
    check(edit.bioDraft.length() == 10 && edit.emojis.size() == EmojiCatalog.all().size(), "the button keeps the picker open, and the limit stays");
    edit.toggleEmojis();
    check(edit.emojis.isEmpty(), "the button closes it again");
    edit.toggleEmojis();
    edit.stopEditing();
    check(edit.emojis.isEmpty(), "the picker closes with the editor");

    edit.startBio("", 0L);
    edit.toggleEmojis();
    List<String> seen = new ArrayList<>();
    int steps = 0;
    for (int before = -1; before != edit.emojiScroll; steps++) {
      before = edit.emojiScroll;
      for (int row = 0; row < edit.visibleEmojiRows(); row++) {
        for (int column = 0; column < GuiSlots.EMOJIS_PER_ROW; column++) {
          int index = edit.emojiAt(row, column);
          if (index >= 0 && !seen.contains(edit.emojis.get(index).name())) {
            seen.add(edit.emojis.get(index).name());
          }
        }
      }
      edit.scrollEmojis(1);
    }
    check(EmojiCatalog.all().size() == 100 && seen.size() == 100 && steps > 3, "the mouse wheel reaches every emoji");
    check(edit.emojiRows.get(0).title().equals("emojisMoving") && edit.emojiRows.stream().filter(row -> row.title() != null).count() == 2, "moving and still emojis have their headlines");
    edit.stopEditing();
    float[] picker = GuiSlots.emojiPicker(false, GuiSlots.EMOJI_ROWS);
    float[] last = GuiSlots.emojiCell(false, GuiSlots.EMOJI_ROWS, GuiSlots.EMOJI_ROWS - 1, GuiSlots.EMOJIS_PER_ROW - 1);
    check(inside(last, picker) && last[1] + last[3] + 11 <= picker[1] + picker[3], "all rows and the name fit into the picker");
    check(last[0] + last[2] <= picker[0] + picker[2] - 4, "the bar has its place next to the emojis");
    check(picker[1] + picker[3] <= GuiSlots.list(true)[1] + GuiSlots.list(true)[3], "the picker ends inside of the profile");
    check(GuiSlots.emojiPicker(false, 1)[3] < GuiSlots.emojiPicker(false, 2)[3], "few emojis need a small picker");
    check(inside(GuiSlots.EMOJI_BUTTON, GuiSlots.BIO) && GuiSlots.EMOJI_BUTTON[0] + GuiSlots.EMOJI_BUTTON[2] <= GuiSlots.BIO_EDIT[0], "the button stands next to the save button");
  }

  private static void bioWrapping() {
    TextDraft session = new TextDraft();
    session.begin("");
    for (int i = 0; i < 100; i++) {
      session.type('a', BioLayout.MAX_LENGTH);
    }
    session.type('b', BioLayout.MAX_LENGTH);
    check(session.draft().length() == 100, "bio stops at 100 characters");

    check(BioLayout.limit(0) == 100, "missing config uses the 100 character cap");
    check(BioLayout.limit(40) == 40, "smaller configured caps stay in force");
    check(BioLayout.limit(280) == 100, "larger configured caps stay at 100");

    TextWrap.Width chars = text -> text.length();
    List<String> oneLine = BioLayout.wrap("Hallo Welt", 40.0F, chars);
    check(oneLine.size() == 1, "short bios stay on one line");

    String fiveLines = "aaaa bbbb cccc dddd eeee ffff gggg hhhh iiii";
    check(BioLayout.wrap(fiveLines, 9.0F, chars).size() == 5, "long bios wrap past four lines");
    check(BioLayout.maxScroll(5) == 1 && BioLayout.maxScroll(4) == 0 && BioLayout.maxScroll(1) == 0, "only bios with more than four lines scroll");
    check(fiveLines.equals(BioLayout.clamp(fiveLines, 100)), "saving keeps the lines below the box");
    check(BioLayout.clamp("a".repeat(130), 100).length() == 100, "clamp keeps the 100 character cap");

    List<String> paragraphs = BioLayout.wrap("Hi\nthere", 40.0F, chars);
    check(paragraphs.size() == 2, "manual line breaks stay as separate lines");
    check("Hi".equals(paragraphs.get(0)) && "there".equals(paragraphs.get(1)), "paragraph text is preserved");

    String longWord = "fasfasasehasevhjsedfhasdfvhhsha";
    List<String> broken = TextWrap.wrap(longWord, 10.0F, chars);
    check(broken.size() > 1, "a long word wraps onto more than one line");
    String joined = "";
    for (int i = 0; i < broken.size(); i++) {
      check(broken.get(i).length() <= 10, "wrapped piece stays inside the box");
      joined = joined + broken.get(i);
    }
    check(longWord.equals(joined), "wrapping keeps every character");
    check("Hallo".equals(TextWrap.ellipsize("Hallo", 5.0F, chars)), "short text is not cut");
    check("Hal...".equals(TextWrap.ellipsize("Hallo Welt", 6.0F, chars)), "long text is cut with dots");
  }

  private static void commentsAndEconomy() {
    ZoneId berlin = ZoneId.of("Europe/Berlin");
    check("24.12.2026".equals(CommentDate.format(1798142870706L, berlin)), "comments show the day they were written");
    check("25.12.2026".equals(CommentDate.format(1798153200000L, berlin)), "the day changes at midnight of the player");
    check(CommentDate.format(0L, berlin).isEmpty(), "comments without a time show no date");

    check(CommentEconomy.validTier(5), "5 coins is a valid comment tier");
    check(CommentEconomy.validTier(500), "500 coins is a valid comment tier");
    check(!CommentEconomy.validTier(7), "7 coins is not a valid comment tier");
    check(CommentEconomy.repDelta(5, false) == 1, "5 coins grant 1 rep");
    check(CommentEconomy.repDelta(20, false) == 4, "20 coins grant 4 rep");
    check(CommentEconomy.repDelta(50, true) == -10, "50 coins can remove 10 rep");
    check(CommentEconomy.repDelta(500, false) == 100, "500 coins grant 100 rep");
    check(CommentEconomy.TIERS.length == 5, "UI still offers five comment tiers");
    check(CommentEconomy.TIERS[0] == 5 && CommentEconomy.TIERS[4] == 500, "UI tiers match the economy");

    check(CommentText.clean("  Hallo :fire:  ", 180).equals("Hallo " + EmojiCatalog.typed("fire").sign()), "names in a comment turn into emojis");
    check(CommentText.clean("a".repeat(200), 180).length() == 180 && CommentText.clean(null, 180).isEmpty(), "comments are cut to the limit");
    check(CommentText.problem(CommentText.clean("Cooles Profil!", 180)) == null, "a friendly comment is fine");
    check("empty_comment".equals(CommentText.problem(CommentText.clean("   ", 180))), "an empty comment is refused");
    for (String insult : List.of("Du Hurensohn", "4rschl0ch", "h.u.r.e", "Hur:heart:ensohn")) {
      check("insult".equals(CommentText.problem(CommentText.clean(insult, 180))), "the insult " + insult + " is refused in comments, too");
    }
  }

  private static void serverAddress() {
    for (String old : List.of("http://localhost:3000", "http://127.0.0.1:3000", " http://localhost:3000/ ")) {
      check(ProfileLinks.isOldServer(old), old + " is from the time before the server for everybody");
    }
    for (String own : List.of(ProfileLinks.SERVER, "http://localhost:3005", "https://localhost:3000.example.com")) {
      check(!ProfileLinks.isOldServer(own), own + " stays");
    }
  }

  private static void commentOrder() {
    ProfileModels.Comment old = comment(1L, 100, false);
    ProfileModels.Comment bad = comment(2L, -4, false);
    ProfileModels.Comment fresh = comment(3L, 1, false);
    List<ProfileModels.Comment> stored = List.of(old, bad, fresh);
    check(CommentOrder.NEWEST.apply(stored).equals(List.of(fresh, bad, old)), "the newest comment comes first");
    check(CommentOrder.BEST.apply(stored).equals(List.of(old, fresh, bad)), "the comment with the most reputation comes first");
    check(CommentOrder.POSITIVE.apply(stored).equals(List.of(fresh, old)), "bad comments can be left out");
    check(CommentOrder.NEGATIVE.apply(stored).equals(List.of(bad)), "and so can good ones");
    ProfileModels.Comment pinned = comment(0L, 4, true);
    for (CommentOrder order : List.of(CommentOrder.NEWEST, CommentOrder.BEST, CommentOrder.POSITIVE)) {
      check(order.apply(List.of(old, bad, pinned, fresh)).get(0) == pinned, "the pinned comment is always the first one");
    }
    check(CommentOrder.NEGATIVE.next() == CommentOrder.NEWEST, "after the last order, the first one comes again");
  }

  private static ProfileModels.Comment comment(long createdAt, int rep, boolean pinned) {
    ProfileModels.Comment comment = new ProfileModels.Comment();
    comment.createdAt = createdAt;
    comment.repGranted = rep;
    comment.pinned = pinned;
    return comment;
  }

  private static void presence() {
    check(Presence.shown(Presence.ONLINE, true) == Presence.AWAY, "somebody who does not move is away");
    check(Presence.shown(Presence.BUSY, true) == Presence.BUSY, "somebody who is busy stays busy");
    check(Presence.afterMoving(Presence.AWAY) == Presence.ONLINE && Presence.afterMoving(Presence.BUSY) == Presence.BUSY, "moving only ends being away");
    check(Presence.of("busy") == Presence.BUSY && Presence.of(null) == Presence.OFFLINE && Presence.of("weg") == Presence.OFFLINE, "unknown means offline");
    check(inside(WindowSlots.STATUS_FIELD, WindowSlots.STATUS_MENU) && inside(WindowSlots.STATUS_SAVE, WindowSlots.STATUS_MENU), "the field sits in the menu");
    check(WindowSlots.STATUS[1] + WindowSlots.STATUS[3] == WindowSlots.STATUS_MENU[1], "the menu touches the dot");
    for (Presence presence : List.of(Presence.ONLINE, Presence.AWAY, Presence.BUSY)) {
      check(inside(WindowSlots.statusRow(presence), WindowSlots.STATUS_MENU), "every choice sits in the menu");
    }
  }

  private static void platforms() {
    check("JoxoTV".equals(Platform.clean(" @JoxoTV ")), "the sign in front of a name is not part of it");
    check("https://www.youtube.com/@JoxoTV".equals(Platform.YOUTUBE.address("JoxoTV")), "a name leads to its page");
    check(Platform.DISCORD.address("joxotv") == null, "Discord has no page for a name");
    String[][] typed = {{"https://www.reddit.com/user/Joxo/?x=1", "Joxo"}, {"u/joxo", "joxo"}, {"evil.com/virus", "virus"}, {"../../login", "login"}, {" @ Gr\u00f6\u00dfe 7 ", "Gr\u00f6\u00dfe 7"}, {"\u00a7ajoxo\n", "ajoxo"}, {"///", ""}};
    for (String[] one : typed) {
      check(one[1].equals(Platform.clean(one[0])) && Platform.problem(Platform.clean(one[0])) == null, "the name in " + one[0] + " is " + Platform.clean(one[0]));
    }
    check("https://www.reddit.com/user/Gr%C3%B6%C3%9Fe%207".equals(Platform.REDDIT.address("Gr\u00f6\u00dfe 7")), "every name works in an address");
    check("https://www.twitch.tv/javascript%3Aalert%281%29%3Fx%3D1".equals(Platform.TWITCH.address("javascript:alert(1)?x=1")), "signs with a meaning lose it");
    check("https://steamcommunity.com/profiles/76561198000000000".equals(Platform.STEAM.address("76561198000000000")), "Steam has pages for numbers");
    for (String bad : List.of("x".repeat(31), "evil.com/virus", "https://evil.com", "../../login")) {
      check("invalid_link".equals(Platform.problem(bad)) && Platform.TWITCH.address(bad) == null, "nobody can hide an address in " + bad);
    }
    check("insult".equals(Platform.problem("Hurensohn")), "insults are not allowed as names");
    check(Platform.problem("") == null && Platform.of("tiktok") == Platform.TIKTOK && Platform.of("myspace") == null, "an empty name removes the link");
    for (float[] slot : List.of(WindowSlots.LINKS_LEFT, WindowSlots.link(0), WindowSlots.link(Platform.VISIBLE - 1), WindowSlots.LINKS_RIGHT, WindowSlots.LINKS_MORE)) {
      check(inside(slot, GuiSlots.BIO) && slot[0] + slot[2] <= GuiSlots.BIO_EDIT[0], "the icons sit in the bio next to the button");
    }
    for (Platform platform : Platform.values()) {
      check(inside(WindowSlots.linkCell(platform), WindowSlots.LINK_LIST) && inside(WindowSlots.linkBox(platform), WindowSlots.linkCell(platform)), "every platform has a line in the list");
      check(platform.address("evil.com/x") == null, "no platform opens a foreign address");
    }
    Map<String, String> names = Map.of("tiktok", "a1", "github", "b2", "discord", "c3");
    check(List.of(Platform.DISCORD, Platform.GITHUB).equals(Platform.onCard(names, List.of("tiktok"), false)), "others only see what is not hidden");
    check(List.of(Platform.DISCORD, Platform.GITHUB, Platform.YOUTUBE, Platform.TWITCH).equals(Platform.onCard(names, List.of("tiktok"), true)), "gray icons fill the free places of the own card");
    ProfileEditState edit = new ProfileEditState();
    edit.scrollLinks(1, 6);
    edit.scrollLinks(5, 6);
    check(edit.linkScroll == 2, "the arrows stop at the last icon");
    edit.scrollLinks(-1, 3);
    check(edit.linkScroll == 0, "four or less icons do not move");
    edit.window = ProfileEditState.Window.LINKS;
    edit.startLink(Platform.KICK, "");
    edit.closeWindow();
    check(edit.window == ProfileEditState.Window.LINKS, "after the name, the list is there again");
    edit.closeWindow();
    edit.startLink(Platform.KICK, "");
    edit.closeWindow();
    check(edit.window == null, "a name that was opened on the card leads back to the card");
  }

  /** Every language has the same texts with the same number of gaps. */
  private static void languages() {
    String folder = System.getProperty("profiles.textures", "core/src/main/resources/assets/profiles/textures/gui") + "/../../i18n/";
    Map<String, Integer> english = texts(folder + "en_us.json");
    check(english.size() > 300, "the English texts can be read");
    for (ProfilesLanguage language : ProfilesLanguage.values()) {
      if (language.file() != null) {
        check(texts(folder + language.file() + ".json").equals(english), language + " has all texts");
        check(ProfilesLanguage.parse(language.word().toUpperCase(Locale.ROOT)) == language && ProfilesLanguage.parse(language.file().substring(0, 2)) == language, language + " can be typed");
      }
    }
    check(ProfilesLanguage.AUTO.next() == ProfilesLanguage.GERMAN && ProfilesLanguage.PORTUGUESE.next() == ProfilesLanguage.AUTO && "Türkçe".equals(ProfilesLanguage.TURKISH.title()), "the button on the card goes through all languages");
    check(ProfilesLanguage.parse("klingonisch") == null && ProfilesLanguage.parse("auto") == ProfilesLanguage.AUTO, "other words are no language");
  }

  /** The keys of a translation file, and how many gaps their texts have. */
  private static Map<String, Integer> texts(String file) {
    Map<String, Integer> texts = new HashMap<>();
    List<String> path = new ArrayList<>();
    try {
      for (String line : Files.readAllLines(Path.of(file))) {
        String part = line.trim();
        if (part.startsWith("}")) {
          path = new ArrayList<>(path.subList(0, Math.max(0, path.size() - 1)));
        } else if (part.endsWith("{")) {
          path.add(part);
        } else {
          texts.put(path + part.substring(0, part.indexOf(':')), part.split("%s", -1).length - 1);
        }
      }
    } catch (IOException exception) {
      throw new UncheckedIOException(exception);
    }
    return texts;
  }

  private static void birthdays() {
    check("12-24".equals(Birthday.parse("24.12.")) && "12-24".equals(Birthday.parse(" 24/12 ")) && "02-29".equals(Birthday.parse("29.2")), "a birthday can be typed in different ways");
    for (String bad : new String[] {null, "", "24", "31.4.", "0.1.", "24.13.", "24.12.2010", "morgen", "-1.5"}) {
      check(Birthday.parse(bad) == null, bad + " is no birthday");
    }
    check(Birthday.isToday("12-24", LocalDate.of(2026, 12, 24)) && !Birthday.isToday("12-24", LocalDate.of(2026, 12, 25)), "the badge comes for one day");
    check(Birthday.isToday("02-29", LocalDate.of(2027, 2, 28)) && !Birthday.isToday("02-29", LocalDate.of(2028, 2, 28)), "February 29 moves in short years");
    check(!Birthday.isToday(null, LocalDate.of(2026, 12, 24)) && !Birthday.isToday("", LocalDate.of(2026, 12, 24)), "without a birthday there is no badge");
    check(!Birthday.celebrated("12-24", "2026-12-26", LocalDate.of(2027, 12, 23)) && Birthday.celebrated("12-24", "2026-12-26", LocalDate.of(2027, 12, 24)), "the cake comes with the next birthday");
    check(Birthday.celebrated("12-24", "2026-12-24", LocalDate.of(2026, 12, 24)) && Birthday.celebrated("12-24", "2026-12-20", LocalDate.of(2027, 1, 3)), "today counts, and who comes later still gets the cake");
    check(!Birthday.celebrated(null, "", LocalDate.of(2026, 12, 24)) && "24.12.".equals(Birthday.typed("12-24")) && Birthday.typed(null).isEmpty(), "without a birthday there is no cake");
    check(Birthday.canChange("", LocalDate.of(2026, 12, 24)) && !Birthday.canChange("2026-12-01", LocalDate.of(2026, 12, 24)) && Birthday.canChange("2026-01-01", LocalDate.of(2026, 12, 24)), "nobody has a birthday every week");
  }

  private static void seasons() {
    for (int[] easter : new int[][] {{2024, 3, 31}, {2025, 4, 20}, {2026, 4, 5}, {2027, 3, 28}, {2028, 4, 16}, {2038, 4, 25}}) {
      LocalDate sunday = LocalDate.of(easter[0], easter[1], easter[2]);
      check(Season.EASTER.open(sunday) && sunday.plusDays(1).equals(Season.EASTER.lastDay(sunday)) && !Season.EASTER.open(sunday.plusDays(2)) && !Season.EASTER.open(sunday.minusDays(15)), "Easter " + easter[0]);
    }
    check(Season.CHRISTMAS.open(LocalDate.of(2026, 12, 1)) && !Season.CHRISTMAS.open(LocalDate.of(2026, 12, 27)), "Christmas ends after its last day");
    for (int[] day : new int[][] {{2026, 12, 29, 0}, {2026, 12, 30, 1}, {2026, 12, 31, 1}, {2027, 1, 1, 1}, {2027, 1, 2, 0}}) {
      check(Season.NEW_YEAR.open(LocalDate.of(day[0], day[1], day[2])) == (day[3] == 1), "New Year has three days, and " + day[2] + "." + day[1] + ". is right");
    }
    check(LocalDate.of(2027, 1, 1).equals(Season.NEW_YEAR.lastDay(LocalDate.of(2026, 12, 30))), "New Year ends in the new year");
    for (String id : List.of("fireworks", "rockets", "party")) {
      Catalog catalog = id.equals("fireworks") ? Catalog.FRAMES : Catalog.DECORATIONS;
      check(catalog.find(id).season() == Season.NEW_YEAR, id + " is only there for New Year");
    }
    LocalDate summer = LocalDate.of(2026, 7, 1);
    check(!Season.open(Season.CHRISTMAS, summer, Map.of()) && Season.open(Season.CHRISTMAS, summer, Map.of("christmas", true)), "a season can be opened by hand");
    check(!Season.open(Season.CHRISTMAS, LocalDate.of(2026, 12, 10), Map.of("christmas", false)) && Season.open(null, summer, null), "a season can be closed by hand");
    List<ShopItem> now = Catalog.DECORATIONS.forSale(List.of("none"), summer, Map.of());
    check(now.stream().noneMatch(item -> item.season() != null), "in summer there is no hat for Christmas");
    check(Catalog.DECORATIONS.forSale(List.of("santa"), summer, Map.of()).size() == now.size() + 1, "who owns it still sees it");
    List<String> everything = now.stream().map(ShopItem::id).toList();
    check(Catalog.DECORATIONS.complete(everything) && !Catalog.DECORATIONS.complete(everything.subList(0, 5)), "things of a season do not count for a full collection");
  }

  private static void daily() {
    LocalDate day = LocalDate.of(2026, 12, 24);
    Set<List<DailyTask>> sets = new HashSet<>();
    for (int i = 0; i < 6; i++) {
      List<DailyTask> tasks = DailyTask.of(day.plusDays(i));
      sets.add(tasks);
      check(new HashSet<>(tasks).size() == DailyTask.PER_DAY, "three different tasks a day");
      check(!tasks.contains(DailyTask.PLAY) || !tasks.contains(DailyTask.MARATHON), "only one task asks for minutes");
    }
    check(sets.size() == 6, "the tasks change every day");
    check(Daily.reward(0) == 10 && Daily.reward(5) == 20 && Daily.reward(500) == 50, "a long streak gives more, but never more than 50");
    Daily daily = new Daily();
    check(!daily.rewardOpen() && daily.claimReward(3) == 0, "without a day there is nothing to pick up");
    daily.begin(day);
    check(daily.claimReward(5) == 20 && daily.claimReward(5) == 0, "the reward can be picked up once");
    DailyTask task = daily.tasks().get(0);
    check(daily.claim(task) == 0, "an unfinished task gives nothing");
    daily.add(task, 1000);
    check(daily.done(task) == task.goal() && daily.open(task) && daily.anythingOpen(), "the progress stops at the goal");
    check(daily.claim(task) == task.coins() && daily.claim(task) == 0, "a task pays once");
    DailyTask closed = List.of(DailyTask.values()).stream().filter(other -> !daily.tasks().contains(other)).findFirst().orElseThrow();
    daily.add(closed, 1000);
    check(daily.claim(closed) == 0 && daily.claim(null) == 0, "tasks of other days pay nothing");
    daily.begin(day.plusDays(1));
    check(daily.rewardOpen() && daily.paid.isEmpty() && daily.progress.isEmpty(), "a new day starts from the beginning");
    daily.visit("a");
    daily.visit("a");
    daily.visit("b");
    check(daily.done(DailyTask.VISIT) == 2, "every profile counts once a day");
    for (int i = 0; i < WindowSlots.FRIENDS_PER_PAGE; i++) {
      check(inside(WindowSlots.friendRow(i), WindowSlots.FRIENDS), "every friend sits in the window");
    }
    for (int row = 0; row <= DailyTask.PER_DAY; row++) {
      check(inside(WindowSlots.rewardButton(row), WindowSlots.REWARDS), "the buttons stay in the window");
    }
    noOverlap("visitor plate", new float[][] {WindowSlots.GIVE}, WindowSlots.gear(false));
    for (int i = 0; i < WindowSlots.PRESENTS_PER_PAGE; i++) {
      check(inside(WindowSlots.presentCard(i), WindowSlots.PRESENTS), "every present sits in the window");
      check(inside(WindowSlots.presentButton(i), WindowSlots.presentCard(i)), "every price sits on its card");
      noOverlap("presents", new float[][] {WindowSlots.presentCard(i)}, WindowSlots.presentCard((i + 1) % WindowSlots.PRESENTS_PER_PAGE));
    }
    check(inside(WindowSlots.UNPACK_CLOSE, WindowSlots.UNPACK), "the button sits below the present");
    testPresents();
    for (int step = 0; step < WindowSlots.STEPS; step++) {
      check(inside(WindowSlots.introNext(step), WindowSlots.intro(step)), "the button stays in the introduction");
      noOverlap("introduction", new float[][] {WindowSlots.intro(step)}, WindowSlots.explained(step));
    }
  }

  private static void idleTimer() {
    IdleTimer idle = new IdleTimer();
    long minute = 60_000L;
    idle.reset(1_000L);
    idle.update(1, 64, 1, 90, 0, 1_000L);
    idle.update(1, 64, 1, 90, 0, 4 * minute);
    check(!idle.away(4 * minute), "somebody who rests for four minutes is still there");
    check(idle.away(1_000L + 5 * minute), "after five minutes without moving, somebody is away");
    idle.update(1, 64, 1, 91, 0, 6 * minute);
    check(!idle.away(6 * minute), "looking around counts as moving");
    idle.update(2, 64, 1, 91, 0, 8 * minute);
    check(!idle.away(12 * minute) && idle.away(13 * minute), "the time starts again with every step");
  }

  private static void streaks() {
    LocalDate today = LocalDate.of(2026, 12, 22);
    check(DailyStreak.next(0, "", today) == 0 && DailyStreak.next(0, "2026-12-21", today) == 1, "the first login starts at 0, and the next day makes 1");
    check(DailyStreak.next(1, "2026-12-21", today) == 2, "consecutive day increments");
    check(DailyStreak.next(2, "2026-12-22", today) == 2, "same day stays unchanged");
    check(DailyStreak.next(4, "2026-12-19", today) == 0, "missed day resets to 0");
    check(DailyStreak.next(0, "2026-12-22", today) == 0, "reset streak stays 0 for the rest of that day");
    check(DailyStreak.next(5, "2026-12-31", LocalDate.of(2027, 1, 1)) == 6, "the streak survives New Year");
  }

  private static void guiSlotsAndPalette() {
    float[][] shared = {
        GuiSlots.CLOSE, GuiSlots.PORTRAIT, GuiSlots.FLAME, GuiSlots.REP,
        GuiSlots.RANK, GuiSlots.BIO, GuiSlots.FAVORITE, GuiSlots.COMMENTS_TAB, GuiSlots.PAGER_PREV,
        GuiSlots.PAGER_LABEL, GuiSlots.PAGER_NEXT, GuiSlots.ORDER
    };
    noOverlap("own profile", shared, GuiSlots.HEADER, GuiSlots.COIN, GuiSlots.FRAMES_TAB, GuiSlots.DECO_TAB, GuiSlots.OWN_LIST);
    noOverlap("visited profile", shared, GuiSlots.VISITOR_HEADER, GuiSlots.LIST, GuiSlots.INPUT, GuiSlots.SEND);
    check(inside(GuiSlots.BIO_EDIT, GuiSlots.BIO), "bio edit button sits in the bio box");
    check(inside(GuiSlots.FAVORITE_EDIT, GuiSlots.FAVORITE), "favorite edit button sits in the favorite box");
    check(inside(GuiSlots.FAVORITE_FIELD, GuiSlots.FAVORITE), "favorite input sits in the favorite box");
    check(inside(GuiSlots.COMMENT_FIELD, GuiSlots.INPUT) && inside(GuiSlots.SIGN_TOGGLE, GuiSlots.INPUT), "comment input and sign toggle sit in the comment bar");
    check(GuiSlots.SIGN_TOGGLE[0] >= GuiSlots.COMMENT_FIELD[0] + GuiSlots.COMMENT_FIELD[2], "sign toggle does not cover the input");
    noOverlap("comment bar", new float[][] {GuiSlots.COMMENT_FIELD, GuiSlots.COMMENT_EMOJI}, GuiSlots.SIGN_TOGGLE);
    check(inside(GuiSlots.COMMENT_EMOJI, GuiSlots.INPUT), "the emoji button sits in the comment bar");
    for (int rows = 1; rows <= GuiSlots.EMOJI_ROWS; rows++) {
      float[] picker = GuiSlots.emojiPicker(true, rows);
      noOverlap("comment emojis", new float[][] {picker, GuiSlots.INPUT}, GuiSlots.TIER_POPUP);
      check(inside(picker, new float[] {49, 30, 340, 220}), "the emojis for a comment stay in the card");
      check(inside(GuiSlots.emojiCell(true, rows, rows - 1, GuiSlots.EMOJIS_PER_ROW - 1), picker), "every emoji stays in the picker");
    }
    check(inside(GuiSlots.QUESTION_YES, GuiSlots.QUESTION) && inside(GuiSlots.QUESTION_NO, GuiSlots.QUESTION), "both answers sit in the question");
    noOverlap("question", new float[][] {GuiSlots.QUESTION_YES}, GuiSlots.QUESTION_NO);
    check(BioLayout.TEXT_Y + BioLayout.VISIBLE_LINES * BioLayout.LINE_HEIGHT <= GuiSlots.BIO_EDIT[1], "bio text ends above the edit button");
    check(inside(BioLayout.SCROLLBAR, GuiSlots.BIO) && BioLayout.SCROLLBAR[0] >= BioLayout.TEXT_X + BioLayout.TEXT_W, "bio scrollbar sits in the box next to the text");
    check(GuiSlots.RANK[2] >= GuiSlots.BADGE_W && GuiSlots.RANK[3] >= GuiSlots.BADGE_H, "rank badge fits its slot");

    for (boolean own : new boolean[] {true, false}) {
      for (int row = 0; row < GuiSlots.commentsPerPage(own); row++) {
        float[] slot = GuiSlots.commentRow(own, row);
        check(inside(slot, GuiSlots.list(own)), "comment rows stay in the list");
        check(inside(GuiSlots.deleteButton(own, row), slot) && inside(GuiSlots.secondButton(own, row), slot), "both buttons stay in their row");
        noOverlap("comment buttons", new float[][] {GuiSlots.deleteButton(own, row)}, GuiSlots.secondButton(own, row));
      }
    }
    for (Catalog shop : Catalog.values()) {
      for (int i = 0; i < GuiSlots.itemsPerPage(shop); i++) {
        check(inside(GuiSlots.shopCard(shop, i), GuiSlots.OWN_LIST), "shop cards stay in the list");
        check(inside(GuiSlots.shopButton(shop, i), GuiSlots.shopCard(shop, i)), "shop buttons stay in their card");
      }
    }
    for (int i = 0; i < GuiSlots.itemsPerPage(Catalog.DECORATIONS); i++) {
      float[] whole = GuiSlots.decorationPreview(i);
      float margin = ShopArt.DECORATION_MARGIN * GuiSlots.DECO_PREVIEW_SCALE;
      float[] preview = {whole[0] + margin, whole[1] + margin, whole[2] - margin * 2, whole[3] - margin * 2};
      check(inside(preview, GuiSlots.shopCard(Catalog.DECORATIONS, i)), "decoration pictures stay in their card");
      check(preview[1] + preview[3] + 9 <= GuiSlots.shopButton(Catalog.DECORATIONS, i)[1], "the name fits between the decoration and the button");
    }
    for (float[] slot : new float[][] {GuiSlots.HEADER, GuiSlots.VISITOR_HEADER, GuiSlots.CLOSE, GuiSlots.PORTRAIT, GuiSlots.LIST, GuiSlots.OWN_LIST, GuiSlots.INPUT, GuiSlots.SEND}) {
      check(inside(slot, new float[] {49, 30, 340, 220}), "every box keeps its distance to the frame border");
    }
    float[] title = GuiSlots.VISITOR_TITLE;
    check(inside(title, GuiSlots.VISITOR_HEADER) && title[0] + title[2] / 2 == GuiSlots.CANVAS_W / 2, "visitors see the name in the middle of the card");
    // The tier popup has to touch the send button, or it closes while the mouse moves over.
    check(GuiSlots.TIER_POPUP[1] + GuiSlots.TIER_POPUP[3] == GuiSlots.SEND[1], "tier popup touches the send button");

    check(GuiSlots.pages(6, GuiSlots.itemsPerPage(Catalog.FRAMES)) == 2, "six frames need two shop pages");
    check(GuiSlots.pages(3, 3) == 1, "three frames stay on one page");
    check(GuiSlots.pages(4, GuiSlots.commentsPerPage(true)) == 2, "the fourth comment opens a second page on the own profile");
    check(GuiSlots.pages(3, GuiSlots.commentsPerPage(false)) == 2, "the third comment opens a second page for visitors");
    check(GuiSlots.pages(0, 3) == 1, "an empty list still has one page");

    check(ProfilePalette.of("default") == ProfilePalette.of("default_gray"), "legacy default uses the gray palette");
    check(ProfilePalette.of("lava") == ProfilePalette.of("default_gray"), "unknown frames use the gray palette");
    for (ShopItem frame : Catalog.FRAMES.items()) {
      check("default_gray".equals(frame.id()) || ProfilePalette.of(frame.id()) != ProfilePalette.of("default_gray"), frame.id() + " has its own palette");
    }

    check(Painter.fitScale(640.0F, 360.0F, 3.0F) == 1.0F, "1080p at GUI scale 3 shows the frame in full size");
    check(Painter.fitScale(480.0F, 270.0F, 4.0F) == 0.75F, "GUI scale 4 snaps to three monitor pixels per texture pixel");
    check(Painter.fitScale(427.0F, 240.0F, 2.0F) > 0.6F, "small windows do not snap down to half size");
    check(Painter.fitScale(640.0F, 360.0F, 3.0F, CardSize.LARGE) == 1.25F, "a large card uses the whole height of a screen with 1080 rows");
    check(Painter.fitScale(480.0F, 270.0F, 4.0F, CardSize.LARGE) == 3.75F / 4.0F, "also at GUI scale 4");
    for (float[] screen : new float[][] {{640, 360, 3}, {640, 339, 3}, {640, 336.33F, 3}, {360, 640, 3}, {480, 270, 4}, {960, 540, 2}, {853, 480, 3}, {1280, 720, 2}, {427, 240, 2}, {427, 240, 3}}) {
      float small = Painter.fitScale(screen[0], screen[1], screen[2], CardSize.SMALL);
      float normal = Painter.fitScale(screen[0], screen[1], screen[2], CardSize.NORMAL);
      float large = Painter.fitScale(screen[0], screen[1], screen[2], CardSize.LARGE);
      float huge = Painter.fitScale(screen[0], screen[1], screen[2], CardSize.HUGE);
      check(small < normal && normal < large && large < huge, "every size is different on a screen with " + screen[0] * screen[2] + " x " + screen[1] * screen[2]);
      check(huge * GuiSlots.BODY_W <= screen[0] && huge * GuiSlots.BODY_H <= screen[1], "a huge card only loses what sticks out of its frame");
      check(large * GuiSlots.CANVAS_W <= screen[0] && large * GuiSlots.CANVAS_H <= screen[1], "a large card stays on the screen");
    }
    check(Painter.fitScale(640.0F, 1009.0F / 3.0F, 3.0F, CardSize.HUGE) == 4.0F / 3.0F, "a maximized window has room for four monitor pixels per texture pixel");
    check(Painter.fitScale(853.0F, 480.0F, 3.0F) == 4.0F / 3.0F, "the normal card grows with the screen");
    check(Painter.fitScale(640.0F, 360.0F, 3.0F, CardSize.SMALL) == 2.0F / 3.0F, "a small card has one monitor pixel less per texture pixel");
    check(Painter.fitScale(427.0F, 240.0F, 2.0F, CardSize.SMALL) >= 0.55F, "a small card stays readable");
    for (boolean own : new boolean[] {true, false}) {
      check(inside(WindowSlots.gear(own), own ? GuiSlots.HEADER : GuiSlots.VISITOR_HEADER), "the gear sits on the name plate");
      for (ProfileEditState.Fold fold : ProfileEditState.Fold.of(own)) {
        float[] panel = WindowSlots.settings(own, fold, fold, 1.0F);
        float[] area = WindowSlots.foldArea(own, fold, fold, 1.0F);
        check(inside(panel, new float[] {49, 30, 340, 222}), "the settings stay on the card, whatever is open");
        check(inside(area, panel), "the open part stays in the settings");
        for (ProfileEditState.Fold line : ProfileEditState.Fold.of(own)) {
          float[] headline = WindowSlots.foldLine(own, line, fold, fold, 1.0F);
          check(inside(headline, panel), "every headline stays in the settings");
          noOverlap("open part and headlines", new float[][] {headline}, area);
          check(inside(WindowSlots.foldLine(own, line, fold, line, .4F), WindowSlots.settings(own, fold, line, .4F)), "also while a part folds out");
        }
      }
      float[] general = WindowSlots.foldArea(own, ProfileEditState.Fold.GENERAL, ProfileEditState.Fold.GENERAL, 1.0F);
      for (int row = 0; row < (own ? WindowSlots.SETTING_ROWS : WindowSlots.VISITOR_SETTING_ROWS); row++) {
        check(inside(WindowSlots.settingButton(own, ProfileEditState.Fold.GENERAL, row), general), "the buttons stay in the settings");
      }
      check(inside(WindowSlots.pictureButton(own), general), "the wide button stays in the settings, too");
      float[] effects = WindowSlots.foldArea(own, ProfileEditState.Fold.EFFECTS, ProfileEditState.Fold.EFFECTS, 1.0F);
      for (int row = 0; row < WindowSlots.EFFECT_ROWS + (own ? 2 : 0); row++) {
        check(inside(WindowSlots.settingButton(own, ProfileEditState.Fold.EFFECTS, row), effects), "the effects stay in the settings");
      }
    }
    noOverlap("settings", new float[][] {WindowSlots.settingButton(true, ProfileEditState.Fold.GENERAL, 6)}, WindowSlots.introductionButton(), WindowSlots.pictureButton(true), WindowSlots.deleteDataButton());
    noOverlap("wide buttons", new float[][] {WindowSlots.introductionButton()}, WindowSlots.pictureButton(true), WindowSlots.deleteDataButton());
    float[] switches = WindowSlots.foldArea(true, ProfileEditState.Fold.BAR, ProfileEditState.Fold.BAR, 1.0F);
    check(inside(WindowSlots.deleteDataButton(), WindowSlots.foldArea(true, ProfileEditState.Fold.GENERAL, ProfileEditState.Fold.GENERAL, 1.0F)), "the button that deletes your data stays in the settings");
    check(inside(WindowSlots.barReset(), switches), "the button that brings the usual bar back stays in the settings");
    for (MenuItem item : MenuItem.values()) {
      check(inside(WindowSlots.barSwitch(item), switches), "every switch stays in the settings");
      noOverlap("switches", new float[][] {WindowSlots.barSwitch(item)}, WindowSlots.barReset(), WindowSlots.barGroup(item.group()));
      for (MenuItem other : MenuItem.values()) {
        if (other != item) {
          noOverlap("two switches", new float[][] {WindowSlots.barSwitch(item)}, WindowSlots.barSwitch(other));
        }
      }
    }
    for (int count = 0; count <= MenuItem.MOST; count++) {
      for (int i = 0; i < count; i++) {
        noOverlap("bar", new float[][] {WindowSlots.barButton(i, count)}, WindowSlots.gear(true), WindowSlots.menu(true), WindowSlots.title(true, count));
        check(i == 0 || WindowSlots.barButton(i, count)[0] > WindowSlots.barButton(i - 1, count)[0], "the bar goes from the left to the right");
      }
      check(WindowSlots.title(true, count)[2] > 105, "a name has room next to every bar");
    }
    noOverlap("menu of visitors", new float[][] {WindowSlots.menu(false)}, WindowSlots.gear(false), WindowSlots.PROTECT_BUTTON, WindowSlots.GIVE, WindowSlots.title(false, 0));
    noOverlap("question about the server", new float[][] {WindowSlots.CONNECT_MORE}, WindowSlots.CONNECT_NO, WindowSlots.CONNECT_YES);
    check(inside(WindowSlots.CONNECT_YES, WindowSlots.CONNECT) && inside(WindowSlots.CONNECT_MORE, WindowSlots.CONNECT), "the answers stay in the question about the server");
    noOverlap("name plate of others", new float[][] {WindowSlots.PROTECT_BUTTON, WindowSlots.GIVE}, WindowSlots.gear(false));
    for (int row = 0; row < GuiSlots.commentsPerPage(true); row++) {
      noOverlap("buttons of a comment", new float[][] {GuiSlots.replyButton(row), GuiSlots.reportButton(true, row)}, GuiSlots.deleteButton(true, row), GuiSlots.secondButton(true, row));
    }
    for (int i = 0; i < WindowSlots.REASONS; i++) {
      check(inside(WindowSlots.reportReason(i), WindowSlots.REPORT), "every reason stays in the window");
    }
    noOverlap("reasons", new float[][] {WindowSlots.reportReason(WindowSlots.REASONS - 1)}, WindowSlots.REPORT_CANCEL);
    for (int i = 0; i < WindowSlots.TOP_PLACES; i++) {
      check(inside(WindowSlots.topRow(i), WindowSlots.TOP), "every place stays in the ranking");
      noOverlap("ranking", new float[][] {WindowSlots.topRow(i)}, WindowSlots.TOP_OWN, WindowSlots.topTab(0));
    }
    check(inside(WindowSlots.REPLY_SAVE, WindowSlots.REPLY) && inside(WindowSlots.PROTECT_BLOCK, WindowSlots.PROTECT), "the buttons stay in their windows");
    check(Audience.of("friends") == Audience.FRIENDS && Audience.of(null) == Audience.ALL && Audience.NOBODY.next() == Audience.ALL, "who may write comments");
    check(inside(WindowSlots.DELETE_YES, WindowSlots.DELETE) && inside(WindowSlots.DELETE_NO, WindowSlots.DELETE), "both answers stay in the question about your data");
  }

  private static void badges() {
    check("og".equals(BadgeCatalog.canonical(" OG ")) && BadgeCatalog.canonical("king") == null && BadgeCatalog.canonical(null) == null, "only listed badges exist");
    for (String own : List.of("staff", "bughunter4", "custom", "custom:nope:Text", "custom:fire")) {
      check(BadgeCatalog.canonical(own) == null, "nobody can give away " + own);
    }
    check("creator".equals(BadgeCatalog.canonical("CREATOR")) && "Creator".equals(BadgeCatalog.typedName("creator")), "players see the usual spelling");
    List<String> founder = BadgeCatalog.shown(null, "JoxoTV", null, 0);
    check(founder.containsAll(List.of("og", "staff", "champion", "favorite5", "veteran5", "generous5", "bughunter4")), "the founder wears every badge to check them");
    check(!founder.contains("favorite1") && !founder.contains("bughunter3"), "but only the best one of every row");
    check(BadgeCatalog.shown(List.of("beta", "flame", "staff", "og"), "Alex", null, 5).equals(List.of("og", "beta", "flame", "bughunter2")), "kept badges and the bug hunter stand in the usual order");
    check("flame".equals(BadgeCatalog.canonical("Dauerbrenner")) && "flame".equals(BadgeCatalog.canonical("flame")), "badges have an English and a German name");
    check(BadgeCatalog.typedNames(true).contains("Plaudertasche") && BadgeCatalog.typedNames(false).contains("Chatterbox"), "the names follow the language");
    String custom = BadgeCatalog.customId(EmojiCatalog.typed(":fire:"), "  Bester   Builder: Nr. 1 \u00A7c ");
    check(custom.equals("custom:fire:Bester Builder: Nr. 1 c") && custom.equals(BadgeCatalog.canonical(custom)), "an own badge keeps its cleaned text");
    check(BadgeCatalog.customId(EmojiCatalog.typed("fire"), "x".repeat(99)).equals("custom:fire:" + "x".repeat(BadgeCatalog.CUSTOM_LENGTH)), "own texts have a limit");
    check(BadgeCatalog.place(custom).equals("custom:fire:") && BadgeCatalog.place("og").equals("og"), "every emoji is a place of its own");
    check(BadgeCatalog.available(custom, Instant.MAX) && !BadgeCatalog.available("custom:fire:", Instant.EPOCH), "an own badge needs a text");
    check(BadgeCatalog.shown(List.of("beta", custom, "og"), "Alex", null, 0).equals(List.of("og", custom, "beta")), "own badges stand near the front");
    BadgeCatalog.Badge shownCustom = BadgeCatalog.of(List.of("king", custom)).get(0);
    check(shownCustom.custom().text().equals("Bester Builder: Nr. 1 c") && shownCustom.custom().emoji().name().equals("fire"), "an own badge has its emoji and its text");
    check(EmojiCatalog.typed("\uD83D\uDD25").name().equals("fire") && EmojiCatalog.typed("king:") != null && EmojiCatalog.typed("nope") == null, "emojis can be typed in every form");
    check(BadgeCatalog.earned(99, 29, 99).isEmpty(), "nothing comes before the goal");
    check(BadgeCatalog.earned(100, 30, 1000).equals(List.of("flame", "chatterbox", "favorite1", "favorite2", "favorite3")), "reached goals give their badges");
    check(BadgeCatalog.shown(BadgeCatalog.earned(0, 0, 4999), "Alex", null, 0).equals(List.of("favorite3")), "a new heart replaces the old one");
    check(BadgeCatalog.shown(BadgeCatalog.earned(0, 0, 10_000), "Alex", null, 12).equals(List.of("favorite5", "bughunter3")), "every row has its own best level");
    check(BadgeCatalog.current("favorite").equals("favorite3") && BadgeCatalog.current("og").equals("og"), "the old heart has a new name");
    testMilestones();
    BadgeCatalog.Goals goals = new BadgeCatalog.Goals();
    goals.friends = 9;
    goals.days = 364L;
    goals.hours = 9L;
    goals.streak = 29;
    goals.coins = 9_999;
    goals.visitors = 499;
    goals.done.nightMinutes = 59;
    goals.done.morningMinutes = 59;
    goals.done.tasks = 49;
    goals.done.perfectDays = 6;
    check(BadgeCatalog.earned(goals).isEmpty(), "the newer badges have goals, too");
    goals.friends = 10;
    goals.days = 365L;
    goals.hours = 249L;
    goals.streak = 100;
    goals.coins = 10_000;
    goals.gifts = 12;
    goals.visitors = 500;
    goals.collected = true;
    goals.celebrated = true;
    goals.mutual = true;
    goals.done.nightMinutes = 60;
    goals.done.morningMinutes = 60;
    goals.done.tasks = 50;
    goals.done.perfectDays = 7;
    goals.done.newYear = true;
    for (int i = 0; i < 300; i++) {
      goals.done.visit("player " + i);
      goals.done.join("mc.server" + i + ".net");
    }
    check(goals.done.visited.size() == 100 && goals.done.servers.size() == 10, "nobody stores more than the goals need");
    check(BadgeCatalog.earned(goals).equals(List.of("collector", "famous", "unstoppable", "anniversary", "midnight", "perfectweek", "saver",
        "flame", "bestfriends", "explorer", "globetrotter", "busybee", "friends", "nightowl", "earlybird", "birthday", "veteran1", "veteran2", "veteran3", "generous1", "generous2", "generous3")), "every goal gives its badge");
    check(BadgeCatalog.shown(List.of("generous1", "generous2", "generous3", "og"), "Alex", null, 0).equals(List.of("og", "generous3")), "only the best level of presents shows");
    for (String badge : BadgeCatalog.earned(goals)) {
      check(BadgeCatalog.of(List.of(badge)).get(0).way() == BadgeCatalog.Way.EARNED, badge + " is known");
    }
    ProfileModels.Profile giver = new ProfileModels.Profile();
    giver.username = "Alex";
    check(BadgeCatalog.step("generous2", giver) == null, "an old server does not tell how many presents there were");
    giver.given = 7;
    check("generous3 presents 7/10 of 5, level 2".equals(step("generous2", giver)) && BadgeCatalog.step("generous2", giver).missing() == 3, "three presents until the next level");
    check("generous5".equals(BadgeCatalog.step("generous4", giver).next()), "the level after a badge that JoxoTV gave earlier");
    giver.given = 80;
    check("null presents 50/50 of 50, level 5".equals(step("generous5", giver)), "nothing comes after the last level");
    giver.playtimeSeconds = 49L * 3600L + 3599L;
    check("veteran2 hours 49/50 of 10, level 1".equals(step("veteran1", giver)) && BadgeCatalog.step("veteran1", giver).done(0) == 1.0D && BadgeCatalog.step("veteran1", giver).done(1) == 39 / 40.0D && BadgeCatalog.step("veteran1", giver).done(2) == 0.0D, "only whole hours count");
    giver.streak = 42;
    check("unstoppable days 42/100 of 30, level 1".equals(step("flame", giver)), "a long streak leads to the next flame");
    giver.badges = List.of("flame", "unstoppable");
    check(BadgeCatalog.step("flame", giver) == null && BadgeCatalog.step("og", giver) == null, "badges without levels have no next one");
    ProfileModels.Profile owner = new ProfileModels.Profile();
    owner.username = "JoxoTV";
    owner.rep = 120;
    check("favorite2".equals(BadgeCatalog.step("favorite5", owner).next()), "JoxoTV wears every badge, but the real number counts");
    check(BadgeCatalog.step("bughunter4", owner) == null, "without the first level, there is no next one");
    check(BadgeCatalog.shown(List.of("birthday"), "Alex", null, 0).equals(List.of("birthday")), "the cake stays after the birthday");
    check(BadgeCatalog.shown(List.of(), "Joxo_TV", "MEMBER", 0).isEmpty(), "a similar name gets nothing");
    check(BadgeCatalog.shown(List.of("og", "king", "og"), "Alex", "VIP", 0).equals(List.of("og")), "unknown badges and duplicates are dropped");
    for (String rank : RankCatalog.ALL) {
      boolean staff = List.of("OWNER", "MOD", "TEAM").contains(rank);
      check(BadgeCatalog.shown(null, "Alex", rank, 0).equals(staff ? List.of("staff") : List.of()), rank + " and the staff badge");
    }
    int[][] levels = {{0, 0}, {1, 1}, {4, 1}, {5, 2}, {9, 2}, {10, 3}, {19, 3}, {20, 4}, {500, 4}};
    for (int[] level : levels) {
      List<String> expected = level[1] == 0 ? List.of() : List.of("bughunter" + level[1]);
      check(BadgeCatalog.shown(null, "Alex", null, level[0]).equals(expected), level[0] + " bugs give exactly one level");
    }
    for (int[] goal : new int[][] {{1, 1}, {2, 5}, {3, 10}, {4, 20}}) {
      String badge = "bughunter" + goal[0];
      check(BadgeCatalog.bugGoal(badge) == goal[1], badge + " needs " + goal[1] + " bugs");
      check(BadgeCatalog.shown(null, "Alex", null, goal[1]).contains(badge) && !BadgeCatalog.shown(null, "Alex", null, goal[1] - 1).contains(badge), badge + " comes with exactly this bug");
    }
    check(BadgeCatalog.bugGoal("og") == 0, "other badges have nothing to do with bugs");
    check(BadgeCatalog.of(null).isEmpty(), "a profile without badges has an empty box");

    Instant lastMoment = ZonedDateTime.of(2027, 3, 1, 23, 59, 59, 0, ZoneId.of("Europe/Berlin")).toInstant();
    check(BadgeCatalog.available("OG", lastMoment), "OG is available through March 1, 2027");
    check(!BadgeCatalog.available("og", lastMoment.plusSeconds(1)), "OG is gone from March 2, 2027 on");
    check(BadgeCatalog.earnsOg(true, List.of(), List.of(), lastMoment), "whoever uses Profiles in time gets OG");
    check(!BadgeCatalog.earnsOg(false, List.of(), List.of(), lastMoment), "nobody gets OG because somebody looked at their profile");
    check(!BadgeCatalog.earnsOg(true, List.of(), List.of(), lastMoment.plusSeconds(1)), "whoever comes later gets no OG");
    check(!BadgeCatalog.earnsOg(true, List.of("og"), List.of(), lastMoment) && !BadgeCatalog.earnsOg(true, List.of(), List.of("og"), lastMoment), "OG comes once, and not after JoxoTV took it away");
    check(!BadgeCatalog.available("king", lastMoment), "an unknown badge is never available");
    check(BadgeCatalog.available("beta", lastMoment.plusSeconds(1)), "the other badges have no end");

    // All badges stand in one row with the same gaps, also the widest ones between the arrows.
    List<BadgeCatalog.Badge> widest = new ArrayList<>(BadgeCatalog.all());
    widest.sort((left, right) -> Float.compare(right.width(), left.width()));
    for (int count = 1; count <= BadgeCatalog.VISIBLE; count++) {
      for (boolean arrows : new boolean[] {true, false}) {
        List<BadgeCatalog.Badge> row = widest.subList(0, count);
        float[] places = GuiSlots.badgePlaces(row, arrows);
        float left = arrows ? GuiSlots.BADGES_LEFT[0] + GuiSlots.BADGES_LEFT[2] : GuiSlots.BADGES[0];
        float right = arrows ? GuiSlots.BADGES_RIGHT[0] : GuiSlots.BADGES[0] + GuiSlots.BADGES[2];
        float first = places[0] - left;
        float last = right - places[count - 1] - row.get(count - 1).width();
        check(first > 0.6F && first < 5.0F && last > 0.6F, count + " badges start on the left");
        check(count < BadgeCatalog.VISIBLE || !arrows || Math.abs(first - last) < 0.7F, "a full row leaves the same room on both sides");
        for (int i = 1; i < count; i++) {
          check(places[i] - places[i - 1] - row.get(i - 1).width() > 0.6F, "badges do not touch each other");
        }
      }
    }
    check(inside(GuiSlots.BADGES_LEFT, GuiSlots.BADGES) && inside(GuiSlots.BADGES_RIGHT, GuiSlots.BADGES), "the arrows sit in the box");
    check(BadgeCatalog.maxScroll(5) == 0 && BadgeCatalog.maxScroll(7) == 2, "only more than five badges scroll");
    ProfileEditState edit = new ProfileEditState();
    edit.scrollBadges(5, 7);
    check(edit.badgeScroll == 2, "scrolling stops at the last badge");
    edit.scrollBadges(-9, 7);
    check(edit.badgeScroll == 0, "scrolling stops at the first badge");

    float decorationEnd = GuiSlots.DECORATION[1] + GuiSlots.DECORATION[3] - ShopArt.DECORATION_MARGIN;
    check(GuiSlots.BADGES[1] >= decorationEnd, "the head decoration does not cover the badges");
    check(GuiSlots.BADGES[1] + GuiSlots.BADGES[3] <= GuiSlots.COMMENTS_TAB[1], "the badges end above the tabs");
  }

  private static List<String> ids(List<BadgeCatalog.Badge> badges) {
    List<String> ids = new ArrayList<>();
    for (BadgeCatalog.Badge badge : badges) {
      ids.add(badge.id());
    }
    return ids;
  }

  private static void textures() {
    String folder = System.getProperty("profiles.textures");
    for (ShopItem frame : Catalog.FRAMES.items()) {
      for (boolean own : new boolean[] {true, false}) {
        texture(folder, ShopArt.frame(frame.id(), own), GuiSlots.CANVAS_W + GuiSlots.FRAME_ROOM * 2, GuiSlots.CANVAS_H + GuiSlots.FRAME_ROOM * 2);
        whole(folder, ShopArt.frame(frame.id(), own), 1);
      }
      texture(folder, ShopArt.frameThumbnail(frame.id()), GuiSlots.THUMB_W, GuiSlots.THUMB_H);
    }
    for (ShopItem decoration : Catalog.DECORATIONS.items()) {
      if (decoration.price() > 0) {
        texture(folder, ShopArt.decoration(decoration.id()), ShopArt.DECORATION_SIZE * ShopArt.DECORATION_PICTURES, ShopArt.DECORATION_SIZE);
        texture(folder, ShopArt.stillDecoration(decoration.id()), ShopArt.DECORATION_SIZE, ShopArt.DECORATION_SIZE);
        whole(folder, ShopArt.decoration(decoration.id()), ShopArt.DECORATION_PICTURES);
      }
    }
    for (BadgeCatalog.Badge badge : BadgeCatalog.all()) {
      texture(folder, badge.file(), badge.width() * 3, badge.height() * 3);
      check(badge.height() <= GuiSlots.BADGES[3] - 2, badge.id() + " fits into the box");
    }
    for (EmojiCatalog.Emoji emoji : EmojiCatalog.all()) {
      texture(folder, emoji.file(), EmojiCatalog.Emoji.SIZE * emoji.pictures(), EmojiCatalog.Emoji.SIZE);
      check(emoji.picture(Long.MAX_VALUE) < emoji.pictures() && emoji.picture(0L) == 0, "the movement of " + emoji.name() + " repeats");
    }
    for (CommentOrder order : CommentOrder.values()) {
      texture(folder, order.icon(), 24, 24);
    }
    for (String icon : List.of("pin", "gear", "friends", "edit", "lock", "coin", "gift", "wish", "wish_off", "reply", "report", "shield")) {
      texture(folder, "icon_" + icon + ".png", 24, 24);
    }
    texture(folder, "icon_coins.png", 42, 42);
    for (Platform platform : Platform.values()) {
      texture(folder, platform.icon(), 33, 33);
      texture(folder, platform.grayIcon(), 33, 33);
    }
    for (String rank : RankCatalog.ALL) {
      texture(folder, RankCatalog.badgeFile(rank), GuiSlots.BADGE_W, GuiSlots.BADGE_H);
    }
  }

  private static void texture(String folder, String name, float width, float height) {
    try {
      BufferedImage image = ImageIO.read(new File(folder, name));
      check(image.getWidth() == width && image.getHeight() == height, name + " has the size the layout expects");
    } catch (IOException exception) {
      throw new AssertionError("missing texture " + name, exception);
    }
  }

  /** Nothing touches the edge of a picture, because it would be cut off there. */
  private static void whole(String folder, String name, int pictures) {
    try {
      BufferedImage sheet = ImageIO.read(new File(folder, name));
      int width = sheet.getWidth() / pictures;
      for (int x = 0; x < sheet.getWidth(); x++) {
        boolean side = x % width == 0 || x % width == width - 1;
        for (int y = 0; y < sheet.getHeight(); y++) {
          if (side || y == 0 || y == sheet.getHeight() - 1) {
            check(sheet.getRGB(x, y) >>> 24 == 0, name + " is cut off at " + x + ", " + y);
          }
        }
      }
    } catch (IOException exception) {
      throw new AssertionError("missing texture " + name, exception);
    }
  }

  private static boolean inside(float[] inner, float[] outer) {
    return inner[0] >= outer[0] && inner[1] >= outer[1]
        && inner[0] + inner[2] <= outer[0] + outer[2] && inner[1] + inner[3] <= outer[1] + outer[3];
  }

  private static void noOverlap(String name, float[][] shared, float[]... extra) {
    List<float[]> slots = new ArrayList<>(List.of(shared));
    slots.addAll(List.of(extra));
    for (int i = 0; i < slots.size(); i++) {
      for (int j = i + 1; j < slots.size(); j++) {
        float[] a = slots.get(i);
        float[] b = slots.get(j);
        boolean apart = a[0] + a[2] <= b[0] || b[0] + b[2] <= a[0] || a[1] + a[3] <= b[1] || b[1] + b[3] <= a[1];
        check(apart, name + ": slots " + i + " and " + j + " overlap");
      }
    }
  }

  private static void catalogs() {
    check(prices(Catalog.FRAMES).equals(
        "default_gray 0, stone 100, honey_oak 2000, cherry_blossom 2000, desert 3000, snow 3000, sunflower 4000, wind 4500, starry_sky 5000, ocean 5000, autumn 6000, nether 7500, fireworks 8000, planets 8500, eclipse 9000, mossy_forest 10000, the_end 10000"), "frames and their prices");
    check(prices(Catalog.DECORATIONS).equals(
        "none 0, leaves 500, autumn 1000, cat 1500, halo 2000, water 2500, santa 2500, party 2500, bunny 2500, tulips 2500, snowfall 3000, sunflower 3000, reef 3500, maple 3500, kasa 4000, pharaoh 4500, wind 4500, clouds 5000, leafcat 5500, storm 6000, fire 6500, rockets 7000, planets 7000, terrarium 7500, eclipse 8000, suit 10000, dragon 10000"), "decorations and their prices");
    for (Catalog shop : Catalog.values()) {
      for (int i = 1; i < shop.items().size() && !shop.items().get(i).grown(); i++) {
        check(shop.items().get(i - 1).price() <= shop.items().get(i).price(), "every shop starts with the cheapest item");
      }
    }
    check("default_gray".equals(Catalog.FRAMES.canonical("default")), "the old name of the gray frame still works");
    check("stone".equals(Catalog.FRAMES.canonical("  stone  ")), "spaces around an id do not matter");
    check("default_gray".equals(Catalog.FRAMES.canonical("lava")) && Catalog.FRAMES.find("lava") == null, "unknown frames count as gray");
    check("none".equals(Catalog.DECORATIONS.canonical(null)) && "none".equals(Catalog.DECORATIONS.canonical("lava")), "unknown decorations count as none");
    check(Catalog.DECORATIONS.cleanOwned(null).equals(List.of("none")), "old profiles own no decoration");
    check(Catalog.DECORATIONS.cleanOwned(List.of("water", "lava", "water")).equals(List.of("none", "water")), "unknown and double items are dropped");
    check(Catalog.FRAMES.cleanOwned(null, "JoxoTV").equals(Catalog.FRAMES.ids()), "the founder owns everything");
    check(Catalog.FRAMES.cleanOwned(null, "Joxo_TV").size() == 1, "a similar name owns nothing");
    check(ShopArt.decorationPicture(0L) == 0 && ShopArt.decorationPicture(140L) == 1 && ShopArt.decorationPicture(140L * 16) == 0, "the animation loops");
  }

  private static String prices(Catalog shop) {
    List<String> prices = new ArrayList<>();
    for (ShopItem item : shop.items()) {
      if (!item.grown()) {
        prices.add(item.id() + " " + item.price());
      }
    }
    return String.join(", ", prices);
  }

  private static void shop() {
    check(!Shop.asksFirst(Catalog.DECORATIONS.find("leaves")) && Shop.asksFirst(Catalog.FRAMES.find("mossy_forest")), "only expensive things need a second yes");
    List<String> gray = List.of("default_gray");
    check("unknown_frame".equals(Shop.buy(Catalog.FRAMES, gray, 5000, "lava").error()), "buying something unknown is rejected");
    check("insufficient_coins".equals(Shop.buy(Catalog.FRAMES, gray, 9999, "mossy_forest").error()), "buying without enough coins is rejected");
    Shop.Outcome moss = Shop.buy(Catalog.FRAMES, gray, 12500, "mossy_forest");
    check(moss.ok() && moss.coins() == 2500 && "mossy_forest".equals(moss.equipped()), "buying spends the coins and puts the item on");
    check(moss.owned().equals(List.of("default_gray", "mossy_forest")) && gray.size() == 1, "the bought item is added to a copy");
    Shop.Outcome again = Shop.buy(Catalog.FRAMES, moss.owned(), 50_000, "mossy_forest");
    check("already_owned".equals(again.error()) && again.coins() == 50_000, "nothing is sold twice");

    check("not_owned".equals(Shop.equip(Catalog.FRAMES, gray, 0, "honey_oak").error()), "only owned items can be worn");
    check("unknown_frame".equals(Shop.equip(Catalog.DECORATIONS, null, 0, "lava").error()), "unknown items cannot be worn");
    check("mossy_forest".equals(Shop.equip(Catalog.FRAMES, moss.owned(), 7, "mossy_forest").equipped()), "an owned item can be worn");
    check("default_gray".equals(Shop.equip(Catalog.FRAMES, null, 0, "default").equipped()), "the gray frame can always be worn");
    check("none".equals(Shop.equip(Catalog.DECORATIONS, null, 0, "none").equipped()), "a decoration can always be taken off");

    Profile profile = new Profile();
    profile.own(Catalog.DECORATIONS, List.of("none", "suit"));
    profile.equip(Catalog.DECORATIONS, "suit");
    check("suit".equals(profile.equippedDecoration) && "default_gray".equals(profile.equipped(Catalog.FRAMES)), "both shops are kept apart");
  }

  private static void commandSuggestions() {
    Map<ProfileAction, String> everybody = new EnumMap<>(Map.of(ProfileAction.HELP, "hilfe", ProfileAction.RANK, "rang", ProfileAction.BADGE, "abzeichen", ProfileAction.LANGUAGE, "sprache", ProfileAction.BUG, "bug",
        ProfileAction.TEAM, "team", ProfileAction.DISCORD, "discord", ProfileAction.APPLY, "bewerben", ProfileAction.VERSION, "version"));
    Map<ProfileAction, String> founder = new EnumMap<>(everybody);
    founder.put(ProfileAction.COINS, "coins");
    List<String> players = List.of("Alex", "JoxoTV");
    List<String> badges = List.of("OG", "Beta");
    CommandSuggestions player = new CommandSuggestions(everybody, List.of("ostern"), false, "weg", players, badges);
    CommandSuggestions joxo = new CommandSuggestions(founder, List.of("ostern"), true, "weg", players, badges);

    check(player.after(new String[] {""}).equals(List.of("hilfe", "sprache", "rang", "abzeichen", "team", "bug", "discord", "bewerben", "version", "ostern", "Alex", "JoxoTV")), "everybody sees the open commands and the players");
    check(joxo.after(new String[] {"r"}).equals(List.of("hilfe", "sprache", "rang", "abzeichen", "team", "bug", "discord", "bewerben", "version", "coins", "ostern", "Alex", "JoxoTV")), "the founder sees everything");
    check(joxo.after(new String[] {"rang", ""}).equals(players), "a rank starts with the player");
    check(joxo.after(new String[] {"RANK", "Alex", ""}).equals(List.of("FOUNDER", "TEAM", "MOD", "DESIGNER", "LEGEND", "VIP+", "VIP", "MEMBER")), "then all ranks are shown, also after the English word");
    check(joxo.after(new String[] {"rang", "Alex", "VIP", ""}).isEmpty(), "nothing follows after the rank");
    check(joxo.after(new String[] {"badge", "Alex", ""}).containsAll(List.of("OG", "Beta", ":fire:")), "badges and emojis for own badges are shown");
    check(ProfileAction.of("Website") == ProfileAction.WEB && ProfileAction.of("apply") == ProfileAction.APPLY && ProfileAction.of("bewerben") == ProfileAction.APPLY, "pages have an English and a German word");
    check(ProfileAction.of("Ränge") == ProfileAction.RANK && ProfileAction.of("badges") == ProfileAction.BADGE && ProfileAction.of("bewerbung") == ProfileAction.APPLY, "other words for the same page work, too");
    for (String word : List.of("bug", "fehler", "bugreport")) {
      check(ProfileAction.of(word) == ProfileAction.BUG, word + " opens the page for bugs and not a player");
    }
    for (String word : List.of("report", "Report", "melden")) {
      check(ProfileAction.of(word) == ProfileAction.REPORT, word + " reports a player and does not open one");
    }
    everybody.put(ProfileAction.REPORT, "melden");
    check(new CommandSuggestions(everybody, List.of("ostern"), false, "weg", players, badges).after(new String[] {"melden", ""}).equals(players), "everybody can report a player");
    for (String word : List.of("bewerben", "Bewerben", "bewerbung", "bewirb", "apply", "application")) {
      check(ProfileAction.of(word) == ProfileAction.APPLY, word + " opens the page for applications and not a player");
    }
    for (String word : List.of("rang", "abzeichen", "bug", "rank", "badge")) {
      check(player.after(new String[] {word, ""}).isEmpty() && !joxo.after(new String[] {word, ""}).isEmpty(), "only JoxoTV gets names after " + word);
    }
    check(!player.after(new String[] {""}).contains("coins"), "nobody else sees the command for coins");
    check(player.after(new String[] {"discord", ""}).isEmpty(), "nothing follows after a page");
    check(player.after(new String[] {"bug", ""}).isEmpty(), "the word alone opens the page for reports");
    check(joxo.after(new String[] {"bug", ""}).equals(players) && joxo.after(new String[] {"bugs", "Alex", ""}).contains("1"), "bugs are counted for a player");
    check(joxo.after(new String[] {"badge", "Alex", "OG", ""}).equals(List.of("weg")), "a badge can be taken away");
    check(player.after(new String[] {"language", ""}).equals(List.of("deutsch", "english", "türkçe", "polski", "français", "español", "auto")), "all languages are shown");
    check(player.after(new String[] {"rang", ""}).isEmpty() && player.after(new String[] {"Alex", ""}).isEmpty(), "nobody else gets help with ranks");
    for (String rank : RankCatalog.typedNames()) {
      check(RankCatalog.isRank(rank), rank + " can be typed");
    }
  }

  private static void editState() {
    ProfileEditState edit = new ProfileEditState();
    ProfileEditState.Limits limits = new ProfileEditState.Limits(10, 5);
    check(!edit.isTyping(), "fresh state is not typing");

    edit.startBio("Hi", 0L);
    check(edit.focused == ProfileEditState.Focus.BIO && edit.isTyping(), "bio editing focuses the bio field");
    edit.type('!', 100L, limits);
    edit.type('!', 105L, limits);
    check("Hi!".equals(edit.bioDraft), "one key press that arrives twice types one letter");
    edit.type('!', 200L, limits);
    check("Hi!!".equals(edit.bioDraft), "two real key presses type two letters");
    edit.refresh("vom Server", "Alex");
    check("Hi!!".equals(edit.bioDraft) && "Alex".equals(edit.favoriteDraft), "loading data keeps the open draft");
    edit.selectAll();
    edit.paste("Neu\r\nhier und noch mehr", limits);
    check("Neu hier u".equals(edit.bioDraft), "pasting replaces the selection, joins lines, and respects the limit");
    edit.backspace();
    check("Neu hier ".equals(edit.bioDraft), "backspace removes one letter");
    edit.stopEditing();
    edit.refresh("vom Server", "Alex");
    check("vom Server".equals(edit.bioDraft) && !edit.isTyping(), "escape drops the draft");

    edit.startFavorite("");
    edit.paste("kleiner Dino", limits);
    check("kleinerDino".equals(edit.favoriteDraft), "player names have no spaces");
    check(edit.bioDraft.equals("vom Server"), "typing a favorite leaves the bio alone");
    edit.stopEditing();
    edit.focused = ProfileEditState.Focus.COMMENT;
    edit.paste("123456789", limits);
    check("12345".equals(edit.commentDraft), "comments stop at the configured length");
    edit.focused = ProfileEditState.Focus.NONE;
    edit.type('x', 900L, limits);
    check("12345".equals(edit.commentDraft), "typing without a focused field does nothing");

    ProfileEditState comment = new ProfileEditState();
    ProfileEditState.Limits longer = new ProfileEditState.Limits(100, 20);
    comment.focused = ProfileEditState.Focus.COMMENT;
    comment.paste("GG :fi", longer);
    check(comment.emojis.size() == EmojiCatalog.search("fi").size() && !comment.emojis.isEmpty(), "the emojis show up while somebody types a name in a comment");
    comment.pickEmoji(0, longer);
    check(comment.commentDraft.equals("GG " + EmojiCatalog.search("fi").get(0).sign()) && comment.emojis.isEmpty(), "a chosen emoji replaces the name");
    comment.clearComment();
    check(comment.commentDraft.isEmpty() && !comment.isTyping(), "the field is empty after sending");
    comment.toggleEmojis();
    check(comment.focused == ProfileEditState.Focus.COMMENT && comment.emojis.size() == EmojiCatalog.all().size(), "the button opens all emojis and the field");
    comment.stopEditing();
    check(comment.emojis.isEmpty(), "leaving the field closes the emojis");
    comment.startComment("7", "Alt");
    comment.paste("er Text", longer);
    check("7".equals(comment.changedComment()) && "Alter Text".equals(comment.commentDraft), "an old comment can be changed");
    comment.clearComment();
    check(comment.changedComment() == null && comment.commentDraft.isEmpty(), "somebody can stop changing a comment");

    ProfileEditState trying = new ProfileEditState();
    trying.openTab(ProfileEditState.Tab.FRAMES);
    trying.tryOn(Catalog.FRAMES, "stone", "default_gray");
    trying.openTab(ProfileEditState.Tab.DECORATIONS);
    trying.tryOn(Catalog.DECORATIONS, "suit", "none");
    check("stone".equals(trying.tried(Catalog.FRAMES)) && "suit".equals(trying.tried(Catalog.DECORATIONS)), "a frame and a decoration can be tried on together");
    trying.tryOn(Catalog.DECORATIONS, "suit", "none");
    check(trying.tried(Catalog.DECORATIONS) == null && trying.isTrying(), "a second click takes it off again");
    trying.tryOn(Catalog.FRAMES, "default_gray", "default_gray");
    check(!trying.isTrying(), "a click on the own frame shows it again");
    trying.tryOn(Catalog.FRAMES, "stone", "default_gray");
    trying.openTab(ProfileEditState.Tab.COMMENTS);
    check(!trying.isTrying(), "the comments show the profile as it really is");

    ProfileEditState bio = new ProfileEditState();
    ProfileEditState.Limits hundred = new ProfileEditState.Limits(100, 5);
    bio.startBio("", 0L);
    bio.paste("w".repeat(120), hundred);
    check(bio.bioDraft.length() == 100, "all 100 characters can be typed, no matter how many lines they need");
    bio.clampBioScroll(7);
    check(bio.bioScroll == 3, "the box follows the caret while typing");
    bio.scrollBio(-1, 7);
    bio.clampBioScroll(7);
    check(bio.bioScroll == 2, "the mouse wheel scrolls away from the caret");
    bio.scrollBio(-9, 7);
    check(bio.bioScroll == 0, "scrolling stops at the first line");
    bio.scrollBio(9, 7);
    check(bio.bioScroll == 3, "scrolling stops at the last line");
    bio.scrollBio(-3, 7);
    bio.backspace();
    bio.clampBioScroll(6);
    check(bio.bioScroll == 2, "typing jumps back to the caret");
    bio.stopEditing();
    bio.clampBioScroll(6);
    check(bio.bioScroll == 0, "closing the editor shows the start of the bio");

    edit.showPage(4, 2);
    check(edit.page() == 1, "the last page is the end");
    edit.tab = ProfileEditState.Tab.DECORATIONS;
    check(edit.page() == 0, "every tab has its own page");
    edit.showPage(-1, 4);
    check(edit.page() == 0, "the first page is the start");
    edit.tab = ProfileEditState.Tab.COMMENTS;
    check(edit.page() == 1, "a tab remembers its page");
    edit.hoveredTier = 3;
    check(edit.activeTierCoins() == 100, "hovered tier selects 100 coins");
    edit.hoveredTier = -1;
    check(edit.activeTierCoins() == 5, "the cheapest tier is the default");

    TextDraft session = new TextDraft();
    session.begin("Alt");
    session.selectAll();
    session.type('N', 280);
    check("N".equals(session.draft()), "typing replaces a select-all draft");
    session.cancel();
    check("Alt".equals(session.draft()) && !session.editing(), "escape restores the saved bio");
  }

  private static void playerLookup() {
    UUID alex = UUID.fromString("11111111-1111-4111-8111-111111111111");
    UUID offline = UUID.nameUUIDFromBytes("OfflinePlayer:alex".getBytes(StandardCharsets.UTF_8));
    int[] requests = {0};
    List<Consumer<String>> pending = new ArrayList<>();
    PlayerLookup lookup = new PlayerLookup(new PlayerLookup.Source() {
      @Override
      public void name(UUID uuid, Consumer<String> callback) {
        requests[0]++;
        pending.add(callback);
      }

      @Override
      public void uuid(String name, Consumer<UUID> callback) {
        requests[0]++;
        callback.accept("steve".equals(name) ? offline : null);
      }
    });
    check(lookup.nameOf(alex) == null && lookup.nameOf(alex) == null && requests[0] == 1, "an open request is not sent twice");
    pending.get(0).accept("Alex");
    check("Alex".equals(lookup.nameOf(alex)), "the answer is remembered");
    check(alex.equals(lookup.uuidOf("@alex")) && requests[0] == 1, "a known name also answers the reverse lookup");
    check(lookup.nameOf(offline) == null && lookup.nameOf(null) == null && requests[0] == 1, "made-up UUIDs are never requested");
    check(lookup.uuidOf("Player") == null && lookup.uuidOf("") == null && requests[0] == 1, "placeholders are never requested");
    check(lookup.uuidOf("Steve") == null && requests[0] == 2, "a made-up UUID is not accepted as an answer");
    check(PlayerNames.isNobody("Niemand") && PlayerNames.isNobody(null) && !PlayerNames.isNobody("Alex"), "nobody is detected");
  }

  private static void testPresents() {
    Profile friend = new Profile();
    friend.ownedFrames = List.of("default_gray", "desert");
    check(Present.of("frames/stone").item().price() == 100 && Present.of("frames/stone").key().equals("frames/stone"), "presents have a short form");
    check(Present.of("frames/default_gray") == null && Present.of("frames/nope") == null && Present.of("stone") == null && Present.of(null) == null, "nobody gives away free or unknown things");
    List<String> wishes = Present.cleanWishes(List.of("frames/desert", "decorations/cat", "decorations/cat", "frames/nope", "frames/snow"), friend);
    check(wishes.equals(List.of("decorations/cat", "frames/snow")), "wishes are known, new, and stand there once");
    LocalDate day = LocalDate.of(2026, 7, 1);
    List<Present> offered = Present.offered(wishes, friend, day, Map.of());
    check(offered.get(0).key().equals("frames/snow") && offered.get(1).key().equals("decorations/cat"), "wishes come first");
    check(offered.stream().noneMatch(present -> present.owned(friend) || present.item().season() != null), "nobody gets something twice or out of season");
    check(Present.offered(wishes, friend, LocalDate.of(2026, 12, 31), Map.of()).stream().anyMatch(present -> present.key().equals("frames/fireworks")), "a season has its presents");
    ProfileEditState edit = new ProfileEditState();
    edit.startCode();
    check(edit.typingCode && edit.window == ProfileEditState.Window.LINK, "codes use the small window");
    edit.startBirthday("");
    check(!edit.typingCode, "a birthday is not a code");
  }

  private static void testMilestones() {
    Milestones done = new Milestones();
    for (String host : List.of("play.example.net", "mc.example.net", "EXAMPLE.net", "example.net.")) {
      done.join(host);
    }
    check(done.servers.size() == 1, "different entrances of a server count once");
    done.join("10.0.0.1");
    done.join("10.1.0.1");
    check(done.servers.size() == 3 && !done.servers.toString().contains("example"), "numbers are different servers, and nobody can read the addresses");
    done.play(10, LocalDateTime.of(2026, 12, 26, 4, 59));
    done.play(5, LocalDateTime.of(2026, 12, 26, 5, 0));
    done.play(5, LocalDateTime.of(2026, 12, 26, 8, 0));
    check(done.nightMinutes == 10 && done.morningMinutes == 5, "nights and mornings have their own minutes");
    done.present(LocalDateTime.of(2026, 12, 31, 23, 59));
    done.present(LocalDateTime.of(2027, 1, 1, 0, 5));
    check(!done.newYear, "midnight does not come too early or too late");
    done.present(LocalDateTime.of(2027, 1, 1, 0, 0, 20));
    check(done.newYear, "somebody was there at midnight");
    LocalDate day = LocalDate.of(2026, 12, 26);
    for (int i = 0; i < 3; i++) {
      done.finish(day.plusDays(i), false);
      done.finish(day.plusDays(i), true);
    }
    check(done.tasks == 6 && done.perfectDays == 3, "perfect days follow each other");
    done.finish(day.plusDays(4), true);
    check(done.perfectDays == 1, "a missing day starts again");
  }

  private static void check(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError(message);
    }
    passed++;
  }
}
