export interface FrameDefinition {
  id: string;
  name: string;
  description: string;
  price: number;
  /** Hex color used by the client as the frame and header accent. */
  previewColor: string;
}

/**
 * Central frame catalog. Prices can be changed here without touching the database schema.
 * The LabyMod addon also ships a matching local catalog for offline preview mode.
 */
export const FRAME_CATALOG: FrameDefinition[] = [
  {
    id: "default_gray",
    name: "Standard Grau",
    description: "A clean classic Minecraft gray card.",
    price: 0,
    previewColor: "#C6C6C6",
  },
  {
    id: "mossy_forest",
    name: "Wald & Moos",
    description: "A stone frame wrapped in moss, vines, and forest leaves.",
    price: 40,
    previewColor: "#3E8A3A",
  },
  {
    id: "honey_oak",
    name: "Honig & Bienen",
    description: "Warm oak planks with golden portrait trim, hives, bees, and honeycomb.",
    price: 50,
    previewColor: "#C4843A",
  },
];

export function canonicalFrameId(id: string): string {
  if (id === "default" || id === "default_gray") {
    return "default_gray";
  }
  return id;
}

export function findFrame(id: string): FrameDefinition | undefined {
  const canonical = canonicalFrameId(id);
  for (const frame of FRAME_CATALOG) {
    if (frame.id === canonical) {
      return frame;
    }
  }
  return undefined;
}
