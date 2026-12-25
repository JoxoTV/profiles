package net.crossprofiles.site;

import java.util.Locale;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.ShopItem;

/** Look of the website: a bright pixel sky. Its colors and what flies through it follow the frame that somebody tries on. */
final class SiteStyle {

  /** Size of the pictures of the card and places on it, in the pixels of the addon. */
  private static final double CARD_WIDTH = 454;
  private static final double CARD_HEIGHT = 295;
  private static final double DECORATION_X = 8 + 43;
  private static final double DECORATION_Y = 6 + 49;
  private static final double DECORATION_SIZE = 76;

  /**
   * Colors of a frame, and what moves in the sky.
   *
   * @param motion fall, fly, or shine
   * @param plant what grows on the hills
   * @param soil color below the ground
   */
  private record Theme(String frame, String sky, String edge, String accent, String dark, String mote, int moteWidth, int moteHeight, String motion, String plant, String soil) {
  }

  private static final Theme[] THEMES = {
      new Theme("default-gray", "#d9deea", "#cdd3e2", "#4f5a78", "#343c54", "dot", 2, 2, "fall", "fir", "#56617a"),
      new Theme("stone", "#d3dfd6", "#c2d1c6", "#4c6b52", "#304635", "daisy", 6, 6, "fall", "spike", "#4d5157"),
      new Theme("honey-oak", "#ffe3a3", "#f6d48a", "#9c5a04", "#6a3b02", "bee", 13, 9, "fly", "round", "#7a4a1c"),
      new Theme("cherry-blossom", "#ffd0de", "#f8bccd", "#b83266", "#7e1d43", "petal", 4, 3, "fall", "blossom", "#8a3f5c"),
      new Theme("starry-sky", "#cbd6ff", "#b9c7fa", "#4153c4", "#28357f", "star", 7, 7, "shine", "crystal", "#2f3570"),
      new Theme("mossy-forest", "#cfeab2", "#bfdd9e", "#417a18", "#29510c", "leaf", 6, 6, "fall", "fir", "#4a7f28")
  };

