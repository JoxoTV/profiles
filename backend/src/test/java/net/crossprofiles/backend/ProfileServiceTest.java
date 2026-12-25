package net.crossprofiles.backend;

import static net.crossprofiles.backend.TestBackend.ALICE;
import static net.crossprofiles.backend.TestBackend.BOB;
import static net.crossprofiles.backend.TestBackend.FOUNDER;
import static net.crossprofiles.backend.TestBackend.STRANGER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.ProfileModels.Profile;
import net.crossprofiles.core.shared.ShopItem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

class ProfileServiceTest {

  private final TestBackend backend = new TestBackend();
  private final ProfileService service = this.backend.service;

  private static void refused(String code, Executable action) {
    assertEquals(code, assertThrows(ApiException.class, action).code());
  }

  private Profile seen(Player player) {
    return this.service.profile(player.uuid(), null);
  }

  @Test
  void newPlayersStartWithCoinsAndTheGrayFrame() {
    this.backend.join(ALICE);
    Profile profile = this.service.profile("@alice", ALICE);
    assertEquals("Alice", profile.username);
    assertEquals(100, profile.coins);
    assertEquals("MEMBER", profile.rank);
    assertEquals(List.of("default_gray"), profile.ownedFrames);
    assertEquals("none", profile.viewer.equippedDecoration);
    assertNull(this.service.profile(ALICE.uuid(), BOB).coins, "nobody else sees the coins");
  }

  @Test
  void unknownPlayersAreLookedUp() {
    assertEquals("Stranger", this.service.profile("stranger", null).username);
    assertEquals(STRANGER.uuid(), this.service.profile(STRANGER.uuid().replace("-", ""), null).uuid);
    refused("not_found", () -> this.service.profile("nobody_here", null));
    refused("invalid_identifier", () -> this.service.profile("not a name", null));
  }

  @Test
  void tenMinutesOfPlayingEarnCoins() {
    this.backend.join(ALICE);
    for (int i = 0; i < 7; i++) {
      this.backend.wait(Duration.ofSeconds(90));
      this.service.heartbeat(ALICE, 90);
    }
    assertEquals(110, this.backend.coins(ALICE));
  }

  @Test
  void nobodyCanReportMoreTimeThanHasPassed() {
    this.backend.join(ALICE);
    this.backend.wait(Duration.ofSeconds(10));
    assertEquals(1 + 12, this.service.heartbeat(ALICE, 90).playtimeSeconds());
    this.backend.wait(Duration.ofHours(1));
    assertEquals(13 + 90, this.service.heartbeat(ALICE, 3600).playtimeSeconds());
    assertEquals(103, this.service.heartbeat(ALICE, -50).playtimeSeconds());
    ProfileService strict = new TestBackend(Map.of("MIN_HEARTBEAT_MS", "10000")).service;
    strict.heartbeat(ALICE, 30);
    refused("rate_limited", () -> strict.heartbeat(ALICE, 30));
  }

  @Test
  void theStreakGrowsEveryDayAndEndsAfterAGap() {
    assertEquals(0, this.service.heartbeat(BOB, 30).streak(), "everybody starts at 0");
    assertEquals(0, this.seen(BOB).rep, "nobody starts with reputation");
    this.backend.wait(Duration.ofDays(1));
    assertEquals(1, this.service.heartbeat(BOB, 30).streak());
    this.backend.wait(Duration.ofDays(3));
    assertEquals(0, this.service.heartbeat(BOB, 30).streak());
  }

  @Test
  void everyPlayerCanLeaveOneComment() {
    this.backend.join(ALICE, BOB);
    ProfileService.CommentReport first = this.service.postComment(ALICE, BOB.uuid(), "Hallo\u0007 :)", 20, false);
    assertEquals("Hallo :)", first.comment().message);
    assertEquals(80, first.coins());
    assertEquals(4, first.targetRep());
    refused("already_commented", () -> this.service.postComment(ALICE, BOB.uuid(), "Nochmal", 5, false));
    assertEquals(80, this.backend.coins(ALICE));

    refused("forbidden", () -> this.service.deleteComment(STRANGER, first.comment().id));
    assertEquals(0, this.service.deleteComment(BOB, first.comment().id).targetRep());
    assertEquals(-1, this.service.postComment(ALICE, "@Bob", "Wieder erlaubt", null, true).targetRep());
    assertEquals(1, this.seen(BOB).commentCount);
  }

