# core

This folder is reserved for the Azahar core, added as a git submodule and left
unmodified.

It is not added yet, because the submodule is large and the toolchain is not
ready. To add it:

```
git submodule add https://github.com/azahar-emu/azahar.git core
git submodule update --init --recursive
```

Rules:

- Do not edit a file inside `core/`.
- The few changes that are truly needed go in `core-patches/`, one patch per
  change, with a note that says why.
- The core compiles with `-O3`, LTO and `-DNDEBUG`. One ABI: `arm64-v8a`.
- The GPLv3 notices and the source link must ship with every public build.
