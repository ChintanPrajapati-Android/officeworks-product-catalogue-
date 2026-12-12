import { z } from "zod";
import { UpstreamCatalogError } from "../../domain/error/DomainError";
import { Product } from "../../domain/model/Product";
import { ProductCatalogPort } from "../../domain/port/ProductCatalogPort";

const FakeStoreProductSchema = z.object({
  id: z.number().int().positive(),
  title: z.string(),
  price: z.number(),
  description: z.string(),
  category: z.string(),
  image: z.string().url(),
  rating: z
    .object({
      rate: z.number().default(0),
      count: z.number().int().nonnegative().default(0),
    })
    .optional()
    .default({ rate: 0, count: 0 }),
});

type FakeStoreProductDto = z.infer<typeof FakeStoreProductSchema>;

function toDomainProduct(dto: FakeStoreProductDto): Product {
  return {
    id: dto.id,
    title: dto.title,
    price: dto.price,
    description: dto.description,
    category: dto.category,
    imageUrl: dto.image,
    rating: {
      rate: dto.rating.rate,
      count: dto.rating.count,
    },
  };
}

export class FakeStoreCatalogAdapter implements ProductCatalogPort {
  private readonly baseUrl: string;

  constructor(
    baseUrl: string,
    private readonly timeoutMs: number = 8000,
  ) {
    this.baseUrl = baseUrl.replace(/\/+$/, "");
  }

  async getAllProducts(): Promise<readonly Product[]> {
    const raw = await this.fetchJson("/products");
    const parsed = z.array(FakeStoreProductSchema).safeParse(raw);
    if (!parsed.success) {
      throw new UpstreamCatalogError("Invalid product list payload from Fake Store API.", parsed.error);
    }
    return parsed.data.map(toDomainProduct);
  }

  async getProductById(id: number): Promise<Product | null> {
    const raw = await this.fetchJson(`/products/${id}`, { allowEmpty: true });
    if (raw === null) {
      return null;
    }
    const parsed = FakeStoreProductSchema.safeParse(raw);
    if (!parsed.success) {
      throw new UpstreamCatalogError(`Invalid product payload for id ${id}.`, parsed.error);
    }
    return toDomainProduct(parsed.data);
  }

  async getCategories(): Promise<readonly string[]> {
    const raw = await this.fetchJson("/products/categories");
    const parsed = z.array(z.string()).safeParse(raw);
    if (!parsed.success) {
      throw new UpstreamCatalogError("Invalid category list payload from Fake Store API.", parsed.error);
    }
    return parsed.data;
  }

  async getProductsByCategory(category: string): Promise<readonly Product[]> {
    const raw = await this.fetchJson(`/products/category/${encodeURIComponent(category)}`);
    const parsed = z.array(FakeStoreProductSchema).safeParse(raw);
    if (!parsed.success) {
      throw new UpstreamCatalogError(
        `Invalid category products payload for "${category}".`,
        parsed.error,
      );
    }
    return parsed.data.map(toDomainProduct);
  }

  private async fetchJson(path: string, options?: { allowEmpty?: boolean }): Promise<unknown> {
    const url = `${this.baseUrl}${path}`;
    let response: Response;

    try {
      response = await fetch(url, {
        headers: { Accept: "application/json" },
        signal: AbortSignal.timeout(this.timeoutMs),
      });
    } catch (error) {
      throw new UpstreamCatalogError(`Failed to reach product source at ${path}.`, error);
    }

    if (response.status === 404 && options?.allowEmpty) {
      return null;
    }

    if (!response.ok) {
      throw new UpstreamCatalogError(`Product source returned HTTP ${response.status} for ${path}.`);
    }

    // Fake Store returns an empty body with HTTP 200 for unknown product IDs.
    const text = await response.text();
    if (!text.trim()) {
      return options?.allowEmpty ? null : [];
    }

    try {
      const parsed: unknown = JSON.parse(text);
      if (parsed === null && options?.allowEmpty) {
        return null;
      }
      return parsed;
    } catch (error) {
      throw new UpstreamCatalogError(`Malformed JSON response from product source for ${path}.`, error);
    }
  }
}
