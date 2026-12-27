package net.crossprofiles.site;

import java.util.Locale;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.ShopItem;

/** Look of the website: a bright pixel sky. Its colors and what flies through it follow the frame that somebody tries on. */
final class SiteStyle {

  /** Size of the pictures of the card and places on it, in the pixels of the addon. */
  private static final double CARD_WIDTH = 454;
  private static final double CARD_HEIGHT = 295;
  private static final double DECORATION_X = 8 + 43 - 14;
  private static final double DECORATION_Y = 6 + 49 - 14;
  private static final double DECORATION_SIZE = 104;

  /**
   * Colors of a frame, and what moves in the sky.
   *
   * @param motion fall, sail, rise, fly, or shine
   * @param horizon color of the sky behind the mountains
   * @param meadow color of the land below the picture, for the moments when somebody scrolls very fast
   */
  private record Theme(String frame, String sky, String edge, String accent, String dark, String mote, int moteWidth, int moteHeight, String motion, String horizon, String meadow) {
  }

  private static final Theme[] THEMES = {
      new Theme("default-gray", "#dbe6f6", "#b4c6e2", "#3f5f96", "#24395f", "dot", 2, 2, "fall", "#fdeee6", "#adc4e6"),
      new Theme("stone", "#dde8dc", "#b0c4b2", "#466a4c", "#2a4030", "daisy", 6, 6, "fall", "#f6f6e6", "#406833"),
      new Theme("honey-oak", "#ffe9b8", "#ecc26c", "#9c5a04", "#643602", "bee", 13, 9, "fly", "#fff5dc", "#6e7822"),
      new Theme("cherry-blossom", "#ffdce6", "#f4aec4", "#b83266", "#741a3c", "petal", 4, 3, "fall", "#fff4ea", "#60854b"),
      new Theme("starry-sky", "#dbe2ff", "#a8b6f4", "#4153c4", "#1f2a70", "star", 7, 7, "shine", "#7068b8", "#2b3071"),
      new Theme("mossy-forest", "#ddf0c4", "#abd084", "#417a18", "#274c0c", "leaf", 6, 6, "fall", "#f4f8d4", "#337526"),
      new Theme("desert", "#ffe6c0", "#ecb87c", "#a04a12", "#5e2808", "glow", 4, 4, "shine", "#ffe0a0", "#a86434"),
      new Theme("snow", "#dce9fb", "#a8c6ec", "#2c5f9c", "#1a3c68", "flake", 7, 7, "fall", "#a4c8d8", "#7498c4"),
      new Theme("ocean", "#d4f4f0", "#8ed2d0", "#12707c", "#0a444e", "bubble", 5, 5, "rise", "#144478", "#b8a46c"),
      new Theme("nether", "#ffe0d2", "#eca68c", "#a82c10", "#5c1006", "ember", 4, 4, "rise", "#ec7830", "#2e1f27"),
      new Theme("fireworks", "#ece6ff", "#bcaef0", "#8a2cb4", "#3c1460", "glow", 4, 4, "shine", "#74406c", "#223c46"),
      new Theme("the-end", "#f2e6fc", "#ccb0e4", "#7a3cac", "#431a64", "spark", 7, 7, "shine", "#54446e", "#563784"),
      new Theme("autumn", "#ffe8cc", "#f0b888", "#a8420c", "#5c2008", "maple", 23, 23, "sail", "#ffecc4", "#847430"),
      new Theme("eclipse", "#e6e6f0", "#b4b4c8", "#44445e", "#1e1e2c", "silver", 7, 7, "shine", "#585872", "#1e1e2a"),
      new Theme("planets", "#e4e8fa", "#b4bce0", "#4c5a9c", "#262e58", "saturn", 15, 15, "shine", "#8486ac", "#9094b4"),
      new Theme("sunflower", "#fff0b4", "#ecca60", "#8a5c00", "#4c3204", "ray", 5, 5, "fall", "#fdf6d8", "#5c9434"),
      new Theme("wind", "#d8f0fa", "#9cd0e8", "#1a6e94", "#0c4058", "feather", 9, 8, "fall", "#ecfafc", "#a8d4e8")
  };

