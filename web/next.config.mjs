export default {
  output: 'standalone',
  serverExternalPackages: ['pg', '@node-rs/argon2'],
  experimental: {
    cpus: 2,
    ...(process.env.LTM_COMPILE_THREADS === '1' && { workerThreads: true, webpackBuildWorker: false }),
  },
};
