# AppSyncJavaClient (Sanitised)

This folder is a **sanitised** version of a Java desktop client used to test a GraphQL API.

## What was removed / replaced
- Real endpoints, IDs, and keys were removed and replaced with placeholders in `*.properties.example`.
- Sample UUIDs and coordinates in JSON payloads were replaced with obvious dummy values.

## How to run
1. Copy a `*.properties.example` file to a local `*.properties` file (kept out of git by `.gitignore`).
2. Fill in your endpoint and credentials.
3. Build and run using Maven.

## Notes
- Do not commit real config files.
- Rotate any keys that may have been exposed previously.