  static final String CSS = """
      @font-face { font-family: "Jersey 10"; src: url("font/jersey-10-latin-400-normal.woff2") format("woff2"); font-display: swap; }
      @font-face { font-family: "Jersey 10"; src: url("font/jersey-10-latin-ext-400-normal.woff2") format("woff2"); font-display: swap; unicode-range: U+0100-0130, U+0132-0151, U+0154-024F, U+1E00-1EFF; }
      .mini { font-weight: 400; }
      :root {
        --ink: #2a2119; --quiet: #4d4439; --plate: #fffefa;
        --common: #666c7c; --uncommon: #2a7f27; --rare: #1a6bb8; --epic: #7f3bcf; --legendary: #966000; --mythic: #b92c8f;
        --pixel: "Jersey 10", ui-monospace, monospace; --text: system-ui, "Segoe UI", Roboto, sans-serif;
      }
      * { box-sizing: border-box; }
      html { scroll-behavior: smooth; scroll-padding-top: 132px; }
      body { margin: 0; background: #fff; color: var(--ink); font: 17px/1.6 var(--text); overflow-x: hidden; }
      img { max-width: 100%; }
      h1, h2, h3, .brand, nav, .button, .rarity, .soon { font-family: var(--pixel); font-weight: 400; letter-spacing: .01em; }
      h1 { font-size: clamp(3rem, 4.7vw, 4rem); line-height: .92; margin: 0 0 20px; text-wrap: balance; }
      h2 { font-size: clamp(2.6rem, 4.6vw, 3.6rem); line-height: 1; margin: 0 0 8px; }
      h3 { font-size: 1.7rem; line-height: 1.05; margin: 0; }
      p { margin: 0 0 12px; }
      a { color: var(--accent); }
      ul, ol { list-style: none; margin: 0; padding: 0; }
      :focus-visible { outline: 3px solid var(--accent); outline-offset: 4px; }

      /* sky: a landscape of its own for every frame */
      .sky { position: fixed; inset: 0; z-index: -2; overflow: hidden; background: var(--horizon); }
      .sky::before { content: ""; position: absolute; inset: 0 0 -300px; background: var(--horizon) var(--air) repeat-x top / auto 1200px; image-rendering: pixelated; translate: 0 calc(var(--down, 0) * -300px); }
      .sun { position: absolute; right: 5vw; top: 110px; width: 160px; height: 160px; background: var(--sun) 0 0 / 100% 100%; image-rendering: pixelated; translate: 0 calc(var(--down, 0) * -70vh); animation: glow 4s steps(4) infinite alternate; }
      /* --down goes from 0 at the top of the page to 1 at its end. The view sinks from the sun to the ground, and near things move more than far ones. */
      .land { position: absolute; left: 0; right: 0; bottom: 0; height: 680px; background: var(--picture) repeat-x bottom center / 1920px 680px; image-rendering: pixelated;
        translate: 0 calc((1 - var(--down, 1)) * var(--deep) - var(--rise, 0px)); }
      .far { --picture: var(--far); --deep: 330px; }
      .middle { --picture: var(--middle); --deep: 440px; }
      /* Below its picture, the meadow goes on, so nothing white looks through while somebody scrolls fast. */
      .near { --picture: var(--near); --deep: 590px; box-shadow: 0 680px 0 0 var(--meadow); }
      .cloud { translate: 0 calc(var(--down, 0) * -75vh); }
      .mote { opacity: .9; }
      /* Now and then, a cloud flies by in front of everything. It is so thin that everybody can still read. */
      .front { position: fixed; inset: 0; z-index: 2; overflow: hidden; pointer-events: none; }
      .front i { position: absolute; left: 0; background: var(--cloud-wide) 0 0 / 100% 100%; image-rendering: pixelated; opacity: .19; transform: translateX(-800px); animation: pass 95s linear infinite; }
      .front i:nth-child(1) { top: 22vh; width: 744px; height: 312px; animation-delay: -8s; }
      .front i:nth-child(2) { top: 58vh; width: 468px; height: 228px; background-image: var(--cloud-small); animation-duration: 130s; animation-delay: -70s; }
      .front i:nth-child(3) { top: 4vh; width: 496px; height: 208px; animation-duration: 160s; animation-delay: -120s; }
      .night .front { opacity: .4; }
      /* A cloud needs less than half of the time for its way, and then it is gone for a while. */
      @keyframes pass { from { transform: translateX(-800px); } 45%, to { transform: translateX(105vw); } }
      /* what hangs from the upper edge of the page */
      .top { position: absolute; left: 0; right: 0; top: 0; z-index: -1; height: 184px; background: var(--top) repeat-x top center / 1920px 184px; image-rendering: pixelated; }
      /* one visit in five: it gets dark, and then the fireworks start */
      .fireworks { position: absolute; inset: 0; width: 100%; height: 100%; image-rendering: pixelated; }
      .dark { position: absolute; inset: 0; background: #2e3a86; mix-blend-mode: multiply; opacity: 0; transition: opacity 2s steps(12); }
      .night .dark { opacity: .94; }
      .top, footer, .sun, .cloud { transition: filter 2s steps(12), opacity 2s steps(12); }
      .night :is(.top, footer) { filter: brightness(.72) saturate(.85); }
      .night .sun { z-index: 1; filter: grayscale(1) brightness(1.15); }
      .night .cloud { opacity: .5; }
      .night .mote { opacity: .5; }
      .sky i { position: absolute; image-rendering: pixelated; background-repeat: no-repeat; background-size: 100% 100%; }
      .cloud { left: 0; width: 248px; height: 104px; background-image: var(--cloud-wide); aspect-ratio: auto; animation: drift 90s linear infinite; }
      """ + clouds() + motes() + themes() + """
      @keyframes glow { to { transform: scale(1.12); } }
      /* boxes hop in one after the other */
      .lively h2, .lively .lead, .lively .note, .lively .grid > li, .lively .strip, .lively .plate, .lively .emoji { opacity: 0; transform: translateY(28px); }
      .lively .here.here.here { opacity: 1; transform: none; transition: opacity .32s steps(4), transform .32s steps(4); }
      .lively .grid > .here.here.here:nth-child(3n+2), .lively .emoji.here.here.here:nth-child(4n+2) { transition-delay: .08s; }
      .lively .grid > .here.here.here:nth-child(3n), .lively .emoji.here.here.here:nth-child(4n+3) { transition-delay: .16s; }
      .lively .emoji.here.here.here:nth-child(4n) { transition-delay: .24s; }
      .lively h1 { animation: arrive .5s steps(6) both; }
      .lively .pitch > p { animation: arrive .5s .12s steps(6) both; }
      @keyframes arrive { from { opacity: 0; transform: translateX(-36px); } }
      @keyframes drift { from { transform: translateX(-260px); } to { transform: translateX(104vw); } }
      @keyframes fall { from { transform: translate(0, -40px); } 50% { transform: translate(46px, 50vh); } to { transform: translate(-12px, 104vh); } }
      @keyframes sail { from { transform: translate(-20px, -60px); } 18% { transform: translate(58px, 14vh); } 36% { transform: translate(-26px, 32vh); } 54% { transform: translate(64px, 52vh); } 72% { transform: translate(-18px, 70vh); } 88% { transform: translate(48px, 90vh); } to { transform: translate(10px, 106vh); } }
      @keyframes tumble { from { background-position-x: 0; } to { background-position-x: 100%; } }
      @keyframes rise { from { transform: translate(0, 104vh); } 50% { transform: translate(30px, 50vh); } to { transform: translate(-10px, -40px); } }
      @keyframes fly { from { transform: translate(-60px, 0); } 25% { transform: translate(26vw, -34px); } 50% { transform: translate(52vw, 10px); } 75% { transform: translate(78vw, -28px); } to { transform: translate(106vw, 0); } }
      @keyframes shine { 0%, 100% { opacity: 0; } 50% { opacity: 1; } }
      @keyframes deco { to { background-position: 100% 0; } }

      /* Frames of the same wood, stone, and steel as the ones of the card. There are three kinds, so neighbors do not look the same. */
      .pitch, .about li, .badges li, .jobs li, .steps li, .strip, .plate, .picks {
        border: 18px solid transparent; border-image: var(--frame-a) 60 120 / 60px 120px / 14px round; background: var(--plate) var(--paper) 0 0 / 480px 240px; background-clip: padding-box; image-rendering: pixelated; }
      .grid > li:nth-child(3n+2), .strip.chat, #commands .plate, .picks.decos { border-image-source: var(--frame-b); }
      .grid > li:nth-child(3n), .strip.bugs, .crew { border-image-source: var(--frame-c); }
      .bar, section > h2, .drop summary, .language div, .lead, .note { border: 14px solid transparent; border-image: var(--beam) 20 / 20px round; background: var(--plate) var(--paper) 0 0 / 480px 240px; background-clip: padding-box; image-rendering: pixelated; }
      .about img, .card img { image-rendering: auto; }

      /* bar: a sign that hangs on two chains */
      header { position: sticky; top: 0; z-index: 3; padding: 20px 20px 0; }
      .bar { position: relative; display: flex; align-items: center; gap: 8px 16px; max-width: 1348px; margin: 0 auto; padding: 8px 16px; }
      .bar > :not(nav) { flex: none; }
      .bar::before, .bar::after { content: ""; position: absolute; top: -38px; width: 20px; height: 32px; background: url("img/site-chain.png") repeat-y bottom / 20px 24px; image-rendering: pixelated; }
      .bar::before { left: 72px; }
      .bar::after { right: 72px; }
      .brand { display: flex; align-items: center; gap: 12px; color: var(--ink); font-size: 2.2rem; line-height: 1; text-decoration: none; }
      .brand img { width: 44px; height: 44px; }
      nav { display: flex; gap: 2px; margin: 0 auto; }
      nav a { flex: none; margin: 4px 2px; padding: 5px 7px 7px; color: var(--ink); font-size: 1.4rem; line-height: 1; text-decoration: none; white-space: nowrap; }
      nav a:hover { color: var(--accent); box-shadow: 0 4px 0 0 var(--accent); }
      /* The button in the bar is like the key P: it sinks a little when somebody points at it, and all the way with a click. Its lower
         edge stays where it is. The box around it does not move, so the button cannot slip away from the mouse. */
      .press { display: block; padding: 0 4px 6px; }
      .bar .button { --low: 9px; display: flex; align-items: center; gap: 10px; margin: 0; padding: 4px 14px 6px; font-size: 1.4rem; translate: 0 calc(9px - var(--low)); transition: translate .22s ease-out, box-shadow .22s ease-out, filter .22s;
        box-shadow: inset 0 2px 0 rgb(255 255 255 / .75), inset 0 4px 0 rgb(255 255 255 / .28), inset 2px 0 0 rgb(255 255 255 / .28), inset -2px 0 0 rgb(0 0 0 / .18), inset 0 -4px 0 rgb(0 0 0 / .2),
          0 0 0 2px var(--dark), 0 -4px 0 0 var(--dark), 4px 0 0 0 var(--dark), -4px 0 0 0 var(--dark), 0 calc(var(--low) - 2px) 0 2px var(--dark), 0 var(--low) 0 0 var(--dark); }
      .bar .press:hover .button { --low: 5px; translate: 0 calc(9px - var(--low)); filter: brightness(1.08); }
      .bar .press .button:is(:active, .down) { --low: 1px; translate: 0 calc(9px - var(--low)); filter: brightness(.9); transition-duration: .08s; }
      .bar .button img { width: 30px; height: auto; }

      /* language: a small menu with flags */
      .language { position: relative; font: 400 1.4rem/1 var(--pixel); }
      .language summary { display: flex; align-items: center; gap: 8px; padding: 8px 4px; cursor: pointer; list-style: none; }
      .language summary::-webkit-details-marker { display: none; }
      .language summary::after { content: ""; width: 4px; height: 4px; margin: -4px 6px 0; background: var(--accent);
        box-shadow: -8px 0 var(--accent), -4px 0 var(--accent), 4px 0 var(--accent), 8px 0 var(--accent), -4px 4px var(--accent), 0 4px var(--accent), 4px 4px var(--accent), 0 8px var(--accent); }
      .language[open] summary::after { transform: translateY(4px) rotate(180deg); }
      .language summary:hover { color: var(--accent); }
      .language img { width: 33px; height: 24px; image-rendering: pixelated; }
      .language div { position: absolute; right: -14px; top: calc(100% + 24px); display: grid; gap: 4px; min-width: 190px; padding: 4px; }
      .language div a { display: flex; align-items: center; gap: 12px; padding: 8px 12px; color: var(--ink); text-decoration: none; }
      .language div a:hover, .language div a[aria-current] { background: var(--sky); }

      main { max-width: 1160px; margin: 0 auto; padding: 0 20px; }
      section { padding: 52px 0; }
      /* the title is a dark sign, and its text hangs below it on two chains */
      section > h2 { width: fit-content; margin: 0 0 24px; padding: 2px 20px 8px; background-image: var(--panel); color: #fff; text-shadow: 0 4px 0 rgb(0 0 0 / .5); }
      /* The board has the same wood, stone, or sky inside as the card. Important words are golden. */
      .lead, .note { position: relative; display: flex; align-items: center; gap: 22px; width: fit-content; max-width: 1000px; margin: 0 0 40px; padding: 14px 24px 16px; background-image: var(--panel); color: #fff6e2;
        box-shadow: inset 0 6px 0 rgb(0 0 0 / .3), inset 0 -2px 0 rgb(255 255 255 / .08); font: 400 1.55rem/1.28 var(--pixel); letter-spacing: .015em; text-shadow: 0 2px 0 rgb(0 0 0 / .65); }
      .lead b, .note b { color: #ffd95e; font-weight: 400; }
      .lead a, .note a { color: #9cd8ff; }
      .mark { flex: none; width: 72px; height: 72px; background-position: 0 0; background-size: auto 72px; image-rendering: pixelated; filter: drop-shadow(0 4px 0 rgb(0 0 0 / .4)); }
      .lead:hover .mark { animation: mark .9s infinite; animation-timing-function: steps(var(--pictures), jump-none); }
      @keyframes mark { to { background-position: 100% 0; } }
      .lead::before, .lead::after { content: ""; position: absolute; left: 14px; top: -38px; width: 20px; height: 24px; background: url("img/site-chain.png") 0 0 / 20px 24px; image-rendering: pixelated; }
      .lead::after { left: 74px; }

      /* small boxes with the notched corners of the plates in the game, and buttons with a bright and a dark edge */
      .emoji, .picks label { --low: 6px; position: relative; margin: 4px; background: linear-gradient(#fff 50%, var(--plate) 50%);
        box-shadow: inset 0 2px 0 #fff, inset 0 -4px 0 var(--edge), inset 2px 0 0 #fff, inset -2px 0 0 var(--sky),
          0 0 0 2px var(--dark), 0 -4px 0 0 var(--dark), 4px 0 0 0 var(--dark), -4px 0 0 0 var(--dark), 0 calc(var(--low) - 2px) 0 2px var(--dark), 0 var(--low) 0 0 var(--dark), 0 calc(var(--low) + 4px) 0 0 rgb(0 0 0 / .18); }
      :is(.emoji, .picks label):hover { --low: 4px; translate: 0 2px; filter: drop-shadow(0 0 6px #fff); }
      .emoji:active { --low: 2px; translate: 0 4px; }
      .button { --low: 6px; position: relative; display: inline-block; overflow: hidden; margin: 4px; padding: 9px 20px 11px; color: #fff; font-size: 1.55rem; line-height: 1.2; text-decoration: none; text-shadow: 0 2px 0 rgb(0 0 0 / .4);
        background: linear-gradient(color-mix(in srgb, var(--accent) 82%, #fff) 45%, var(--accent) 45% 80%, color-mix(in srgb, var(--accent) 86%, #000) 80%);
        box-shadow: inset 0 2px 0 rgb(255 255 255 / .75), inset 0 4px 0 rgb(255 255 255 / .28), inset 2px 0 0 rgb(255 255 255 / .28), inset -2px 0 0 rgb(0 0 0 / .18), inset 0 -4px 0 rgb(0 0 0 / .2),
          0 0 0 2px var(--dark), 0 -4px 0 0 var(--dark), 4px 0 0 0 var(--dark), -4px 0 0 0 var(--dark), 0 calc(var(--low) - 2px) 0 2px var(--dark), 0 var(--low) 0 0 var(--dark), 0 calc(var(--low) + 4px) 0 0 rgb(0 0 0 / .22); }
      /* light that runs over the button */
      .button::after { content: ""; position: absolute; top: 0; bottom: 0; left: -72px; width: 48px; background: linear-gradient(100deg, transparent 20%, rgb(255 255 255 / .7) 20% 48%, transparent 48% 60%, rgb(255 255 255 / .5) 60% 74%, transparent 74%); }
      /* A button goes down and gets a white glow when somebody points at it, and it goes down all the way with a click. */
      .button:hover { --low: 4px; translate: 0 2px; filter: brightness(1.08) drop-shadow(0 0 0 #fff) drop-shadow(0 0 7px rgb(255 255 255 / .95)); }
      .button:hover::after { left: calc(100% + 24px); transition: left .55s steps(16); }
      .button:active { --low: 2px; translate: 0 4px; filter: brightness(.94) drop-shadow(0 0 4px rgb(255 255 255 / .8)); }
      .button.quiet { color: var(--dark); text-shadow: none; background: linear-gradient(#fff 45%, var(--plate) 45% 80%, var(--sky) 80%); }
      .button.quiet::after { background: linear-gradient(100deg, transparent 20%, color-mix(in srgb, var(--accent) 34%, transparent) 20% 48%, transparent 48% 60%, color-mix(in srgb, var(--accent) 24%, transparent) 60% 74%, transparent 74%); }
      .button, .emoji, .picks label, .drop summary { transition: translate .12s steps(2), filter .2s steps(4); }
      .buttons { display: flex; flex-wrap: wrap; gap: 18px; margin: 26px 0 8px; }

      /* card to try out */
      .hero { display: grid; grid-template-columns: minmax(0, 5fr) minmax(0, 8fr); gap: 32px; align-items: start; padding: 56px 0 40px; }
      /* On big screens, every pixel of the card is exactly two pixels big. */
      @media (min-width: 1400px) and (min-height: 820px) {
        .hero { width: 1348px; margin-left: calc(50% - 674px); grid-template-columns: minmax(0, 1fr) 908px; }
      }
      .pitch { margin-top: 20px; padding: 26px 26px 22px; }
      .pitch p { font-size: 1.12rem; max-width: 44ch; text-wrap: pretty; }
      .pitch .soon { display: inline-block; margin: 0 0 18px; padding: 2px 12px 4px; background: var(--dark); color: #fff; font-size: 1.4rem; }
      .try { position: relative; min-width: 0; }
      /* in the middle of the card, so the page does not jump when they get the focus */
      .try input { position: absolute; left: 50%; top: 40%; opacity: 0; pointer-events: none; }
      .card { position: relative; aspect-ratio: 454 / 295; }
      .view { position: absolute; opacity: 0; transition: opacity .2s steps(3); }
      .card img { inset: 0; width: 100%; height: 100%; }
      .moves { background-size: 1600% 100%; background-position: 0 0; image-rendering: pixelated; animation: deco 2.24s steps(16, jump-none) infinite; }
      """ + places() + """
      .drops { position: relative; margin-top: 34px; display: grid; grid-template-columns: 1fr 1fr; gap: 22px; }
      .drop summary { position: relative; display: flex; align-items: center; gap: 12px; min-height: 126px; padding: 6px 48px 6px 14px; cursor: pointer; list-style: none; font: 400 1.5rem/1.05 var(--pixel); }
      .drop summary::-webkit-details-marker { display: none; }
      .drop summary:hover { filter: brightness(1.04) drop-shadow(0 0 6px #fff); }
      .drop[open] summary { background-image: none; background-color: var(--sky); }
      .what { display: grid; gap: 2px; font-size: 1.75rem; line-height: 1; }
      .what small { width: fit-content; color: var(--accent); font-size: 1.3rem; line-height: 1; }
      /* arrow of three pixel steps */
      .drop summary::after { content: ""; position: absolute; right: 20px; top: 50%; width: 4px; height: 4px; margin-top: -4px; background: var(--accent);
        box-shadow: -8px 0 var(--accent), -4px 0 var(--accent), 4px 0 var(--accent), 8px 0 var(--accent), -4px 4px var(--accent), 0 4px var(--accent), 4px 4px var(--accent), 0 8px var(--accent); }
      .drop[open] summary::after { transform: rotate(180deg); }
      .now { display: none; align-items: center; gap: 18px; }
      .now > img { height: 44px; width: auto; image-rendering: pixelated; }
      .picks { position: absolute; z-index: 1; left: 0; right: 0; top: calc(100% + 14px); font-family: var(--pixel); }
      /* one row that glides to the side with the mouse wheel or a finger */
      .row { display: flex; gap: 16px; overflow-x: auto; padding: 12px 12px 20px; scrollbar-width: thin; scrollbar-color: var(--accent) var(--sky); overscroll-behavior: contain; }
      .row label { flex: 0 0 152px; }
      .picks label { display: grid; justify-items: center; align-content: start; gap: 4px; padding: 10px 4px 12px; text-align: center; cursor: pointer; font-size: 1.45rem; line-height: 1; }
      .picks small { display: block; margin-top: 5px; font-size: 1.05rem; color: var(--accent); }
      .picks label > img { height: 60px; width: auto; image-rendering: pixelated; margin-bottom: 4px; }
      .mini { position: relative; display: block; flex: none; width: 76px; height: 76px; margin-bottom: 2px; }
      .mini img { position: absolute; left: 14px; top: 14px; width: 48px; height: 48px; image-rendering: pixelated; }
      .mini i { position: absolute; inset: -14px; }

      .grid { display: grid; gap: 22px; }
      .about { grid-template-columns: repeat(2, minmax(0, 1fr)); }
      .about li { padding: 12px 12px 18px; }
      .badges li, .about li, .jobs li, .steps li { transition: opacity .32s steps(4), transform .32s steps(4), filter .2s steps(4); }
      :is(.badges, .about, .jobs) li:hover { filter: brightness(1.02) drop-shadow(0 0 7px rgb(255 255 255 / .9)); }
      .about img { display: block; width: 100%; height: auto; margin-bottom: 14px; }
      .about h3, .about p { margin: 0 8px 4px; }
      .about h3 { font-size: 2rem; }
      .emojis + h2 { margin-top: 64px; }
      .badges { grid-template-columns: repeat(auto-fill, minmax(320px, 1fr)); }
      .badges li { display: flex; gap: 18px; align-items: center; padding: 16px 18px; }
      .badges img { flex: none; width: 72px; height: 72px; object-fit: contain; image-rendering: pixelated; }
      .badges p { margin: 0; line-height: 1.4; }
      .badges .rarity { font-size: 1.35rem; line-height: 1.1; margin: 0 0 4px; }
      .common .rarity { color: var(--common); } .uncommon .rarity { color: var(--uncommon); } .rare .rarity { color: var(--rare); }
      .epic .rarity { color: var(--epic); } .legendary .rarity { color: var(--legendary); } .mythic .rarity { color: var(--mythic); }

      .strip { display: flex; gap: 26px; align-items: center; padding: 22px 28px; margin: 28px 0; }
      .strip img { flex: none; image-rendering: pixelated; }
      .strip.chat { --accent: #5865f2; --dark: #343d9c; }
      .strip.chat img { width: 120px; height: 98px; }
      .strip p { margin: 0; max-width: 64ch; }
      .strip .buttons { margin: 18px 0 8px; }

      .plate { padding: 14px 24px; }
      .ranks li { display: grid; grid-template-columns: 190px 1fr; gap: 24px; align-items: center; padding: 8px 0; }
      .ranks img { height: 42px; width: auto; justify-self: end; image-rendering: pixelated; }

      .emojis { display: grid; grid-template-columns: repeat(auto-fill, minmax(136px, 1fr)); gap: 18px; }
      .emoji { display: grid; justify-items: center; gap: 8px; padding: 14px 6px 10px; border: 0; color: var(--ink); cursor: pointer; font: inherit; }
      .emoji img { image-rendering: pixelated; }
      .emoji code { font-size: .86rem; }

      .jobs { grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); }
      .steps { grid-template-columns: repeat(3, minmax(0, 1fr)); }
      .crew { padding: 34px 28px 36px; text-align: center; }
      .crew .logo { width: 120px; height: 120px; image-rendering: pixelated; }
      .crew > p { margin: 0 auto 30px; }
      .crewRanks { display: grid; gap: 14px; }
      .crewRanks > div { padding: 22px 12px 10px; border-top: 4px dotted var(--edge); }
      .crewRanks > div > img { height: 48px; width: auto; image-rendering: pixelated; }
      .crewRanks ul { display: flex; flex-wrap: wrap; justify-content: center; gap: 24px 44px; margin-top: 20px; }
      .crewRanks .face, .crewRanks .free i { display: block; width: 144px; height: 144px; margin: 0 auto 10px; image-rendering: pixelated; }
      .crewRanks .free i { background: var(--sky); box-shadow: inset 0 0 0 4px var(--edge); }
      .crewRanks .free a { font: 400 1.4rem/1 var(--pixel); color: var(--quiet); text-decoration: none; }
      .crewRanks .free a:hover { color: var(--accent); }
      .crewRanks .free a:hover i { box-shadow: inset 0 0 0 4px var(--accent); }
      .crewRanks h3 { font-size: 2.1rem; }
      .jobs li { display: grid; justify-items: center; align-content: start; padding: 30px 22px 26px; text-align: center; }
      .tool { position: relative; display: block; width: 96px; height: 96px; }
      .tool img { position: absolute; inset: 0; width: 96px; height: 96px; image-rendering: pixelated; }
      .tool.mod { top: 8px; }
      /* Hammer and wrench swing apart and hit each other, and sparks fly. The brush dabs into its colors, and paint splashes around. */
      .tool i { position: absolute; left: -24px; top: -24px; width: 144px; height: 144px; image-rendering: pixelated; }
      .tool .sparks { background: url("img/site-sparks.png") 0 0 / 1152px 144px; }
      .tool .paint { background: url("img/site-paint.png") 0 0 / 2592px 144px; }
      .tool .swords { left: 0; top: 0; width: 96px; height: 96px; background: url("img/emoji_swords.png") 0 0 / 768px 96px; }
      .tool .hammer { transform-origin: 16% 84%; }
      .tool .wrench { transform-origin: 84% 84%; }
      .lively .jobs .here .hammer { animation: hammer .96s .6s 2; }
      .lively .jobs .here .wrench { animation: wrench .96s .6s 2; }
      .lively .jobs .here .sparks { animation: sparks .96s .6s steps(8) 2; }
      .lively .jobs .here .paint { animation: paint 1.98s .6s steps(18); }
      .lively .jobs .here .swords { animation: swords .8s .6s steps(8) 2; }
      .jobs li:hover .hammer.hammer.hammer { animation: hammer .96s infinite; }
      .jobs li:hover .wrench.wrench.wrench { animation: wrench .96s infinite; }
      .jobs li:hover .sparks.sparks.sparks { animation: sparks .96s steps(8) infinite; }
      .jobs li:hover .paint.paint.paint { animation: paint 1.98s steps(18) infinite; }
      .jobs li:hover .swords.swords.swords { animation: swords .8s steps(8) infinite; }
      @keyframes hammer { 0%, 64%, 100% { transform: none; } 22%, 29% { transform: rotate(24deg); } 37% { transform: rotate(-7deg); } 48% { transform: rotate(5deg); } }
      @keyframes wrench { 0%, 64%, 100% { transform: none; } 22%, 29% { transform: rotate(-24deg); } 37% { transform: rotate(7deg); } 48% { transform: rotate(-5deg); } }
      @keyframes swords { to { background-position: -768px 0; } }
      @keyframes sparks { to { background-position: -1152px 0; } }
      @keyframes paint { to { background-position: -2592px 0; } }
      .jobs h3 { font-size: 2.3rem; margin: 10px 0 6px; }
      .jobs .buttons { justify-content: center; gap: 14px; margin: 12px 0 0; }
      .jobs .button { font-size: 1.35rem; padding: 7px 14px 9px; }
      .jobs + .note { margin-left: auto; margin-right: auto; text-align: center; }
      .note { max-width: 860px; margin: 30px 0 0; font-size: 1.35rem; }
      .facts { width: 100%; max-width: none; }
      .facts dl { display: grid; grid-template-columns: max-content 1fr; width: 100%; margin: 0; }
      .facts dt, .facts dd { margin: 0; padding: 9px 26px 9px 0; border-bottom: 2px solid rgb(255 255 255 / .1); }
      .facts dt { color: #ffd95e; }
      .facts dt:last-of-type, .facts dd:last-of-type { border-bottom: 0; }
      .topics { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 26px; margin: 26px 0 0; padding: 0; list-style: none; }
      .topics .note { width: auto; max-width: none; margin: 0; align-items: start; }
      .topics h3 { margin: 0 0 8px; font: inherit; font-size: 1.55rem; color: #ffd95e; }
      .topics p { margin: 0 0 8px; }

      /* commands look like the line where somebody types in the game */
      .typing { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 16px 28px; padding: 22px 24px 26px; }
      .typing li { display: grid; gap: 8px; align-content: start; }
      .typing span { padding: 0 4px; font-size: .98rem; line-height: 1.4; }
      .type { display: block; width: 100%; padding: 9px 14px 11px; border: 2px solid #8b8b8b; background: linear-gradient(#111 50%, #000 50%); box-shadow: 0 0 0 2px #1a1a1a, inset 0 2px 0 #2c2c2c; cursor: pointer; text-align: left; }
      .type code { color: #fff; font: 400 1.55rem/1.1 var(--pixel); letter-spacing: .02em; text-shadow: 2px 2px 0 #3f3f3f; overflow-wrap: anywhere; }
      .type b { color: #ffd84c; font-weight: 400; text-shadow: 2px 2px 0 #403515; }
      .type i { color: #9c9c9c; font-style: normal; }
      .type code::after { content: "_"; opacity: 0; }
      .type:hover { border-color: #fff; background: linear-gradient(#222 50%, #111 50%); }
      .type:hover code::after { opacity: 1; animation: blink .9s steps(2, jump-none) infinite; }
      @keyframes blink { to { opacity: 0; } }

      /* three steps with an arrow between them */
      .steps { gap: 22px 58px; }
      .steps li { position: relative; display: grid; justify-items: center; align-content: start; gap: 12px; padding: 24px 18px 22px; text-align: center; font: 400 1.6rem/1.15 var(--pixel); }
      /* The part of the puzzle hops once, the magnifying glass searches slowly, and the key goes down. The boxes around them stand still. */
      .act { display: block; width: 112px; height: 112px; }
      .act img, .act i { display: block; width: 112px; height: 112px; image-rendering: pixelated; }
      .act i { background: url("img/site-key.png") 0 0 / 784px 112px; transition: background-position .45s steps(6); }
      .key:hover i { background-position: -672px 0; }
      .puzzle:hover img { animation: hop .9s ease-in-out; }
      .lens:hover img { animation: search 4s ease-in-out infinite; }
      @keyframes hop { 0%, 60%, 100% { translate: 0 0; } 30% { translate: 0 -10px; } 78% { translate: 0 -3px; } }
      @keyframes search { 0%, 100% { translate: 0 0; } 25% { translate: 7px -4px; } 50% { translate: 1px 5px; } 75% { translate: -7px -1px; } }
      .steps li::before { content: ""; position: absolute; left: 6px; top: 6px; width: 56px; height: 56px; background: var(--numbers) 0 0 / 168px 56px; image-rendering: pixelated; }
      .steps li:nth-child(2)::before { background-position: -56px 0; }
      .steps li:nth-child(3)::before { background-position: -112px 0; }
      .steps li + li::after { content: ""; position: absolute; left: -40px; top: 50%; width: 6px; height: 6px; background: #fff;
        box-shadow: -6px -6px #fff, -12px -12px #fff, -6px 6px #fff, -12px 12px #fff, -6px 0 #fff, -12px -6px #fff, -12px 6px #fff, 0 6px 0 2px rgb(0 0 0 / .25), -12px 18px 0 2px rgb(0 0 0 / .25); }

      /* The end of the page leaves room for the landscape. */
      footer { margin-top: 460px; }
      .ground { height: 216px; background: var(--ground) repeat-x bottom center / 960px 216px; image-rendering: pixelated; }
      .soil { background: linear-gradient(transparent 60px, rgb(0 0 0 / .5) 130px), var(--soil) top center / 960px 320px; image-rendering: pixelated; padding: 96px 36px 26px; color: #fff;
        text-shadow: 2px 0 0 #000, -2px 0 0 #000, 0 2px 0 #000, 0 -2px 0 #000, 0 4px 0 rgb(0 0 0 / .6); }
      .soil p { margin: 0; font: 400 1.25rem/1.2 var(--pixel); letter-spacing: .02em; }
      .links { display: flex; flex-wrap: wrap; gap: 10px 30px; margin: 0 0 14px; }
      .soil a { display: flex; align-items: center; gap: 10px; color: #fff; font: 400 1.7rem/1 var(--pixel); text-decoration: none; }
      .soil a img { width: auto; height: 40px; image-rendering: pixelated; }
      .soil a:first-child img { image-rendering: auto; }
      .legal { display: flex; flex-wrap: wrap; justify-content: space-between; gap: 6px 30px; }
      .legal a { display: inline; font-size: 1.1rem; color: #d8cdbf; }
      .soil a:hover { color: #ffe07a; }

      /* events and news */
      [hidden] { display: none !important; }
      nav .page { color: var(--accent); } nav [aria-current] { box-shadow: 0 4px 0 0 var(--accent); }
      button.button { border: 0; cursor: pointer; font-family: var(--pixel); }
      .state { padding: 1px 10px 3px; color: #fff; font: 400 1.2rem/1.2 var(--pixel); white-space: nowrap; background: #5c6680; } .state.now { background: #2a7f27; } .state.soon { background: #1a6bb8; }
      .almanac { padding: 18px 22px; }
      .turn { display: flex; flex-wrap: wrap; align-items: center; gap: 8px 14px; } .turn h3 { min-width: 11ch; text-align: center; font-size: 2.2rem; } .turn p { margin: 0 0 0 auto; } .turn .button { font-size: 1.35rem; padding: 5px 14px 8px; }
      .days { display: grid; grid-template-columns: repeat(7, minmax(0, 1fr)); gap: 6px; font-family: var(--pixel); }
      .days > b { color: var(--quiet); font-weight: 400; text-align: center; }
      .sheet { margin: 18px 0 14px; } .month .days > :is(span, button) { min-height: 62px; padding: 4px 9px; font: 400 1.5rem/1.1 var(--pixel); text-align: left; }
      .days > :is(span, button) { border: 0; background: rgb(0 0 0 / .05); color: var(--ink); font: 400 1rem/1.5 var(--pixel); padding: 0; text-align: center; vertical-align: top; }
      .days .event { color: #fff; cursor: pointer; text-shadow: 0 2px 0 rgb(0 0 0 / .35); box-shadow: inset 0 -4px 0 rgb(0 0 0 / .2); } .days .event:hover { filter: brightness(1.12); }
      .christmas:is(.event, i) { background: #c8323c; } .new_year:is(.event, i) { background: #6a48d8; } .easter:is(.event, i) { background: #3f9a3c; }
      .days .today { outline: 4px solid #f0a820; outline-offset: -1px; }
      .sheet.year { display: grid; grid-template-columns: repeat(auto-fill, minmax(210px, 1fr)); gap: 20px 24px; } .year .days { gap: 2px; } .year .days .today { outline-width: 2px; }
      .small .month { display: block; width: 100%; margin: 0 0 4px; padding: 0; border: 0; background: none; color: var(--accent); cursor: pointer; font: 400 1.5rem/1.2 var(--pixel); text-align: left; }
      .legend { display: grid; gap: 6px; margin: 0; padding: 0; list-style: none; } .legend .line { display: flex; flex-wrap: wrap; align-items: center; gap: 4px 14px; width: 100%; padding: 7px 10px; border: 0; background: rgb(0 0 0 / .05); color: var(--ink); cursor: pointer; font: 400 1.4rem/1.2 var(--pixel); text-align: left; }
      .legend .line:hover { background: rgb(0 0 0 / .1); } .legend i { width: 20px; height: 20px; } .legend strong { font-weight: 400; } .legend .state { margin-left: auto; } .zone { margin: 12px 0 0; color: var(--quiet); font-size: .92rem; }
      .festivals { grid-template-columns: repeat(3, minmax(0, 1fr)); margin: 34px 0 0; padding: 0; list-style: none; } .festivals > li { padding: 12px 14px 18px; border: 18px solid transparent; border-image: var(--frame-a) 60 120 / 60px 120px / 14px round; background: var(--plate) var(--paper) 0 0 / 480px 240px; background-clip: padding-box; }
      .festivals .open { display: block; width: 100%; padding: 0; border: 0; background: none; cursor: pointer; } .festivals .open img, .wide, .post img, .story > img { display: block; width: 100%; height: auto; image-rendering: pixelated; }
      .head { display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 4px 12px; margin: 14px 0 4px; } .festivals p { margin: 0 0 8px; } .festivals .coins { display: flex; align-items: center; gap: 8px; } .festivals .coins img { width: 26px; image-rendering: pixelated; }
      .count { display: flex; flex-wrap: wrap; gap: 6px; margin: 8px 0 12px; font-family: var(--pixel); } .count small { flex-basis: 100%; color: var(--quiet); font-size: 1.2rem; } .count span { flex: 1; min-width: 50px; padding: 4px 2px 6px; background: var(--dark); color: #fff; text-align: center; } .count b { display: block; font-size: 2rem; font-weight: 400; line-height: 1; } .count span i { font-style: normal; font-size: 1rem; }
      .festivals .buttons { margin: 14px 0 0; }
      .detail { width: min(760px, calc(100vw - 24px)); max-height: calc(100vh - 24px); padding: 0; border: 0; background: none; color: var(--ink); overflow-y: auto; } .detail::backdrop { background: rgb(8 10 24 / .72); } .detail .plate { opacity: 1; transform: none; padding: 14px 22px 22px; } .detail h4, .story h4 { margin: 22px 0 8px; font: 400 1.7rem/1.1 var(--pixel); }
      .detail dl { display: grid; grid-template-columns: max-content 1fr; gap: 4px 20px; margin: 0; } .detail dt { color: var(--quiet); } .detail dd { margin: 0; }
      .things { display: flex; flex-wrap: wrap; gap: 14px 24px; margin: 0; padding: 0; list-style: none; } .things li { display: grid; justify-items: center; gap: 4px; } .things img { image-rendering: pixelated; }
      .sieve { display: flex; flex-wrap: wrap; align-items: center; gap: 12px 20px; padding: 12px 18px; } .kinds { display: flex; flex-wrap: wrap; gap: 6px; margin: 0; flex: 1 1 520px; } .kinds .button { display: flex; align-items: center; gap: 8px; padding: 5px 12px 8px; font-size: 1.3rem; } .kinds img { width: 24px; height: 24px; image-rendering: pixelated; }
      .sieve input { flex: 1 1 220px; min-width: 0; padding: 9px 14px 11px; border: 3px solid var(--dark); border-radius: 0; background: #fff; color: var(--ink); font: 400 1.35rem/1 var(--pixel); }
      .posts { display: grid; gap: 26px; margin-top: 30px; } .more { display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 26px; } .posts .plate { opacity: 1; transform: none; padding: 14px 16px 18px; } .posts h3 { margin: 12px 0 6px; font-size: 1.9rem; } .posts h3 a { color: inherit; text-decoration: none; } .posts h3 a:hover { color: var(--accent); }
      .post { display: flex; flex-direction: column; } .post > div { display: flex; flex-direction: column; flex: 1; } .post p { margin: 0 0 8px; } .post .buttons { margin: auto 0 0; padding-top: 8px; } .posts .about { display: flex; align-items: center; gap: 8px; color: var(--quiet); font-size: .95rem; } .posts .about img { flex: none; width: 24px; height: 24px; margin: 0; }
      .post.big { display: grid; grid-template-columns: minmax(0, 5fr) minmax(0, 4fr); gap: 26px; align-items: center; } .post.big h3 { font-size: 2.6rem; } .latest { width: fit-content; padding: 1px 12px 4px; background: var(--dark); color: #fff; font: 400 1.35rem/1.2 var(--pixel); }
      .story { width: 100%; max-width: 820px; margin: 0 auto; } .story h3 { font-size: 2.8rem; } .story p, .story li { font-size: 1.12rem; overflow-wrap: anywhere; } .story ul { margin: 0 0 14px; padding-left: 24px; list-style: square; } .calm { text-align: center; font: 400 1.5rem/1.3 var(--pixel); }
      @media (max-width: 900px) { .festivals, .post.big { grid-template-columns: minmax(0, 1fr); } .month .days > :is(span, button) { min-height: 42px; padding: 2px 5px; font-size: 1.25rem; } .days { gap: 3px; } .turn p { margin: 0; } .almanac { padding: 10px 6px; } .legend .state { margin-left: 34px; } .turn h3 { flex: 1; font-size: 1.8rem; } }
      @media (min-width: 1400px) {
        nav a { margin: 4px 1px; padding: 5px 6px 7px; }
      }
      /* Not enough room for one line: the links get a line of their own. */
      @media (max-width: 1399px) {
        .bar { flex-wrap: wrap; gap: 2px 16px; }
        .brand { margin-right: auto; }
        nav { order: 5; width: 100%; justify-content: center; }
        nav a { padding: 5px 11px 7px; }
        html { scroll-padding-top: 172px; }
      }
      @media (max-width: 900px) {
        .topics { grid-template-columns: 1fr; gap: 18px; }
        .facts dl { grid-template-columns: 1fr; }
        .facts dt { padding-bottom: 0; border-bottom: 0; }
        header { padding: 6px 6px 0; }
        .bar { flex-wrap: wrap; gap: 2px 8px; padding: 4px 8px; border-width: 10px; border-image-width: 14px; }
        .bar::before, .bar::after { display: none; }
        .brand { gap: 8px; font-size: 1.7rem; margin-right: auto; }
        .language { order: -1; }
        .brand { order: -2; }
        .bar .button { gap: 7px; padding: 3px 8px 5px; font-size: 1.2rem; }
        .brand img { width: 36px; height: 36px; }
        .language summary span { display: none; }
        .language { font-size: 1.25rem; }
        nav { justify-content: flex-start; margin: 0; overflow-x: auto; }
        nav a { margin: 2px 1px; padding: 4px 5px 6px; font-size: 1.2rem; }
        html { scroll-padding-top: 126px; }
        .about { grid-template-columns: minmax(0, 1fr); }
        .hero { grid-template-columns: minmax(0, 1fr); gap: 20px; padding-top: 24px; }
        .pitch { margin-top: 0; padding: 18px 16px; }
        footer { margin-top: 380px; }
        section { padding: 36px 0; }
        .drops { gap: 14px; }
        .drop summary { min-height: 84px; padding: 4px 28px 4px 8px; font-size: 1.2rem; }
        .drop summary::after { right: 12px; }
        .what { font-size: 1.3rem; }
        .what small { font-size: 1.1rem; }
        .now { gap: 8px; }
        .now > img { display: none; }
        .now .mini { display: none; }
        .row { gap: 12px; padding: 8px 6px 16px; }
        .row label { flex-basis: 112px; }
        .picks label { font-size: 1.15rem; }
        .crewRanks > div { padding: 18px 4px 10px; }
        .crewRanks > div > img { height: 36px; }
        .crewRanks ul { gap: 14px; }
        .crewRanks .face, .crewRanks .free i { width: 88px; height: 88px; }
        .crew { padding: 26px 12px 28px; }
        .badges { grid-template-columns: minmax(0, 1fr); }
        .emojis { grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 14px; }
        .ranks li { grid-template-columns: minmax(0, 1fr); gap: 4px; padding: 12px 0; }
        .ranks img { height: 36px; justify-self: start; }
        .typing { grid-template-columns: minmax(0, 1fr); padding: 14px 8px 18px; }
        .steps { grid-template-columns: minmax(0, 1fr); gap: 46px; }
        .steps li + li::after { left: 50%; top: -38px; rotate: 90deg; }
        .soil { padding: 80px 16px 22px; }
        .strip { align-items: flex-start; gap: 16px; padding: 16px 14px; }
        .strip img { width: 64px; height: 64px; }
        .strip.chat img { width: 72px; height: 60px; }
        .picks .mini { width: 60px; height: 60px; }
        .picks .mini img { left: 11px; top: 11px; width: 38px; height: 38px; }
        .picks .mini i { inset: -11px; }
        .picks label > img { height: 44px; }
        .sun { right: -30px; }
        .mote:nth-of-type(2n) { display: none; }
        .lead, .note { gap: 14px; padding: 12px 14px 14px; font-size: 1.35rem; }
        .mark { width: 48px; height: 48px; background-size: auto 48px; align-self: start; }
        .front i { opacity: .15; scale: .6; }
      }
      @media (prefers-reduced-motion: reduce) {
        html { scroll-behavior: auto; }
        .cloud, .moves, .sun, .front i, .mark, .act img, .jobs li:hover .tool :is(img, i) { animation: none !important; }
        .cloud { transform: translateX(calc(var(--stop) * 1vw)); }
        .mote { display: none; }
      }
      """;

