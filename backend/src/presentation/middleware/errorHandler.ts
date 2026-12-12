import { NextFunction, Request, RequestHandler, Response } from "express";
import { ZodError } from "zod";
import {
  CategoryNotFoundError,
  DomainError,
  EmailDeliveryError,
  InvalidQueryError,
  ProductNotFoundError,
  UpstreamCatalogError,
} from "../../domain/error/DomainError";

export function asyncHandler(
  handler: (req: Request, res: Response, next: NextFunction) => Promise<void>,
): RequestHandler {
  return (req, res, next) => {
    handler(req, res, next).catch(next);
  };
}

export function errorHandler(
  error: unknown,
  _req: Request,
  res: Response,
  _next: NextFunction,
): void {
  if (error instanceof ZodError) {
    res.status(400).json({
      error: {
        code: "VALIDATION_ERROR",
        message: error.issues[0]?.message ?? "Invalid request payload.",
        details: error.issues.map((issue) => ({
          field: issue.path.join("."),
          message: issue.message,
        })),
      },
    });
    return;
  }

  if (error instanceof ProductNotFoundError || error instanceof CategoryNotFoundError) {
    res.status(404).json({
      error: {
        code: error.code,
        message: error.message,
      },
    });
    return;
  }

  if (error instanceof InvalidQueryError) {
    res.status(400).json({
      error: {
        code: error.code,
        message: error.message,
      },
    });
    return;
  }

  if (error instanceof UpstreamCatalogError || error instanceof EmailDeliveryError) {
    console.error(`[${error.code}]`, error.message, error.causeError ?? "");
    res.status(502).json({
      error: {
        code: error.code,
        message: error.message,
      },
    });
    return;
  }

  if (error instanceof DomainError) {
    res.status(400).json({
      error: {
        code: error.code,
        message: error.message,
      },
    });
    return;
  }

  console.error("[INTERNAL_ERROR]", error);
  res.status(500).json({
    error: {
      code: "INTERNAL_SERVER_ERROR",
      message: "An unexpected error occurred.",
    },
  });
}
