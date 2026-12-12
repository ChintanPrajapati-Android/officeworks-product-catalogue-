import { Product } from "../domain/model/Product";

/**
 * Deterministic top-rated ranking:
 * 1. Higher average rating first
 * 2. Higher review count breaks ties
 * 3. Lower product id provides stable ordering
 */
export function sortProductsByTopRated(products: readonly Product[]): Product[] {
  return [...products].sort((a, b) => {
    if (b.rating.rate !== a.rating.rate) {
      return b.rating.rate - a.rating.rate;
    }
    if (b.rating.count !== a.rating.count) {
      return b.rating.count - a.rating.count;
    }
    return a.id - b.id;
  });
}
