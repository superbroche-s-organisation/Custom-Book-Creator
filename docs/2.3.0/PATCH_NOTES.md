# Custom Book Creator V2.3.0

Author: **Superbroche** | December 6, 2026

Version: `2.3.0`. This release includes the three V2.3 test snapshots. Download the plugin ZIP matching your MCreator version from the [GitHub release](https://github.com/superbroche-s-organisation/Custom-Book-Creator/releases/tag/v2.3.0).

## Customization and preview

A new **Customization** category sits between **Visuals** and **Properties**. Background controls have moved here, beside a live preview of the complete book. The preview uses the page currently selected in **Book editor**, including its title formatting, text, images and buttons. Selection handles and grid overlays stay in the editing canvas.

Uncheck **Show the category menu on the left** to hide the in-game sidebar. The remaining page is centered, and the preview updates immediately. Page navigation and links remain available; the signing action moves below the page for writable books. Existing books keep their menu until you change this setting.

For GUI skins, hiding the sidebar preserves the right-hand page portion of the image. Save/reopen and general Undo/Redo retain the menu option. Regenerate workspace code after saving to apply the layout in Minecraft.

## Background controls

Color selectors are now visible only in **Custom colors** mode. **GUI image** displays the GUI texture selector, and **Default** hides both sets of custom controls.

## MCreator 2026.3

A separate ZIP supports stable MCreator 2026.3.49611, including NeoForge 26.3 and the existing NeoForge 1.21.1 target. The plugin's item capability is adapted to the changed MCreator API. NeoForge 26.3 links keep Minecraft's confirmation screen and use the new URI/browser API; starting-book overflow drops use the server-only prediction mode.

Previous plugin variants are retained:

| MCreator ZIP | Included generator extensions |
| --- | --- |
| 2026.3 | Forge 1.20.1; NeoForge 1.21.1, 1.21.8, 26.1.2, 26.2, 26.3; Fabric 26.1.2, 26.2 |
| 2026.2 | Forge 1.20.1; NeoForge 1.21.1, 1.21.8, 26.1.2, 26.2; Fabric 26.2 |
| 2024.4 | Forge 1.20.1; NeoForge 1.21.1 |
| 2022.2 | Forge 1.17.1 |

Each target requires a compatible complete generator installed separately. A packaged extension does not make an older generator compatible with a new MCreator version. Native 2026.3 checks specifically cover its NeoForge 1.21.1/26.3 generators and the Fabric 26.1.2 generator described in the validation report. Other retained extensions still require matching generator ports.

## Book backgrounds

Open **Customization → Book background** and choose:

- **Default:** retain the existing book appearance.
- **Custom colors:** use MCreator's native color selectors for the page, category sidebar and border.
- **GUI image:** choose a GUI/screen texture from MCreator. One image stretches over the complete book area, including both panels and the gap. A 410 × 320 image matches the book's design proportions. The writing buttons below the page remain separate.

The Customization preview displays the full book; the Book editor canvas displays its page portion. Grid snapping and existing text/title/element editing continue to work. Background changes participate in the book's general Undo/Redo. Selecting Default and clearing/reloading an image do not leave a stale texture selection.

Existing books use Default until edited. Colors and GUI references survive saving and reopening. The GUI texture is stored as a native screen-texture reference. Invalid settings fall back to valid defaults; missing assets retain their saved reference rather than silently erasing it.

## Fabric 26.1.2

The MCreator 2026.3 ZIP adds Fabric 26.1.2 item opening, book UI, writing, presets, signing, sound and starting-book templates. Networking uses the current Fabric serverbound/clientbound payload registries. Generated Java is compiled against Fabric Loader 0.20.1 and Fabric API 0.155.3+26.1.2.

## Installation

Close MCreator, keep only one Custom Book Creator ZIP installed and use the ZIP matching your MCreator version. For the latest version, install `CustomBookCreator-MCreator2026.3-v2.3.0.zip`. Restart MCreator, save a book and regenerate existing workspace code before launching the mod. A separate compatible Fabric generator is needed for Fabric workspaces. The sources archive is not an installable plugin.

Regression, native MCreator save/reload and generated-code compilation checks cover the changes. No complete interactive gameplay, multiplayer or dedicated-server session is claimed; see [validation](VALIDATION.md).
