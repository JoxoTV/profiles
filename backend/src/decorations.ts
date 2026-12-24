export interface DecorationDefinition {
  id: string;
  name: string;
  price: number;
}

export const NO_DECORATION = "none";

/** Animated decorations around the player head. DecorationCatalog.java in the addon has the same list. */
export const DECORATION_CATALOG: DecorationDefinition[] = [
  { id: NO_DECORATION, name: "Ohne Deko", price: 0 },
  { id: "leaves", name: "Dschungel", price: 500 },
  { id: "autumn", name: "Herbstlaub", price: 1000 },
  { id: "water", name: "Wasserring", price: 2500 },
  { id: "clouds", name: "Sternwolken", price: 5000 },
  { id: "terrarium", name: "Terrarium", price: 7500 },
];

export function findDecoration(id: string | null | undefined): DecorationDefinition | undefined {
  const wanted = (id ?? "").trim();
  return DECORATION_CATALOG.find((decoration) => decoration.id === wanted);
}

/** Unknown and missing ids count as no decoration. */
export function canonicalDecorationId(id: string | null | undefined): string {
  return findDecoration(id)?.id ?? NO_DECORATION;
}
