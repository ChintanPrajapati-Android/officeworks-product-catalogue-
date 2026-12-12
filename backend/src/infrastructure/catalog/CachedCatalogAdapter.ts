import { Product } from "../../domain/model/Product";
import { ProductCatalogPort } from "../../domain/port/ProductCatalogPort";

interface CacheEntry<T> {
  readonly value: T;
  readonly expiresAt: number;
}

/**
 * Decorator adding short-lived in-memory caching around any ProductCatalogPort.
 * Keeps search and category queries fast while shielding against upstream rate limits.
 */
export class CachedCatalogAdapter implements ProductCatalogPort {
  private readonly ttlMs: number;
  private allProductsCache: CacheEntry<readonly Product[]> | null = null;
  private categoriesCache: CacheEntry<readonly string[]> | null = null;

  constructor(
    private readonly delegate: ProductCatalogPort,
    ttlSeconds: number,
  ) {
    this.ttlMs = ttlSeconds * 1000;
  }

  async getAllProducts(): Promise<readonly Product[]> {
    if (this.ttlMs > 0 && this.isValid(this.allProductsCache)) {
      return this.allProductsCache.value;
    }

    const products = await this.delegate.getAllProducts();
    if (this.ttlMs > 0) {
      this.allProductsCache = { value: products, expiresAt: Date.now() + this.ttlMs };
    }
    return products;
  }

  async getProductById(id: number): Promise<Product | null> {
    if (this.ttlMs > 0 && this.isValid(this.allProductsCache)) {
      const cachedMatch = this.allProductsCache.value.find((item) => item.id === id);
      if (cachedMatch) {
        return cachedMatch;
      }
    }
    return this.delegate.getProductById(id);
  }

  async getCategories(): Promise<readonly string[]> {
    if (this.ttlMs > 0 && this.isValid(this.categoriesCache)) {
      return this.categoriesCache.value;
    }

    const categories = await this.delegate.getCategories();
    if (this.ttlMs > 0) {
      this.categoriesCache = { value: categories, expiresAt: Date.now() + this.ttlMs };
    }
    return categories;
  }

  async getProductsByCategory(category: string): Promise<readonly Product[]> {
    if (this.ttlMs > 0 && this.isValid(this.allProductsCache)) {
      return this.allProductsCache.value.filter(
        (item) => item.category.toLowerCase() === category.toLowerCase(),
      );
    }
    return this.delegate.getProductsByCategory(category);
  }

  private isValid<T>(entry: CacheEntry<T> | null): entry is CacheEntry<T> {
    return entry !== null && Date.now() < entry.expiresAt;
  }
}
