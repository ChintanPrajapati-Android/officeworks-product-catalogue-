import { InvalidQueryError } from "../domain/error/DomainError";
import { Product } from "../domain/model/Product";
import { ProductCatalogPort } from "../domain/port/ProductCatalogPort";
import { sortProductsByTopRated } from "./ratingSort";

export class SearchProductsUseCase {
  constructor(private readonly catalogPort: ProductCatalogPort) {}

  async execute(rawQuery: string): Promise<readonly Product[]> {
    const query = rawQuery.trim().toLowerCase();
    if (!query) {
      throw new InvalidQueryError("Search term must not be empty.");
    }

    const products = await this.catalogPort.getAllProducts();
    const matches = products.filter(
      (product) =>
        product.title.toLowerCase().includes(query) ||
        product.description.toLowerCase().includes(query) ||
        product.category.toLowerCase().includes(query),
    );

    return sortProductsByTopRated(matches);
  }
}
