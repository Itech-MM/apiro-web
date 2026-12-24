# Apiro Desktop

Use Apiro Desktop to send requests to your application, mock its responses (in the app or with a local HTTP server) and chain requests into scenarios.

## Contents

- [Requirements](#requirements)
- [Install](#install)
- [Quick start](#quick-start)
- [The window](#the-window)
- [Search and Command Palette](#search-and-command-palette)
- [Projects](#projects)
- [Create a project from your application or spec](#create-a-project-from-your-application-or-spec)
- [Update a project when your API changes](#update-a-project-when-your-api-changes)
- [Project Doctor](#project-doctor)
- [Requests and cURL](#requests-and-curl)
- [Before send and After response](#before-send-and-after-response)
- [Variables](#variables)
- [Environments](#environments)
- [Authorization](#authorization)
- [Folders and inheritance](#folders-and-inheritance)
- [Response inspector, diff and contract drift](#response-inspector-diff-and-contract-drift)
- [Mocks](#mocks)
- [Scenarios](#scenarios)
- [History](#history)
- [Settings and plugins](#settings-and-plugins)
- [Logs, diagnostics and updates](#logs-diagnostics-and-updates)
- [Keyboard shortcuts](#keyboard-shortcuts)
- [Where your data is kept](#where-your-data-is-kept)
- [Troubleshooting](#troubleshooting)
- [Current limits](#current-limits)

## Requirements

- Windows (x64), macOS (Apple Silicon), or Linux (amd64)
- Native v{{appVersion}} desktop installers include a bundled Java runtime (no separate Java installation is required)

## Install

Download Apiro Desktop v{{appVersion}} for your operating system. All files and checksums are on the [v{{appVersion}} Release page]({{releaseUrl}}):

| Platform | Download | Notes |
|---|---|---|
| Windows (x64) | [Apiro-{{appVersion}}-windows-x64.msi]({{desktopWindowsUrl}}) | Native installer with bundled Java runtime |
| macOS (Apple Silicon) | [Apiro-{{appVersion}}-macos-arm64.dmg]({{desktopMacosUrl}}) | Drag **Apiro** into **Applications** |
| Linux (amd64) | [Apiro-{{appVersion}}-linux-amd64.deb]({{desktopLinuxUrl}}) | Debian / Ubuntu package with bundled runtime |

To verify your download against `SHA256SUMS.txt` from the release page:

```bash
# macOS / Linux
shasum -a 256 -c SHA256SUMS.txt --ignore-missing
```

```powershell
# Windows (PowerShell)
Get-FileHash .\Apiro-{{appVersion}}-windows-x64.msi -Algorithm SHA256
```

> **First launch on macOS & Windows:** Installers are not yet Apple/Microsoft code-signed, so your OS may show a security prompt:
> - **macOS:** Drag **Apiro** into **Applications**. If macOS shows *"Apiro Not Opened / Apple could not verify..."*, click **Done**, then open **System Settings → Privacy & Security → Open Anyway** (or run `xattr -cr /Applications/Apiro.app` in Terminal).
> - **Windows:** If Microsoft Defender SmartScreen prompts, click **More info → Run anyway**.
> - **Windows installer location:** Since v1.1.0, the Windows installer installs per-user by default under `%LOCALAPPDATA%` without a directory chooser. Your projects, settings, and history stay in your user profile. If upgrading from an older per-machine install in `Program Files`, uninstall the older copy so you don't have two shortcuts.

## Quick start

You can try Apiro without connecting an application. Click **Try sample project** on the welcome screen (or choose **Help -> Load Sample Project**) to open **Apiro Demo Store**. **Help -> Interactive Workspace Tour** walks you through the window in 5 steps.

To connect your own API:

1. Make your application publish its API with the [Apiro SDK](apiro-sdk.md), then start your application (or export an OpenAPI, Swagger, or Postman file).
2. In Apiro Desktop, choose **New Project** (or **File -> Import Project...**).
3. Choose **Running application**, enter `http://localhost:8080/apiro/manifest`, and paste the access token if your application asks for one.
4. Click **Load**, review the endpoints, generated mock cases, and suggested scenarios, and choose **Import**.
5. Open a request in the tree and press **Ctrl+Enter** (**Cmd+Enter** on macOS) to send it.

## The window

![Apiro Desktop main window with the request tree on the left, the request editor in the center and the response panel below it](/images/desktop/desktop-window.png)

| Area | What it does |
|---|---|
| Left rail | Switch between **Requests**, **History**, **Environments** and **Mocks** |
| Request tree | Your folders, requests and scenarios. Filter by text, item type or HTTP method, sort, collapse/expand, locate the active item, or drag to reorder and move. Folders get a small badge based on their subject (auth, users, orders, settings, health, files) |
| Request editor (center) | Open tabs for requests and scenarios. Switch between **Top / Bottom** and **Side-by-side** split layouts (**Ctrl+Alt+L**), or collapse the sidebar (**Ctrl+\\**) |
| Quick Settings (right drawer) | Collapsible panel (**Ctrl+J**) for quick edits to **Variables**, **Before send**, and **After response** without leaving the request |
| Response panel | Status, time, size, headers, sent request, cookies, timeline, response history, JSON path tree, **Pin / Diff**, and **Contract** status |
| Status bar | Save state, cursor position (`line:col`), **MOCK** mode indicator, active environment switcher, TLS verification toggle, and cookie jar toggle |

When nothing is open, the welcome screen offers quick actions (**New project**, **Open project**, **Try sample project**, **Take 60-second workspace tour**) and recent projects.

## Search and Command Palette

Press **Ctrl+K** (**Cmd+K** on macOS) to search across open projects for requests, scenarios, folders, environments, variables and commands. Prefix your query to focus on a specific category:

| Prefix | Searches |
|---|---|
| `>` | Commands (same as opening the Command Palette directly with **Ctrl+Shift+P**) |
| `@` | Environments |
| `$` | Variables |
| `#` | Requests |

Press **Ctrl+Shift+P** (**Cmd+Shift+P** on macOS) to open the **Command Palette**. From there you can switch environments, toggle layouts, run **Project Doctor**, toggle TLS/cookies, switch themes or import a cURL command.

![Search and Command Palette dialog listing requests, folders, environments, variables and commands across open projects](/images/desktop/desktop-search.png)

## Projects

A project is one file ending in `.apiro.json`. It stores your requests, folders, environments, variables, computed values, prerequisites, captures, mock rules, mock profile and scenarios. Commit it alongside your service code or open the same file in the [Apiro CLI](apiro-cli.md).

| Action | How |
|---|---|
| New project | **Ctrl+Shift+N** |
| Open project | **Ctrl+O**, or choose from **Open Recent** |
| Switch between open projects | Use the project switcher or search with **Ctrl+K** |
| Save active tab | **Ctrl+S** saves the currently active tab without committing or dropping drafts on other open tabs |

Project settings (name, base URL, **Before send** defaults, authorization, headers, variables, request defaults and manifest source) are in **Project Settings**.

### Import and export projects

- **Import (`File -> Import Project...`)**: Open or drag-and-drop `.apiro.json` projects, Postman Collection v2.1 files, OpenAPI 3.x / Swagger 2.0 JSON specs, or Apiro manifest files onto the window.
- **Export (`File -> Export Project...`)**: Export an open project to **Apiro Project (`.apiro.json`)** (with optional toggles for scenarios, mocks/mock profile, environments, and plaintext secrets off by default), **Postman Collection v2.1 (`.postman_collection.json`)**, or **OpenAPI 3.0 (`.openapi.json`)**.

## Create a project from your application or spec

Apiro can create a project from your application's manifest or from an API specification file.

![New project dialog with the choice between a running application and a manifest, OpenAPI, or Postman file](/images/desktop/desktop-new-project.png)

1. Choose **New Project**, then enter a name and folder for the `.apiro.json` file.
2. Choose where to read the API from:
   - **Running application**: enter the manifest URL, for example `http://localhost:8080/apiro/manifest`. Add the access token if the app asks for one.
   - **Manifest file**: browse to an **Apiro manifest** (`apiro-manifest.json`), **OpenAPI 3.x / Swagger 2.0 JSON**, or **Postman Collection v2.x JSON** file, and enter the base URL if not provided by the file.
3. Click **Load**. Apiro fetches and validates the source.
4. **Review**: choose folders and requests with **Select all** or **Select none**. When endpoints declare responses or global errors, Review also displays how many mock cases will be generated per endpoint.
5. **Scenarios**: review deterministic multi-step scenarios suggested from your endpoints (such as authentication followed by resource flows), filter by **All folders** or **Selected folders**, or pick **Select HIGH** to select only the high-confidence flows.
6. Click **Import**.

![Manifest import Scenarios page listing suggested multi-step flows with confidence levels and folder scope](/images/desktop/desktop-import-scenarios.png)

The access token is used only for fetching the manifest and is not saved in the project.

## Update a project when your API changes

Open **Project Settings**, open the manifest source page, and import again. Apiro compares the new manifest with what you imported before:

- New requests are added and changed requests are updated.
- **Nothing is deleted.** Requests no longer present in the code are listed as removed and kept in your tree.
- Open tabs with unsaved edits are skipped so your work isn't overwritten.
- Generated mock rules follow schema changes. Rules you haven't edited are regenerated. Rules you edited are left alone and marked **Out of date**, so you can check the diff and decide whether to regenerate.

You can scope comparisons to **Everything imported so far** or **Only these folders**.

## Project Doctor

Open **File -> Project Doctor...** (or run **Project Doctor...** from the Command Palette) to check the active project and environment for setup problems before you send anything:

- Missing `${baseUrl}` value
- Empty or unset auth and secret variables (`token`, `apiKey`, `password`, etc.)
- Unresolved `${...}` variable references across requests, folders and project defaults
- Invalid JSON or XML request bodies and broken scenario body overrides
- Missing upload files referenced by multipart or binary request bodies
- Shadowed mock rules

If you open a project with a missing `baseUrl` or unset auth secrets, **Project Doctor** opens by itself. Fill in the values there and click **Apply Fixes**, or go to **Mocks** to fix shadowed rules. Each issue also shows the matching `apiro` CLI fix command.

![Project Doctor dialog showing detected configuration issues with inline fix inputs and CLI equivalents](/images/desktop/desktop-doctor.png)

## Requests and cURL

A request has a method, a URL and these sections:

| Part | What it is |
|---|---|
| Params | Query parameters with per-row enable switches |
| Headers | Request headers with per-row enable switches and header name/value autocomplete |
| Authorization | Inherit from folder or project, None, Basic, Bearer or API key |
| Body | None, JSON, XML, Text, HTML, Form, Multipart (fields and files) or Binary — with formatting, live validation, and `${variable}` references (including XML) |
| Settings | Connect/socket timeouts, redirects, proxy and TLS verification for this request |

Send with **Ctrl+Enter** (**Cmd+Enter** on macOS). Whenever the URL contains variables, a live **URL preview bar** below the URL field shows the resolved address (`→`) with a **Copy preview** button. If a variable is missing, the bar shows `!` and a shortcut to **Variables** in Quick Settings.

![Request editor with the query, headers, authorization, body, live URL preview bar and response panel](/images/desktop/desktop-request-editor.png)

To add your own items: **New Request** (**Ctrl+N**) or **New Folder**. Press **F2** to rename and **Delete** to remove an item in the tree.

### Import and export cURL

- **Import from cURL**: Choose **File -> Import from cURL...** (or from the request tree's **More** menu or Command Palette) and paste a `curl` command (supports bash `\` and Windows cmd `^` multiline continuations). Method, URL, query parameters, headers, authorization and body are parsed into a new request.
- **Copy cURL**: Click **Copy cURL** in the request toolbar or right-click a request in the tree to copy the resolved `curl` command with secret values masked.

![Import from cURL dialog with multiline curl command input and optional request name](/images/desktop/desktop-import-curl.png)

### Imported requests

Requests imported from your application already have their path, query and header parameters, content types, body shapes and validation rules filled in. Path variables such as `${id}` start empty on their folder so you can fill them once and reuse them across endpoints in that folder.

## Before send and After response

Next to the URL bar, **Before send** and **After response** open the Quick Settings drawer so you can set up a request and pull values from its response without writing scripts. **Before send** can also be configured on a folder or project and inherited down the tree.

![Quick Settings drawer showing Before send and After response panels for computed values, prerequisites, and captures](/images/desktop/desktop-before-after.png)

### Computed values

Computed variables defined in **Before send** are worked out again each time the request runs. Click **Preview values** to check them before sending.

| Group | Functions |
|---|---|
| Values | `Template`, `UUID`, `Random text` (alphanumeric, digits, letters, hex), `Date and time` (epoch seconds/millis, ISO, custom pattern with zone and offset) |
| Encoding | `Base64 encode`, `Base64 decode`, `Hex encode`, `Hex decode`, `URL encode`, `URL decode` |
| Text | `Change case`, `Trim`, `Substring`, `Replace` (plain text or regex) |
| Data | `JSON get`, `JSON set`, `JSON sort keys`, `JSON minify`, `Sorted parameter string` |
| Digest | `Hash` (`SHA-256`, `SHA-512`, `SHA-384`, `SHA-1`, `MD5`), `HMAC` |

### Prerequisites (Run before)

Set one or more requests to run automatically before the selected request (for example, calling `/auth/login` or refreshing an API token).

| Condition | When the prerequisite runs |
|---|---|
| Always | Every time this request is sent |
| If empty | Only when a target variable has no value |
| If expired | When the target variable is empty or its stored lifetime has passed |
| If matches | When the target variable equals a specific value |

### After response (Captures)

Extract values from the response using **JSON path**, **Header**, **Regex** or **Status**, and store them either in the **Session** (in-memory for the open session) or in the active **Environment** (persisted). Captures also support optional lifetimes (**Expires in**, **Expires at**, or reading a JWT `exp` claim automatically) which tells prerequisites when to refresh a token.

## Variables

Write `${name}` in any URL, parameter, header, authorization field or body. Type `${` in any field to open variable autocomplete. Defined variables are highlighted and missing ones are flagged before you send.

![List of variable suggestions that opens when you type a dollar sign and an opening brace](/images/desktop/desktop-variables.png)

Variables can live on the **project**, an **environment** or a **folder**. Closest scope wins:

1. Computed values / session captures
2. Folder (closest folder to the request)
3. Active environment
4. Project

Mark sensitive values as **Secret** to mask them in editors.

### Generated values

These built-in dynamic variables generate a fresh value on every send:

| Variable | Value |
|---|---|
| `${$uuid}` | A unique UUID v4 |
| `${$timestamp}` | Current epoch time in milliseconds |
| `${$isoTimestamp}` | Current UTC ISO-8601 timestamp |
| `${$randomInt}` | Random integer |
| `${$randomEmail}` | Random `@example.test` email address |
| `${$randomString}` | Random alphanumeric string |

## Environments

An environment is a named set of variables, such as `dev`, `staging` or `mock`. Switch the active environment from the top bar, status bar, Command Palette, or from the **Environments** page in the left rail.

![Environments page with the values of the active environment](/images/desktop/desktop-environments.png)

## Authorization

Configure authorization once on a project or folder and let child requests inherit it, or override per request.

| Type | Variables to set |
|---|---|
| Bearer token | `token` |
| Basic | `username`, `password` |
| API key | `apiKeyName`, `apiKey` |

If your application declares its authentication scheme in the SDK, imported restricted requests already reference these variables.

> **Secrets are not stored in the `.apiro.json` file.** They're kept in the `.apiro` folder next to it, so you can share or commit the project file without your credentials. The secret files aren't encrypted, so don't share the `.apiro` folder.

## Folders and inheritance

Folders share authorization, headers, variables, **Before send** rules (computed values and prerequisites) and request settings with every request inside them. Subfolders and individual requests can override any inherited entry.

## Response inspector, diff and contract drift

Use the response panel to read payloads, compare runs and spot changes in your backend's schema:

| Feature | What it does |
|---|---|
| Tabs | Switch between **Body**, **Headers**, **Sent**, **Cookies**, **Timeline** and **History** (per-request past runs) |
| JSON Path Tree | Click the tree toggle in the vertical response toolbar to search JSON keys, values or `$.path` expressions, **Copy value**, **Copy path**, or click **Save var** to store a value directly into your environment or project variables |
| Pin & Diff | Click **Pin** on any response (or on an entry in the **History** tab) to set it as a baseline, then click **Diff** to compare headers and formatted bodies side by side |
| Contract Drift | For imported requests whose manifest declares response schemas, Apiro checks the status code and JSON fields and shows **Contract OK** or **Contract Drift (N)** in the response header |
| Save as mock | Turn a live response into a mock rule or add it as a new case for that endpoint |

![Response panel showing the searchable JSON Path tree, Save var action bar, and Pin/Diff controls](/images/desktop/desktop-response-inspector.png)

## Mocks

Open **Mocks** from the left rail to inspect, edit and test local mock rules for your project, or expose them over HTTP with the built-in mock server.

![Mocks page with grouped endpoints, case tabs, HTTP Server bar, Mock profile and Test match](/images/desktop/desktop-mocks.png)

### Mock mode and Local HTTP Mock Server

Use mocks in two ways:

- **In-app Mock Mode**: Toggle or create a **Mock environment** from the banner at the top of the **Mocks** page (or in **Environments**). While active, sending a request or running a scenario routes traffic through Apiro's built-in **Mock Engine** instead of the network, with a **MOCK** badge in the status bar and response header.
- **Local HTTP Mock Server**: Use the **HTTP Server** bar at the top of the **Mocks** page to set a **Port** (default `9000`), optionally enable **CORS** (`Access-Control-Allow-*` headers and preflight responses), and click **Start Server**. External browsers, mobile apps, or other services can call the clickable server URL (`http://127.0.0.1:9000`). Toggle the **Server Logs** drawer to inspect live hits, filter by **All**, **Matched**, or **Miss**, and search requests.

### Grouped endpoints, filtering and multi-case matching

Mock rules are grouped by endpoint (`METHOD + normalized path`) with a pinned case-tab bar across the top of the editor so all response variations for an endpoint stay together. Filter the rule list by search text or status chips (**All**, **Enabled**, **Disabled**, **Issues**).

When an incoming request hits the Mock Engine, enabled rules are evaluated by:

1. **Priority** (lowest integer wins first).
2. **Specificity** (when priorities tie): literal path segments beat `{param}` / `*`, which beat `**` catch-alls; more query, header, absent-header and body conditions beat fewer; an explicit HTTP method beats `ANY`.
3. **Rule order** as the final tie-breaker.

Each rule can match on:

- HTTP method (`GET`, `POST`, etc., or `ANY`) and path pattern (`/orders/{id}`, `/files/*`, `/proxy/**`)
- Required query parameters and headers
- **Absent headers** (for example, matching when `Authorization` is missing or blank)
- **Body conditions** using JSON path, Form fields, Multipart fields or plain-text assertions

If a higher-priority or more general rule intercepts everything meant for a later rule, Apiro flags the blocked rule as **SHADOWED** in the case list and offers a one-click **Fix priority** action.

### Responses, delays and failures

Each rule holds one or more **Responses** cycled in sequence (round-robin) on repeated calls. For every response you can set:

- HTTP status code, headers and response body (supports `${variable}` expansion)
- Simulated delay in milliseconds (`delayMillis`)
- Simulated transport failures (`TIMEOUT`, `CONNECTION`, `UNKNOWN_HOST`, `TLS`, `INVALID_REQUEST`, `BODY_TOO_LARGE`, `FILE_MISSING`, `OTHER`)

### Save as mock from any request or history item

Right-click a request in the tree or click **Save as mock** from a response or history entry to turn real traffic into a mock rule. If cases already exist for that endpoint, Apiro opens a case picker so you can:

- Create a **New case** (automatically extracts path, query and JSON/form/multipart body conditions)
- **Add response** to an existing rule's sequence
- **Replace** an existing case's response

### Forced cases with X-Mock-Case and Test match

Manifest-generated alternate status codes and global error cases match on a generated `X-Mock-Case` header (shown with a **Forced by header** badge in the editor). Add `-H "X-Mock-Case: <caseKey>"` or toggle the header in your request to deterministically trigger edge responses like `400`, `404` or `BusinessException`.

Click **Test match** in the **Mocks** toolbar and enter a method, path, headers and body. Apiro shows which enabled rule would win and takes you to it, without sending anything.

### Mock Profile and re-import drift tracking

Click **Mock profile** on the **Mocks** page to configure response templates for the whole project, plus JSON-path patches to the response wrapper (such as `$.code = UNAUTHORIZED` or `$.success = false`). There are five slots:

- `401 Unauthenticated`
- `403 Forbidden`
- `404 Not Found`
- `400 / 422 Validation`
- `500 Server Error`

![Mock Profile dialog configuring project-wide error slots and JSON-path patches](/images/desktop/desktop-mock-profile.png)

When your manifest declares global `errors`, Apiro fills the profile slots you haven't changed and applies your patches to the generated auth and error cases.

On manifest re-import:

- Unedited generated rules update automatically when their endpoint or response schema changes.
- Edited generated rules are preserved and marked **OUT OF DATE** with a **View diff** dialog showing current vs latest manifest output side by side, plus **Regenerate** or **Convert to manual**.
- Rules whose endpoint disappeared from the manifest are marked **ENDPOINT REMOVED** and kept until you delete them.

## Scenarios

A scenario runs requests in order and passes values from one step to the next, so you can test a whole workflow.

### Build a scenario

1. Create a scenario manually, select runs in **History -> Create Scenario**, or import suggested scenarios from a manifest.
2. Choose **Add step** or drag requests from the tree into the scenario.
3. Switch between **List** and **Diagram** views (with **Undo** / **Redo**, zoom, auto-arrange, and grid/snap toggles). In Diagram view, drag steps or nudge the active step with the arrow keys, and draw conditional branches.
4. Select any step to configure it in the floating step inspector.

![Scenario in list view with the settings of the selected step, its extracted values and assertions](/images/desktop/desktop-scenario-steps.png)

### Step settings

| Setting | What it does |
|---|---|
| Name | Defaults to the request name |
| Delay (ms) | Waits before the step runs |
| URL / Path override | Replaces the request URL for this step only |
| Headers, query | Adds or replaces values for this step only |
| Body override | Patches or replaces fields of the request body for this step only (uses snapshot override by default) |
| On failure | **Stop** the scenario, or **Continue** |

### Extract values from a response

Pull values from a response into scenario variables for downstream steps as `${name}`:

| Source | Example |
|---|---|
| JSON path | A field in the response body, such as `$.data.id` or `$.token` |
| Header | A response header |
| Regex | A pattern matched against the body |
| Status | The HTTP status code |

### Check the response

Add assertions to decide whether a step passes:

| Check | Operators |
|---|---|
| Status, JSON path, header, response time, body | equals, not equals, contains, not contains, exists, not exists, greater than, greater or equal, less than, less or equal, matches regex, is empty, not empty |

### Branches

Configure conditional branches between steps in Diagram or List view. Branches evaluate from top to bottom:

- Without branches, steps run sequentially.
- A branch fires when **all** or **any** of its rules match, or acts as an **else** fallback.
- Branch rules inspect status, JSON path, header, response time, body, variables, or whether the step passed or failed.

### Run a scenario over a CSV file

Open the scenario **Data** page to manage scenario variables and execute the scenario once per row of a `.csv` or `.tsv` file. Variable data links follow direct outgoing steps and active inbound links.

| Option | What it does |
|---|---|
| Delimiter | Comma, semicolon, tab or custom |
| First row is header | Maps column headers to `${columnName}` |
| Start and end row | Runs a slice of the file |
| Stop remaining rows on first failure | Halts the dataset run after the first failed row |

Reference columns as `${columnName}`, plus `${_row}`, `${_index}` and `${_total}`. Preview parsed columns and rows before starting.

![Dataset options for a CSV file with a preview of its columns and rows](/images/desktop/desktop-scenario-dataset.png)

### Run results

Each step displays its HTTP status, duration, response payload, extracted variables and assertion summary. Dataset runs track pass numbers such as **Pass 2/10** with iteration selector controls. Click **Stop** to cancel at any time. Completed runs are saved to scenario history.

![Scenario run results showing the status of each step and the pass number](/images/desktop/desktop-scenario-run.png)

## History

The project's history records every request you send and every scenario you run, with the responses (mocked ones too). Open **History** from the left rail to:

- Filter runs by search query, kind (**All**, **Requests**, **Scenarios**, **Mocked**), status (**All**, **2xx**, **3xx**, **4xx**, **5xx / Err**) and HTTP method.
- Open the **Inspector** side panel to view sent headers, response headers and formatted/tree response bodies.
- Select two runs and click **Compare (2)** to view a side-by-side response diff.
- Select two or more request runs and click **Create Scenario** to build a scenario from them. Apiro adds status assertions and detects values passed between calls, such as tokens or IDs.
- Replay a run, copy it as a cURL command, or save a response as a mock rule.

![History page listing the requests and scenario runs with filter chips, inspector, Compare and Create Scenario controls](/images/desktop/desktop-history.png)

## Settings and plugins

Open **Settings** from the top bar to change the app's preferences. There are six pages:

| Page | What you can change |
|---|---|
| General | **Theme** (including installed plugin themes), **Icon pack** (or **Theme default**), default project location, max recent projects |
| Editor | Code editor font family/size, tab size, spaces vs. tabs, line numbers, current-line highlight, per-language formatters and custom keywords, theme-aware syntax/UI color overrides, and a syntax-highlighted **JSON (settings)** editor with live validation |
| Requests | Default connect/socket timeouts, TLS certificate verification, cookies |
| History | Maximum retained history entries per project |
| Diagram | Scenario diagram grid measurement unit (`px`, `cm`, `mm`, `in`, `pt`), grid spacing, DPI and major grid interval |
| Plugins | Browse **Installed** plugins, search by name/ID, enable/disable, uninstall, open folder, reload, or switch to **Upload** to install a `.zip` archive from a URL or local file |

Request defaults apply whenever a project, folder or request does not override them.

![Settings dialog with the general, editor, request defaults, history, diagram and plugins pages](/images/desktop/desktop-settings.png)

To add your own themes or icon packs by hand, put the plugin folders in `~/.apiro/plugins/<plugin-id>` and click **Reload** under **Settings -> Plugins**. See the [Plugin Development Guide](apiro-plugins.md) to build your own or browse ready-made bundles in the [Plugins library](/plugins).

![Settings dialog showing the Plugins tab with installed themes and icon packs](/images/desktop/desktop-plugins.png)

## Logs, diagnostics and updates

- **Logs**: Application logs are written to `~/.apiro/logs/`. Open **Help -> View Logs...** to inspect logs inside Apiro or **Help -> Open Logs Folder** to browse the files directly.
- **Diagnostics bundle**: Choose **Help -> Export Diagnostics...** to save a `.zip` support bundle with authorization tokens, passwords, and API keys redacted automatically.
- **Documentation**: Open **Help -> Documentation** anytime to jump to this guide (`https://flexitech.publicvm.com/apiro/docs/desktop`).
- **Updates and issues**: Apiro checks for new releases by itself. You can also check with **Help -> Check for Updates...**. To report a bug, open **Help -> Report an Issue...** or visit [GitHub Issues](https://github.com/flexitech-mm/apiro/issues/new).

## Keyboard shortcuts

Press **Ctrl+/** (**Cmd+/** on macOS) or choose **Help -> Keyboard Shortcuts...** at any time to search shortcuts in-app. On macOS use **Cmd** in place of **Ctrl** (**Option** for **Alt**).

| Action | Shortcut |
|---|---|
| New project | Ctrl+Shift+N |
| Open project | Ctrl+O |
| New request | Ctrl+N |
| Save active tab | Ctrl+S |
| Search open projects | Ctrl+K |
| Open Command Palette | Ctrl+Shift+P |
| Toggle Quick Settings drawer | Ctrl+J |
| Toggle Requests sidebar | Ctrl+\ |
| Toggle Split Layout (Side-by-side / Top-Bottom) | Ctrl+Alt+L |
| Send the selected request or run scenario | Ctrl+Enter |
| Keyboard Shortcuts reference | Ctrl+/ |
| Close active dialog or overlay | Esc |
| Exit | Ctrl+Q |
| Rename an item in the tree | F2 |
| Remove an item in the tree | Delete |

## Where your data is kept

| What | Where |
|---|---|
| Requests, folders, environments, mocks, scenarios | Your `.apiro.json` project file |
| Secret values and captured environment values | In the `.apiro` folder next to the project file |
| Request history, payloads and scenario runs | Also in the `.apiro` folder next to the project file |
| App preferences and plugins | Saved in your user directory (`~/.apiro`) |

Deleting a project from disk removes its data; if moving a project manually, copy its `.apiro` folder alongside the `.apiro.json` file to keep secrets and history.

Project files also work with the [Apiro CLI](apiro-cli.md). Close a project in one tool before modifying it in the other so changes are not overwritten.

## Troubleshooting

| Problem | What to do |
|---|---|
| The manifest cannot be loaded | Check that your application is running and the URL ends in `/apiro/manifest` |
| `401` when loading the manifest | Paste the access token from your application's startup log or `apiro.token` |
| Requests return 401 or 403 | Check authorization on the project or folder and verify secret values in the active environment, or run **File -> Project Doctor...** |
| Requests hit mocks unexpectedly (or live server instead of mocks) | Check the **MOCK** badge in the status bar and switch environments |
| Response shows **Contract Drift** | Click or hover the **Contract Drift** badge to inspect status or field mismatches against the imported manifest schema |
| A mock rule is marked `SHADOWED` | Select the rule and click **Fix priority** or adjust its conditions/priority so a broader rule does not match first |
| A variable is marked unknown | Define it on the project, active environment, folder or **Before send** computed values, or click **Variables** in the URL preview bar |
| A path value such as `${id}` is empty | Set it on the folder that holds the request |
| HTTPS errors on a test server | Turn off **Verify TLS certificates** in settings or click **TLS verify** in the status bar for local development only |
| A request or mock rule stays after removal from code | Removed items are kept intentionally (`ENDPOINT REMOVED` for mocks). Delete them when no longer needed |

## Current limits

- Simultaneous edits in Desktop and CLI on the same open project are not merged automatically.
- Secrets in `.apiro` are stored unencrypted on disk; keep `.apiro` out of version control.
