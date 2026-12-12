import { CategoryNotFoundError } from "../domain/error/DomainError";
import { CategoryCatalog } from "../domain/model/Product";
import { ProductCatalogPort } from "../domain/port/ProductCatalogPort";
import { sortProductsByTopRated } from "./ratingSort";

export class GetCategoryCatalogUseCase {
  constructor(
    private readonly catalogPort: ProductCatalogPort,
    private readonly topRatedLimit: number = 2,
  ) {}

  async execute(rawCategory: string): Promise<CategoryCatalog> {
    const category = rawCategory.trim();
    const products = await this.catalogPort.getProductsByCategory(category);

    if (products.length === 0) {
      throw new CategoryNotFoundError(category);
    }

    const sorted = sortProductsByTopRated(products);
    const splitIndex = Math.min(this.topRatedLimit, sorted.length);

    return {
      category,
      topRated: sorted.slice(0, splitIndex),
      additional: sorted.slice(splitIndex),
    };
  }
}
