export interface FrameDefinition {
  id: string;
  name: string;
  description: string;
  price: number;
  /** Hex color used by the client as the frame and header accent. */
  previewColor: string;
}

export const DEFAULT_FRAME_ID = "default_gray";

/**
 * Central frame catalog. Prices can be changed here without touching the database schema.
 * The LabyMod addon also ships a matching local catalog for offline preview mode.
 */
export const FRAME_CATALOG: FrameDefinition[] = [
  {
    id: "default_gray",
    name: "Standard Grau",
    description: "A plain gray card without decoration.",
    price: 0,
    previewColor: "#5C5C67",
  },
  {
    id: "stone",
    name: "Stone",
    description: "An old stone wall with ivy and a small stone cat.",
    price: 100,
    previewColor: "#7B7986",
  },
  {
    id: "honey_oak",
    name: "Honig & Blumen",
    description: "Warm oak planks with golden honey drips and wildflowers.",
    price: 2000,
    previewColor: "#C4843A",
  },
  {
    id: "cherry_blossom",
    name: "Kirschblüte",
    description: "A dark wood frame wrapped in pink cherry blossoms.",
    price: 2000,
    previewColor: "#E8A0B4",
  },
  {
    id: "starry_sky",
    name: "Sternenhimmel",
    description: "A midnight frame with white stars, small clouds, and a crescent moon.",
    price: 5000,
    previewColor: "#4A5FBF",
  },
  {
    id: "mossy_forest",
    name: "Wald & Moos",
    description: "A stone frame wrapped in moss, vines, and forest leaves.",
    price: 10000,
    previewColor: "#3E8A3A",
  },
];

const FRAME_IDS = new Set(FRAME_CATALOG.map((frame) => frame.id));

export function canonicalFrameId(id: string | null | undefined): string {
  const value = (id ?? "").trim();
  if (value === "default" || value === DEFAULT_FRAME_ID) {
    return DEFAULT_FRAME_ID;
  }
  return value;
}

export function isKnownFrame(id: string | null | undefined): boolean {
  return FRAME_IDS.has(canonicalFrameId(id));
}

export function findFrame(id: string | null | undefined): FrameDefinition | undefined {
  const canonical = canonicalFrameId(id);
  return FRAME_CATALOG.find((frame) => frame.id === canonical);
}
