import dotenv from "dotenv";
import path from "node:path";
import { z } from "zod";

// Load root .env if present; harmless in Docker where env vars are injected directly.
dotenv.config({ path: path.resolve(process.cwd(), "../.env") });
dotenv.config();

const EnvSchema = z.object({
  PORT: z.coerce.number().int().positive().default(3000),
  NODE_ENV: z.enum(["development", "test", "production"]).default("development"),
  CORS_ORIGIN: z.string().default("*"),
  PRODUCT_SOURCE_PROVIDER: z.enum(["fakestore"]).default("fakestore"),
  FAKE_STORE_BASE_URL: z.string().url().default("https://fakestoreapi.com"),
  CATALOG_CACHE_TTL_SECONDS: z.coerce.number().int().nonnegative().default(300),
  HOME_TOP_RATED_COUNT: z.coerce.number().int().positive().max(20).default(5),
  CATEGORY_TOP_RATED_COUNT: z.coerce.number().int().positive().max(20).default(2),
  EMAIL_PROVIDER: z.enum(["smtp", "console"]).default("smtp"),
  SMTP_HOST: z.string().default("localhost"),
  SMTP_PORT: z.coerce.number().int().positive().default(1025),
  SMTP_SECURE: z
    .string()
    .default("false")
    .transform((value) => value.toLowerCase() === "true"),
  SALES_INBOX_EMAIL: z.string().email().default("sales@catalogue.local"),
  EMAIL_FROM: z.string().email().default("noreply@catalogue.local"),
});

export type AppConfig = z.infer<typeof EnvSchema>;

export function loadConfig(rawEnv: NodeJS.ProcessEnv = process.env): AppConfig {
  return EnvSchema.parse(rawEnv);
}