  @Test
  void aRefusedCommentChangesNothing() {
    this.backend.join(ALICE, BOB);
    refused("insufficient_coins", () -> this.service.postComment(ALICE, BOB.uuid(), "Zu teuer", 500, false));
    refused("invalid_coin_cost", () -> this.service.postComment(ALICE, BOB.uuid(), "Krumm", 7, false));
    refused("empty_comment", () -> this.service.postComment(ALICE, BOB.uuid(), "  ", 5, false));
    refused("self_comment", () -> this.service.postComment(BOB, BOB.uuid(), "Ich", 5, false));
    refused("not_found", () -> this.service.postComment(ALICE, "Carol", "Wer?", 5, false));
    assertEquals(100, this.backend.coins(ALICE));
    assertEquals(0, this.seen(BOB).commentCount);
  }

  @Test
  void ownTextsAreCleanedAndCut() {
    this.backend.join(ALICE, BOB);
    Profile changed = this.service.updateSelf(ALICE, "a".repeat(101), "@bob");
    assertEquals("a".repeat(100), changed.bio);
    assertEquals("Bob", changed.favorite.username);
    assertEquals(BOB.uuid(), changed.favorite.uuid);
    assertEquals("Bob", this.service.updateSelf(ALICE, "Neu", null).favorite.username, "a missing value stays as it is");
    assertEquals("Nobody", this.service.updateSelf(ALICE, null, "Nobody").favorite.username);
    assertEquals("Neu", this.seen(ALICE).bio);
    this.service.updateSelf(ALICE, "Du Arschloch", null);
    assertEquals("[locked]", this.seen(ALICE).bio, "an insult never reaches another player");
    this.service.updateSelf(ALICE, "Neu", null);
    assertEquals("New_Player", this.service.updateSelf(ALICE, null, "New_Player").favorite.username);
    refused("invalid_username", () -> this.service.updateSelf(ALICE, null, "kein name"));
  }

  @Test
  void bothShopsSellEverythingOnce() {
    for (Catalog shop : Catalog.values()) {
      this.backend.join(ALICE);
      for (ShopItem item : shop.items().subList(1, shop.items().size())) {
        this.backend.giveCoins(ALICE, item.price() - 1);
        refused("insufficient_coins", () -> this.service.buy(ALICE, shop, item.id()));
        refused("not_owned", () -> this.service.equip(ALICE, shop, item.id()));
        this.backend.giveCoins(ALICE, item.price() + 7);
        assertEquals(7, this.service.buy(ALICE, shop, item.id()).coins());
        refused("already_owned", () -> this.service.buy(ALICE, shop, item.id()));
        assertEquals(item.id(), this.seen(ALICE).equipped(shop));
        assertEquals(7, this.backend.coins(ALICE));
      }
      assertEquals(shop.ids(), this.seen(ALICE).owned(shop));
      this.service.equip(ALICE, shop, shop.freeId());
      assertEquals(shop.freeId(), this.seen(ALICE).equipped(shop));
      refused("unknown_frame", () -> this.service.buy(ALICE, shop, "lava"));
    }
  }

  @Test
  void theFounderOwnsEverythingAndManagesTheRest() {
    this.backend.join(FOUNDER, BOB);
    this.service.equip(FOUNDER, Catalog.DECORATIONS, "suit");
    assertEquals("suit", this.seen(FOUNDER).equippedDecoration);
    assertEquals(9000, this.service.setCoins(FOUNDER, 9000).coins);
    refused("invalid_coins", () -> this.service.setCoins(FOUNDER, -1));
    assertEquals("MOD", this.service.setRank(FOUNDER, "Bob", "mod").rank());
    assertEquals("MOD", this.seen(BOB).rank);
    refused("invalid_rank", () -> this.service.setRank(FOUNDER, "Bob", "King"));
    refused("forbidden", () -> this.service.setRank(BOB, "Bob", "OWNER"));
    refused("forbidden", () -> this.service.setCoins(BOB, 5));
    // Even the highest rank does not give the rights of JoxoTV.
    this.service.setRank(FOUNDER, "Bob", "FOUNDER");
    refused("forbidden", () -> this.service.setCoins(BOB, 5));
    refused("forbidden", () -> this.service.setRank(BOB, "Alice", "VIP"));
    refused("forbidden", () -> this.service.setBadge(BOB, "Alice", "champion", true));
    refused("forbidden", () -> this.service.addBugs(BOB, "Alice", 1));
    this.service.setRank(FOUNDER, "Bob", "mod");
    Player similar = new Player("55555555-5555-4555-8555-555555555555", "Joxo_TV");
    refused("not_owned", () -> this.service.equip(similar, Catalog.FRAMES, "stone"));
  }

