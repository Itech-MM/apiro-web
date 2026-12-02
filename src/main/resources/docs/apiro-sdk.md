# Apiro SDK

The Apiro SDK lets your Spring application describe its own API to Apiro. Add one dependency, turn it on, and your app publishes a **manifest**: a JSON description of every endpoint, its parameters, request bodies, validation rules and security. Apiro Desktop and the Apiro CLI import the manifest and give you a ready-made set of requests to send.

You do not write or maintain any API description by hand. The manifest is built from the routes Spring has registered.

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

1. At startup the SDK reads the routes registered in Spring MVC.
2. It builds the manifest once and serves it at `/apiro/manifest`.
3. Apiro fetches the manifest and creates a project with all your requests.
4. When your API changes, you update the project in Apiro. New requests are added, changed ones are refreshed, and your saved edits are kept.

The endpoint is **off by default** and is protected by a token.

## Modules

| Module | Use it when | Java |
|---|---|---|
| `apiro-spring-boot-starter` | Your app uses Spring Boot. Turns on with a property | 8+ |
| `apiro-spring-webmvc` | Your app uses plain Spring MVC, without Boot. Turns on with `@EnableApiro` | 8+ |
| `apiro-spec` | You read or write manifests yourself. Plain model classes, no dependencies | 8+ |

Most people only need the starter. It brings in the other two.

## Requirements

- Java 8 or later
- Spring MVC (servlet based). Spring WebFlux is not supported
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

Look for these lines in the log:

```
Apiro manifest endpoint is enabled at /apiro/manifest
Apiro manifest token (generated, apiro.token is not set): <token>
```

