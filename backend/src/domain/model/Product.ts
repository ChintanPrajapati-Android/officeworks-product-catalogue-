export interface ProductRating {
  readonly rate: number;
  readonly count: number;
}

export interface Product {
  readonly id: number;
  readonly title: string;
  readonly price: number;
  readonly description: string;
  readonly category: string;
  readonly imageUrl: string;
  readonly rating: ProductRating;
}

export interface HomeCatalog {
  readonly featuredTopRated: readonly Product[];
  readonly categories: readonly string[];
}

export interface CategoryCatalog {
  readonly category: string;
  readonly topRated: readonly Product[];
  readonly additional: readonly Product[];
}
