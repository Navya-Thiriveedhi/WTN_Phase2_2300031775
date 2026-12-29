import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// Vite config (runs on port 5173)
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    allowedHosts: [".trycloudflare.com"],
    proxy: {
      "/api": {
        target: "http://localhost:8090",
        changeOrigin: true
      }
    }
  }
});
