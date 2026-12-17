# Apiro SDK

The Apiro SDK lets your Spring application describe its own API to Apiro. Add one dependency and enable it in development. Your app then publishes a **manifest**, a JSON file listing its endpoints, parameters, request body schemas, validation rules and security declarations, plus response and error details if there are any. Apiro Desktop and the Apiro CLI import it and create requests and mock cases for you.

You don't have to write or maintain API description files. The manifest comes from the routes registered in Spring MVC.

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
- [Build an SDK for your language](#build-an-sdk-for-your-language)
- [SDK documentation and resources](#sdk-documentation-and-resources)
- [License](#license)

## How it works

```
Your Spring app  ──(SDK)──▶  GET /apiro/manifest  ──▶  Apiro Desktop / Apiro CLI
```

1. At startup, the SDK inspects the routes registered in Spring MVC.
2. It builds the manifest once and exposes it at `/apiro/manifest`.
3. Apiro fetches the manifest, creates your project folders and requests, suggests multi-step scenarios, and generates multi-case mock rules when response or error metadata is declared.
4. When your API changes, import again. Apiro adds new requests, updates changed ones and keeps your edits. It also checks live responses against the declared schemas and shows you which mock rules are out of date.

The endpoint is **off by default** and protected by an access token.

## Modules

| Module | Use it when | Java |
|---|---|---|
| `apiro-spring-boot-starter` | Your app uses Spring Boot. Turns on via `apiro.enabled` | 8+ |
| `apiro-spring-webmvc` | Your app uses plain Spring MVC without Boot. Turns on with `@EnableApiro` | 8+ |
| `apiro-spec` | You read or produce manifests directly. Plain model classes and validator, zero dependencies | 8+ |

Most Spring Boot applications only need `apiro-spring-boot-starter`, which brings in the other modules.

## Requirements

- Java 8 or later
- Spring MVC (servlet-based). Spring WebFlux is not supported
- Supports Spring Boot 2.7 to 4.1 and Spring Framework 4.0 to 7.0 (tested in CI on 4.3 to 7.0)

## Spring Boot setup

### 1. Add the dependency

Maven:

```xml
<dependency>
    <groupId>io.github.itech-mm.apiro</groupId>
    <artifactId>apiro-spring-boot-starter</artifactId>
    <version>{{sdkVersion}}</version>
</dependency>
```

Gradle Kotlin DSL (`build.gradle.kts`):

```kotlin
implementation("io.github.itech-mm.apiro:apiro-spring-boot-starter:{{sdkVersion}}")
```

Gradle Groovy DSL (`build.gradle`):

```groovy
implementation 'io.github.itech-mm.apiro:apiro-spring-boot-starter:{{sdkVersion}}'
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

The manifest is now available at `http://localhost:8080/apiro/manifest`. Continue with [Import into Apiro](#import-into-apiro).

## Plain Spring MVC setup

### 1. Add the dependency

```xml
<dependency>
    <groupId>io.github.itech-mm.apiro</groupId>
    <artifactId>apiro-spring-webmvc</artifactId>
    <version>{{sdkVersion}}</version>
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

For legacy Spring 4 XML applications (`dispatcher-servlet.xml` with `<mvc:annotation-driven/>`), register `ApiroWebMvcConfiguration` inside a `dev` profile instead:

```xml
<beans profile="dev">
    <context:annotation-config/>
    <context:property-placeholder location="classpath:apiro.properties" ignore-unresolvable="true"/>
    <bean class="io.github.itech_mm.apiro.spring.webmvc.ApiroWebMvcConfiguration"/>
</beans>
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

The manifest lists all your routes, so callers must send a token in the `X-Apiro-Token` header. Requests missing a valid token receive `401 Unauthorized`.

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

Missing parent directories are created, and where the system supports it, only the current user gets access to the file. An exported manifest is useful in CI, or when Apiro can't reach your server:

```
apiro import shop --from shop-manifest.json --base-url http://localhost:8080
```

## What goes into the manifest

The SDK reads Spring MVC handler mappings and records only what it can tell from them and your code:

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

Body classes become named schemas. Nested objects, collections, generics and recursive types are written as references, so there are no cycles. The manifest never contains live data, credentials, tokens or secrets.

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

Method annotations don't say *how* clients authenticate, so set the scheme in your configuration:

```properties
apiro.security.authentication=bearer
```

Restricted endpoints are then imported with authentication already set up, using variables you fill in with your secrets. If mocks are generated, they also get a `401 Unauthenticated` rule.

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

Apiro builds each request URL from `contextPath + servletPath + path`. The SDK works these out for you:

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
    <version>{{sdkVersion}}</version>
</dependency>
```

Manifest readers in Apiro also accept additive `endpoints[*].responses` and top-level `errors` entries without bumping `manifestVersion`, using them to generate multi-case mock rules (`X-Mock-Case` header cases, `401 Unauthenticated` cases), verify live responses for contract drift, and seed project-wide `MockProfile` error templates on import and re-import:

```json
{
  "manifestVersion": 1,
  "source": "runtime",
  "generator": {
    "name": "apiro-spring-webmvc",
    "version": "{{sdkVersion}}",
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

More canonical sample manifests (including `orders.json`, `responses.json`, `generics.json`, `conditions.json`, and `security.json`) are available in the [apiro-spec examples folder](https://github.com/Itech-MM/apiro-sdk/tree/main/apiro-spec/src/main/resources/examples).

## Build an SDK for your language

Using **Python (Django / FastAPI / Flask)**, **C# / .NET (ASP.NET Core)**, **Go (net/http / Gin / Echo / Fiber)**, **Node.js / TypeScript (NestJS / Express / Fastify)**, **PHP (Laravel)**, **Ruby (Rails)**, or **Rust**?

**Community developers are warmly invited to build and publish Apiro SDKs for any language or framework!** There are no rigid architecture, naming, or dependency rules—build your library in whatever style fits your ecosystem best.

To work seamlessly with Apiro Desktop and Apiro CLI, your SDK only needs two things:

1. **Endpoint & token:** Expose `GET /apiro/manifest` (returning `application/json` with `Cache-Control: no-store`) protected by the `X-Apiro-Token` header (`401 Unauthorized` when missing or invalid), or export the manifest to a `.json` file.
2. **Manifest v1 JSON pattern:** Emit valid JSON matching `manifestVersion: 1` (`generator`, `endpoints`, optional `parameters`, `body`, `responses`, `errors`, `security`, and `schemas`).

Start with our step-by-step **[Build an Apiro SDK Guide](https://github.com/Itech-MM/apiro-sdk/blob/main/docs/building-an-sdk.md)** (includes a 30-second working JSON template and starting ideas for Python, C#/.NET, Go, and Node.js). Once you have a prototype or release, open a thread on **[flexitech-mm/apiro/issues](https://github.com/flexitech-mm/apiro/issues)** to get your SDK featured on this site.

## SDK documentation and resources

Browse the complete guides and source in the **[Apiro SDK GitHub repository](https://github.com/Itech-MM/apiro-sdk)**:

- [SDK Overview & Quick Start (README)](https://github.com/Itech-MM/apiro-sdk#readme) — Maven & Gradle setup, Spring Boot and plain Spring MVC quick starts, and compatibility matrix.
- [Configuration & Security Guide](https://github.com/Itech-MM/apiro-sdk/blob/main/docs/configuration.md) — All `apiro.*` properties, Spring Security `SecurityFilterChain` permit rules, profile warnings, and file export.
- [Spring Integration Guide](https://github.com/Itech-MM/apiro-sdk/blob/main/docs/spring-integration.md) — Spring Boot starter vs. `@EnableApiro`, programmatic `ManifestBuilder`, and dependency hygiene.
- [Manifest v1 Specification](https://github.com/Itech-MM/apiro-sdk/blob/main/docs/manifest-format.md) — Full field reference, parameter & Bean Validation mapping, `responses` / `errors`, and security annotations.
- [Build an Apiro SDK (Community Guide)](https://github.com/Itech-MM/apiro-sdk/blob/main/docs/building-an-sdk.md) — Open guide for global developers building SDKs for Python, C#/.NET, Go, Node.js, and other stacks.
- [Canonical Example Manifests](https://github.com/Itech-MM/apiro-sdk/tree/main/apiro-spec/src/main/resources/examples) — Reference JSON fixtures from `apiro-spec`.

## License

Copyright 2026 **Flexitech MM**. Licensed under the [Apache License 2.0](https://github.com/Itech-MM/apiro-sdk/blob/main/LICENSE). Source: <https://github.com/Itech-MM/apiro-sdk>
