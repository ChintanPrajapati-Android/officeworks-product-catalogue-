import request from "supertest";
import { describe, expect, it } from "vitest";
import { createApp } from "../src/app";
import { GetCategoryCatalogUseCase } from "../src/application/GetCategoryCatalogUseCase";
import { GetHomeCatalogUseCase } from "../src/application/GetHomeCatalogUseCase";
import { GetProductDetailsUseCase } from "../src/application/GetProductDetailsUseCase";
import { SearchProductsUseCase } from "../src/application/SearchProductsUseCase";
import { SubmitEnquiryUseCase } from "../src/application/SubmitEnquiryUseCase";
import { InMemoryCatalogPort, RecordingEmailSender } from "./fakes";

function createTestServer() {
  const catalogPort = new InMemoryCatalogPort();
  const emailSender = new RecordingEmailSender();

  const app = createApp({
    corsOrigin: "*",
    getHomeCatalog: new GetHomeCatalogUseCase(catalogPort, 5),
    getCategoryCatalog: new GetCategoryCatalogUseCase(catalogPort, 2),
    searchProducts: new SearchProductsUseCase(catalogPort),
    getProductDetails: new GetProductDetailsUseCase(catalogPort),
    submitEnquiry: new SubmitEnquiryUseCase(catalogPort, emailSender),
  });

  return { app, emailSender };
}

describe("HTTP API critical paths", () => {
  it("GET /health returns ok", async () => {
    const { app } = createTestServer();
    const res = await request(app).get("/health");
    expect(res.status).toBe(200);
    expect(res.body).toEqual({ status: "ok" });
  });

  it("GET /api/catalog/home returns 5 featured products and categories", async () => {
    const { app } = createTestServer();
    const res = await request(app).get("/api/catalog/home");

    expect(res.status).toBe(200);
    expect(res.body.featuredTopRated).toHaveLength(5);
    expect(res.body.categories).toContain("men's clothing");
  });

  it("GET /api/catalog/categories/:category handles URL-encoded categories", async () => {
    const { app } = createTestServer();
    const res = await request(app).get("/api/catalog/categories/men's%20clothing");

    expect(res.status).toBe(200);
    expect(res.body.category).toBe("men's clothing");
    expect(res.body.topRated).toHaveLength(1);
    expect(res.body.additional).toHaveLength(0);
  });

  it("GET /api/catalog/search filters products and validates empty queries", async () => {
    const { app } = createTestServer();

    const valid = await request(app).get("/api/catalog/search").query({ q: "keyboard" });
    expect(valid.status).toBe(200);
    expect(valid.body.products).toHaveLength(1);
    expect(valid.body.products[0].id).toBe(2);

    const invalid = await request(app).get("/api/catalog/search").query({ q: "   " });
    expect(invalid.status).toBe(400);
    expect(invalid.body.error.code).toBe("VALIDATION_ERROR");
  });

  it("GET /api/catalog/products/:id returns 404 when product does not exist", async () => {
    const { app } = createTestServer();
    const res = await request(app).get("/api/catalog/products/9999");

    expect(res.status).toBe(404);
    expect(res.body.error.code).toBe("PRODUCT_NOT_FOUND");
  });

  it("POST /api/enquiries validates input and sends sales email", async () => {
    const { app, emailSender } = createTestServer();

    const badRes = await request(app).post("/api/enquiries").send({
      productId: 1,
      customerName: "A",
      customerEmail: "not-an-email",
      message: "hi",
    });
    expect(badRes.status).toBe(400);
    expect(badRes.body.error.code).toBe("VALIDATION_ERROR");

    const okRes = await request(app).post("/api/enquiries").send({
      productId: 1,
      customerName: "Alex Taylor",
      customerEmail: "alex@example.com",
      message: "Please confirm stock availability.",
    });
    expect(okRes.status).toBe(201);
    expect(okRes.headers["cache-control"]).toBe("no-store");
    expect(okRes.body.message).toContain("Thank you");
    expect(emailSender.sentEmails).toHaveLength(1);
  });

  it("applies security headers and rate limiting on POST /api/enquiries", async () => {
    const catalogPort = new InMemoryCatalogPort();
    const emailSender = new RecordingEmailSender();
    const app = createApp({
      corsOrigin: "*",
      getHomeCatalog: new GetHomeCatalogUseCase(catalogPort, 5),
      getCategoryCatalog: new GetCategoryCatalogUseCase(catalogPort, 2),
      searchProducts: new SearchProductsUseCase(catalogPort),
      getProductDetails: new GetProductDetailsUseCase(catalogPort),
      submitEnquiry: new SubmitEnquiryUseCase(catalogPort, emailSender),
      enquiryRateLimitMax: 2,
    });

    const payload = {
      productId: 1,
      customerName: "Alex Taylor",
      customerEmail: "alex@example.com",
      message: "Checking rate limit behavior.",
    };

    const first = await request(app).post("/api/enquiries").send(payload);
    expect(first.status).toBe(201);
    expect(first.headers["x-powered-by"]).toBeUndefined();
    expect(first.headers["x-content-type-options"]).toBe("nosniff");

    const second = await request(app).post("/api/enquiries").send(payload);
    expect(second.status).toBe(201);

    const third = await request(app).post("/api/enquiries").send(payload);
    expect(third.status).toBe(429);
    expect(third.body.error.code).toBe("RATE_LIMIT_EXCEEDED");
  });
});
