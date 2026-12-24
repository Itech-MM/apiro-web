# Apiro Theme & Plugin Development Guide

Apiro plugins are declarative folders containing themes, icon packs, and font files. No code executes when loading a plugin, and any malformed plugin is isolated cleanly on the **Settings -> Plugins** page without interrupting application startup.

You can browse and preview ready-made themes, icon packs, and fonts in the [Plugins library](/plugins).

## Installation Folder

Apiro scans this directory on startup and whenever you click **Reload** in **Settings -> Plugins**:

```text
~/.apiro/plugins/
```

Each plugin lives in its own subfolder:

```text
~/.apiro/plugins/acme.midnight/
  plugin.json
  themes/midnight.json
  icons/rounded.json
  fonts/FiraSans-Regular.ttf
```

## Plugin Manifest (`plugin.json`)

Create a `plugin.json` file at the root of your plugin folder:

```json
{
  "$schema": "https://raw.githubusercontent.com/flexitech-mm/apiro/main/docs/schemas/plugin.schema.json",
  "id": "acme.midnight",
  "name": "Midnight",
  "version": "1.0.0",
  "apiro": ">=1.0.0",
  "contributes": {
    "themes": [
      {
        "id": "midnight",
        "name": "Midnight",
        "base": "dark",
        "file": "themes/midnight.json"
      }
    ],
    "iconPacks": [
      {
        "id": "rounded",
        "name": "Rounded",
        "file": "icons/rounded.json"
      }
    ],
    "fonts": [
      {
        "family": "Fira Sans",
        "files": ["fonts/FiraSans-Regular.ttf"]
      }
    ]
  }
}
```

Rules to keep in mind:

- Paths must stay inside the plugin directory (no absolute paths or `..` traversal).
- Built-in theme IDs (`light`, `dark`) and the built-in icon pack ID (`default`) cannot be overridden.
- Required manifest fields are `id`, `name`, and `version`.

## Theme Files (`themes/*.json`)

A theme inherits every key from its declared `base` (`"light"` or `"dark"`), so you only need to specify the values you want to override.

- **`ui`**: JavaFX CSS color variables (`-fx-*`, `-app-*`, `-method-*`, `-dg-*`). Accepts hex (`#RRGGBB`, `#RRGGBBAA`), `rgb(...)`, `rgba(...)`, `transparent`, or another variable reference (such as `-fx-primary`).
- **`editor`**: Code editor syntax and chrome colors (`background`, `background-inset`, `foreground`, `token-keyword`, `token-string`, `token-number`, `token-variable`, etc.). Must be color literals.
- **`fonts`**: Optional `"ui"` and `"mono"` font family names. Pair with `contributes.fonts` to bundle `.ttf` or `.otf` font files.
- **`iconPack`**: Optional icon pack ID applied when the **Icon pack** setting is set to **Theme default**.

When contributed through `plugin.json`, `id`, `name`, and `base` may be omitted from the theme JSON file.

Example (`themes/midnight.json`):

```json
{
  "$schema": "https://raw.githubusercontent.com/flexitech-mm/apiro/main/docs/schemas/theme.schema.json",
  "ui": {
    "-fx-base": "#0B0F1A",
    "-fx-background": "#0B0F1A",
    "-fx-surface": "#111827",
    "-fx-input-bg": "#111827",
    "-fx-control-bg": "#182135",
    "-fx-control-inner-background": "#111827",
    "-fx-control-hover": "#1F2A44",
    "-fx-control-pressed": "#2A395B",
    "-fx-text-color": "#E5ECFF",
    "-fx-border-base": "#23304D",
    "-fx-primary": "#7C5CFF",
    "-fx-primary-dark": "#6544EC",
    "-fx-on-primary": "#FFFFFF",
    "-app-chrome": "#080C15",
    "-app-layer": "#0E1422",
    "-app-tree-selected": "#241E4A",
    "-method-get": "#34D399"
  },
  "editor": {
    "background": "#0B0F1A",
    "background-inset": "#080C15",
    "foreground": "#E5ECFF",
    "token-keyword": "#C4B5FD",
    "token-string": "#34D399",
    "token-number": "#FBBF24",
    "token-variable": "#7DD3FC"
  },
  "iconPack": "rounded"
}
```

