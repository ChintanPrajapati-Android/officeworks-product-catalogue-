import { ProductNotFoundError } from "../domain/error/DomainError";
import { Product } from "../domain/model/Product";
import { ProductCatalogPort } from "../domain/port/ProductCatalogPort";

export class GetProductDetailsUseCase {
  constructor(private readonly catalogPort: ProductCatalogPort) {}

  async execute(productId: number): Promise<Product> {
    const product = await this.catalogPort.getProductById(productId);
    if (!product) {
      throw new ProductNotFoundError(productId);
    }
    return product;
  }
}