  private SiteStyle() {
  }

  /** Every cloud has its own height, size, and speed. */
  private static String clouds() {
    // Every size is a whole number of pixels per pixel of the picture.
    int[][] clouds = {{16, 100, 125}, {24, 100, 170}, {38, 150, 105}, {52, 100, 155}, {66, 100, 135}, {80, 100, 180}, {90, 150, 112}};
    StringBuilder css = new StringBuilder();
    for (int i = 0; i < clouds.length; i++) {
      int width = (i % 2 == 0 ? 248 : 156) * clouds[i][1] / 100;
      css.append(line(".cloud:nth-of-type(%d) { top: %dvh; width: %dpx; height: %dpx; animation-duration: %ds; animation-delay: -%ds; --stop: %d;%s }",
          i + 1, clouds[i][0], width, i % 2 == 0 ? width * 52 / 124 : width * 38 / 78, clouds[i][2], clouds[i][2] * (i * 3 % 7) / 7, i * 13 % 90, i % 2 == 0 ? "" : " background-image: var(--cloud-small);"));
    }
    return css.toString();
  }

  private static String motes() {
    StringBuilder css = new StringBuilder(".mote { top: 0; animation: var(--motion) 14s linear infinite; background-image: var(--mote); width: var(--mote-width); height: var(--mote-height); }\n");
    for (int i = 0; i < 16; i++) {
      // The places are spread evenly, but not in order. Bees use the height, and everything else the width.
      css.append(line(".mote:nth-of-type(%d) { --place: %d; --height: %d; animation-duration: calc(%ds * var(--speed, 1)), %.1fs; animation-delay: -%ds, -%.1fs; }", 8 + i, (i * 37 + 11) % 97, (i * 61 + 7) % 90, 11 + i * 5 % 9, 1.7 + i * 7 % 10 * .12, i * 7 % 19, i * .37));
    }
    return css.toString();
  }

