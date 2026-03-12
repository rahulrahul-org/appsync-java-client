# AppSyncJavaClient (Sanitised) — GraphQL API Test Harness

This repository contains a small **Java desktop test client** that exercises a **GraphQL endpoint** end‑to‑end.
It was built as a lightweight harness to validate queries and mutations without relying on a mobile UI.

> **Important:** This is a **sanitised** release. It intentionally contains **no real endpoints, keys, IDs, or production data**.

---

## What this tool does

- Sends GraphQL **queries** and **mutations** to a configured endpoint
- Helps validate:
  - request/response payload shapes
  - schema changes (regression checks)
  - basic workflow calls (create/read/update flows)
- Useful for **repeatable testing** during backend iteration

---

## Prerequisites

- **Java 8+** (Java 11+ recommended)
- **Maven** (or your IDE’s Maven integration)
- Network access to the target GraphQL endpoint

---

## Quick start

### 1) Configure your environment (do not commit secrets)

Copy the example config file(s) and fill in your local values.

Look for files named:

- `*.properties.example` (or similar)

Create a local copy **without** the `.example` suffix, for example:

- `appsync.properties.example` → `appsync.properties`

Then set (names may vary depending on your code):

- `GRAPHQL_ENDPOINT`: your GraphQL endpoint URL
- `AUTH_MODE`: `API_KEY` / `USER_POOLS` / `IAM`
- Credentials for your chosen auth mode (API key, tokens, region, etc.)

> Tip: keep config files out of git. This repo includes a `.gitignore` for that.

---

### 2) Build

```bash
mvn clean package
```

### 3) Run

You can run the client either from your IDE or from the command line.

**Option A — Run from IDE (recommended)**
- Import the project as a Maven project
- Locate and run the main class:
  - `org.mrkf.dp.amazonaws.testing.client.DPTester`

**Option B — Run from command line**
After `mvn clean package`, run the compiled classes using Maven Exec Plugin (add it if not already present), e.g.:

```bash
mvn -q exec:java -Dexec.mainClass="org.mrkf.dp.amazonaws.testing.client.DPTester"
```

If your build produces an executable JAR, you can also run:

```bash
java -jar target/<your-jar-name>.jar
```

---

## How to use (typical flow)

1. Set your endpoint and auth in the config file
2. Run the client
3. Execute the included sample requests (queries/mutations)
4. Inspect responses in console logs
5. Repeat after schema changes to confirm nothing broke

---

## Safety & hygiene checklist (before you publish or share)

✅ Must do:
- Do **not** commit real:
  - endpoint URLs
  - API keys / tokens
  - user pool IDs / client IDs
  - region/account identifiers
- Replace sample payloads with **dummy** values
- Add rate limiting / backoff if you are running loops
- Rotate any secret that might have been exposed previously

---

## Folder guide (high level)

- `src/` — Java source code for the client
- `*.properties.example` — sanitised config templates (copy locally)
- `.gitignore` — ignores real config files and local artifacts

---

## Disclaimer

This tool is provided for **demonstration and learning** purposes only.
No warranty is provided. This repo is **not affiliated with any employer, council, or external organisation**.
