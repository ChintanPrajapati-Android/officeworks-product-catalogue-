export abstract class DomainError extends Error {
  abstract readonly code: string;

  protected constructor(message: string) {
    super(message);
    this.name = new.target.name;
  }
}

export class ProductNotFoundError extends DomainError {
  readonly code = "PRODUCT_NOT_FOUND";

  constructor(productId: number) {
    super(`Product with id ${productId} was not found.`);
  }
}

export class CategoryNotFoundError extends DomainError {
  readonly code = "CATEGORY_NOT_FOUND";

  constructor(category: string) {
    super(`Category "${category}" was not found.`);
  }
}

export class InvalidQueryError extends DomainError {
  readonly code = "INVALID_QUERY";

  constructor(message: string) {
    super(message);
  }
}

export class UpstreamCatalogError extends DomainError {
  readonly code = "UPSTREAM_CATALOG_ERROR";

  constructor(message: string, public readonly causeError?: unknown) {
    super(message);
  }
}

export class EmailDeliveryError extends DomainError {
  readonly code = "EMAIL_DELIVERY_ERROR";

  constructor(message: string, public readonly causeError?: unknown) {
    super(message);
  }
}
