import { loadConfig } from "./config.js";
import { createApp } from "./app.js";

const config = loadConfig();
const { app, db } = createApp(config);

const server = app.listen(config.port, config.host, () => {
  console.log(`Profiles backend listening on http://${config.host}:${config.port}`);
});

function shutdown(signal: string): void {
  console.log(`Received ${signal}, closing Profiles backend`);
  server.close(() => {
    db.close();
    process.exit(0);
  });
}

process.on("SIGINT", () => shutdown("SIGINT"));
process.on("SIGTERM", () => shutdown("SIGTERM"));