## Icon Packs (`icons/*.json`)

Icon packs override shapes from a **24x24** grid using a single SVG path string per key. Any icon omitted from a pack automatically falls back to Apiro's built-in `default` icon pack.

Available icon keys (38 total, matching `default.json`):

`play`, `stop`, `plus`, `minus`, `search`, `folder`, `folder-open`, `folder-plus`, `edit`, `copy`, `refresh`, `trash`, `save`, `wrap`, `tree`, `history`, `globe`, `mock`, `settings`, `contrast`, `chevron-right`, `chevron-down`, `close`, `tune`, `check`, `filter`, `locate`, `expand-all`, `more`, `folder-badge-lock`, `folder-badge-user`, `folder-badge-cart`, `folder-badge-gear`, `folder-badge-pulse`, `folder-badge-file`, `sidebar`, `split-h`, `split-v`.

Example (`icons/rounded.json`):

```json
{
  "$schema": "https://raw.githubusercontent.com/flexitech-mm/apiro/main/docs/schemas/icon-pack.schema.json",
  "icons": {
    "play": "M8 6.82v10.36c0 .79.87 1.27 1.54.84l8.14-5.18a1 1 0 0 0 0-1.69L9.54 5.98A.998.998 0 0 0 8 6.82z",
    "stop": "M8 6h8c1.1 0 2 .9 2 2v8c0 1.1-.9 2-2 2H8c-1.1 0-2-.9-2-2V8c0-1.1.9-2 2-2z",
    "plus": "M18 13h-5v5c0 .55-.45 1-1 1s-1-.45-1-1v-5H6c-.55 0-1-.45-1-1s.45-1 1-1h5V6c0-.55.45-1 1-1s1 .45 1 1v5h5c.55 0 1 .45 1 1s-.45 1-1 1z",
    "settings": "M19.14 12.94c.04-.3.06-.61.06-.94 0-.32-.02-.64-.07-.94l2.03-1.58c.18-.14.23-.41.12-.61l-1.92-3.32c-.12-.22-.37-.29-.59-.22l-2.39.96c-.5-.38-1.03-.7-1.62-.94l-.36-2.54c-.04-.24-.24-.41-.48-.41h-3.84c-.24 0-.43.17-.47.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96c-.22-.08-.47 0-.59.22L2.74 8.87c-.12.21-.08.47.12.61l2.03 1.58c-.05.3-.09.63-.09.94s.02.64.07.94l-2.03 1.58c-.18.14-.23.41-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32c.12-.22.07-.47-.12-.61l-2.01-1.58zM12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z"
  }
}
```

## Bundling Fonts

Place `.ttf` or `.otf` files inside your plugin folder (for example `fonts/`), declare them under `contributes.fonts` in `plugin.json`, and reference the font family name from your theme file:

```json
{
  "fonts": {
    "ui": "Fira Sans",
    "mono": "JetBrains Mono"
  }
}
```

## Test, Package, and Share

1. Copy your plugin folder into `~/.apiro/plugins/acme.midnight`.
2. Open Apiro Desktop, go to **Settings -> Plugins**, and click **Reload**.
3. Open **Settings -> General -> Theme** and choose your theme (and optionally set **Icon pack** to **Theme default** or your custom pack).
4. To distribute a plugin, zip the plugin folder (so `acme.midnight/plugin.json` sits inside the archive). Users can install it directly from **Settings -> Plugins -> Upload** using either a local `.zip` file or a direct URL.

For full Desktop settings details, see [Apiro Desktop](apiro-desktop.md#settings-and-plugins).

## Editor Autocomplete (JSON Schemas)

Reference these schemas via `$schema` to enable autocomplete and validation in VS Code or IntelliJ IDEA:

- [plugin.schema.json](https://github.com/flexitech-mm/apiro/blob/main/docs/schemas/plugin.schema.json)
- [theme.schema.json](https://github.com/flexitech-mm/apiro/blob/main/docs/schemas/theme.schema.json)
- [icon-pack.schema.json](https://github.com/flexitech-mm/apiro/blob/main/docs/schemas/icon-pack.schema.json)
- [Sample plugin (`acme.midnight`)](https://github.com/flexitech-mm/apiro/tree/main/docs/sample-plugin)
