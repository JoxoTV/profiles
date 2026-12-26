package net.crossprofiles.core.ui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.crossprofiles.core.shared.ProfileModels.Comment;

/** Orders for the comments on a profile. The pinned one always comes first. */
public enum CommentOrder {
  NEWEST,
  BEST,
  POSITIVE,
  NEGATIVE;

  private static final Comparator<Comment> PINNED_FIRST = Comparator.comparing(comment -> !comment.pinned);
  private static final Comparator<Comment> NEWEST_FIRST = Comparator.comparingLong((Comment comment) -> comment.createdAt).reversed();
  private static final Comparator<Comment> BEST_FIRST = Comparator.comparingInt(Comment::rep).reversed();

  private final String key = this.name().toLowerCase(Locale.ROOT);
  private final String icon = "icon_sort_" + this.key + ".png";

  /** Part of the names in the translations. */
  public String key() {
    return this.key;
  }

  public String icon() {
    return this.icon;
  }

  /** The order after this one. After the last one, it starts again. */
  public CommentOrder next() {
    return values()[(this.ordinal() + 1) % values().length];
  }

  /** The comments to show, in this order. */
  public List<Comment> apply(List<Comment> comments) {
    List<Comment> shown = new ArrayList<>(comments);
    if (this == POSITIVE) {
      shown.removeIf(comment -> comment.rep() <= 0);
    } else if (this == NEGATIVE) {
      shown.removeIf(comment -> comment.rep() >= 0);
    }
    shown.sort(PINNED_FIRST.thenComparing(this == BEST ? BEST_FIRST.thenComparing(NEWEST_FIRST) : NEWEST_FIRST));
    return shown;
  }
}