  private static String themes() {
    StringBuilder css = new StringBuilder();
    for (Theme theme : THEMES) {
      boolean first = theme.frame.equals("mossy-forest");
      String body = first ? ":root" : "body:has(#frame-" + theme.frame + ":checked)";
      css.append(line("%s { --sky: %s; --edge: %s; --accent: %s; --dark: %s; --mote: url(\"img/site-%s.png\"); --mote-width: %dpx; --mote-height: %dpx; --motion: %s; --speed: %s; --horizon: %s; --meadow: %s;%s }",
          body, theme.sky, theme.edge, theme.accent, theme.dark, theme.mote, theme.moteWidth * 3, theme.moteHeight * 3, theme.motion, theme.motion.equals("shine") ? ".3" : theme.motion.equals("fly") ? "1.7" : theme.motion.equals("sail") ? "1.3" : "1",
          theme.horizon, theme.meadow, pictures(theme.frame)));
      if (theme.motion.equals("sail")) {
        // Every third one is another leaf, and all of them turn over while they sail down.
        css.append(line("%1$s .mote { background-size: 1200%% 300%%; animation-name: sail, tumble; animation-timing-function: ease-in-out, steps(12, jump-none); }", body));
        css.append(line("%1$s .mote:nth-of-type(3n) { background-position-y: 50%%; }\n%1$s .mote:nth-of-type(3n+1) { background-position-y: 100%%; }", body));
      }
      if (theme.motion.equals("fly") || theme.motion.equals("shine")) {
        // A few bees are enough. More of them would hide the texts.
        if (theme.motion.equals("fly")) {
          css.append(line("%s .mote:nth-of-type(n+14) { display: none; }", body));
        }
        css.append(line("%s .mote { %s }", body, theme.motion.equals("fly") ? "left: 0; top: calc(var(--place) * 1vh);" : "left: calc(var(--place) * 1vw); top: calc(var(--height) * 1vh);"));
      }
    }
    css.append(".mote { left: calc(var(--place) * 1vw); }\n");
    return css.toString();
  }

