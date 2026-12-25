package net.crossprofiles.site;

/** Look of the website. Its boxes have the same notched corners as the plates in the game. */
final class SiteStyle {

  static final String CSS = """
      @font-face { font-family: "Jersey 10"; src: url("font/jersey-10-latin-400-normal.woff2") format("woff2"); font-display: swap; }
      :root {
        --ground: #191511; --plate: #2a211a; --rim: #6f5337; --ink: #f4eadb; --quiet: #bfae98; --leaf: #8cc63f; --leaf-dark: #4a7f28;
        --common: #c4c8d0; --uncommon: #78e070; --rare: #6cb8ff; --epic: #c890ff; --legendary: #ffc040; --mythic: #ff8ce8;
        --pixel: "Jersey 10", ui-monospace, monospace; --text: system-ui, "Segoe UI", Roboto, sans-serif;
      }
      * { box-sizing: border-box; }
      html { scroll-behavior: smooth; scroll-padding-top: 84px; color-scheme: dark; }
      body { margin: 0; background: var(--ground); color: var(--ink); font: 17px/1.6 var(--text); }
      img { max-width: 100%; }
      h1, h2, h3, .brand, nav, .button, legend, .picks, .price, .rarity { font-family: var(--pixel); font-weight: 400; letter-spacing: .01em; }
      h1 { font-size: clamp(3.4rem, 7.4vw, 5.8rem); line-height: .88; margin: 0 0 20px; text-wrap: balance; }
      h2 { font-size: clamp(2.6rem, 4.6vw, 3.6rem); line-height: 1; margin: 0 0 8px; }
      h3 { font-size: 1.65rem; line-height: 1.05; margin: 0; }
      p { margin: 0 0 12px; }
      a { color: var(--leaf); }
      :focus-visible { outline: 3px solid var(--leaf); outline-offset: 4px; }
      ul { list-style: none; margin: 0; padding: 0; }

      header { position: sticky; top: 0; z-index: 2; display: flex; align-items: center; gap: 12px 28px; padding: 12px max(20px, calc((100vw - 1160px) / 2)); background: var(--ground); border-bottom: 4px solid var(--plate); }
      .brand { display: flex; align-items: center; gap: 12px; color: var(--ink); font-size: 2.1rem; text-decoration: none; }
      nav { display: flex; gap: 4px 20px; margin-left: auto; overflow-x: auto; }
      nav a { color: var(--quiet); font-size: 1.4rem; text-decoration: none; white-space: nowrap; padding: 6px 0; }
      nav a:hover { color: var(--ink); }
      nav .language { color: var(--leaf); }

      main { max-width: 1160px; margin: 0 auto; padding: 0 20px; }
      section { padding: 56px 0; }
      .lead { color: var(--quiet); max-width: 60ch; margin-bottom: 28px; }

      .hero { display: grid; grid-template-columns: minmax(0, 5fr) minmax(0, 7fr); gap: 40px; align-items: center; padding: 56px 0 40px; }
      .pitch p { color: var(--quiet); font-size: 1.12rem; max-width: 46ch; }
      .buttons { display: flex; flex-wrap: wrap; gap: 16px; margin: 28px 0 0; }
      .button { display: inline-block; padding: 10px 20px 12px; margin: 4px; background: var(--leaf); color: #14200a; font-size: 1.5rem; line-height: 1.2; text-decoration: none;
        box-shadow: 0 -4px 0 0 var(--leaf-dark), 0 4px 0 0 var(--leaf-dark), 4px 0 0 0 var(--leaf-dark), -4px 0 0 0 var(--leaf-dark); }
      .button:hover { background: #a9dc55; }
      .button:active { transform: translateY(2px); }
      .button.quiet { background: var(--plate); color: var(--ink); box-shadow: 0 -4px 0 0 var(--rim), 0 4px 0 0 var(--rim), 4px 0 0 0 var(--rim), -4px 0 0 0 var(--rim); }
      .button.quiet:hover { background: #3a2e24; }

      .card { border: 0; margin: 0; padding: 0; min-width: 0; }
      .card legend, .card input { position: absolute; opacity: 0; pointer-events: none; }
      .views { display: grid; }
      .views img { grid-area: 1 / 1; width: 100%; height: auto; opacity: 0; transition: opacity .18s steps(3); }
      .picks { display: flex; flex-wrap: wrap; justify-content: center; gap: 6px 18px; margin-top: 14px; }
      .picks label { cursor: pointer; font-size: 1.35rem; line-height: 1.2; color: var(--quiet); padding: 4px 0; border-bottom: 4px solid transparent; }
      .picks label:hover { color: var(--ink); }
      """ + frames() + """

      .grid { display: grid; gap: 20px; }
      .grid li, .emoji, #install ol li { background: var(--plate); margin: 4px; box-shadow: 0 -4px 0 0 #3d3026, 0 4px 0 0 #3d3026, 4px 0 0 0 #3d3026, -4px 0 0 0 #3d3026; }
      .frames { grid-template-columns: repeat(auto-fill, minmax(320px, 1fr)); }
      .frames li, .decorations li { padding: 18px; text-align: center; }
      .frames img { display: block; width: 100%; height: auto; margin-bottom: 12px; }
      .decorations { grid-template-columns: repeat(auto-fill, minmax(190px, 1fr)); }
      .decorations img { display: block; margin: 0 auto 10px; width: 152px; height: 152px; image-rendering: pixelated; }
      .price { color: var(--legendary); font-size: 1.35rem; line-height: 1.2; margin: 2px 0 0; }

      .strip { display: flex; gap: 28px; align-items: center; padding: 40px 0; border-top: 4px solid var(--plate); border-bottom: 4px solid var(--plate); }
      .strip img { flex: none; image-rendering: pixelated; }
      .strip p { margin: 0; color: var(--quiet); max-width: 64ch; }
      .strip .buttons { margin-top: 18px; }

      .badges { grid-template-columns: repeat(auto-fill, minmax(320px, 1fr)); }
      .badges li { display: flex; gap: 18px; align-items: center; padding: 16px 18px; }
      .badges img { flex: none; width: 72px; height: 72px; object-fit: contain; image-rendering: pixelated; }
      .badges p { margin: 0; line-height: 1.4; color: var(--quiet); }
      .badges .rarity { font-size: 1.3rem; line-height: 1.1; margin: 0 0 4px; }
      .common .rarity { color: var(--common); } .uncommon .rarity { color: var(--uncommon); } .rare .rarity { color: var(--rare); }
      .epic .rarity { color: var(--epic); } .legendary .rarity { color: var(--legendary); } .mythic .rarity { color: var(--mythic); }

      .ranks { display: grid; gap: 14px; }
      .ranks li { display: grid; grid-template-columns: 200px 1fr; gap: 24px; align-items: center; }
      .ranks img { height: 40px; width: auto; justify-self: end; image-rendering: pixelated; }
      .ranks span { color: var(--quiet); }

      .emojis { display: grid; grid-template-columns: repeat(auto-fill, minmax(124px, 1fr)); gap: 16px; }
      .emoji { display: grid; justify-items: center; gap: 8px; padding: 14px 6px 10px; border: 0; color: var(--quiet); cursor: pointer; font: inherit; }
      .emoji:hover { background: #3a2e24; color: var(--ink); }
      .emoji img { image-rendering: pixelated; }
      .emoji code { font-size: .86rem; }

      dl { margin: 20px 0 0; }
      dl div { display: grid; grid-template-columns: minmax(200px, 260px) 1fr; gap: 6px 24px; padding: 12px 0; border-top: 2px solid var(--plate); }
      dt code { color: var(--leaf); font-size: 1rem; }
      dd { margin: 0; color: var(--quiet); }

      #install ol { list-style: none; counter-reset: step; margin: 24px 0 0; padding: 0; display: grid; gap: 20px; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); }
      #install ol li { counter-increment: step; padding: 18px 20px; }
      #install ol li::before { content: counter(step); display: block; font: 400 2.8rem/1 var(--pixel); color: var(--leaf); margin-bottom: 8px; }
      .note { margin-top: 28px; color: var(--quiet); max-width: 70ch; }

      footer { max-width: 1160px; margin: 0 auto; padding: 32px 20px 48px; color: var(--quiet); font-size: .92rem; }
      footer a { margin-right: 18px; }

      @media (max-width: 860px) {
        header { flex-wrap: wrap; }
        nav { margin-left: 0; width: 100%; }
        html { scroll-padding-top: 124px; }
        .hero { grid-template-columns: minmax(0, 1fr); gap: 28px; padding-top: 32px; }
        section { padding: 40px 0; }
        .frames, .badges { grid-template-columns: minmax(0, 1fr); }
        .decorations { grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 14px; }
        .decorations img { width: 114px; height: 114px; }
        .emojis { grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 12px; }
        .ranks li { grid-template-columns: 128px 1fr; gap: 16px; }
        .ranks img { height: 30px; }
        dl div { grid-template-columns: minmax(0, 1fr); }
        .strip { align-items: flex-start; gap: 18px; }
      }
      @media (prefers-reduced-motion: reduce) { html { scroll-behavior: auto; } .views img { transition: none; } }
      """;

  private SiteStyle() {
  }

  /** The chosen frame becomes visible, and its name gets a line. */
  private static String frames() {
    StringBuilder css = new StringBuilder();
    for (var frame : net.crossprofiles.core.shared.Catalog.FRAMES.items()) {
      String id = frame.id().replace('_', '-');
      css.append("#pick-").append(id).append(":checked ~ .views .view-").append(id).append(" { opacity: 1; }\n");
      css.append("#pick-").append(id).append(":checked ~ .picks label[for=pick-").append(id).append("] { color: var(--ink); border-color: var(--leaf); }\n");
      css.append("#pick-").append(id).append(":focus-visible ~ .picks label[for=pick-").append(id).append("] { outline: 3px solid var(--leaf); outline-offset: 4px; }\n");
    }
    return css.toString();
  }
}
