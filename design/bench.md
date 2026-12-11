# Performance and layout bench

Targets are from the spec, section 10. A number goes in the "measured" column
only after a real run on a real device. No device has run this build yet.

## Targets

| Number | Target | Measured | Date | Device |
|---|---|---|---|---|
| Cold start to first shell frame | < 800 ms | — | — | — |
| Shell memory, idle | < 120 MB | — | — | — |
| Release APK, arm64 | < 40 MB | — | — | — |
| Dropped frames in the shell | < 1 % | — | — | — |
| Frame while scrolling a 200 item list | no frame > 16.6 ms | — | — | — |
| Game start, tap to first frame | < 1.5 s | — | — | — |

## Layout check

Screenshots at 540 × 960 px and 768 × 1340 px. Measure four points on each
page:

1. caps app name top,
2. page title baseline,
3. first content row top,
4. app bar top.

Each point must be within 2 px of the reference. Reference images go in
`design/reference/`, comparisons in `design/compare/`.

## Status

- Toolchain and build: not measured yet.
- Layout: no reference screenshots are in the repo yet.
- Motion: not recorded yet.