  /** The pictures of a landscape and its frame. */
  private static String pictures(String frame) {
    StringBuilder css = new StringBuilder();
    for (String[] picture : new String[][] {{"air", "sky"}, {"sun", "sun"}, {"cloud-wide", "cloud-wide"}, {"cloud-small", "cloud-small"}, {"far", "far"}, {"middle", "middle"},
        {"near", "near"}, {"ground", "ground"}, {"soil", "soil"}, {"frame-a", "frame-a"}, {"frame-b", "frame-b"}, {"frame-c", "frame-c"}, {"beam", "beam"}, {"numbers", "numbers"}, {"panel", "panel"}, {"paper", "paper"}, {"top", "top"}}) {
      css.append(" --").append(picture[0]).append(": url(\"img/site-").append(picture[1]).append('-').append(frame).append(".png\");");
    }
    return css.toString();
  }

  /** Where the decoration sits on the card, and which frame and decoration are visible. */
  private static String places() {
    StringBuilder css = new StringBuilder(line(".card i { left: %.3f%%; top: %.3f%%; width: %.3f%%; height: %.3f%%; }",
        DECORATION_X / CARD_WIDTH * 100, DECORATION_Y / CARD_HEIGHT * 100, DECORATION_SIZE / CARD_WIDTH * 100, DECORATION_SIZE / CARD_HEIGHT * 100));
    // The status and the badges lie in front of the decoration, so there is a hole in it.
    double left = (49 - DECORATION_X + 8) / DECORATION_SIZE * 100;
    double right = left + 64 / DECORATION_SIZE * 100;
    double top = (118 - DECORATION_Y + 6) / DECORATION_SIZE * 100;
    double bottom = top + 19 / DECORATION_SIZE * 100;
    css.append(line(".card i { clip-path: polygon(evenodd, 0 0, 100%% 0, 100%% 100%%, 0 100%%, 0 0, %1$.2f%% %3$.2f%%, %2$.2f%% %3$.2f%%, %2$.2f%% %4$.2f%%, %1$.2f%% %4$.2f%%, %1$.2f%% %3$.2f%%); }", left, right, top, bottom));
    for (Catalog catalog : Catalog.values()) {
      String kind = catalog == Catalog.FRAMES ? "frame" : "deco";
      for (ShopItem item : catalog.items()) {
        String id = kind + "-" + item.id().replace('_', '-');
        css.append(line("#%s:checked ~ .card .%s { opacity: 1; }", id, id));
        css.append(line("#%s:checked ~ .drops .now-%s { display: flex; }", id, id));
        css.append(line("#%s:checked ~ .drops label[for=%s] { --low: 4px; translate: 0 2px; background: var(--sky); }", id, id));
        css.append(line("#%s:focus-visible ~ .drops label[for=%s] { outline: 3px solid var(--dark); outline-offset: 6px; }", id, id));
      }
    }
    return css.toString();
  }

  private static String line(String text, Object... values) {
    return String.format(Locale.ROOT, text, values) + "\n";
  }
}
