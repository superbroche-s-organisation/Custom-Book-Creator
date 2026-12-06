# V2.3 validation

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

## Test 3 — December 6, 2026

### Customization and preview

- The new Customization page sits between Visuals and Properties and uses the existing page renderer for its full-book preview.
- The presentation-renderer test checks actual body text, suppresses selection borders, and verifies that painting preserves editor selection.
- Native UI checks cover visible/hidden-menu preview dimensions, the menu checkbox, JSON persistence, all three background control modes and real native color/texture components. Both preview layouts were rendered to PNG and visually inspected. These are Swing component checks, not a full desktop session.
- All 28 regression programs pass on 2026.3. The later presentation-renderer assertion also passes. MCreator 2024.4 passes focused background, editor action and Save validation tests; its native checks exercise both Save buttons and read-only/writable storage/reload on Forge 1.20.1 and NeoForge 1.21.1 after the interaction-page index changed.
- MCreator 2022.2 passes plugin compilation, ABI/registration, JSON reload and 12 generated-template checks after adapting the new category to its older page API.

### Hidden-menu runtime

- Missing/null visibility settings preserve the menu on older books. Saved hidden-menu flags survive reload.
- Screen-logic tests verify that hidden categories create no labels/click regions and do not capture mouse-wheel scrolling. Generated writable-book fixtures use the hidden layout, including the signing footer and GUI-image crop.
- Native 2026.3 registration, generation, save and reload pass for read-only/writable books on NeoForge 26.3 and Fabric 26.1.2. The final rebuilt ZIP passes these checks again.
- Real Gradle `compileJava` passes on Fabric 26.1.2 and NeoForge 26.3 with the newly generated hidden-menu code. Generated Java also compiles against the available NeoForge 1.21.1 / 21.1.265 cache; two event-bus deprecation warnings remain.

The installed `D:/MCreator` has since changed to the newer SDK. A direct 2026.2 build attempt therefore found its removed `IItem` API. Compatibility compilation and focused tests use the retained 2026.2 core classes, with the current Java runtime/dependency libraries; this is an ABI/regression check, not a new complete 2026.2 SDK installation test. The older 1.21.1 game-JAR cache path was also stale and was replaced by the available 21.1.265 cache for the API compilation above. Neither fixture adjustment required a plugin behavior change.

Evidence: `build/v23-test3-tests20263.log`, `build/v23-test3-presentation.log`, `build/v23-test3-tests20244.log`, `build/v23-test3-native20244.log`, `build/v23-test3-tests20222.log`, `build/v23-test3-20262-retained-core.log`, `build/v23-test3-build-final.log`, `build/v23-test3-native20263-final.log`, `build/v23-test3-compile-fabric2612.log`, `build/v23-test3-compile-neoforge263.log` and `build/v23-test3-compile-neoforge1211.log`.

No complete interactive gameplay or multiplayer session is claimed. Regenerate workspace code after installation to test the menu option in Minecraft. No release or tag is created.

## Release V2.3.0 — December 6, 2026

The user approved publication after the third test snapshot. Production Java and game templates are unchanged from that tested snapshot; the final build changes the version to `2.3.0` and updates documentation. All four plugin variants are rebuilt separately.

### Regression and compatibility checks

- **MCreator 2026.3.49611:** all 28 test programs pass against the final ZIP.
- **MCreator 2026.2.33518:** all 28 test programs pass against the final ZIP using a freshly downloaded official portable SDK, rather than the mixed-library fallback described above. SDK SHA-256 matches GitHub's published digest: `c32b062d834d58f869911e5ed4fa5c6171e676fe6148d81a8a5eba6037cd6a8b`.
- **MCreator 2024.4:** the background, editor action, screen runtime and Save validation programs pass against the final ZIP.
- **MCreator 2022.2:** plugin compilation, ABI/registration, JSON reload and all 12 generated-template checks pass against the final ZIP.
- Every final plugin ZIP passes archive integrity, stable-version, author, customization-class and menu-setting checks. Packaging additionally verifies generator inventories, Java bytecode targets and the exact source archive inventory from the committed sources.

### Native save and generation checks

- **2026.3:** native registration, UI components, generation and storage/reload pass for read-only and writable books on NeoForge 26.3 and Fabric 26.1.2.
- **2026.2:** the same checks pass on the bundled NeoForge 1.21.1 generator with the official SDK. The native UI fixture now detects the workspace-panel API instead of relying on the version label; that refactor is already present in stable 2026.2. Its initial fixture-compilation failure required no plugin change.
- **2024.4:** both actual Save listeners pass on Forge 1.20.1 and NeoForge 1.21.1, followed by read-only/writable generation and storage/reload.

The generated Minecraft code is unchanged from the successful Fabric 26.1.2, NeoForge 26.3 and NeoForge 1.21.1 compilation checks recorded for test 3. No additional full game launch, multiplayer or dedicated-server session is claimed.

Evidence: `build/v230-tests20263.log`, `build/v230-tests20262.log`, `build/v230-tests20244.log`, `build/v230-tests20222.log`, `build/v230-native20263.log`, `build/v230-native20262-final.log`, `build/v230-native20244.log` and `build/v230-package.log`.

Release assets are limited to the four installable MCreator ZIPs and one sources ZIP. Description, patch notes, icon and upload instructions remain in the repository. The GitHub API asset inventory is checked before publication; only these five ZIPs are uploaded.
