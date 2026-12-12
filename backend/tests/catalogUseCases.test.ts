import { describe, expect, it } from "vitest";
import { GetCategoryCatalogUseCase } from "../src/application/GetCategoryCatalogUseCase";
import { GetHomeCatalogUseCase } from "../src/application/GetHomeCatalogUseCase";
import { GetProductDetailsUseCase } from "../src/application/GetProductDetailsUseCase";
import { SearchProductsUseCase } from "../src/application/SearchProductsUseCase";
import { SubmitEnquiryUseCase } from "../src/application/SubmitEnquiryUseCase";
import {
  CategoryNotFoundError,
  InvalidQueryError,
  ProductNotFoundError,
} from "../src/domain/error/DomainError";
import { InMemoryCatalogPort, RecordingEmailSender } from "./fakes";

describe("Catalog & Enquiry UseCases", () => {
  it("returns exactly 5 featured top-rated products ordered by rating", async () => {
    const useCase = new GetHomeCatalogUseCase(new InMemoryCatalogPort(), 5);
    const result = await useCase.execute();

    expect(result.featuredTopRated).toHaveLength(5);
    expect(result.featuredTopRated.map((p) => p.id)).toEqual([4, 1, 2, 5, 6]);
    expect(result.categories).toEqual(["electronics", "jewelery", "men's clothing", "home office"]);
  });

  it("splits category products into topRated and additional", async () => {
    const useCase = new GetCategoryCatalogUseCase(new InMemoryCatalogPort(), 2);
    const result = await useCase.execute("electronics");

    expect(result.category).toBe("electronics");
    expect(result.topRated.map((p) => p.id)).toEqual([1, 2]);
    expect(result.additional.map((p) => p.id)).toEqual([3]);
  });

  it("throws CategoryNotFoundError when category has no products", async () => {
    const useCase = new GetCategoryCatalogUseCase(new InMemoryCatalogPort(), 2);
    await expect(useCase.execute("nonexistent")).rejects.toBeInstanceOf(CategoryNotFoundError);
  });

  it("searches across title, description, and category case-insensitively", async () => {
    const useCase = new SearchProductsUseCase(new InMemoryCatalogPort());

    const wirelessMatches = await useCase.execute("WIRELESS");
    expect(wirelessMatches.map((p) => p.id)).toEqual([1]);

    const officeMatches = await useCase.execute("office");
    expect(officeMatches.map((p) => p.id)).toEqual([2, 6, 7]);
  });

  it("rejects empty search terms", async () => {
    const useCase = new SearchProductsUseCase(new InMemoryCatalogPort());
    await expect(useCase.execute("   ")).rejects.toBeInstanceOf(InvalidQueryError);
  });

  it("returns product details or throws ProductNotFoundError", async () => {
    const useCase = new GetProductDetailsUseCase(new InMemoryCatalogPort());
    const found = await useCase.execute(5);
    expect(found.title).toBe("Canvas Laptop Backpack");

    await expect(useCase.execute(999)).rejects.toBeInstanceOf(ProductNotFoundError);
  });

  it("dispatches enquiry email with product metadata and returns confirmation", async () => {
    const emailSender = new RecordingEmailSender();
    const useCase = new SubmitEnquiryUseCase(new InMemoryCatalogPort(), emailSender);

    const confirmation = await useCase.execute({
      productId: 1,
      customerName: "Jane Doe",
      customerEmail: "jane@example.com",
      customerPhone: "0400123456",
      message: "Do you offer bulk discounts for 20 units?",
    });

    expect(confirmation.productId).toBe(1);
    expect(confirmation.message).toContain("Thank you");
    expect(emailSender.sentEmails).toHaveLength(1);
    expect(emailSender.sentEmails[0]).toMatchObject({
      productId: 1,
      productTitle: "Ergonomic Wireless Mouse",
      customerName: "Jane Doe",
      customerEmail: "jane@example.com",
    });
  });
});
