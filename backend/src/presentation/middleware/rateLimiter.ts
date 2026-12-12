import { RequestHandler } from "express";

export interface RateLimitOptions {
  readonly windowMs: number;
  readonly maxRequests: number;
  readonly message?: string;
}

interface ClientWindow {
  count: number;
  resetAt: number;
}

/**
 * Lightweight in-memory fixed-window rate limiter to protect public endpoints
 * (especially POST /api/enquiries) from abuse without external Redis dependencies.
 */
export function createRateLimiter(options: RateLimitOptions): RequestHandler {
  const clients = new Map<string, ClientWindow>();

  return (req, res, next) => {
    const key = req.ip || req.socket.remoteAddress || "unknown";
    const now = Date.now();
    const existing = clients.get(key);

    if (!existing || now >= existing.resetAt) {
      clients.set(key, { count: 1, resetAt: now + options.windowMs });
      res.setHeader("X-RateLimit-Limit", String(options.maxRequests));
      res.setHeader("X-RateLimit-Remaining", String(options.maxRequests - 1));
      next();
      return;
    }

    if (existing.count >= options.maxRequests) {
      const retryAfterSeconds = Math.max(1, Math.ceil((existing.resetAt - now) / 1000));
      res.setHeader("Retry-After", String(retryAfterSeconds));
      res.setHeader("X-RateLimit-Limit", String(options.maxRequests));
      res.setHeader("X-RateLimit-Remaining", "0");
      res.status(429).json({
        error: {
          code: "RATE_LIMIT_EXCEEDED",
          message: options.message ?? "Too many requests. Please try again shortly.",
        },
      });
      return;
    }

    existing.count += 1;
    res.setHeader("X-RateLimit-Limit", String(options.maxRequests));
    res.setHeader("X-RateLimit-Remaining", String(options.maxRequests - existing.count));
    next();
  };
}
