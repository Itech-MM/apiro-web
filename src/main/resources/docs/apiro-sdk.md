# Apiro SDK

The Apiro SDK lets your Spring application describe its own API to Apiro. Add one dependency, enable it in development, and your app publishes a **manifest**: a JSON description of every endpoint, parameter, request body schema, validation rule, security declaration, and optional response/error metadata. Apiro Desktop and the Apiro CLI import the manifest to generate ready-to-run requests and mock cases automatically.

You never write or maintain API description files by hand; the manifest reflects the exact routes registered in Spring MVC.

## Contents

- [How it works](#how-it-works)
- [Modules](#modules)
- [Requirements](#requirements)
- [Spring Boot setup](#spring-boot-setup)
- [Plain Spring MVC setup](#plain-spring-mvc-setup)
- [Configuration](#configuration)
- [The access token](#the-access-token)
- [Import into Apiro](#import-into-apiro)
- [Export the manifest to a file](#export-the-manifest-to-a-file)
- [What goes into the manifest](#what-goes-into-the-manifest)
- [Security](#security)
- [Keep controllers out of the manifest](#keep-controllers-out-of-the-manifest)
- [Context path and servlet path](#context-path-and-servlet-path)
- [Troubleshooting](#troubleshooting)
- [Manifest format](#manifest-format)
- [License](#license)

## How it works

```
Your Spring app  ──(SDK)──▶  GET /apiro/manifest  ──▶  Apiro Desktop / Apiro CLI
```

1. At startup, the SDK inspects the routes registered in Spring MVC.
2. It builds the manifest once and exposes it at `/apiro/manifest`.
3. Apiro fetches the manifest, creates your project folders and requests, suggests multi-step scenarios, and generates multi-case mock rules when response or error metadata is declared.
4. When your API evolves, re-import into Apiro: new requests are added, updated ones refresh safely, user edits are preserved, live responses are checked for contract drift against declared schemas, and mock rule drift is flagged side-by-side.

The endpoint is **off by default** and protected by an access token.

## Modules

| Module | Use it when | Java |
|---|---|---|
| `apiro-spring-boot-starter` | Your app uses Spring Boot. Turns on via `apiro.enabled` | 8+ |
| `apiro-spring-webmvc` | Your app uses plain Spring MVC without Boot. Turns on with `@EnableApiro` | 8+ |
| `apiro-spec` | You read or produce manifests directly. Plain model classes and validator, zero dependencies | 8+ |

Most Spring applications only need `apiro-spring-boot-starter`, which pulls in the other modules transitively.

## Requirements

- Java 8 or later
- Spring MVC (servlet-based). Spring WebFlux is not supported
- Tested against Spring Boot 2.7 to 4.1 and Spring Framework 5.3 to 7.0

## Spring Boot setup

### 1. Add the dependency

Maven:

```xml
<dependency>
    <groupId>io.github.itech-mm.apiro</groupId>
    <artifactId>apiro-spring-boot-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

Gradle:

```groovy
implementation 'io.github.itech-mm.apiro:apiro-spring-boot-starter:1.0.0'
```

### 2. Turn it on

`application.properties`:

```properties
apiro.enabled=true
```

or `application.yml`:

```yaml
apiro:
  enabled: true
```

### 3. Start your application

Look for these lines in your application log:

```
Apiro manifest endpoint is enabled at /apiro/manifest
Apiro manifest token (generated, apiro.token is not set): <token>
```

Your manifest is now live at `http://localhost:8080/apiro/manifest`. Continue with [Import into Apiro](#import-into-apiro).

## Plain Spring MVC setup

### 1. Add the dependency

```xml
<dependency>
    <groupId>io.github.itech-mm.apiro</groupId>
    <artifactId>apiro-spring-webmvc</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 2. Add `@EnableApiro`

Place `@EnableApiro` on any `@Configuration` class:

```java
@Configuration
@EnableApiro
public class AppConfig {
}
```

All properties in [Configuration](#configuration) are read from the Spring `Environment` and work with any property source you already configure.

## Configuration

All settings are optional.

| Property | Default | What it does |
|---|---|---|
| `apiro.enabled` | `false` | Spring Boot only. Enables `/apiro/manifest` |
| `apiro.token` | generated | Access token callers must supply. See [The access token](#the-access-token) |
| `apiro.context-path` | from `server.servlet.context-path` | Context path written to the manifest |
| `apiro.servlet-path` | from `spring.mvc.servlet.path` | Dispatcher servlet path written to the manifest |
| `apiro.exclude-packages` | none | Packages whose controllers are omitted from the manifest |
| `apiro.security.authentication` | none | Authentication schemes used by your app: `bearer`, `basic`, `apiKey` |
| `apiro.export-file` | none | File path where the manifest is exported on startup |

List properties accept comma-separated strings or YAML list syntax:

```properties
apiro.exclude-packages=com.shop.internal,com.shop.admin
apiro.security.authentication=bearer
```

```yaml
apiro:
  exclude-packages:
    - com.shop.internal
    - com.shop.admin
  security:
    authentication:
      - bearer
```

## The access token

Because the manifest exposes your application's route surface, callers must send the token in the `X-Apiro-Token` header. Requests missing a valid token receive `401 Unauthorized`.

- **Set your own token:** `apiro.token=my-secret-token`
- **Leave it unset:** a random token is generated on every startup and logged once.

Test the endpoint directly:

```
curl -H "X-Apiro-Token: <token>" http://localhost:8080/apiro/manifest
```

> **Use it in development.** Enabling the manifest outside `dev`, `development`, `local` or `test` profiles logs a warning. Do not expose `/apiro/manifest` in production without setting a strong custom token (or disabling it in production profiles).

Tokens are compared in constant time and responses include `Cache-Control: no-store`.

## Import into Apiro

With your application running:

**In Apiro Desktop:** create a new project, choose **Running application**, enter `http://localhost:8080/apiro/manifest`, paste the access token, then click **Load** to review endpoints, generated mock cases, and suggested scenarios before importing.

**In the Apiro CLI:**

```
apiro import shop --from http://localhost:8080/apiro/manifest --token <token>
```

Later, when your controllers or DTOs change:

```
apiro update shop --token <token>
```

Apiro Desktop and the Apiro CLI can also import OpenAPI 3.x / Swagger 2.0 JSON specs and Postman Collection v2.x JSON files using the same import flow. The access token is used only for the HTTP call and is never written into `.apiro.json`.

## Export the manifest to a file

Configure `apiro.export-file` to write the manifest to disk on every startup:

```properties
apiro.export-file=build/apiro/manifest.json
```

Parent directories are created automatically and permissions are restricted to the current user where supported. Use exported manifests in CI or when Apiro cannot reach a running server directly:

```
apiro import shop --from shop-manifest.json --base-url http://localhost:8080
```

## What goes into the manifest

The SDK inspects Spring MVC handler mappings and records only facts it can determine directly:

| Part | Taken from |
|---|---|
| Method and path | `@RequestMapping`, `@GetMapping`, `@PostMapping` and sibling annotations. Multiple methods on one mapping expand into one endpoint per method |
| Path, query and header parameters | `@PathVariable`, `@RequestParam`, `@RequestHeader`, including required flags and default values |
| Request body | `@RequestBody`, with content type and full object schema |
| Content types | `consumes` and `produces` attributes |
| Extra mapping conditions | `params` and `headers` conditions |
| Validation rules | Bean Validation constraints (`@NotNull`, `@NotBlank`, `@NotEmpty`, `@Size`, `@Min`, `@Max`, `@DecimalMin`, `@DecimalMax`, `@Positive`, `@PositiveOrZero`, `@Pattern`, `@Email`) across both `javax.validation` and `jakarta.validation` |
| Deprecation | `@Deprecated` |
| Handler | Class name, method name and erased parameter types for accurate re-import matching |
| Application | `spring.application.name`, context path and servlet path |

Body classes resolve into named schemas. Nested objects, collections, generics and recursive structures are referenced safely without cycles. The manifest never exposes live data, credentials, tokens or secrets.

## Security

The SDK reports only what your code explicitly declares:

| Annotation | Reported as |
|---|---|
| `@PreAuthorize` | `restricted`, or `open` for `permitAll` |
| `@Secured` | `restricted` |
| `@RolesAllowed` | `restricted` |
| `@DenyAll` | `restricted` |
| `@PermitAll` | `open` |

Annotations are inspected on the handler method first, then on the controller class and superclasses across both `javax` and `jakarta` packages.

Because method annotations alone do not reveal *how* clients authenticate, specify your scheme via configuration:

```properties
apiro.security.authentication=bearer
```

Restricted endpoints then import with pre-wired authentication settings and placeholder variables ready for your environment secrets (plus an automatic `401 Unauthenticated` mock rule when generating mocks):

| Scheme | Variables in Apiro |
|---|---|
| `bearer` | `token` |
| `basic` | `username`, `password` |
| `apiKey` | `apiKeyName`, `apiKey` |

## Keep controllers out of the manifest

Exclude internal or actuator packages (subpackages match automatically):

```properties
apiro.exclude-packages=com.shop.internal
```

## Context path and servlet path

Apiro constructs full request URLs from `contextPath + servletPath + path`. The SDK resolves them automatically:

| Written to the manifest | Read from, in order |
|---|---|
| Context path | `apiro.context-path`, `server.servlet.context-path`, `server.context-path` |
| Servlet path | `apiro.servlet-path`, `spring.mvc.servlet.path` |

When running behind a path-rewriting reverse proxy, set `apiro.context-path` explicitly. If omitted, Apiro infers it from the manifest fetch URL. Host and port are never stored inside the manifest.

## Troubleshooting

| Problem | What to do |
|---|---|
| `404` on `/apiro/manifest` | Verify `apiro.enabled=true` (Boot) or `@EnableApiro` (plain Spring), and include any context/servlet path |
| `401 Unauthorized` | Pass the token in `X-Apiro-Token` (check startup log or `apiro.token`) |
| Token changes on every restart | Set a fixed `apiro.token` in your dev profile |
| Missing endpoint | Confirm its package is not listed in `apiro.exclude-packages` and uses Spring MVC annotations |
| Empty authorization on imported requests | Configure `apiro.security.authentication` and annotate restricted methods/classes |
| Path variable is empty after import | Set it on its folder in Desktop or via `apiro var set <project> <name> <value> --folder <folder>` |
| Non-development profile warning | Disable Apiro in production profiles or set a strong `apiro.token` |
| `apiro.enabled` has no effect | Boot properties apply to Spring Boot only; plain Spring MVC requires `@EnableApiro` |

## Manifest format

The manifest is plain, versioned JSON (`manifestVersion: 1`). Framework producers emit it and Apiro consumes it. Use the `apiro-spec` dependency when building custom tools:

```xml
<dependency>
    <groupId>io.github.itech-mm.apiro</groupId>
    <artifactId>apiro-spec</artifactId>
    <version>1.0.0</version>
</dependency>
```

Manifest readers in Apiro also accept additive `endpoints[*].responses` and top-level `errors` entries without bumping `manifestVersion`, using them to generate multi-case mock rules (`X-Mock-Case` header cases, `401 Unauthenticated` cases), verify live responses for contract drift, and seed project-wide `MockProfile` error templates on import and re-import:

```json
{
  "manifestVersion": 1,
  "source": "runtime",
  "generator": {
    "name": "apiro-spring-webmvc",
    "version": "1.0.0",
    "framework": "spring-webmvc"
  },
  "application": {
    "name": "orders-service",
    "contextPath": "/shop"
  },
  "endpoints": [
    {
      "id": "POST /orders/{customerId}#com.shop.OrderController.create(long,com.shop.CreateOrder)",
      "method": "POST",
      "path": "/orders/{customerId}",
      "group": "OrderController",
      "name": "create",
      "consumes": ["application/json"],
      "produces": ["application/json"],
      "parameters": [
        {
          "name": "customerId",
          "in": "path",
          "required": true,
          "schema": { "type": "integer", "format": "int64" }
        }
      ],
      "body": {
        "contentType": "application/json",
        "required": true,
        "schema": { "ref": "com.shop.CreateOrder" }
      },
      "responses": [
        {
          "status": 201,
          "contentType": "application/json",
          "schema": { "ref": "com.shop.OrderReceipt" }
        }
      ],
      "security": {
        "authentication": { "status": "declared", "schemes": ["bearer"], "source": "configuration" },
        "authorization": { "status": "declared", "access": "restricted", "source": "method-annotation" }
      }
    }
  ],
  "errors": [
    {
      "status": 400,
      "exception": "com.shop.ValidationException",
      "contentType": "application/json",
      "schema": { "ref": "com.shop.ApiError" }
    }
  ],
  "schemas": {
    "com.shop.CreateOrder": {
      "type": "object",
      "properties": {
        "items": { "type": "array", "items": { "ref": "com.shop.OrderLine" }, "minItems": 1 },
        "note": { "type": "string", "maxLength": 200 }
      },
      "required": ["items"]
    }
  }
}
```

More sample manifests are available in the `apiro-spec` module under `examples/`.

## License

Apache License 2.0. Source: <https://github.com/Itech-MM/apiro-sdk>
