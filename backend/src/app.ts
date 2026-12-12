import cors from "cors";
import express, { Express } from "express";
import helmet from "helmet";
import { GetCategoryCatalogUseCase } from "./application/GetCategoryCatalogUseCase";
import { GetHomeCatalogUseCase } from "./application/GetHomeCatalogUseCase";
import { GetProductDetailsUseCase } from "./application/GetProductDetailsUseCase";
import { SearchProductsUseCase } from "./application/SearchProductsUseCase";
import { SubmitEnquiryUseCase } from "./application/SubmitEnquiryUseCase";
import { errorHandler } from "./presentation/middleware/errorHandler";
import { createRateLimiter } from "./presentation/middleware/rateLimiter";
import { createCatalogRouter } from "./presentation/routes/catalogRoutes";
import { createEnquiryRouter } from "./presentation/routes/enquiryRoutes";

export interface AppDependencies {
  readonly corsOrigin: string;
  readonly getHomeCatalog: GetHomeCatalogUseCase;
  readonly getCategoryCatalog: GetCategoryCatalogUseCase;
  readonly searchProducts: SearchProductsUseCase;
  readonly getProductDetails: GetProductDetailsUseCase;
  readonly submitEnquiry: SubmitEnquiryUseCase;
  readonly enquiryRateLimitMax?: number;
}

export function createApp(deps: AppDependencies): Express {
  const app = express();

  app.disable("x-powered-by");
  app.use(helmet());
  app.use(cors({ origin: deps.corsOrigin === "*" ? true : deps.corsOrigin }));
  app.use(express.json({ limit: "32kb" }));

  const generalLimiter = createRateLimiter({
    windowMs: 60_000,
    maxRequests: 120,
  });

  const enquiryLimiter = createRateLimiter({
    windowMs: 60_000,
    maxRequests: deps.enquiryRateLimitMax ?? 10,
    message: "Too many enquiry submissions. Please wait a minute before trying again.",
  });

  app.get("/health", (_req, res) => {
    res.json({ status: "ok" });
  });

  app.use(
    "/api/catalog",
    generalLimiter,
    createCatalogRouter({
      getHomeCatalog: deps.getHomeCatalog,
      getCategoryCatalog: deps.getCategoryCatalog,
      searchProducts: deps.searchProducts,
      getProductDetails: deps.getProductDetails,
    }),
  );

  app.use(
    "/api/enquiries",
    enquiryLimiter,
    (_req, res, next) => {
      res.setHeader("Cache-Control", "no-store");
      next();
    },
    createEnquiryRouter({
      submitEnquiry: deps.submitEnquiry,
    }),
  );

  app.use((_req, res) => {
    res.status(404).json({
      error: {
        code: "ROUTE_NOT_FOUND",
        message: "Endpoint not found.",
      },
    });
  });

  app.use(errorHandler);

  return app;
}
