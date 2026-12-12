import { Router } from "express";
import { GetCategoryCatalogUseCase } from "../../application/GetCategoryCatalogUseCase";
import { GetHomeCatalogUseCase } from "../../application/GetHomeCatalogUseCase";
import { GetProductDetailsUseCase } from "../../application/GetProductDetailsUseCase";
import { SearchProductsUseCase } from "../../application/SearchProductsUseCase";
import { asyncHandler } from "../middleware/errorHandler";
import {
  CategoryParamSchema,
  ProductIdParamSchema,
  SearchQuerySchema,
} from "../schema/catalogSchemas";

export interface CatalogRouteDependencies {
  readonly getHomeCatalog: GetHomeCatalogUseCase;
  readonly getCategoryCatalog: GetCategoryCatalogUseCase;
  readonly searchProducts: SearchProductsUseCase;
  readonly getProductDetails: GetProductDetailsUseCase;
}

export function createCatalogRouter(deps: CatalogRouteDependencies): Router {
  const router = Router();

  router.get(
    "/home",
    asyncHandler(async (_req, res) => {
      const homeCatalog = await deps.getHomeCatalog.execute();
      res.json(homeCatalog);
    }),
  );

  router.get(
    "/categories/:category",
    asyncHandler(async (req, res) => {
      const { category } = CategoryParamSchema.parse(req.params);
      const result = await deps.getCategoryCatalog.execute(category);
      res.json(result);
    }),
  );

  router.get(
    "/search",
    asyncHandler(async (req, res) => {
      const { q } = SearchQuerySchema.parse(req.query);
      const products = await deps.searchProducts.execute(q);
      res.json({ query: q, products });
    }),
  );

  router.get(
    "/products/:id",
    asyncHandler(async (req, res) => {
      const { id } = ProductIdParamSchema.parse(req.params);
      const product = await deps.getProductDetails.execute(id);
      res.json(product);
    }),
  );

  return router;
}
