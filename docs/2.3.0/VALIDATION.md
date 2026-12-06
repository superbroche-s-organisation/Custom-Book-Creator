# V2.3 test 1 validation

Author: **Superbroche** | December 5, 2026

## SDK and generators

- Official portable MCreator **2026.3.49611** SDK, downloaded from the MCreator GitHub release. SHA-256: `5f1fca9e585cb4f707120f3e91dde54f7928cd3fba99ab8692b31736fdcdc4e7`.
- Separate compilation retains MCreator **2026.2.33518**, **2024.4.52410** and **2022.2** plugin variants. No installed MCreator SDK or user workspace was replaced.
- New 2026.3 native checks use its bundled NeoForge 1.21.1 and 26.3 generators.
- Fabric 26.1.2 native checks use [litQA's generator](https://github.com/litQA/Fabric-26.1.2-Generator), pinned to commit `68bb76a3b8e0e3409252ee8a3d36445dcbaf34b8`. Its resources were packaged using the upstream build substitutions, targeting major MCreator version `2026.3` instead of the upstream default exact build `2026.3.48716`, so the native test can run on `49611`. The generator is a separate dependency and is not embedded in Custom Book Creator. A local test copy is supplied as `dist/v2.3-test-dependencies/generator-fabric-26.1.2-MCreator2026.3.zip`, with upstream credit/license retained. It is not a Custom Book Creator GitHub asset. A distributed generator ZIP pinned to another build may need an upstream-compatible build.

## Automated coverage

- All **28** regression programs pass on 2026.3 after the SDK fixture updates. A later focused run rechecks background behavior, editor Undo/Redo, screen logic, generation and workspace image reload after the new-profile changes. The final native UI run uses the final packaged background editor.
- The 2026.2 and 2024.4 suites were exercised; the raw-template screen-logic fixture initially failed on the newly introduced template condition and was updated. Focused reruns pass for background migration/persistence/templates, screen logic, book history and template rendering. The final 2026.2 package retains its original six profiles.
- The final 2022.2 ZIP passes legacy ABI, registration, JSON reload and 12 generated-template checks.
- `BookBackgroundTest` covers older books with missing fields, malformed modes/colors/resource names, JSON save/reload, and every packaged renderer in Default/Colors/GUI modes.
- Native UI fixtures use the real JColor and texture widgets and a window-free dialog holder. They check color-change callbacks, pixel colors, correct cropping of a 410 × 320 skin, texture reset and the default preview. This is not a full desktop interaction test.
- Native 2026.3 loader/generator/storage/reload checks pass for read-only and writable books on NeoForge 1.21.1, NeoForge 26.3 and Fabric 26.1.2, including backgrounds.
- Native 2024.4 checks include both Save listeners plus color/GUI backgrounds and storage/reload on Forge 1.20.1 and NeoForge 1.21.1.

## Generated Java compilation

- **Fabric 26.1.2:** real Minecraft 26.1.2, Fabric Loader **0.20.1**, Fabric API **0.155.3+26.1.2**, Java 25. Gradle `compileJava` passes with ten generated Java files, including GUI backgrounds, writing/networking and the starting-book ledger. The compile fixture uses cached Loom 1.17.21; it is an API compilation fixture, not a generator setup test.
- **NeoForge 26.3:** Minecraft 26.3 / NeoForge **26.3.0.99**, Java 25. Gradle `compileJava` passes after updating URI handling and the drop prediction argument. The new GUI skin, writing and starting-book code are included.
- **NeoForge 1.21.1:** generated GUI-skin code compiles against the existing NeoForge **21.1.232** libraries with Java 21 compatibility. Two event-bus deprecation warnings remain. The local classpath fixture needed its existing mergetool API JAR added; this required no plugin change.

Other retained targets keep their prior generator API adaptations and are covered by template regression checks and the previous API compilation evidence. No fresh full game build is claimed for every historical combination.

## Evidence and limits

Local logs: `build/v23-tests20263-final.log`, `build/v23-targeted20263.log`, `build/v23-targeted20262.log`, `build/v23-targeted20244.log`, `build/v23-legacy-final.log`, `build/v23-native20263-final.log`, `build/v23-native20244-final.log`, `build/v23-compile-fabric2612.log`, `build/v23-compile-neoforge263.log`, `build/v23-api-neoforge1211/compile.log` and `build/v23-package.log`.

No complete interactive gameplay, multiplayer or dedicated-server session has been run for this snapshot. Native fixtures stop before analytics/desktop tab handling where applicable. Use the latest test ZIP in a backed-up workspace and test in-game behavior before authorizing a release. Sources are pushed without creating a tag, draft release or public release.

## Test 2 — December 6, 2026

`2.3.0-test.2` changes the background editor's control visibility: only Custom colors shows color selectors, only GUI image shows the texture selector, and Default hides both. The 2026.3 ZIP was rebuilt. The native UI fixture verifies visibility in all three modes, preview pixels and texture reset; generation/storage/reload also pass for read-only and writable books on NeoForge 26.3. Evidence: `build/v23-test2-build.log` and `build/v23-test2-native.log`. No game template or networking change was made for this update, so no additional game compilation was needed.