  static final String CSS = """
      @font-face { font-family: "Jersey 10"; src: url("font/jersey-10-latin-400-normal.woff2") format("woff2"); font-display: swap; }
      .mini { font-weight: 400; }
      :root {
        --ink: #2a2119; --quiet: #4d4439; --plate: #ffffff;
        --common: #666c7c; --uncommon: #2a7f27; --rare: #1a6bb8; --epic: #7f3bcf; --legendary: #966000; --mythic: #b92c8f;
        --pixel: "Jersey 10", ui-monospace, monospace; --text: system-ui, "Segoe UI", Roboto, sans-serif;
      }
      * { box-sizing: border-box; }
      html { scroll-behavior: smooth; scroll-padding-top: 108px; }
      body { margin: 0; background: #fff; color: var(--ink); font: 17px/1.6 var(--text); overflow-x: hidden; }
      img { max-width: 100%; }
      h1, h2, h3, .brand, nav, .button, .rarity, .soon { font-family: var(--pixel); font-weight: 400; letter-spacing: .01em; }
      h1 { font-size: clamp(3.4rem, 6.6vw, 5.4rem); line-height: .88; margin: 0 0 20px; text-wrap: balance; }
      h2 { font-size: clamp(2.6rem, 4.6vw, 3.6rem); line-height: 1; margin: 0 0 8px; }
      h3 { font-size: 1.7rem; line-height: 1.05; margin: 0; }
      p { margin: 0 0 12px; }
      a { color: var(--accent); }
      ul, ol { list-style: none; margin: 0; padding: 0; }
      :focus-visible { outline: 3px solid var(--accent); outline-offset: 4px; }

      /* sky */
      .sky { position: fixed; inset: 0; z-index: -1; overflow: hidden; background: #fff; }
      .sky::before { content: ""; position: absolute; inset: 0; background: var(--sky); transition: background .5s steps(6);
        -webkit-mask: url("img/site-fade.png") repeat-x top / 16px 800px; mask: url("img/site-fade.png") repeat-x top / 16px 800px; image-rendering: pixelated; }
      .sun { position: absolute; right: 5vw; top: 104px; width: 104px; height: 104px; background: url("img/site-sun.png") 0 0 / 100% 100%; image-rendering: pixelated; animation: glow 4s steps(4) infinite alternate; }
      /* --down goes from 0 at the top of the page to 1 at its end. The view sinks from the sun to the ground, and near hills move more than far ones. */
      .land { position: absolute; left: 0; right: 0; bottom: -500px; height: 836px; image-rendering: pixelated; transition: background .5s steps(6);
        -webkit-mask: var(--shape) repeat-x top center / 1600px 336px, linear-gradient(#000 0 0) 0 334px / 100% 502px no-repeat; mask: var(--shape) repeat-x top center / 1600px 336px, linear-gradient(#000 0 0) 0 334px / 100% 502px no-repeat;
        translate: 0 calc((1 - var(--down, 1)) * var(--deep) - var(--down, 0) * var(--rise, 0px)); }
      .mountains { --shape: url("img/site-mountains.png"); --deep: 200px; background: color-mix(in srgb, var(--sky) 45%, #fff); }
      .hills { --shape: var(--hills); --deep: 290px; background: color-mix(in srgb, var(--sky) 78%, #fff); }
      .trees { --shape: var(--trees); --deep: 380px; background: var(--edge); }
      .sun { translate: 0 calc(var(--down, 0) * -70vh); }
      .cloud { translate: 0 calc(var(--down, 0) * -75vh); }
      .sky::before { translate: 0 calc(var(--down, 0) * -260px); }
      .mote { opacity: .85; }
      /* one visit in ten: a night with a moon and fireworks */
      .fireworks { position: absolute; inset: 0; width: 100%; height: 100%; image-rendering: pixelated; }
      .sky { transition: background 1s steps(8); }
      .night .sky { background: color-mix(in srgb, var(--dark) 62%, #070816); }
      .night .sky::before { background: color-mix(in srgb, var(--dark) 22%, #070816); }
      .night .mountains { background: color-mix(in srgb, var(--dark) 86%, #070816); }
      .night .hills { background: color-mix(in srgb, var(--dark) 92%, #fff); }
      .night .trees { background: color-mix(in srgb, var(--dark) 78%, #070816); }
      .night .sun { filter: grayscale(1) brightness(1.08); }
      .night .cloud { opacity: .22; }
      .night :is(h1, .pitch > p, section > h2, .lead, .part, .note) { color: #fff; }
      .sky i { position: absolute; image-rendering: pixelated; background-repeat: no-repeat; background-size: 100% 100%; }
      .cloud { left: 0; width: 176px; height: 72px; background-image: url("img/site-cloud-wide.png"); aspect-ratio: auto; animation: drift 90s linear infinite; }
      """ + clouds() + motes() + themes() + """
      @keyframes glow { to { transform: scale(1.12); } }
      @keyframes float { to { transform: translateY(-10px); } }
      /* boxes hop in one after the other */
      .lively h2, .lively .lead, .lively .grid > li, .lively .strip, .lively .plate, .lively .emoji, .lively .part { opacity: 0; transform: translateY(28px); }
      .lively .here.here.here { opacity: 1; transform: none; transition: opacity .32s steps(4), transform .32s steps(4); }
      .lively .grid > .here.here.here:nth-child(3n+2), .lively .emoji.here.here.here:nth-child(4n+2) { transition-delay: .08s; }
      .lively .grid > .here.here.here:nth-child(3n), .lively .emoji.here.here.here:nth-child(4n+3) { transition-delay: .16s; }
      .lively .emoji.here.here.here:nth-child(4n) { transition-delay: .24s; }
      .lively .card { animation: float 2.6s steps(5) infinite alternate; }
      .lively h1 { animation: arrive .5s steps(6) both; }
      .lively .pitch > p { animation: arrive .5s .12s steps(6) both; }
      @keyframes arrive { from { opacity: 0; transform: translateX(-36px); } }
      @keyframes drift { from { transform: translateX(-260px); } to { transform: translateX(104vw); } }
      @keyframes fall { from { transform: translate(0, -40px); } 50% { transform: translate(46px, 50vh); } to { transform: translate(-12px, 104vh); } }
      @keyframes fly { from { transform: translate(-60px, 0); } 25% { transform: translate(26vw, -34px); } 50% { transform: translate(52vw, 10px); } 75% { transform: translate(78vw, -28px); } to { transform: translate(106vw, 0); } }
      @keyframes shine { 0%, 100% { opacity: 0; } 50% { opacity: 1; } }
      @keyframes deco { to { background-position: 100% 0; } }

      /* bar */
      header { position: sticky; top: 0; z-index: 3; padding: 14px 20px 0; }
      .bar { display: flex; align-items: center; gap: 8px 20px; max-width: 1200px; margin: 0 auto; padding: 8px 16px; background: #fff;
        box-shadow: 0 -4px 0 0 var(--accent), 0 8px 0 0 var(--accent), 4px 0 0 0 var(--accent), -4px 0 0 0 var(--accent); transition: box-shadow .5s steps(6); }
      .brand { display: flex; align-items: center; gap: 12px; color: var(--ink); font-size: 2.3rem; line-height: 1; text-decoration: none; }
      nav { display: flex; gap: 2px; margin: 0 auto; }
      nav a { flex: none; padding: 6px 12px; color: var(--ink); font-size: 1.4rem; line-height: 1; text-decoration: none; white-space: nowrap; }
      nav a:hover { color: var(--accent); }
      .bar .button { font-size: 1.35rem; padding: 6px 14px 8px; }
      .language { font: 400 1.35rem/1 var(--pixel); text-decoration: none; }
      .language:hover { text-decoration: underline; }

      main { max-width: 1160px; margin: 0 auto; padding: 0 20px; }
      section { padding: 52px 0; }
      .lead { max-width: 60ch; margin-bottom: 26px; }

      /* boxes with the notched corners of the plates in the game */
      .grid li, .emoji, .plate, .strip, .button, .picks label { position: relative; background: var(--plate); margin: 4px;
        box-shadow: 0 -4px 0 0 var(--edge), 0 4px 0 0 var(--edge), 4px 0 0 0 var(--edge), -4px 0 0 0 var(--edge); }
      .button { display: inline-block; padding: 9px 20px 11px; background: var(--accent); color: #fff; font-size: 1.55rem; line-height: 1.2; text-decoration: none;
        box-shadow: 0 -4px 0 0 var(--dark), 0 8px 0 0 var(--dark), 4px 0 0 0 var(--dark), -4px 0 0 0 var(--dark); }
      .button:hover { background: var(--dark); }
      .button:active { transform: translateY(4px); box-shadow: 0 -4px 0 0 var(--dark), 0 4px 0 0 var(--dark), 4px 0 0 0 var(--dark), -4px 0 0 0 var(--dark); }
      .button.quiet { background: #fff; color: var(--dark); }
      .button.quiet:hover { background: var(--sky); }
      .buttons { display: flex; flex-wrap: wrap; gap: 18px; margin: 26px 0 8px; }

      /* card to try out */
      .hero { display: grid; grid-template-columns: minmax(0, 5fr) minmax(0, 8fr); gap: 36px; align-items: start; padding: 44px 0 40px; }
      .pitch { padding-top: 40px; }
      .pitch p { font-size: 1.12rem; max-width: 44ch; }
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
      .drop summary { position: relative; display: flex; align-items: center; gap: 12px; min-height: 84px; margin: 4px; padding: 6px 52px 6px 18px; background: #fff; cursor: pointer; list-style: none; font: 400 1.5rem/1.05 var(--pixel);
        box-shadow: 0 -4px 0 0 var(--accent), 0 8px 0 0 var(--accent), 4px 0 0 0 var(--accent), -4px 0 0 0 var(--accent); }
      .drop summary::-webkit-details-marker { display: none; }
      .drop summary:hover, .drop[open] summary { background: var(--sky); }
      .drop summary small { position: absolute; left: 14px; top: -16px; padding: 0 8px 2px; background: var(--accent); color: #fff; font-size: 1.15rem; }
      /* arrow of three pixel steps */
      .drop summary::after { content: ""; position: absolute; right: 20px; top: 50%; width: 4px; height: 4px; margin-top: -4px; background: var(--accent);
        box-shadow: -8px 0 var(--accent), -4px 0 var(--accent), 4px 0 var(--accent), 8px 0 var(--accent), -4px 4px var(--accent), 0 4px var(--accent), 4px 4px var(--accent), 0 8px var(--accent); }
      .drop[open] summary::after { transform: rotate(180deg); }
      .now { display: none; align-items: center; gap: 12px; }
      .now > img { height: 44px; width: auto; image-rendering: pixelated; }
      .picks { position: absolute; z-index: 1; left: 0; right: 0; top: calc(100% + 18px); display: grid; gap: 16px; grid-template-columns: repeat(3, minmax(0, 1fr)); margin: 4px; padding: 18px; background: #fff; font-family: var(--pixel);
        box-shadow: 0 -4px 0 0 var(--accent), 0 8px 0 0 var(--accent), 4px 0 0 0 var(--accent), -4px 0 0 0 var(--accent), 0 24px 40px rgb(0 0 0 / .22); }
      .picks.decos { grid-template-columns: repeat(4, minmax(0, 1fr)); }
      .picks label { display: grid; justify-items: center; align-content: start; gap: 4px; padding: 10px 4px 12px; text-align: center; cursor: pointer; font-size: 1.45rem; line-height: 1; }
      .picks label:hover { background: var(--sky); }
      .picks label > img { height: 60px; width: auto; image-rendering: pixelated; margin-bottom: 4px; }
      .mini { position: relative; display: block; flex: none; width: 76px; height: 76px; margin-bottom: 2px; }
      .mini img { position: absolute; left: 14px; top: 14px; width: 48px; height: 48px; image-rendering: pixelated; }
      .mini i { position: absolute; inset: 0; }

      .grid { display: grid; gap: 22px; }
      .about { grid-template-columns: repeat(2, minmax(0, 1fr)); }
      .about li { padding: 14px 14px 20px; }
      .about img { display: block; width: 100%; height: auto; margin-bottom: 14px; }
      .about h3, .about p { margin: 0 8px 4px; }
      .about h3 { font-size: 2rem; }
      .part { font-size: 2.2rem; margin: 40px 0 18px; }
      .badges { grid-template-columns: repeat(auto-fill, minmax(320px, 1fr)); }
      .badges li { display: flex; gap: 18px; align-items: center; padding: 16px 18px; }
      .badges img { flex: none; width: 72px; height: 72px; object-fit: contain; image-rendering: pixelated; }
      .badges p { margin: 0; line-height: 1.4; }
      .badges .rarity { font-size: 1.35rem; line-height: 1.1; margin: 0 0 4px; }
      .common .rarity { color: var(--common); } .uncommon .rarity { color: var(--uncommon); } .rare .rarity { color: var(--rare); }
      .epic .rarity { color: var(--epic); } .legendary .rarity { color: var(--legendary); } .mythic .rarity { color: var(--mythic); }

      .strip { display: flex; gap: 26px; align-items: center; padding: 26px 30px; margin: 28px 4px; }
      .strip img { flex: none; image-rendering: pixelated; }
      .strip p { margin: 0; max-width: 64ch; }
      .strip .buttons { margin: 18px 0 8px; }

      .plate { padding: 14px 24px; }
      .ranks li { display: grid; grid-template-columns: 190px 1fr; gap: 24px; align-items: center; padding: 8px 0; }
      .ranks img { height: 42px; width: auto; justify-self: end; image-rendering: pixelated; }

      .emojis { display: grid; grid-template-columns: repeat(auto-fill, minmax(136px, 1fr)); gap: 18px; }
      .emoji { display: grid; justify-items: center; gap: 8px; padding: 14px 6px 10px; border: 0; color: var(--ink); cursor: pointer; font: inherit; }
      .emoji:hover { background: var(--sky); }
      .emoji img { image-rendering: pixelated; }
      .emoji code { font-size: .86rem; }

      .jobs, .steps { grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); }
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
      .jobs li { display: grid; justify-items: center; align-content: start; padding: 26px 26px 30px; text-align: center; }
      .tool { position: relative; display: block; width: 96px; height: 96px; }
      .tool img { position: absolute; inset: 0; width: 96px; height: 96px; image-rendering: pixelated; }
      .tool.mod img { top: 8px; }
      /* the tools strike against each other, and the brush paints in a circle */
      .jobs li:hover .team img:first-child { animation: strike .5s steps(5) infinite; }
      .jobs li:hover .team img:last-child { animation: strikeBack .5s steps(5) infinite; }
      .jobs li:hover .designer img:last-child { transform-origin: 40% 62%; animation: paint 1.2s steps(12) infinite; }
      @keyframes strike { 50% { transform: rotate(-16deg) translate(-4px, 2px); } }
      @keyframes strikeBack { 50% { transform: rotate(16deg) translate(4px, 2px); } }
      @keyframes paint { to { transform: rotate(360deg); } }
      .jobs h3 { font-size: 2.3rem; margin: 10px 0 6px; }
      .jobs .buttons { justify-content: center; gap: 14px; margin: 12px 0 0; }
      .jobs .button { font-size: 1.35rem; padding: 7px 14px 9px; }
      .jobs + .note { margin-left: auto; margin-right: auto; text-align: center; }
      .note { margin-top: 24px; max-width: 72ch; color: var(--quiet); }

      dl { margin: 20px 4px 0; }
      dl div { display: grid; grid-template-columns: minmax(200px, 260px) 1fr; gap: 4px 24px; padding: 10px 0; }
      dl div + div { border-top: 4px dotted var(--edge); }
      dt code { color: var(--accent); font-size: 1rem; font-weight: 600; }
      dd { margin: 0; }

      .steps { counter-reset: step; }
      .steps li { counter-increment: step; padding: 18px 22px; }
      .steps li::before { content: counter(step); display: block; font: 400 3rem/1 var(--pixel); color: var(--accent); margin-bottom: 4px; }

      footer { margin-top: 60px; }
      .ground { height: 120px; background: var(--ground) repeat-x bottom center / 960px 120px; image-rendering: pixelated; }
      .soil { background: var(--soil); color: #fff; padding: 18px max(20px, calc((100vw - 1160px) / 2)) 34px; font-size: .95rem; }
      .soil a { color: #fff; margin-right: 18px; }

      @media (max-width: 900px) {
        header { padding: 8px 10px 0; }
        .bar { flex-wrap: wrap; padding: 6px 10px; }
        .brand { font-size: 1.9rem; margin-right: auto; }
        .brand img { width: 36px; height: 36px; }
        nav { order: 5; width: 100%; margin: 0; overflow-x: auto; }
        nav a { font-size: 1.25rem; padding: 6px 8px; }
        html { scroll-padding-top: 138px; }
        .about { grid-template-columns: minmax(0, 1fr); }
        .hero { grid-template-columns: minmax(0, 1fr); gap: 20px; padding-top: 24px; }
        .pitch { padding-top: 0; }
        section { padding: 36px 0; }
        .drops { gap: 14px; }
        .drop summary { min-height: 72px; padding: 6px 34px 6px 10px; font-size: 1.25rem; }
        .drop summary::after { right: 14px; }
        .now { gap: 8px; }
        .now > img { height: 30px; }
        .now .mini { display: none; }
        .picks, .picks.decos { grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 14px; padding: 14px; }
        .picks label { font-size: 1.15rem; }
        .crewRanks > div { padding: 18px 4px 10px; }
        .crewRanks > div > img { height: 36px; }
        .crewRanks ul { gap: 14px; }
        .crewRanks .face, .crewRanks .free i { width: 88px; height: 88px; }
        .crew { padding: 26px 12px 28px; }
        .badges { grid-template-columns: minmax(0, 1fr); }
        .emojis { grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 14px; }
        .ranks li { grid-template-columns: 122px 1fr; gap: 16px; }
        .ranks img { height: 30px; }
        dl div { grid-template-columns: minmax(0, 1fr); }
        .strip { align-items: flex-start; gap: 16px; padding: 20px 18px; }
        .strip img { width: 64px; height: 64px; }
        .picks .mini { width: 60px; height: 60px; }
        .picks .mini img { left: 11px; top: 11px; width: 38px; height: 38px; }
        .picks label > img { height: 44px; }
        .sun { right: -30px; }
        .mote:nth-of-type(2n) { display: none; }
      }
      @media (prefers-reduced-motion: reduce) {
        html { scroll-behavior: auto; }
        .cloud, .moves, .sun, .jobs li:hover .tool img { animation: none; }
        .cloud { transform: translateX(calc(var(--stop) * 1vw)); }
        .mote { display: none; }
      }
      """;