  @Test
  void ogComesByItselfUntilMarch2027() {
    TestBackend late = new TestBackend(BadgeCatalog.OG_ENDS.minusSeconds(1), Map.of());
    late.join(ALICE);
    assertEquals(List.of("og"), late.service.profile("Alice", null).badges);
    assertEquals(List.of(), late.service.profile("Stranger", null).badges, "looking somebody up gives them nothing");
    late.wait(Duration.ofSeconds(1));
    late.join(ALICE, BOB);
    assertEquals(List.of(), late.service.profile("Bob", null).badges);
    assertEquals(List.of("og"), late.service.profile("Alice", null).badges, "early players keep it");
    refused("badge_expired", () -> late.service.setBadge(FOUNDER, "Bob", "og", true));
  }

  @Test
  void aTakenBadgeDoesNotComeBackByItself() {
    this.backend.join(BOB);
    assertEquals(List.of(), this.service.setBadge(FOUNDER, "Bob", "OG", false).badges());
    this.backend.join(BOB);
    assertEquals(List.of(), this.seen(BOB).badges);
    assertEquals(List.of("og"), this.service.setBadge(FOUNDER, "Bob", "OG", true).badges());
    refused("unknown_badge", () -> this.service.setBadge(FOUNDER, "Bob", "king", true));
    refused("forbidden", () -> this.service.setBadge(ALICE, "Bob", "og", false));
  }

  @Test
  void foundBugsRaiseOneBadge() {
    this.backend.join(BOB, FOUNDER);
    this.service.setBadge(FOUNDER, "Bob", "og", false);
    long firstDay = this.backend.millis();
    assertEquals(1, this.service.addBugs(FOUNDER, "Bob", 1).bugs());
    assertEquals(List.of("bughunter1"), this.seen(BOB).badges);
    this.backend.wait(Duration.ofDays(2));
    assertEquals(firstDay, this.seen(BOB).badgeDates.get("bughunter1"), "the badge remembers its first day");
    int[] totals = {5, 10, 20};
    for (int i = 0; i < totals.length; i++) {
      this.service.addBugs(FOUNDER, "Bob", totals[i] - this.seen(BOB).bugs - 1);
      assertEquals(List.of("bughunter" + (i + 1)), this.seen(BOB).badges, "one bug before the next level");
      this.service.addBugs(FOUNDER, "Bob", 1);
      assertEquals(List.of("bughunter" + (i + 2)), this.seen(BOB).badges, "the new level replaces the old one");
    }
    assertEquals(this.backend.millis(), this.seen(BOB).badgeDates.get("bughunter4"));
    this.service.addBugs(FOUNDER, "Bob", -50);
    assertEquals(List.of(), this.seen(BOB).badges);
    refused("forbidden", () -> this.service.addBugs(BOB, "Bob", 5));
    assertEquals(BadgeCatalog.all().size(), this.seen(FOUNDER).badges.size(), "the founder wears every badge");
    this.service.setRank(FOUNDER, "Bob", "TEAM");
    assertEquals(List.of("staff"), this.seen(BOB).badges);
  }

  @Test
  void joxoGivesSpecialBadges() {
    this.backend.join(BOB);
    assertEquals(List.of("og", "creator"), this.service.setBadge(FOUNDER, "Bob", "Creator", true).badges());
    assertEquals(List.of("og", "creator", "beta"), this.service.setBadge(FOUNDER, "Bob", "beta", true).badges());
    assertEquals(List.of("og", "beta"), this.service.setBadge(FOUNDER, "Bob", "creator", false).badges());
    refused("unknown_badge", () -> this.service.setBadge(FOUNDER, "Bob", "staff", true));
    assertEquals(List.of("og", "beta", "flame"), this.service.setBadge(FOUNDER, "Bob", "Dauerbrenner", true).badges());
  }

  @Test
  void joxoMakesHisOwnBadges() {
    this.backend.join(BOB);
    this.service.setBadge(FOUNDER, "Bob", "custom:fire:Bester Builder", true);
    this.backend.wait(Duration.ofSeconds(1));
    assertEquals(List.of("og", "custom:fire:Bester Builder", "custom:star:Held"), this.service.setBadge(FOUNDER, "Bob", "custom:star:Held", true).badges());
    assertEquals(List.of("og", "custom:star:Held", "custom:fire:Neu"), this.changedFire("custom:fire:Neu", true), "a new text replaces the old one");
    assertEquals(List.of("og", "custom:star:Held"), this.changedFire("custom:fire:", false));
    refused("badge_expired", () -> this.service.setBadge(FOUNDER, "Bob", "custom:fire:", true));
    refused("forbidden", () -> this.service.setBadge(BOB, "Bob", "custom:fire:Ich", true));
  }

