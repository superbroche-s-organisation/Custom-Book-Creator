# Custom Book Creator 2.3

Source code for **Custom Book Creator**, with separate plugin packages for **MCreator 2026.3, 2026.2, 2024.4 and 2022.2**.

Author: **Superbroche**.

**[V2.3.0 is available on GitHub](https://github.com/superbroche-s-organisation/Custom-Book-Creator/releases/tag/v2.3.0).** It adds MCreator 2026.3, NeoForge 26.3, Fabric 26.1.2 on 2026.3, and book backgrounds using native MCreator color controls or a GUI texture. The new **Customization** category, between **Visuals** and **Properties**, includes a live full-book preview and an option to show or hide the left category menu. Existing books retain their default appearance and visible menu. Download the ZIP matching your MCreator version; the release contains four plugin ZIPs and one sources ZIP. See the [patch notes](docs/2.3.0/PATCH_NOTES.md), [validation](docs/2.3.0/VALIDATION.md), [English feature description](docs/2.3.0/MCREATOR_DESCRIPTION.md) and [MCreator upload instructions](docs/2.3.0/MCREATOR_UPLOAD.md).

**V2.2** adds independent sound/music page elements using Minecraft's **Jukebox/Note Blocks** volume, general Undo/Redo and Delete, inline player writing with controls below the page, a scrollable category list, centered signing, detailed writing help and visual book-content translations. The translation editor displays white text while preserving actual colors, including rich copy/paste.

Player-writable zones, preset choices, server-side permissions, permanent signatures, rich text, independent paragraph alignment, page-title design, media, drag-and-drop organization and starting books remain available.

**V2.2.1 fixes both Save buttons on MCreator 2024.4**, for Forge 1.20.1 and NeoForge 1.21.1, and revalidates NeoForge 1.21.1 on MCreator 2026.2.

Download the three plugin variants and the sources ZIP from [V2.2.1 on GitHub](https://github.com/superbroche-s-organisation/Custom-Book-Creator/releases/tag/v2.2.1). See the [patch notes](docs/2.2.1/PATCH_NOTES.md), [changelog](CHANGELOG.md), [usage guide](docs/2.2.0/GUIDE.md), [hotfix validation](docs/2.2.1/VALIDATION.md), [full V2.2 compatibility and validation](docs/2.2.0/VALIDATION.md), and [feature description](docs/2.2.1/MCREATOR_DESCRIPTION.md).

This release succeeds V2.1.0 and includes the four unpublished 2.2 test snapshots. Historical documents describe their snapshots, not necessarily current behavior.

## Compatibility

| Plugin ZIP | Generator profiles in the archive |
| --- | --- |
| MCreator 2026.3 | Forge 1.20.1; NeoForge 1.21.1, 1.21.8, 26.1.2, 26.2, 26.3; Fabric 26.1.2, 26.2 |
| MCreator 2026.2 | Forge 1.20.1; NeoForge 1.21.1, 1.21.8, 26.1.2, 26.2; Fabric 26.2 |
| MCreator 2024.4 | Forge 1.20.1; NeoForge 1.21.1 |
| MCreator 2022.2 | Forge 1.17.1 |

For **Minecraft 1.21.1 / NeoForge on MCreator 2026.2**, use the **MCreator2026.2** plugin ZIP and an installed NeoForge 1.21.1 generator compatible with MCreator 2026.2. This combination is included and revalidated in `2.2.1`; see the [test report](docs/2.2.1/VALIDATION.md#mcreator-20262--neoforge-1211).

A matching **workspace generator compatible with that MCreator version** must also be installed. The plugin ZIP does not supply a complete generator and cannot downgrade a workspace. The 2022.2 ZIP uses Java 17 plugin bytecode; the other three use Java 21. Generated game code follows the selected generator's Java requirements.

V2.2 deliberately ships only profiles with successful generated-code compilation. It does **not** promise every Forge/NeoForge/Fabric combination from 1.17.1 to 26.2. The other experimental 1.20.x adapters remain in the sources but are excluded from standard release ZIPs. If your V2 workspace uses one of those excluded profiles, keep its previous plugin until that port is validated; back up before changing plugins. Build with `-IncludeExperimental` only for development (the output is explicitly named `-experimental`).

## Build

Run from PowerShell:

```powershell
.\build.ps1 -MCreatorRoot "C:\Path\To\MCreator20263" -TargetMCreator 2026.3
```

The script compiles against the selected MCreator installation and creates the installable ZIP in `dist`. For older packages add `-TargetMCreator 2026.2`, `-TargetMCreator 2024.4` or `-TargetMCreator 2022.2` and use that version's installation path.

From V2.3 onward, GitHub releases attach exactly five files: the four MCreator plugin ZIPs and `CustomBookCreator-v<VERSION>-sources.zip`. Documentation, checksums, icons and upload kits are not separate release attachments. `package-release.ps1 -OutputDirectory <new-folder>` prepares and validates this five-file upload directory. See [release rules](AGENTS.md).

## Test

```powershell
.\test.ps1 -MCreatorRoot "C:\Path\To\MCreator20263" -TargetMCreator 2026.3 -GeneratedSourcesDirectory "build\generated-validation"
```

This rebuilds the plugin and runs the applicable Java regression tests. The optional output directory retains representative generated sources for compilation against Minecraft and loader APIs. Use `test-mcreator2022.ps1` for the legacy package. See the [validation report](docs/2.2.0/VALIDATION.md) for exact commands and remaining manual checks.

V2.2.1 passes all 27 automated programs on 2026.2 and all 26 applicable programs on 2024.4, including the new pre-save validation regression, Swing editor/drag tests, generated interaction and scaled-border tests, translation clipboard checks, and 73 writing protocol/client checks. The 2022.2 package passes its legacy ABI/registration/reload and 12-template checks. Real generated-code compilation is recorded separately for each packaged profile; game templates are unchanged from V2.2.0. No complete interactive gameplay or dedicated-server launch test is claimed.

## Installation and upgrade

Back up the workspace and close MCreator before replacing the old plugin ZIP. Keep only one Custom Book Creator plugin installed, including any copy in the MCreator installation's `plugins` directory as well as the user plugin directory. An old installation-directory copy can mask a newer user-directory copy.

Install only the `CustomBookCreator-MCreator<your-version>-v<version>.zip` matching your installation. Restart MCreator, regenerate the workspace code and build it. A **sources ZIP or MCreator upload kit is not a plugin** and must never be placed in a `plugins` directory. MCreator attempts to load every ZIP there and can report `plugin is null` for a source archive.

**After replacing a plugin ZIP, use MCreator's Regenerate code action.** Existing books keep their previously generated Java until regeneration; replacing the ZIP alone cannot update their in-game keyboard handling or interface. Regeneration applies the new behavior to old books as well.

## Localization

English is the source language. The editor keeps its 30 MCreator locale catalogs. New controls/help have English fallbacks, with French translations supplied. In-game writing controls are in English.

Use **Translations** above the book preview to translate authored book titles, categories, page titles, body text, button/sound labels and writing-zone labels. These entries use MCreator's normal Localization resources and follow the player's Minecraft language, with the original text as fallback. The translation editor displays white text while preserving saved color tags. See the [translation guide](docs/2.2.0/GUIDE.md#book-content-translations) for the scope and stable keys.

## Starting books

Each custom book can optionally be granted once to every player on their first world join. A persistent per-player marker prevents the book from being granted again after death or reconnection.

Version 1.1 makes the grant server-only, uses the correct persistent-data API for each supported NeoForge version, and records the marker only after the book has been handed to the player.

## Book organization and navigation

- Drag categories to reorder them.
- Drag pages to reorder them or move them to another category.
- Page and category identifiers stay stable, so existing internal page buttons continue to target the same page after a move.
- Enable **Stop on the last page of each category** in Properties to hide and disable the right arrow on a category's final page. Leave it disabled to continue directly to the next category.
- Scroll the category list to reach every category. The selection header/chevron and old sidebar page counter/arrows are removed. Signing is centered at the bottom; writing controls appear below the right-hand page.

## Compatibility fixes

The GUI provides the JVM bridge required by MCreator 2026.2:

```text
getElementFromGUI()Lnet/mcreator/element/GeneratableElement;
```

The plugin also ensures that a valid Mixin configuration is generated when GeckoLib Reborn declares one. Nerdy's Player Animator keeps its higher-priority Mixin template when installed.
