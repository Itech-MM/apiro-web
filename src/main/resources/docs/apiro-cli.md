# Apiro CLI

Use the Apiro CLI to send your application's API requests, run scenarios with CI reports, serve mocks over HTTP and check your project setup from the command line.

It runs in a terminal, a shell script or CI, and works with the same `.apiro.json` project files as [Apiro Desktop](apiro-desktop.md).

New here, with no project yet? Start with [Create a project](#create-a-project).

## Contents

- [Requirements](#requirements)
- [Install](#install)
- [Quick start](#quick-start)
- [Before you start](#before-you-start)
- [See your projects](#see-your-projects)
- [List requests and scenarios](#list-requests-and-scenarios)
- [Show a request or export cURL](#show-a-request-or-export-curl)
- [Send a request](#send-a-request)
- [Change a request before sending](#change-a-request-before-sending)
- [Preview without sending](#preview-without-sending)
- [Scenarios and CI reports](#scenarios-and-ci-reports)
- [Mock rules and local mock server](#mock-rules-and-local-mock-server)
- [Diagnose project setup](#diagnose-project-setup)
- [Environments](#environments)
- [Variables](#variables)
- [Passwords, tokens and API keys](#passwords-tokens-and-api-keys)
- [Create a project](#create-a-project)
- [Update a project](#update-a-project)
- [Add or remove a project](#add-or-remove-a-project)
- [Use in scripts](#use-in-scripts)
- [Where your data is kept](#where-your-data-is-kept)
- [Troubleshooting](#troubleshooting)
- [Current limits](#current-limits)
- [All commands](#all-commands)

## Requirements

- Windows (x64), macOS (Apple Silicon), or Linux (amd64)
- Self-contained v{{appVersion}} portable archives include a bundled Java runtime (no separate Java installation is required)

## Install

Download Apiro CLI v{{appVersion}} for your operating system. All files and checksums are on the [v{{appVersion}} Release page]({{releaseUrl}}):

| Platform | Download | Launcher |
|---|---|---|
| Windows (x64) | [apiro-cli-{{appVersion}}-windows-x64.zip]({{cliWindowsUrl}}) | `apiro.exe` |
| macOS (Apple Silicon) | [apiro-cli-{{appVersion}}-macos-arm64.tar.gz]({{cliMacosUrl}}) | `apiro` |
| Linux (amd64) | [apiro-cli-{{appVersion}}-linux-amd64.tar.gz]({{cliLinuxUrl}}) | `apiro` |

1. Download and unpack the archive for your operating system.
2. Add the extracted `apiro-cli-{{appVersion}}` directory to your `PATH` so `apiro` is available anywhere.
3. Verify the installation:

```
apiro help
```

> **Note:** Each archive bundles its own Java runtime (`apiro.exe` on Windows; `./apiro` on macOS/Linux). On macOS, if Gatekeeper blocks an archive downloaded from a browser, clear the quarantine attribute with `xattr -cr ./apiro-cli-{{appVersion}}`.

## Quick start

Make your application publish its API with the [Apiro SDK](apiro-sdk.md), start it, then run:

```
apiro import shop --from http://localhost:8080/apiro/manifest --token <token>
apiro env add shop dev
apiro doctor shop -e dev
apiro list shop
apiro send shop <request-id> -e dev --pretty
```

`shop` is the project name you choose. Copy `<request-id>` (or a unique prefix of it) from `apiro list`. You can also import directly from an OpenAPI 3.x / Swagger 2.0 JSON spec or a Postman Collection v2.x JSON file.

## Before you start

The examples below use a project named `shop` and an environment named `dev`. Replace them with your own names, and `<request-id>` with an id from [`apiro list`](#list-requests-and-scenarios).

In PowerShell, macOS or Linux shells, wrap any argument containing `${...}` in single quotes so the shell does not expand it.

For built-in help on any command:

```
apiro help
apiro help send
apiro help scenario
apiro help mock
apiro help doctor
```

## See your projects

```
apiro projects
```

Shows each project's name and file path. A project marked `(file not found)` was moved or deleted.

## List requests and scenarios

```
apiro list shop
```

```
Project: shop (file version 5)

Environments
  dev

Scenarios
  (none)

Requests
  3f0c9a52-6d1e-4b7a-9c58-2a41e7d0b913  POST    Auth / login
  a84e21c7-0b5f-4e39-8d6a-7c92f1b3e504  GET     Orders / getOrder
```

Pass `--json` to print the project listing as structured JSON. Use each request's id in `show` and `send`, since two folders can hold requests with the same name.

## Show a request or export cURL

```
apiro show shop <request-id>
```

```
Auth / login
  Id:     3f0c9a52-6d1e-4b7a-9c58-2a41e7d0b913
  Method: POST
  URL:    ${baseUrl}/auth/login

Authorization (from project)
  None

Body (JSON, application/json)
{
  "login_name": "",
  "password": ""
}

Variables
  baseUrl  http://localhost:8080  from project
```

Nothing is sent. You see the saved request, each variable it uses and where the value comes from. Give any variable marked `(missing)` a value before you send.

| Command | Result |
|---|---|
| `apiro show shop <request-id> -e dev` | Includes values from `dev` |
| `apiro show shop <request-id> --body` | Prints only the request body |
| `apiro show shop <request-id> --body > body.json` | Saves the body to a file you can edit |
| `apiro show shop <request-id> --json` | Prints request details as JSON |
| `apiro show shop <request-id> -e dev --curl` | Prints the request as a `curl` command with secrets masked |
| `apiro show shop <request-id> -e dev --curl --reveal` | Prints the `curl` command with unmasked secret values |

Secret values and credentials are hidden in default output unless `--reveal` is passed with `--curl`.

## Send a request

```
apiro send shop <request-id> -e dev
```

Prints the response body to standard output and prints the status line (status, time, size) to standard error. No environment is active unless passed with `-e`. When `-e` selects a **mock environment** (or when `--mock` is passed), Apiro evaluates the project's local mock rules instead of opening a network connection.

| Option | What it does |
|---|---|
| `-e`, `--env <name>` | Uses the values of this environment |
| `--var <name=value>` | Sets a variable for this send only (repeatable) |
| `-i`, `--include` | Prints response status and headers before the body |
| `--pretty` | Indents a JSON or XML response |
| `--json` | Prints the full result as JSON |
| `--fail` | Exits with code `3` when status is 400 or higher |
| `--allow-unresolved` | Sends even when some variables have no value |
| `--mock` | Sends against the mock engine instead of the network |

`apiro send` validates JSON and XML request bodies before sending and reports syntax errors early.

Save a formatted response to a file:

```
apiro send shop <request-id> -e dev --pretty > response.json
```

To trigger a specific manifest-generated edge or error mock case when using mocks, pass `-H "X-Mock-Case: <caseKey>"`.

## Change a request before sending

Overrides apply to one `send` only. Your saved `.apiro.json` file doesn't change.

### Query parameters and headers

```
apiro send shop <request-id> -e dev --query page=2 --query limit=10
apiro send shop <request-id> -e dev -H "X-Trace: 1"
```

`--query` and `-H` (`--header`) add or replace values and enable disabled saved query parameters for that send.

### Single fields of a JSON body

```
apiro send shop <request-id> -e dev --set customer.name="John Smith"
apiro send shop <request-id> -e dev --set items[0].qty:=5
apiro send shop <request-id> -e dev --remove customer.note
```

| Option | What it does |
|---|---|
| `--set path=value` | Sets a field as a string |
| `--set path:=value` | Sets a field to a number, `true`, `false`, `null`, object or array |
| `--remove path` | Removes a field |

### The whole body

Save the body, edit it, and send the file:

```
apiro show shop <request-id> --body > body.json
apiro send shop <request-id> -e dev --body-file body.json
```

Save edited files as UTF-8. You can also pass a short inline body with `--body`. Use either `--body` / `--body-file` or `--set` / `--remove`, not both.

## Preview without sending

Add `--dry-run` to see the final URL, headers, authorization and body without sending:

```
apiro send shop <request-id> -e dev --set qty:=5 --dry-run
```

Nothing is sent, and secret values are masked as `***`.

## Scenarios and CI reports

You can list a project's scenarios and run them in a terminal or a CI pipeline. Runs can loop over a CSV or TSV file and write JUnit and HTML reports.

```
apiro scenario list shop
apiro scenario run shop "Checkout Flow" -e dev --fail
apiro scenario run shop "Checkout Flow" -e ci --dataset users.csv --junit reports/junit.xml --html reports/report.html --fail
```

| Option for `scenario run` | What it does |
|---|---|
| `-e`, `--env <name>` | Active environment name (supports mock environments) |
| `--var <name=value>` | Override a variable for this run (repeatable) |
| `--dataset <file>` | Run once per row of a CSV/TSV file |
| `--delimiter <char>` | Dataset delimiter (default: comma, or tab for `.tsv`) |
| `--no-header` | Treat first dataset row as data rather than headers |
| `--start-row <n>` | 1-based start row for dataset |
| `--end-row <n>` | 1-based end row for dataset |
| `--stop-on-fail` | Halt remaining dataset rows after first failure |
| `--junit <file>` | Write JUnit XML report to `<file>` |
| `--html <file>` | Write HTML report to `<file>` |
| `--json` | Print structured JSON run summary to stdout |
| `--fail` | Exit with code `3` if the scenario or any dataset pass fails |
| `-q`, `--quiet` | Suppress banner and verbose step progress |

```terminal
$ apiro scenario run shop "Checkout Flow" -e dev --fail
Running scenario: Checkout Flow

[PASSED] 1. Auth / login  200  38 ms
    extract token = ***
    pass status == 200
[PASSED] 2. Orders / create  201  51 ms
    extract orderId = ord_1042
    pass status == 201
[PASSED] 3. Orders / getOrder  200  29 ms
    pass $.id == "ord_1042"

Scenario passed in 118 ms: 3 passed, 0 failed, 0 skipped
```

`<scenario-id-or-name>` matches by scenario id, unique id prefix, name, or `Folder / Name` path.

## Mock rules and local mock server

These commands work with the mock rules in the project, including the ones created by `import` and `update`:

| Command | What it does |
|---|---|
| `apiro mock list <project>` | Lists mock rules in priority order with status, `absent=` headers, `case=` (`X-Mock-Case`) and responses |
| `apiro mock list <project> --json` | Prints mock rule summaries as JSON |
| `apiro mock show <project> <rule-id>` | Prints full match conditions and responses for one rule as JSON |
| `apiro mock enable <project> <rule-id>` | Enables a rule and saves the project |
| `apiro mock disable <project> <rule-id>` | Disables a rule and saves the project |
| `apiro mock serve <project>` | Starts a local HTTP mock server backed by the project's mock rules |

`<rule-id>` accepts either the full rule id or a unique id prefix from `apiro mock list`.

```terminal
$ apiro mock list shop
Project: shop (3 mock rules)

  8f2c1a40  [on ]  prio=10  POST   /auth/login -> 200  (Valid login) [generated]
  a19d4e02  [on ]  prio=20  GET    /orders/{id}  case=404 -> 404  (Order not found) [generated]
  c44b71e9  [off]  prio=30  GET    /orders/{id}  absent=Authorization -> 401 [generated, edited]

$ apiro mock show shop 8f2c1a40
{
  "id": "8f2c1a40-6d1e-4b7a-9c58-2a41e7d0b913",
  "name": "Valid login",
  "enabled": true,
  "priority": 10,
  "method": "POST",
  "path": "/auth/login"
}
```

`apiro mock list` tags each rule with its status:

- `generated`: auto-generated from the manifest and up to date
- `generated, edited`: generated rule customized in Desktop
- `out of date`: manifest schema or signature changed since the rule was edited
- `endpoint removed`: endpoint was removed from the manifest (rule kept)
- `manual` / `captured`: created manually or captured from a request/history response

### Serve mocks over HTTP

Start a local HTTP mock server for frontend apps, mobile simulators, or integration tests:

```
apiro mock serve shop --port 9000 -e mock --cors --watch
```

| Option for `mock serve` | What it does |
|---|---|
| `--port <number>` | Port to listen on (default: `9000`) |
| `--host <address>` | Host address to bind (default: `127.0.0.1`) |
| `-e`, `--env <name>` | Resolve `${variable}` values in mock responses using this environment |
| `--cors` | Respond to CORS preflight (`OPTIONS`) and set `Access-Control-Allow-*` headers |
| `--watch` | Watch the `.apiro.json` file and hot-reload rules when it changes |

## Diagnose project setup

Run `apiro doctor` to check a project for a missing `baseUrl`, empty or unset auth secrets, unresolved `${...}` variables, invalid JSON/XML bodies, missing upload files, broken scenario body overrides, and shadowed mock rules. It prints a command to fix each one.

```
apiro doctor shop -e dev
apiro doctor shop -e ci --fail
```

| Option | What it does |
|---|---|
| `-e`, `--env <environment>` | Check against this environment (defaults to active or single environment) |
| `--json` | Print the diagnostic report as JSON |
| `--fail` | Exit with code `1` when any error is found |

```terminal
$ apiro doctor shop -e dev
Doctor: shop (environment: dev)

  [ERROR] Unresolved variable ${orderId}
          Used in GET Orders / getOrder (URL)
          Fix: apiro var set shop orderId <value> --folder "Orders"
  [WARN]  Secret token has no value on this machine
          Referenced by Authorization (Bearer)
          Fix: apiro var set shop token <value> -e dev --secret

Summary: 1 error(s), 1 warning(s).
```

## Environments

An environment is a named set of variables, for example one for local dev, one for staging and one for mocks.

| Command | What it does |
|---|---|
| `apiro env list shop` | Lists environments |
| `apiro env add shop dev` | Adds an environment |
| `apiro env remove shop dev` | Removes an environment with all its values and secrets |

Select an environment with `-e` when sending or running scenarios:

```
apiro send shop <request-id> -e dev
```

## Variables

Reference `${name}` in URLs, parameters, headers, authorization or bodies, and manage values with `var`:

```
apiro var set shop userId 5 -e dev
apiro var list shop
apiro var remove shop userId -e dev
```

Without `-e`, values apply project-wide. Omit the value to enter it interactively:

```
apiro var set shop userId -e dev
```

If a value starts with `-`, place `--` before it:

```
apiro var set shop offset -e dev -- -5
```

Set a per-environment base URL:

```
apiro var set shop baseUrl https://test.example.com -e dev
```

### Folder values

Scope a variable to a folder:

```
apiro var set shop id 5 --folder Orders
```

In imported projects, path parameters such as `${id}` start out empty on their folder. Set them here. If several folders have the same name, `var set` lists their ids so you can pick one.

### Which value is used

When a variable exists in multiple scopes, the first match wins:

1. `--var` on `send` or `scenario run`
2. Folder closest to the request
3. Environment selected with `-e`
4. Project

### Generated values

Built-in dynamic variables generate a new value on every send:

| Variable | Value |
|---|---|
| `${$uuid}` | Unique UUID v4 |
| `${$timestamp}` | Epoch time in milliseconds |
| `${$isoTimestamp}` | Current UTC ISO-8601 date and time |
| `${$randomInt}` | Random integer |
| `${$randomEmail}` | Random `@example.test` email address |
| `${$randomString}` | Random alphanumeric string |

## Passwords, tokens and API keys

Store credentials as secrets inside an environment. Omit the value to type it without exposing it in shell history:

```
apiro var set shop token -e dev --secret
```

Secrets are masked in `var list` and `show`. Only environment variables can be marked secret.

When your application declares security in the SDK, imported requests already reference these variables:

| Authorization | Variables to set |
|---|---|
| Bearer token | `token` |
| Basic | `username`, `password` |
| API key | `apiKeyName`, `apiKey` |

You can also add authorization to a single send, or use a secret inside a JSON body:

```
apiro send shop <request-id> -e dev -H "Authorization: Bearer ${token}"
apiro var set shop password -e dev --secret
apiro send shop <request-id> -e dev --set password=${password}
```

## Create a project

Apiro builds a project from your application's manifest (see the [Apiro SDK](apiro-sdk.md)), an OpenAPI 3.x / Swagger 2.0 JSON spec, or a Postman Collection v2.x JSON file.

From a running application:

```
apiro import shop --from http://localhost:8080/apiro/manifest
```

If the application enforces an access token, add `--token <token>` (the token is never saved).

From an exported manifest, OpenAPI/Swagger JSON, or Postman v2.x JSON file:

```
apiro import shop --from shop-manifest.json --base-url http://localhost:8080
apiro import shop --from openapi.json --base-url http://localhost:8080
apiro import shop --from collection.postman_collection.json
```

When importing endpoints that declare responses or global errors, Apiro also generates default mock cases (including `401 Unauthenticated` cases for restricted endpoints) and prints the mock rule count.

Project names may contain up to 64 letters, digits, `-` or `_` and start with a letter or digit (case-insensitive).

Next, [add an environment](#environments), run [`apiro doctor`](#diagnose-project-setup) if needed, and [list requests](#list-requests-and-scenarios).

## Update a project

Re-import the manifest after code changes:

```
apiro update shop
```

Pass `--token <token>` if the application requires it.

- New requests are added and changed requests are updated.
- Nothing is deleted: endpoints removed from code are reported and kept.
- Requests with unsaved edits in Desktop are skipped and left untouched.
- Generated mock rules track drift: unedited rules regenerate cleanly, edited rules stay intact and are flagged **out of date**, and removed-endpoint rules stay kept.

To point an existing project at a new manifest source or base URL:

```
apiro update shop --from http://localhost:9090/apiro/manifest
apiro update shop --base-url http://localhost:9090
```

## Add or remove a project

Register an existing `.apiro.json` file (such as one created in Apiro Desktop):

```
apiro add shop "C:\Projects\shop.apiro.json"
```

The file stays in place. Pass `--from` on `apiro update` the first time you update it from a manifest.

Unregister a project without deleting its file:

```
apiro remove shop
```

Most commands also accept a `.apiro.json` file path instead of a registered project name. `update` and `remove` require a registered name.

## Use in scripts

Response bodies go to `stdout`. Status lines and warnings go to `stderr`, so they don't end up in your pipes.

| Exit code | Meaning |
|---|---|
| 0 | Success (`send` received a response, or `scenario run` passed) |
| 1 | Runtime failure (e.g., server unreachable, or `doctor --fail` found an error) |
| 2 | Invalid command, missing argument, or unresolved variable |
| 3 | With `--fail`, HTTP status was 400+ (`send`) or a scenario/dataset run failed (`scenario run`) |

```
apiro send shop <request-id> -e dev --fail -q
echo %ERRORLEVEL%
```

On macOS and Linux, check `echo $?`.

| Setting | Effect |
|---|---|
| `-q`, `--quiet` or `--no-banner` | Suppresses the start-up banner |
| `--json` | Outputs structured JSON without the banner |
| `APIRO_BANNER=off` | Disables the banner globally |
| `NO_COLOR` | Disables ANSI color in output |

### Example for CI

```
apiro import shop --from shop-manifest.json --base-url http://localhost:8080 -q
apiro var set shop token "$API_TOKEN" -e ci --secret
apiro doctor shop -e ci --fail -q
apiro scenario run shop "Checkout Flow" -e ci --junit reports/junit.xml --html reports/report.html --fail -q
```

## Where your data is kept

Projects imported through the CLI are stored in `~/.apiro-cli` (override with `APIRO_HOME`). Each project has a `.apiro` folder next to it that holds secrets and local history.

> **Secrets are stored as plain text.** Do not commit or share the `.apiro` folder.

Close a project in Apiro Desktop before modifying it with CLI commands so neither tool overwrites the other.

## Troubleshooting

| Message or problem | What to do |
|---|---|
| `No project named ...` | Run `apiro projects` to check registered project names |
| `No request with id ...` | Run `apiro list <project>` and copy the id |
| `No mock rule ...` | Run `apiro mock list <project>` and copy the rule id or unique prefix |
| `Undefined variables: ...` | Pass `-e <env>` or set values with `apiro var set`, or run `apiro doctor` |
| `secret ... has no value on this machine` | Set it with `apiro var set ... --secret` |
| Status is 401 or 403 | Verify your token and header config using `--dry-run` |
| Path variable is empty in URL | Set it on its folder with [`--folder`](#folder-values) |
| `A project file is already there` | Register it using the `apiro add` command shown in the error |
| The manifest cannot be loaded | Verify the app is running, the URL ends in `/apiro/manifest`, and the token is valid |

## Current limits

- Form, multipart and binary bodies cannot be edited inline via CLI `--set`.
- Single-send CLI overrides (`--set`, `--query`, `-H`) are not written back to the `.apiro.json` file.

## All commands

| Command | What it does |
|---|---|
| `apiro projects` | Shows registered projects |
| `apiro list <project>` | Lists requests, environments and scenarios |
| `apiro show <project> <request-id>` | Inspects one request, its variables, or exports `--curl` |
| `apiro send <project> <request-id>` | Sends one request (or runs against mock rules with `--mock` / mock env) |
| `apiro scenario list <project>` | Lists scenarios with step counts and configured datasets |
| `apiro scenario run <project> <scenario>` | Runs a scenario (and optional CSV/TSV dataset) with JUnit/HTML/JSON reports |
| `apiro mock list`, `show`, `enable`, `disable`, `serve` | Lists, inspects, toggles and serves project mock rules over HTTP |
| `apiro doctor <project>` | Checks `baseUrl`, secrets, variables, JSON/XML bodies, upload files, body overrides and shadowed mocks |
| `apiro env list`, `add`, `remove` | Manages environments |
| `apiro var list`, `set`, `remove` | Manages project, environment and folder variables |
| `apiro import <name> --from <source>` | Creates a project from an Apiro manifest, OpenAPI/Swagger JSON, or Postman JSON |
| `apiro update <name>` | Re-imports a manifest and reports request + mock drift |
| `apiro add <name> <file>` | Registers an existing project file |
| `apiro remove <name>` | Unregisters a project without deleting its file |
| `apiro help <command>` | Shows help for a command |