  private List<String> changedFire(String badge, boolean given) {
    this.backend.wait(Duration.ofSeconds(1));
    return this.service.setBadge(FOUNDER, "Bob", badge, given).badges();
  }

  @Test
  void aStreakOfThirtyDaysGivesABadgeThatStays() {
    this.backend.join(BOB);
    this.service.setBadge(FOUNDER, "Bob", "og", false);
    // The first day counts as 0.
    for (int day = 0; day <= 30; day++) {
      assertEquals(List.of(), this.seen(BOB).badges, "before day " + day);
      this.service.heartbeat(BOB, 60);
      this.backend.wait(Duration.ofDays(1));
    }
    assertEquals(List.of("flame"), this.seen(BOB).badges);
    this.backend.wait(Duration.ofDays(5));
    this.service.heartbeat(BOB, 60);
    assertEquals(0, this.seen(BOB).streak);
    assertEquals(List.of("flame"), this.seen(BOB).badges, "the badge stays after the streak is over");
  }

  @Test
  void aTakenEarnedBadgeStaysAway() {
    this.backend.join(BOB);
    this.service.setBadge(FOUNDER, "Bob", "og", false);
    this.service.setBadge(FOUNDER, "Bob", "flame", false);
    for (int day = 0; day < 31; day++) {
      this.service.heartbeat(BOB, 60);
      this.backend.wait(Duration.ofDays(1));
    }
    assertEquals(List.of(), this.seen(BOB).badges);
  }

  @Test
  void commentsAndReputationGiveBadgesThatStay() {
    this.backend.join(ALICE, BOB);
    this.service.setBadge(FOUNDER, "Bob", "og", false);
    this.service.setBadge(FOUNDER, "Alice", "og", false);
    String last = "";
    for (int i = 0; i < 100; i++) {
      Player fan = new Player(String.format("66666666-6666-4666-8666-%012d", i), "Fan_" + i);
      this.backend.join(fan);
      this.backend.giveCoins(ALICE, 5);
      assertEquals(List.of(), this.seen(ALICE).badges);
      this.service.postComment(ALICE, fan.username(), "Hallo", 5, false);
      this.backend.giveCoins(fan, 500);
      if (this.seen(BOB).rep < BadgeCatalog.FAVORITE_REP) {
        assertEquals(List.of(), this.seen(BOB).badges);
        last = this.service.postComment(fan, "Bob", "Super", 500, false).comment().id;
      }
    }
    assertEquals(List.of("chatterbox"), this.seen(ALICE).badges);
    assertEquals(List.of("favorite"), this.seen(BOB).badges);
    this.service.deleteComment(BOB, last);
    assertEquals(List.of("favorite"), this.seen(BOB).badges, "the badge stays when the reputation goes down");
  }

  @Test
  void namesFollowTheAccount() {
    this.backend.join(ALICE, BOB);
    this.backend.join(new Player(BOB.uuid(), "Alice"));
    assertEquals(BOB.uuid(), this.service.profile("Alice", null).uuid);
    assertEquals("user_11111111", this.seen(ALICE).username);
  }

  @Test
  void playersAreForgottenByTheRateLimiterAfterAMinute() {
    RateLimiter limiter = new RateLimiter(this.backend);
    assertEquals(List.of(true, true, false), List.of(limiter.allow("a", 2), limiter.allow("a", 2), limiter.allow("a", 2)));
    this.backend.wait(Duration.ofSeconds(61));
    assertEquals(true, limiter.allow("b", 2));
    assertEquals(1, limiter.size());
  }

  @Test
  void settingsComeFromNames() {
    Settings settings = Settings.of(Map.of("PORT", " 4000 ", "COMMENT_MAX_LENGTH", ""));
    assertEquals(4000, settings.port());
    assertEquals(180, settings.economy().commentMaxLength);
    assertThrows(IllegalArgumentException.class, () -> Settings.of(Map.of("PORT", "abc")));
    assertEquals(Instant.parse("2027-03-01T23:00:00Z"), BadgeCatalog.OG_ENDS);
  }
}