  private SiteStyle() {
  }

  /** Every cloud has its own height, size, and speed. */
  private static String clouds() {
    int[][] clouds = {{9, 100, 95}, {22, 64, 140}, {38, 120, 80}, {52, 72, 125}, {66, 96, 105}, {80, 60, 150}, {90, 110, 88}};
    StringBuilder css = new StringBuilder();
    for (int i = 0; i < clouds.length; i++) {
      int width = 176 * clouds[i][1] / 100;
      css.append(line(".cloud:nth-of-type(%d) { top: %dvh; width: %dpx; height: %dpx; animation-duration: %ds; animation-delay: -%ds; --stop: %d;%s }",
          i + 1, clouds[i][0], width, width * 10 / 24, clouds[i][2], clouds[i][2] * (i * 3 % 7) / 7, i * 13 % 90, i % 2 == 0 ? "" : " background-image: url(\"img/site-cloud-small.png\");"));
    }
    return css.toString();
  }

  private static String motes() {
    StringBuilder css = new StringBuilder(".mote { top: 0; animation: var(--motion) 14s linear infinite; background-image: var(--mote); width: var(--mote-width); height: var(--mote-height); }\n");
    for (int i = 0; i < 16; i++) {
      // The places are spread evenly, but not in order. Bees use the height, and everything else the width.
      css.append(line(".mote:nth-of-type(%d) { --place: %d; --height: %d; animation-duration: calc(%ds * var(--speed, 1)); animation-delay: -%ds; }", 8 + i, (i * 37 + 11) % 97, (i * 61 + 7) % 90, 11 + i * 5 % 9, i * 7 % 19));
    }
    return css.toString();
  }

