# AIKOQL Java SDK — Gradle Build Scan sample

**Build Scan (SDK 0.5.2, live test against the released 0.5.2 server):** https://gradle.com/s/456c7tdqtvboc

This is a small, real Gradle consumer project for AIKOQL's published Java SDK.
It deliberately does **not** wrap AIKOQL's Rust workspace in Gradle. Instead,
it demonstrates the JVM integration surface that a Java application would
actually use.

## What it demonstrates

- Resolves `com.aikoql:aikoql-client:0.5.2` from Maven Central.
- Compiles a Java 17 application against the first-party AIKOQL Java SDK.
- Runs offline API-contract smoke tests against the published artifact.
- Includes a runnable example that connects to an AIKOQL TCP endpoint,
  performs the MCP initialization handshake, calls `health`, and discovers
  the server schema.
- Can publish a Gradle Build Scan for the build.

## Requirements

- JDK 17+
- Gradle 8.7+ (or a compatible current Gradle release)
- Network access to Maven Central for the first dependency resolution

## Build and test

From this directory:

```bash
gradle clean test
gradle build
```

To create and publish a Build Scan:

```bash
gradle clean build --scan
```

Gradle may ask you to accept the Build Scan Terms of Service. Review the
terms and accept them interactively if you agree. The scan is shareable;
review its contents before sharing the URL.

## Run against a live AIKOQL server

Set the endpoint and token in your shell. Do not commit credentials or put
them in Gradle command-line arguments.

macOS/Linux:

```bash
export AIKOQL_MCP_ADDR="127.0.0.1:9090"
export AIKOQL_TCP_TOKEN="<your-tcp-token>"
gradle run
```

PowerShell:

```powershell
$env:AIKOQL_MCP_ADDR = "127.0.0.1:9090"
$env:AIKOQL_TCP_TOKEN = "<your-tcp-token>"
gradle run
```

Use the actual TCP address and token configured for your AIKOQL deployment.
The sample assumes the server's TCP/MCP endpoint is reachable from this machine.

## Generate and commit a Gradle Wrapper

To make the sample reproducible for contributors, generate the wrapper once
using your installed Gradle:

```bash
gradle wrapper --gradle-version 8.14
```

Then commit the generated `gradlew`, `gradlew.bat`, and `gradle/wrapper/`
files. After that, use `./gradlew clean build --scan`.

## Build Scan privacy

A Build Scan publishes build metadata to the Gradle-hosted scan service.
Do not run with `--scan` until you have reviewed and accepted the applicable
terms. Avoid putting secrets in build arguments or source files. This sample
does not configure automatic CI scan publication.

## Repository context

The AIKOQL server and core workspace remain Rust/Cargo-based. This project
is an independent JVM integration sample that consumes the published Java
client (`com.aikoql:aikoql-client`). It is suitable as a developer-facing
example and as a focused demonstration of Gradle/JVM dependency integration.

## Build, test, CI

```bash
./gradlew clean build          # offline contract tests; live test is skipped
AIKOQL_BIN=/path/to/aikoql ./gradlew clean build   # also runs the live remember -> get round trip
```

`AikoqlLiveIT` starts a real AIKOQL server on a free loopback port, writes a
Knowledge Object through SDK 0.5.2, reads it back and asserts the payload.
GitHub Actions (`.github/workflows/build.yml`) downloads the pinned, checksum-verified
v0.5.2 server release, runs `./gradlew clean build` on every PR and uploads the test report.

SDK note: while building this sample I found that `Json.Value` was package-private, so external
consumers could not read response fields. I fixed it upstream
([aikoql#71](https://github.com/anckursingh/aikoql/pull/71)); it ships in 0.5.2, which this build
uses from Maven Central.
