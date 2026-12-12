import { HomeCatalog } from "../domain/model/Product";
import { ProductCatalogPort } from "../domain/port/ProductCatalogPort";
import { sortProductsByTopRated } from "./ratingSort";

export class GetHomeCatalogUseCase {
  constructor(
    private readonly catalogPort: ProductCatalogPort,
    private readonly featuredLimit: number = 5,
  ) {}

  async execute(): Promise<HomeCatalog> {
    const [products, categories] = await Promise.all([
      this.catalogPort.getAllProducts(),
      this.catalogPort.getCategories(),
    ]);

    const featuredTopRated = sortProductsByTopRated(products).slice(0, this.featuredLimit);

    return {
      featuredTopRated,
      categories,
    };
  }
}
