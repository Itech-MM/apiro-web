# Apiro Desktop

Apiro Desktop is an app for exploring, sending and testing your application's API. Connect it to your running application, and it creates every request for you. Then send them, chain them into scenarios, and keep a history of what you sent.

## Contents

- [Requirements](#requirements)
- [Install](#install)
- [Quick start](#quick-start)
- [The window](#the-window)
- [Projects](#projects)
- [Create a project from your application](#create-a-project-from-your-application)
- [Update a project when your API changes](#update-a-project-when-your-api-changes)
- [Requests](#requests)
- [Variables](#variables)
- [Environments](#environments)
- [Authorization](#authorization)
- [Folders and inheritance](#folders-and-inheritance)
- [Scenarios](#scenarios)
- [History](#history)
- [Settings](#settings)
- [Keyboard shortcuts](#keyboard-shortcuts)
- [Where your data is kept](#where-your-data-is-kept)
- [Troubleshooting](#troubleshooting)
- [Current limits](#current-limits)

## Requirements

- Windows, macOS or Linux
- Java 17 or later, if your download does not include it

<!-- TODO: confirm supported OS list, installer types and whether a Java runtime is bundled before publishing. -->

## Install

<!-- TODO: replace with the real download steps for each platform once installers exist. -->

1. Download the installer for your system from the download page.
2. Run it and follow the steps.
3. Open **Apiro**.

## Quick start

1. Make your application publish its API with the [Apiro SDK](apiro-sdk.md). Start the application.
2. In Apiro, choose **New project**.
3. Choose **Running application**, enter `http://localhost:8080/apiro/manifest`, and paste the access token if your application asks for one.
4. Load the endpoints, review them, and import.
5. Open a request in the tree, and press **Ctrl+Enter** (**Cmd+Enter** on macOS) to send it.

## The window

![Apiro Desktop main window with the request tree on the left, the request editor in the center and the response panel below it](/images/desktop/desktop-window.png)

| Area | What it does |
|---|---|
| Request tree (left) | Your folders, requests and scenarios. Drag to reorder or move |
| Request editor (center) | The selected request, in a tab. Open several tabs and send them at the same time |
| Response panel | Status, time, size, headers and body of the last response |
| Status bar | Messages such as **Project saved** and **Ready** |

When nothing is open, the welcome page shows quick actions (new request, new folder, save, search, open another project) and short tips.

## Projects

A project is one file ending in `.apiro.json`. It holds your requests, folders, environments, variables and scenarios. You can keep it in your repository, share it with your team, or open it with the [Apiro CLI](apiro-cli.md).

| Action | How |
|---|---|
| New project | **Ctrl+Shift+N** |
| Open project | **Ctrl+O**. Recent projects are listed on the welcome page |
| Switch between open projects | Use the project picker, or search with **Ctrl+K** |
| Save | Changes are saved automatically. **Ctrl+S** saves right away |

![Search dialog listing requests, folders, environments and variables across the open projects](/images/desktop/desktop-search.png)

Project settings (name, base URL, authorization, headers, variables, request defaults and where the manifest comes from) are in **Project Settings**.

## Create a project from your application

Apiro creates a project from your application's manifest, a description of its endpoints that your application publishes.

![New project dialog with the choice between a running application and a manifest file](/images/desktop/desktop-new-project.png)

1. **New project**, then enter a name and where to save it.
2. Choose where to read the manifest from:
   - **Running application**: enter the address, for example `http://localhost:8080/apiro/manifest`. Add the access token only if the application asks for one.
   - **Manifest file**: browse to a file such as `orders.manifest.json`, and enter the base URL, for example `http://localhost:8080`.
3. **Load**. Apiro reads the manifest.
4. **Review**. Choose the folders and requests to import with **Select all** or **Select none**.
5. **Import**. A summary shows what was added.

The access token is used for the import and is not saved.

## Update a project when your API changes

Open **Project Settings**, go to the manifest source page, and import again. Apiro compares the new manifest with what you imported before:

- New requests are added and changed ones are updated.
- **Nothing is deleted.** Requests that no longer exist in your application are listed and kept.
- Your own edits are kept. Requests with unsaved edits are left as they are.

You can compare **Everything imported so far** or **Only these folders**.

## Requests

A request has a method, a URL and these parts:

| Part | What it is |
|---|---|
| Params | Query parameters. Each row can be switched on or off |
| Headers | Request headers, with on/off switches |
| Authorization | Inherit from the folder or project, none, Basic, Bearer or API key |
| Body | None, JSON, XML, Text, HTML, Form, Multipart (with files) or Binary |
| Settings | Timeouts, redirects, proxy and TLS for this request |

Send with **Ctrl+Enter**. The response panel shows the status, time and size, the headers, and the body. JSON is formatted for you.

![Request editor with the query, headers, authorization and body sections above the response](/images/desktop/desktop-request-editor.png)

To create your own request: **New request** (**Ctrl+N**) or **New folder**. Press **F2** to rename and **Delete** to remove an item in the tree.

### Imported requests

Requests from your application come with their parameters, body shape and validation rules already filled in. Body fields show an empty example you can edit. Path values such as `${id}` start empty on their folder, so give them a value before sending.

## Variables

Write `${name}` in a URL, parameter, header, authorization or body. Type `${` in any field to get a list of variables to insert. Variables that are defined are highlighted, and unknown ones are marked so you can fix them before sending.

![List of variable suggestions that opens when you type a dollar sign and an opening brace](/images/desktop/desktop-variables.png)

Variables can be defined on:

- the **project**
- an **environment**
- a **folder**

When a name has several values, the closest one wins: a folder beats the environment, and the environment beats the project. Mark a value as **Secret** to hide it in the editor.

### Generated values

These create a new value every time you send:

| Variable | Value |
|---|---|
| `${$uuid}` | A unique id |
| `${$timestamp}` | The current time as a number |
| `${$isoTimestamp}` | The current date and time as text |
| `${$randomInt}` | A random number |
| `${$randomEmail}` | A random email address |
| `${$randomString}` | Random text |

## Environments

An environment is a named set of values, for example one for your test server and one for production. Typical use: each environment has its own `baseUrl` and its own secrets.

Open **Environments** to add, rename or remove them. Use **Switch environment** to choose which one requests use.

![Environments page with the values of the active environment](/images/desktop/desktop-environments.png)

## Authorization

Set authorization once on the project or a folder, and let requests inherit it. A request can override it.

| Type | Variables to set |
|---|---|
| Bearer token | `token` |
| Basic | `username`, `password` |
| API key | `apiKeyName`, `apiKey` |

If your application describes its security through the SDK, imported requests already use these variables. Put the values in an environment as secrets.

> **Secrets are stored on your computer, outside the project file,** so you can share a project without sharing your passwords. They are not encrypted. Do not share the folder that holds them.

## Folders and inheritance

Folders can share authorization, headers, variables and settings with every request inside them. A request or a subfolder can change what it inherits.

## Scenarios

A scenario runs a series of requests in order, passing values from one to the next. Use it to test a whole flow, such as sign in, create an order, then fetch it.

### Build a scenario

1. Create a scenario, then choose **Add step**, or drag requests from the tree into it.
2. Switch between **List** and **Diagram** views. In the diagram, drag steps to arrange them.
3. Select a step to edit it.

![Scenario in list view with the settings of the selected step, its extracted values and assertions](/images/desktop/desktop-scenario-steps.png)

### Step settings

| Setting | What it does |
|---|---|
| Name | Defaults to the request name |
| Delay (ms) | Waits before the step runs |
| URL / Path override | Replaces the request URL for this step only |
| Headers, query | Adds or replaces values for this step only |
| Body override | Changes fields of the request body for this step only |
| On failure | **Stop** the scenario, or **Continue** |

### Extract values from a response

Pull a value out of a response into a variable, so later steps can use it as `${name}`.

| Source | Example |
|---|---|
| JSON path | A field in the response body, such as an id or token |
| Header | A response header |
| Regex | A pattern matched against the body |
| Status | The status code |

### Check the response

Add assertions to decide if a step passes.

| Check | Operators |
|---|---|
| Status, JSON path, header, response time, body | equals, not equals, contains, not contains, exists, not exists, greater than, greater or equal, less than, less or equal |

### Branches

After a step runs, choose what runs next. Branches are checked from top to bottom.

- Without branches, steps run in order.
- A branch can follow when **all** or **any** of its rules match, or be an **else** branch that runs when nothing else matched.
- Rules can check the status, a JSON path, a header, the response time, the body, a variable, or whether the step passed or failed. Operators also include matches regex, is empty and not empty.

### Run a scenario over a CSV file

Open **Dataset** to run the steps once per row of a `.csv` or `.tsv` file.

| Option | What it does |
|---|---|
| Delimiter | Comma, semicolon, tab and others |
| First row is header | Uses the first row for column names |
| Start and end row | Runs only part of the file |
| Stop remaining rows on first failure | Ends the run at the first failed row |

Use columns as `${columnName}`, and also `${_row}`, `${_index}` and `${_total}`. A preview shows the columns and rows before you run.

![Dataset options for a CSV file with a preview of its columns and rows](/images/desktop/desktop-scenario-dataset.png)

### Run results

Each step shows its status, time, the response, the values extracted, and how many assertions passed. When a dataset runs several passes, results show the pass number, for example **Pass 2/10**. Stop a run at any time with **Stop**. Runs are saved so you can open them later.

![Scenario run results showing the status of each step and the pass number](/images/desktop/desktop-scenario-run.png)

## History

Every request you send, and every scenario run, is saved in the project's history, with its response. Open **History** to browse and search entries, and to clear them. **Settings** controls how many entries are kept per project. Older entries are dropped when new ones arrive.

![History page listing the requests and scenario runs that were sent](/images/desktop/desktop-history.png)

## Settings

Open **Settings** for application preferences.

| Page | What you can change |
|---|---|
| General | Theme (**Light** or **Dark**), default project location, maximum recent projects |
| Request defaults | Default connect and socket timeouts, TLS certificate verification, cookies |
| History | History size per project |

Request defaults apply when a project, folder or request does not set its own value. Proxy, redirects and timeouts can also be set per project, folder or request.

![Settings dialog with the general, request defaults and history pages](/images/desktop/desktop-settings.png)

## Keyboard shortcuts

On macOS use **Cmd** in place of **Ctrl**.

| Action | Shortcut |
|---|---|
| New project | Ctrl+Shift+N |
| Open project | Ctrl+O |
| New request | Ctrl+N |
| Save | Ctrl+S |
| Search open projects | Ctrl+K |
| Send the selected request | Ctrl+Enter |
| Rename an item in the tree | F2 |
| Remove an item in the tree | Delete |

## Where your data is kept

| What | Where |
|---|---|
| Requests, folders, environments, scenarios | Your `.apiro.json` project file |
| Secret values | In the `.apiro` folder next to the project file |
| Request history and scenario runs | Also in the `.apiro` folder next to the project file |
| App preferences | Saved on your computer, in your user account |

Deleting a project from the tree also deletes its `.apiro` folder. To move a project, copy the `.apiro` folder with the project file if you want to keep its secrets and history.

Project files also open in the [Apiro CLI](apiro-cli.md). Close a project in one tool before changing it in the other, or one may overwrite the other's change.

<!-- TODO: confirm where app preferences are stored on each OS before publishing. -->

## Troubleshooting

| Problem | What to do |
|---|---|
| The manifest cannot be loaded | Check that your application is running, and the address and token. The path ends in `/apiro/manifest` |
| `401` when loading the manifest | Paste the access token. Find it in your application's startup log, or in `apiro.token` |
| Requests return 401 or 403 | Check authorization on the project or folder, and that its variables have values in the active environment |
| A variable is marked unknown | Define it on the project, the active environment or a folder |
| A path value such as `${id}` is empty | Set it on the folder that holds the request |
| Requests go to the wrong server | Check the active environment and its `baseUrl` |
| HTTPS errors on a test server | Turn off **Verify TLS certificates** in settings, for development only |
| A request is missing after an update | Requests removed from your application are kept, not deleted. Check that the folder was included in the import |
| A project shows as not found | The file was moved or deleted. Open it again from its new location |

## Current limits

- Changes made in one place are not merged automatically if the same project is open in both the desktop app and the CLI.
- Secrets are stored as plain text.
