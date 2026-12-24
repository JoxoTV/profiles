import net.crossprofiles.core.ui.BioEditSession;

/** Headless check that bio typing, refresh, save, and cancel keep the draft. */
public final class BioEditSessionCheck {

  public static void main(String[] args) {
    BioEditSession session = new BioEditSession();
    session.begin("");
    check(session.editing(), "edit starts");
    session.type('H', 280);
    session.type('i', 280);
    session.type(' ', 280);
    session.type('!', 280);
    check("Hi !".equals(session.draft()), "typed text stays in the draft");
    session.refresh("server overwrite");
    check("Hi !".equals(session.draft()), "refresh does not wipe an open draft");
    session.backspace();
    check("Hi ".equals(session.draft()), "backspace removes the last character");
    String saved = session.save();
    check("Hi ".equals(saved) && !session.editing(), "save keeps the typed bio");
    session.begin(saved);
    session.type('x', 280);
    session.cancel();
    check("Hi ".equals(session.draft()) && !session.editing(), "escape restores the saved bio");
    session.begin("");
    session.type('A', 1);
    session.type('B', 1);
    check("A".equals(session.draft()), "max length stops extra characters");
    session.begin("Alt");
    session.selectAll();
    session.type('N', 280);
    check("N".equals(session.draft()), "typing replaces a select-all draft");
    session.begin("Alt");
    session.selectAll();
    session.backspace();
    check(session.draft().isEmpty(), "backspace clears a select-all draft");
    session.begin("Alt");
    session.selectAll();
    session.deleteForward();
    check(session.draft().isEmpty(), "delete clears a select-all draft");
    System.out.println("BioEditSessionCheck ok");
  }

  private static void check(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError(message);
    }
  }
}
