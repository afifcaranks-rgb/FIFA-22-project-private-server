# Development roadmap

## Phase 1: API foundation
- Node.js HTTP server
- Health and configuration routes
- Fictional player data for API testing

## Phase 2: Independent game data
- Choose a database
- Define club, squad, and player schemas
- Add validation and automated tests

## Phase 3: Test environment
- Add secure authentication for accounts created specifically for this project
- Add test inventory and match-session records
- Add rate limits and audit logs

## Compatibility boundary

The current APK has not been shown to support this API. Do not assume that changing an app endpoint will make it compatible. Future client integration must use an authorized interface and must not collect EA credentials or impersonate official services.
