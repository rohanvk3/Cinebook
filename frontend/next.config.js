module.exports = {
  devIndicators: false,
  outputFileTracingRoot: __dirname,
  turbopack: { root: __dirname },
  poweredByHeader: false,
  ...(process.env.NEXT_PUBLIC_CINEBOOK_EXPORT === "1" && {
    output: "export",
    experimental: { cpus: 2 },
  }),
  ...(process.env.CINEBOOK_STANDALONE === "1" && { output: "standalone" }),
};