  private static String themes() {
    StringBuilder css = new StringBuilder();
    for (Theme theme : THEMES) {
      boolean first = theme.frame.equals("mossy-forest");
      String body = first ? ":root" : "body:has(#frame-" + theme.frame + ":checked)";
      css.append(line("%s { --sky: %s; --edge: %s; --accent: %s; --dark: %s; --mote: url(\"img/site-%s.png\"); --mote-width: %dpx; --mote-height: %dpx; --motion: %s; --speed: %s; --hills: url(\"img/site-hills-%s.png\"); --trees: url(\"img/site-trees-%s.png\"); --ground: url(\"img/site-ground-%s.png\"); --soil: %s; }",
          body, theme.sky, theme.edge, theme.accent, theme.dark, theme.mote, theme.moteWidth * 4, theme.moteHeight * 4, theme.motion, theme.motion.equals("shine") ? ".3" : theme.motion.equals("fly") ? "1.7" : "1",
          theme.plant, theme.plant, theme.frame, theme.soil));
      if (!theme.motion.equals("fall")) {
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

  /** Where the decoration sits on the card, and which frame and decoration are visible. */
  private static String places() {
    StringBuilder css = new StringBuilder(line(".card i { left: %.3f%%; top: %.3f%%; width: %.3f%%; height: %.3f%%; }",
        DECORATION_X / CARD_WIDTH * 100, DECORATION_Y / CARD_HEIGHT * 100, DECORATION_SIZE / CARD_WIDTH * 100, DECORATION_SIZE / CARD_HEIGHT * 100));
    for (Catalog catalog : Catalog.values()) {
      String kind = catalog == Catalog.FRAMES ? "frame" : "deco";
      for (ShopItem item : catalog.items()) {
        String id = kind + "-" + item.id().replace('_', '-');
        css.append(line("#%s:checked ~ .card .%s { opacity: 1; }", id, id));
        css.append(line("#%s:checked ~ .drops .now-%s { display: flex; }", id, id));
        css.append(line("#%s:checked ~ .drops label[for=%s] { box-shadow: 0 -4px 0 0 var(--accent), 0 4px 0 0 var(--accent), 4px 0 0 0 var(--accent), -4px 0 0 0 var(--accent); background: var(--sky); }", id, id));
        css.append(line("#%s:focus-visible ~ .drops label[for=%s] { outline: 3px solid var(--dark); outline-offset: 6px; }", id, id));
      }
    }
    return css.toString();
  }

  private static String line(String text, Object... values) {
    return String.format(Locale.ROOT, text, values) + "\n";
  }
}
