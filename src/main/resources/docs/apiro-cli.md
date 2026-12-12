# Apiro CLI

Look up, send and test your application's API requests and manage project mocks from the command line.

Use it in a terminal, in shell scripts and in CI. It works with the same `.apiro.json` project files as [Apiro Desktop](apiro-desktop.md).

New here, with no project yet? Start with [Create a project](#create-a-project).

## Contents

- [Requirements](#requirements)
- [Install](#install)
- [Quick start](#quick-start)
- [Before you start](#before-you-start)
- [See your projects](#see-your-projects)
- [List requests](#list-requests)
- [Show a request](#show-a-request)
- [Send a request](#send-a-request)
- [Change a request before sending](#change-a-request-before-sending)
- [Preview without sending](#preview-without-sending)
- [Mock rules](#mock-rules)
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

- Windows, macOS or Linux
- Java 17 or later, if your download does not include a bundled runtime

## Install

1. Download the Apiro CLI package for your operating system.
2. Unpack it and add its `bin` folder to your `PATH` so `apiro` is available anywhere.
3. Verify the installation:

```
apiro help
```

## Quick start

Make your application publish its API with the [Apiro SDK](apiro-sdk.md), start it, then run:

```
apiro import shop --from http://localhost:8080/apiro/manifest --token <token>
apiro env add shop dev
apiro list shop
apiro send shop <request-id> -e dev --pretty
```

`shop` is the project name you choose. Copy `<request-id>` (or a unique prefix of it) from `apiro list`.

## Before you start

The examples below use a project named `shop` and an environment named `dev`. Replace them with your own names, and `<request-id>` with an id from [`apiro list`](#list-requests).

In PowerShell, macOS or Linux shells, wrap any argument containing `${...}` in single quotes so the shell does not expand it.

For built-in help on any command:

```
apiro help
apiro help send
apiro help mock
```

## See your projects

```
apiro projects
```

Shows each project's name and file path. A project marked `(file not found)` was moved or deleted.

## List requests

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

Use each request's id in `show` and `send`, since two folders can hold requests with the same name.

## Show a request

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

Nothing is sent. You inspect the saved request together with every referenced variable and its resolved source. Variables marked `(missing)` require a value before sending.

| Command | Result |
|---|---|
| `apiro show shop <request-id> -e dev` | Includes values from `dev` |
| `apiro show shop <request-id> --body` | Prints only the request body |
| `apiro show shop <request-id> --body > body.json` | Saves the body to a file you can edit |
| `apiro show shop <request-id> --json` | Prints request details as JSON |

Secret values and credentials are hidden in output.

## Send a request

```
apiro send shop <request-id> -e dev
```

Prints the response body to standard output and prints the status line (status, time, size) to standard error. No environment is active unless passed with `-e`. When `-e` selects a **mock environment**, Apiro evaluates the project's local mock rules instead of opening a network connection.

![Terminal showing the apiro list and apiro send commands with a formatted response](/images/desktop/cli-send.png)

| Option | What it does |
|---|---|
| `-e`, `--env <name>` | Uses the values of this environment |
| `--pretty` | Indents a JSON response |
| `-i`, `--include` | Also prints response headers |
| `--var <name=value>` | Sets a variable for this send only (repeatable) |
| `--json` | Prints the full result as JSON |
| `--fail` | Exits with code `3` when status is 400 or higher |
| `--allow-unresolved` | Sends even when some variables have no value |

Save a formatted response to a file:

```
apiro send shop <request-id> -e dev --pretty > response.json
```

To trigger a specific manifest-generated edge or error mock case when using a mock environment, pass `-H "X-Mock-Case: <caseKey>"`.

## Change a request before sending

Overrides apply to a single `send` invocation; your saved `.apiro.json` file is untouched.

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

Add `--dry-run` to inspect the resolved URL, headers, authorization and body before transmitting:

```
apiro send shop <request-id> -e dev --set qty:=5 --dry-run
```

Nothing is sent, and secret values are masked as `***`.

## Mock rules

Inspect and toggle mock rules stored in the project (including rules generated during `import` and `update`):

| Command | What it does |
|---|---|
| `apiro mock list <project>` | Lists mock rules in priority order with status, `absent=` headers, `case=` (`X-Mock-Case`) and responses |
| `apiro mock list <project> --json` | Prints mock rule summaries as JSON |
| `apiro mock show <project> <rule-id>` | Prints full match conditions and responses for one rule as JSON |
| `apiro mock enable <project> <rule-id>` | Enables a rule and saves the project |
| `apiro mock disable <project> <rule-id>` | Disables a rule and saves the project |

`<rule-id>` accepts either the full rule id or a unique id prefix from `apiro mock list`.

![Terminal output of apiro mock list and apiro mock show](/images/desktop/cli-mock.png)

Status tags shown in `apiro mock list` indicate rule lifecycle:

- `generated`: auto-generated from the manifest and up to date
- `generated, edited`: generated rule customized in Desktop
- `out of date`: manifest schema or signature changed since the rule was edited
- `endpoint removed`: endpoint was removed from the manifest (rule kept)
- `manual` / `captured`: created manually or captured from a request/history response

## Environments

An environment is a named set of variables, for example one for local dev, one for staging and one for mocks.

| Command | What it does |
|---|---|
| `apiro env list shop` | Lists environments |
| `apiro env add shop dev` | Adds an environment |
| `apiro env remove shop dev` | Removes an environment with all its values and secrets |

Select an environment with `-e` when sending:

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

Path parameters such as `${id}` in imported projects are initialized empty on their folder; set them here. If multiple folders share a name, `var set` lists their ids so you can target one unambiguously.

### Which value is used

When a variable exists in multiple scopes, the first match wins:

1. `--var` on `send`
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

You can also add authorization ad hoc or reuse a secret in a JSON body:

```
apiro send shop <request-id> -e dev -H "Authorization: Bearer ${token}"
apiro var set shop password -e dev --secret
apiro send shop <request-id> -e dev --set password=${password}
```

## Create a project

Apiro builds a project directly from your application's manifest (see the [Apiro SDK](apiro-sdk.md)).

From a running application:

```
apiro import shop --from http://localhost:8080/apiro/manifest
```

If the application enforces an access token, add `--token <token>` (the token is never saved).

From an exported manifest file:

```
apiro import shop --from shop-manifest.json --base-url http://localhost:8080
```

When importing endpoints that declare responses or global errors, Apiro also generates default mock cases (including `401 Unauthenticated` cases for restricted endpoints) and prints the mock rule count.

Project names may contain up to 64 letters, digits, `-` or `_` and start with a letter or digit (case-insensitive).

Next, [add an environment](#environments) and [list requests](#list-requests).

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

Response bodies print to `stdout`, while status lines and warnings go to `stderr`, making piping clean.

| Exit code | Meaning |
|---|---|
| 0 | Success (`send` received a response) |
| 1 | Runtime failure (e.g., server unreachable) |
| 2 | Invalid command, missing argument, or unresolved variable |
| 3 | With `--fail`, HTTP status was 400 or higher |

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
apiro send shop <request-id> -e ci --fail -q
```

## Where your data is kept

Projects imported through the CLI are stored in `~/.apiro-cli` (override with `APIRO_HOME`). Each project maintains a sibling `.apiro` folder holding secrets and local history.

> **Secrets are stored as plain text.** Do not commit or share the `.apiro` folder.

Close a project in Apiro Desktop before modifying it with CLI commands so neither tool overwrites the other.

## Troubleshooting

| Message or problem | What to do |
|---|---|
| `No project named ...` | Run `apiro projects` to check registered project names |
| `No request with id ...` | Run `apiro list <project>` and copy the id |
| `No mock rule ...` | Run `apiro mock list <project>` and copy the rule id or unique prefix |
| `Undefined variables: ...` | Pass `-e <env>` or set values with `apiro var set` |
| `secret ... has no value on this machine` | Set it with `apiro var set ... --secret` |
| Status is 401 or 403 | Verify your token and header config using `--dry-run` |
| Path variable is empty in URL | Set it on its folder with [`--folder`](#folder-values) |
| `A project file is already there` | Register it using the `apiro add` command shown in the error |
| The manifest cannot be loaded | Verify the app is running, the URL ends in `/apiro/manifest`, and the token is valid |

## Current limits

- Scenarios are listed by `apiro list` and executed in Apiro Desktop.
- Form, multipart and binary bodies cannot be edited inline via CLI `--set`.
- Single-send CLI overrides (`--set`, `--query`, `-H`) are not written back to the `.apiro.json` file.

## All commands

| Command | What it does |
|---|---|
| `apiro projects` | Shows registered projects |
| `apiro list <project>` | Lists requests, environments and scenarios |
| `apiro show <project> <request-id>` | Inspects one request and its variables |
| `apiro send <project> <request-id>` | Sends one request (or runs against mock rules in a mock env) |
| `apiro mock list`, `show`, `enable`, `disable` | Lists, inspects and toggles project mock rules |
| `apiro env list`, `add`, `remove` | Manages environments |
| `apiro var list`, `set`, `remove` | Manages project, environment and folder variables |
| `apiro import <name> --from <source>` | Creates a project (and generates mock cases) from a manifest |
| `apiro update <name>` | Re-imports a manifest and reports request + mock drift |
| `apiro add <name> <file>` | Registers an existing project file |
| `apiro remove <name>` | Unregisters a project without deleting its file |
| `apiro help <command>` | Shows help for a command |
