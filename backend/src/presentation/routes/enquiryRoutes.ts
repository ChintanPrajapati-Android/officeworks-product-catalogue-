import { Router } from "express";
import { SubmitEnquiryUseCase } from "../../application/SubmitEnquiryUseCase";
import { asyncHandler } from "../middleware/errorHandler";
import { SubmitEnquiryBodySchema } from "../schema/catalogSchemas";

export interface EnquiryRouteDependencies {
  readonly submitEnquiry: SubmitEnquiryUseCase;
}

export function createEnquiryRouter(deps: EnquiryRouteDependencies): Router {
  const router = Router();

  router.post(
    "/",
    asyncHandler(async (req, res) => {
      const body = SubmitEnquiryBodySchema.parse(req.body);
      const confirmation = await deps.submitEnquiry.execute(body);
      res.status(201).json(confirmation);
    }),
  );

  return router;
}
