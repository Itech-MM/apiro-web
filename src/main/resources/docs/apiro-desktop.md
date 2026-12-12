# Apiro Desktop

Explore, send and test your application's API, simulate responses with built-in mocks, and chain requests into stateful scenarios.

## Contents

- [Requirements](#requirements)
- [Install](#install)
- [Quick start](#quick-start)
- [The window](#the-window)
- [Projects](#projects)
- [Create a project from your application](#create-a-project-from-your-application)
- [Update a project when your API changes](#update-a-project-when-your-api-changes)
- [Requests](#requests)
- [Before send and After response](#before-send-and-after-response)
- [Variables](#variables)
- [Environments](#environments)
- [Authorization](#authorization)
- [Folders and inheritance](#folders-and-inheritance)
- [Mocks](#mocks)
- [Scenarios](#scenarios)
- [History](#history)
- [Settings and plugins](#settings-and-plugins)
- [Keyboard shortcuts](#keyboard-shortcuts)
- [Where your data is kept](#where-your-data-is-kept)
- [Troubleshooting](#troubleshooting)
- [Current limits](#current-limits)

## Requirements

- Windows, macOS or Linux
- Java 17 or later, if your download does not include a bundled runtime

## Install

1. Download the Apiro Desktop package for your operating system.
2. Run the installer or unpack the archive.
3. Open **Apiro**.

## Quick start

1. Make your application publish its API with the [Apiro SDK](apiro-sdk.md), then start your application.
2. In Apiro Desktop, choose **New Project**.
3. Choose **Running application**, enter `http://localhost:8080/apiro/manifest`, and paste the access token if your application asks for one.
4. Click **Load**, review the endpoints (and any generated mock cases), and choose **Import**.
5. Open a request in the tree and press **Ctrl+Enter** (**Cmd+Enter** on macOS) to send it.

## The window

![Apiro Desktop main window with the request tree on the left, the request editor in the center and the response panel below it](/images/desktop/desktop-window.png)

| Area | What it does |
|---|---|
| Left rail | Switch between **Requests**, **History**, **Environments** and **Mocks** |
| Request tree | Your folders, requests and scenarios. Drag to reorder or move |
| Request editor (center) | Open tabs for requests and scenarios. Edit independently without losing drafts on other tabs |
| Response panel | Status, time, size, headers, captures and formatted body of the last response |
| Status bar | Save state, active environment, **MOCK** mode indicator, TLS and cookie status |

When nothing is open, the welcome page offers quick actions (**New Request**, **New Folder**, **Open Project**, **Import**) and recent projects.

## Projects

A project is one file ending in `.apiro.json`. It stores your requests, folders, environments, variables, computed values, prerequisites, captures, mock rules, mock profile and scenarios. Commit it alongside your service code or open the same file in the [Apiro CLI](apiro-cli.md).

| Action | How |
|---|---|
| New project | **Ctrl+Shift+N** |
| Open project | **Ctrl+O**, or choose from **Open Recent** |
| Switch between open projects | Use the project switcher or search with **Ctrl+K** |
| Save active tab | **Ctrl+S** saves the currently active tab without committing or dropping drafts on other open tabs |

![Search dialog listing requests, folders, environments and variables across the open projects](/images/desktop/desktop-search.png)

Project settings (name, base URL, **Before send** defaults, authorization, headers, variables, request defaults and manifest source) are in **Project Settings**.

## Create a project from your application

Apiro creates a project directly from your application's manifest, a JSON description of its endpoints, schemas, security and declared responses.

![New project dialog with the choice between a running application and a manifest file](/images/desktop/desktop-new-project.png)

1. Choose **New Project**, then enter a name and folder for the `.apiro.json` file.
2. Choose where to read the manifest from:
   - **Running application**: enter the manifest URL, for example `http://localhost:8080/apiro/manifest`. Add the access token if the app asks for one.
   - **Manifest file**: browse to a file such as `manifest.json`, and enter the base URL, for example `http://localhost:8080`.
3. Click **Load**. Apiro fetches and validates the manifest.
4. **Review**: choose folders and requests with **Select all** or **Select none**. When endpoints declare responses or global errors, Review also displays how many mock cases will be generated per endpoint.
5. Click **Import**.

The access token is used only for fetching the manifest and is not saved in the project.

## Update a project when your API changes

Open **Project Settings**, open the manifest source page, and import again. Apiro compares the new manifest with what you imported before:

- New requests are added and changed requests are updated.
- **Nothing is deleted.** Requests no longer present in the code are listed as removed and kept in your tree.
- Open tabs with unsaved edits are skipped so your work in progress is never overwritten.
- Generated mock rules track schema drift: unedited rules regenerate cleanly, while edited rules stay untouched and are marked **Out of date** so you can inspect a diff or regenerate on your own terms.

You can scope comparisons to **Everything imported so far** or **Only these folders**.

## Requests

A request has a method, a URL and these sections:

| Part | What it is |
|---|---|
| Params | Query parameters with per-row enable switches |
| Headers | Request headers with per-row enable switches |
| Authorization | Inherit from folder or project, None, Basic, Bearer or API key |
| Body | None, JSON, XML, Text, HTML, Form, Multipart (fields and files) or Binary |
| Settings | Connect/socket timeouts, redirects, proxy and TLS verification for this request |

Send with **Ctrl+Enter** (**Cmd+Enter** on macOS). The response panel formats JSON automatically and shows headers, timing breakdown and payload size.

![Request editor with the query, headers, authorization and body sections above the response](/images/desktop/desktop-request-editor.png)

To add your own items: **New Request** (**Ctrl+N**) or **New Folder**. Press **F2** to rename and **Delete** to remove an item in the tree.

### Imported requests

Requests imported from your application come with their path/query/header parameters, content types, body shapes and validation constraints already populated. Path variables such as `${id}` start empty on their folder so you can fill them once and reuse them across endpoints in that folder.

## Before send and After response

Next to the URL bar, **Before send** and **After response** give every request automated setup and value extraction without writing external scripts. **Before send** can also be configured on a folder or project and inherited down the tree.

![Request toolbar showing Before send and After response panels for computed values, prerequisites, and captures](/images/desktop/desktop-before-after.png)

### Computed values

Define computed variables in **Before send** that evaluate fresh before a request runs. Click **Preview values** to verify outputs before sending.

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

Extract values from the response using **JSON path**, **Header**, **Regex** or **Status**, and store them either in the **Session** (in-memory for the open session) or in the active **Environment** (persisted). Captures also support optional lifetimes (**Expires in**, **Expires at**, or reading a JWT `exp` claim automatically) so prerequisites know when to refresh a token.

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

An environment is a named set of variables, such as `dev`, `staging` or `mock`. Switch the active environment from the top bar or from the **Environments** page in the left rail.

![Environments page with the values of the active environment](/images/desktop/desktop-environments.png)

## Authorization

Configure authorization once on a project or folder and let child requests inherit it, or override per request.

| Type | Variables to set |
|---|---|
| Bearer token | `token` |
| Basic | `username`, `password` |
| API key | `apiKeyName`, `apiKey` |

If your application declares its authentication scheme in the SDK, imported restricted requests already reference these variables.

> **Secrets are stored locally outside the `.apiro.json` file** inside the `.apiro` folder next to it, so you can share or commit the project file safely without committing credentials. Secret files are not encrypted; do not share the `.apiro` folder.

## Folders and inheritance

Folders share authorization, headers, variables, **Before send** rules (computed values and prerequisites) and request settings with every request inside them. Subfolders and individual requests can override any inherited entry.

## Mocks

Open **Mocks** from the left rail to inspect, edit and test local mock rules for your project without starting an external server.

![Mocks page with grouped endpoints, case tabs, Mock profile and Test match](/images/desktop/desktop-mocks.png)

### Mock mode

Toggle or create a **Mock environment** directly from the banner at the top of the **Mocks** page (or mark an environment as a mock environment in **Environments**). Whenever a mock environment is active:

- Sending a request (or running a scenario) routes traffic through Apiro's built-in **Mock Engine** instead of the network.
- A **MOCK** badge appears in the status bar and in response metadata.
- Switching back to a normal environment returns requests to live HTTP traffic with zero edits.

### Grouped endpoints and multi-case matching

Mock rules are grouped by endpoint (`METHOD + normalized path`) with a pinned case-tab bar across the top of the editor so all response variations for an endpoint stay together.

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

Click **Test match** in the **Mocks** toolbar to simulate any HTTP method, path, headers and body against your enabled rules and jump straight to the winning rule without sending traffic.

### Mock Profile and re-import drift tracking

Click **Mock profile** on the **Mocks** page to configure project-wide response templates and JSON-path envelope patches (such as `$.code = UNAUTHORIZED` or `$.success = false`) across five standard slots:

- `401 Unauthenticated`
- `403 Forbidden`
- `404 Not Found`
- `400 / 422 Validation`
- `500 Server Error`

![Mock Profile dialog configuring project-wide error slots and JSON-path patches](/images/desktop/desktop-mock-profile.png)

When your manifest declares global `errors`, Apiro automatically seeds uncustomized profile slots and applies your patches to generated auth and error cases.

On manifest re-import:

- Unedited generated rules update automatically when their endpoint or response schema changes.
- Edited generated rules are preserved and marked **OUT OF DATE** with a **View diff** dialog showing current vs latest manifest output side by side, plus **Regenerate** or **Convert to manual**.
- Rules whose endpoint disappeared from the manifest are marked **ENDPOINT REMOVED** and kept until you delete them.

![Mock diff dialog comparing an edited rule against the latest manifest case](/images/desktop/desktop-mock-diff.png)

## Scenarios

A scenario runs a sequence of requests in order, passing extracted values from one step to the next to verify an entire workflow.

### Build a scenario

1. Create a scenario, then choose **Add step** or drag requests from the tree into it.
2. Switch between **List** and **Diagram** views. In Diagram view, drag steps to arrange the flow and draw conditional branches.
3. Select any step to configure it.

![Scenario in list view with the settings of the selected step, its extracted values and assertions](/images/desktop/desktop-scenario-steps.png)

### Step settings

| Setting | What it does |
|---|---|
| Name | Defaults to the request name |
| Delay (ms) | Waits before the step runs |
| URL / Path override | Replaces the request URL for this step only |
| Headers, query | Adds or replaces values for this step only |
| Body override | Patches or replaces fields of the request body for this step only |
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

Add assertions to determine whether a step passes:

| Check | Operators |
|---|---|
| Status, JSON path, header, response time, body | equals, not equals, contains, not contains, exists, not exists, greater than, greater or equal, less than, less or equal, matches regex, is empty, not empty |

### Branches

Configure conditional branches between steps in Diagram or List view. Branches evaluate from top to bottom:

- Without branches, steps run sequentially.
- A branch fires when **all** or **any** of its rules match, or acts as an **else** fallback.
- Branch rules inspect status, JSON path, header, response time, body, variables, or whether the step passed or failed.

### Run a scenario over a CSV file

Open **Dataset** to execute the scenario once per row of a `.csv` or `.tsv` file.

| Option | What it does |
|---|---|
| Delimiter | Comma, semicolon, tab or custom |
| First row is header | Maps column headers to `${columnName}` |
| Start and end row | Runs a slice of the file |
| Stop remaining rows on first failure | Halts the dataset run after the first failed row |

Reference columns as `${columnName}`, plus `${_row}`, `${_index}` and `${_total}`. Preview parsed columns and rows before starting.

![Dataset options for a CSV file with a preview of its columns and rows](/images/desktop/desktop-scenario-dataset.png)

### Run results

Each step displays its HTTP status, duration, response payload, extracted variables and assertion summary. Dataset runs track pass numbers such as **Pass 2/10**. Click **Stop** to cancel at any time. Completed runs are saved to scenario history.

![Scenario run results showing the status of each step and the pass number](/images/desktop/desktop-scenario-run.png)

## History

Every request sent and scenario executed is recorded in the project's history along with its response (including mocked responses). Open **History** from the left rail to filter, inspect, replay or save a response as a mock rule.

![History page listing the requests and scenario runs that were sent](/images/desktop/desktop-history.png)

## Settings and plugins

Open **Settings** from the top bar to configure application preferences across four sections:

| Page | What you can change |
|---|---|
| General | **Theme** (including installed plugin themes), **Icon pack**, default project location, max recent projects |
| Requests | Default connect/socket timeouts, TLS certificate verification, cookies |
| History | Maximum retained history entries per project |
| Plugins | Browse installed plugins, filter by name/ID, enable/disable, uninstall, reload, or install a `.zip` archive from file or URL |

Request defaults apply whenever a project, folder or request does not override them.

![Settings dialog with the general, request defaults, history and plugins pages](/images/desktop/desktop-settings.png)

To author or drop in custom themes and icon packs manually, place plugin folders inside `~/.apiro/plugins/<plugin-id>` and click **Reload** under **Settings -> Plugins**.

![Settings dialog showing the Plugins tab with installed themes and icon packs](/images/desktop/desktop-plugins.png)

## Keyboard shortcuts

On macOS use **Cmd** in place of **Ctrl**.

| Action | Shortcut |
|---|---|
| New project | Ctrl+Shift+N |
| Open project | Ctrl+O |
| New request | Ctrl+N |
| Save active tab | Ctrl+S |
| Search open projects | Ctrl+K |
| Send the selected request | Ctrl+Enter |
| Rename an item in the tree | F2 |
| Remove an item in the tree | Delete |

## Where your data is kept

| What | Where |
|---|---|
| Requests, folders, environments, mocks, scenarios | Your `.apiro.json` project file |
| Secret values and captured environment values | In the `.apiro` folder next to the project file |
| Request history and scenario runs | Also in the `.apiro` folder next to the project file |
| App preferences and plugins | Saved in your user directory (`~/.apiro`) |

Deleting a project from disk removes its data; if moving a project manually, copy its `.apiro` folder alongside the `.apiro.json` file to keep secrets and history.

Project files also work with the [Apiro CLI](apiro-cli.md). Close a project in one tool before modifying it in the other so changes are not overwritten.

## Troubleshooting

| Problem | What to do |
|---|---|
| The manifest cannot be loaded | Check that your application is running and the URL ends in `/apiro/manifest` |
| `401` when loading the manifest | Paste the access token from your application's startup log or `apiro.token` |
| Requests return 401 or 403 | Check authorization on the project or folder and verify secret values in the active environment |
| Requests hit mocks unexpectedly (or live server instead of mocks) | Check the **MOCK** badge in the status bar and switch environments |
| A mock rule is marked `SHADOWED` | Select the rule and click **Fix priority** or adjust its conditions/priority so a broader rule does not match first |
| A variable is marked unknown | Define it on the project, active environment, folder or **Before send** computed values |
| A path value such as `${id}` is empty | Set it on the folder that holds the request |
| HTTPS errors on a test server | Turn off **Verify TLS certificates** in settings for local development only |
| A request or mock rule stays after removal from code | Removed items are kept intentionally (`ENDPOINT REMOVED` for mocks). Delete them when no longer needed |

## Current limits

- Simultaneous edits in Desktop and CLI on the same open project are not merged automatically.
- Secrets in `.apiro` are stored unencrypted on disk; keep `.apiro` out of version control.
