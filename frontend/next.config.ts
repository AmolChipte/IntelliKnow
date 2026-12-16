import type { NextConfig } from "next";

// "standalone" makes a small build for Docker
const nextConfig: NextConfig = {
  output: "standalone",
};

export default nextConfig;