Your manifest is now available at `http://localhost:8080/apiro/manifest`. Continue with [Import into Apiro](#import-into-apiro).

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

Put it on any `@Configuration` class:

```java
@Configuration
@EnableApiro
public class AppConfig {
}
```

The settings in [Configuration](#configuration) are read from the Spring `Environment`, so they work with any property source you already use.

## Configuration

All settings are optional.

| Property | Default | What it does |
|---|---|---|
| `apiro.enabled` | `false` | Spring Boot only. Exposes the manifest at `/apiro/manifest` |
| `apiro.token` | generated | The token callers must send. See [The access token](#the-access-token) |
| `apiro.context-path` | from `server.servlet.context-path` | Context path written to the manifest |
| `apiro.servlet-path` | from `spring.mvc.servlet.path` | Dispatcher servlet path written to the manifest |
| `apiro.exclude-packages` | none | Packages whose controllers are left out of the manifest |
| `apiro.security.authentication` | none | Authentication schemes your app uses: `bearer`, `basic`, `apiKey` |
| `apiro.export-file` | none | File the manifest is written to at startup |

Lists accept comma-separated values or indexed entries:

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

The manifest lists your API's routes, so it is not public. Callers must send the token in the `X-Apiro-Token` header. Requests without a valid token get `401 Unauthorized`.

- **Set your own:** `apiro.token=my-secret-token`
- **Leave it unset:** a random token is generated every time the app starts and written to the log once.

Test it yourself:

```
curl -H "X-Apiro-Token: <token>" http://localhost:8080/apiro/manifest
```

> **Use it in development.** The manifest exposes your application's route surface. If you enable it while a profile other than `dev`, `development`, `local` or `test` is active, the SDK logs a warning. Do not leave it on in production without setting your own strong token.

The token is compared in constant time, and responses are sent with `Cache-Control: no-store`.

## Import into Apiro

With your application running:

**In Apiro Desktop:** create a new project, choose **Running application**, enter the address `http://localhost:8080/apiro/manifest`, paste the token, then load and review the endpoints before importing.

**In the Apiro CLI:**

```
apiro import shop --from http://localhost:8080/apiro/manifest --token <token>
```

Later, to pick up changes in your API:

```
apiro update shop --token <token>
```

The token is used for the request and is not saved.

## Export the manifest to a file

Set `apiro.export-file` and the manifest is written to that file every time the app starts:

```properties
apiro.export-file=build/apiro/manifest.json
```

Folders are created if needed. On systems that support it, the file is saved readable by you only.

Use this when the app cannot be reached by Apiro directly, for example in CI or on another machine. Then import the file:

```
apiro import shop --from shop-manifest.json --base-url http://localhost:8080
```

## What goes into the manifest

The SDK reads your Spring MVC mappings and reports only what it can know for certain.

| Part | Taken from |
|---|---|
| Method and path | `@RequestMapping`, `@GetMapping`, `@PostMapping` and the other mapping annotations. One mapping with several methods becomes one endpoint per method |
| Path, query and header parameters | `@PathVariable`, `@RequestParam`, `@RequestHeader`, including required flags and default values |
| Request body | `@RequestBody`, with its content type and a schema of your class |
| Content types | `consumes` and `produces` on the mapping |
| Extra mapping conditions | `params` and `headers` conditions |
| Validation rules | Bean Validation annotations on body classes: `@NotNull`, `@NotBlank`, `@NotEmpty`, `@Size`, `@Min`, `@Max`, `@DecimalMin`, `@DecimalMax`, `@Positive`, `@PositiveOrZero`, `@Pattern`, `@Email` (both `javax.validation` and `jakarta.validation`) |
| Deprecation | `@Deprecated` |
| Handler | Class name, method name and parameter types, so Apiro can tell endpoints apart when you update |
| Application | `spring.application.name`, context path and servlet path |

Body classes become named schemas. Nested objects, lists and generic types are supported, and recursive types are handled safely by reference.

The manifest never contains real data, credentials, tokens, example values or response bodies.

## Security

The SDK reports what your code declares about access. It does not guess.

| Annotation | Reported as |
|---|---|
| `@PreAuthorize` | `restricted`, or `open` for `permitAll` |
| `@Secured` | `restricted` |
| `@RolesAllowed` | `restricted` |
| `@DenyAll` | `restricted` |
| `@PermitAll` | `open` |

Annotations are read on the method first, then on the class and its parent classes. Both `javax` and `jakarta` annotations work.

An annotation shows that access is limited. It does not say *how* callers sign in. To let Apiro set up the right authorization on imported requests, tell the SDK which scheme your app uses:

```properties
apiro.security.authentication=bearer
```

The scheme is applied to restricted endpoints only. When Apiro imports them, it prepares the variables you need to fill in:

| Scheme | Variables in Apiro |
|---|---|
| `bearer` | `token` |
| `basic` | `username`, `password` |
| `apiKey` | `apiKeyName`, `apiKey` |

## Keep controllers out of the manifest

List packages to leave out. Subpackages are included in the match:

```properties
apiro.exclude-packages=com.shop.internal
```

## Context path and servlet path

Apiro builds each request URL from `contextPath + servletPath + path`.

The SDK picks these up from your properties automatically:

| Written to the manifest | Read from, in order |
|---|---|
| Context path | `apiro.context-path`, `server.servlet.context-path`, `server.context-path` |
| Servlet path | `apiro.servlet-path`, `spring.mvc.servlet.path` |

If your app sits behind a proxy that rewrites paths, set `apiro.context-path` yourself. If the SDK does not know the context path, Apiro works it out from the address it fetched the manifest from.

The server address itself (host and port) is never in the manifest. Apiro takes it from where you imported, or from the base URL you give.

## Troubleshooting

| Problem | What to do |
|---|---|
| `404` on `/apiro/manifest` | Check `apiro.enabled=true` (Boot) or `@EnableApiro` (plain Spring). Include your context path and servlet path in the address |
| `401 Unauthorized` | Send the token in the `X-Apiro-Token` header. Find a generated token in the startup log, or set `apiro.token` |
| The token changes on every restart | Set `apiro.token` to a fixed value |
| An endpoint is missing | Check it is not in a package listed in `apiro.exclude-packages`. Only Spring MVC mappings are included |
| Authorization is empty on imported requests | Set `apiro.security.authentication` and use a supported security annotation on the endpoint |
| A path variable is empty after import | Set it in Apiro. In the CLI: `apiro var set <project> <name> <value> --folder <folder>` |
| Warning about a non-development profile | The endpoint is on in a profile like `prod`. Turn it off, or set your own token |
| Application is not Boot and the property does nothing | Properties like `apiro.enabled` apply to Spring Boot. In plain Spring, use `@EnableApiro` |

## Manifest format

The manifest is plain JSON. Frameworks write it, Apiro reads it. If you build your own producer or reader, use the `apiro-spec` module, which has the model classes and a validator.

```xml
<dependency>
    <groupId>io.github.itech-mm.apiro</groupId>
    <artifactId>apiro-spec</artifactId>
    <version>1.0.0</version>
</dependency>
```

A short example:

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
      "security": {
        "authentication": { "status": "declared", "schemes": ["bearer"], "source": "configuration" },
        "authorization": { "status": "declared", "access": "restricted", "source": "method-annotation" }
      }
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

More examples are in the `apiro-spec` module under `examples/`.

## License

Apache License 2.0. Source: <https://github.com/Itech-MM/apiro-sdk>
