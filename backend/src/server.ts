import { buildApplication } from "./container";
import { loadConfig } from "./infrastructure/config/env";

const config = loadConfig();
const app = buildApplication(config);

const server = app.listen(config.PORT, () => {
  console.info(
    `Product Catalogue API listening on port ${config.PORT} (catalog=${config.PRODUCT_SOURCE_PROVIDER}, email=${config.EMAIL_PROVIDER})`,
  );
});

function shutdown(signal: string): void {
  console.info(`Received ${signal}, shutting down HTTP server...`);
  server.close(() => {
    process.exit(0);
  });
}

process.on("SIGTERM", () => shutdown("SIGTERM"));
process.on("SIGINT", () => shutdown("SIGINT"));
