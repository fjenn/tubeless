// Starts the Kotlin/Wasm app once the header rules are in place.
await tubeless.ready;
// the emoji font in before the first text is laid out (tubeless.js / instant.js read it at once, beside the wasm; 2.5 s at most)
await Promise.race([tubeless.fonts?.early, new Promise((r) => setTimeout(r, 2500))]);
const t = performance.now();
await import("./tubeless.mjs");
console.log(`[tubeless] wasm module in ${Math.round(performance.now() - t)} ms`);
