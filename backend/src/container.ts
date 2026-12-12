import { Express } from "express";
import { createApp } from "./app";
import { GetCategoryCatalogUseCase } from "./application/GetCategoryCatalogUseCase";
import { GetHomeCatalogUseCase } from "./application/GetHomeCatalogUseCase";
import { GetProductDetailsUseCase } from "./application/GetProductDetailsUseCase";
import { SearchProductsUseCase } from "./application/SearchProductsUseCase";
import { SubmitEnquiryUseCase } from "./application/SubmitEnquiryUseCase";
import { EmailSenderPort } from "./domain/port/EmailSenderPort";
import { ProductCatalogPort } from "./domain/port/ProductCatalogPort";
import { CachedCatalogAdapter } from "./infrastructure/catalog/CachedCatalogAdapter";
import { FakeStoreCatalogAdapter } from "./infrastructure/catalog/FakeStoreCatalogAdapter";
import { AppConfig } from "./infrastructure/config/env";
import { ConsoleEmailAdapter } from "./infrastructure/email/ConsoleEmailAdapter";
import { SmtpEmailAdapter } from "./infrastructure/email/SmtpEmailAdapter";

function createCatalogPort(config: AppConfig): ProductCatalogPort {
  const upstream = new FakeStoreCatalogAdapter(config.FAKE_STORE_BASE_URL);
  return new CachedCatalogAdapter(upstream, config.CATALOG_CACHE_TTL_SECONDS);
}

function createEmailSenderPort(config: AppConfig): EmailSenderPort {
  if (config.EMAIL_PROVIDER === "console") {
    return new ConsoleEmailAdapter(config.SALES_INBOX_EMAIL);
  }
  return new SmtpEmailAdapter({
    host: config.SMTP_HOST,
    port: config.SMTP_PORT,
    secure: config.SMTP_SECURE,
    fromAddress: config.EMAIL_FROM,
    salesInboxAddress: config.SALES_INBOX_EMAIL,
  });
}

export function buildApplication(config: AppConfig): Express {
  const catalogPort = createCatalogPort(config);
  const emailSender = createEmailSenderPort(config);

  return createApp({
    corsOrigin: config.CORS_ORIGIN,
    getHomeCatalog: new GetHomeCatalogUseCase(catalogPort, config.HOME_TOP_RATED_COUNT),
    getCategoryCatalog: new GetCategoryCatalogUseCase(catalogPort, config.CATEGORY_TOP_RATED_COUNT),
    searchProducts: new SearchProductsUseCase(catalogPort),
    getProductDetails: new GetProductDetailsUseCase(catalogPort),
    submitEnquiry: new SubmitEnquiryUseCase(catalogPort, emailSender),
  });
}
