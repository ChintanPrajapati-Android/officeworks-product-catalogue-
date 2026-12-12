import { Product } from "../model/Product";

/**
 * Outbound port decoupling catalog use cases from any specific upstream product source
 * (Fake Store API today, internal PIM / PostgreSQL / Shopify tomorrow).
 */
export interface ProductCatalogPort {
  getAllProducts(): Promise<readonly Product[]>;
  getProductById(id: number): Promise<Product | null>;
  getCategories(): Promise<readonly string[]>;
  getProductsByCategory(category: string): Promise<readonly Product[]>;
}
