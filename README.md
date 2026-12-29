# FIFA 22 Private Server Lab

An independent, community-made backend prototype for local testing and learning.

> This project is not affiliated with, endorsed by, or connected to EA. It does not provide access to EA services, bypass EA authentication, or use EA account credentials.

## Current status

- [x] Node.js HTTP API scaffold
- [x] Health endpoint
- [x] Demo game configuration endpoint
- [x] Fictional demo player data
- [ ] Persistent database
- [ ] Secure accounts for this independent test environment
- [ ] Matchmaking prototype

## Requirements

Node.js 18 or newer.

## Run locally

```sh
cd backend
npm start
```

The API listens on port 8080 by default.

## Endpoints

- `GET /api/health`
- `GET /api/v1/config`
- `GET /api/v1/players`

Test with:

```sh
curl http://localhost:8080/api/health
```

## APK compatibility

The uploaded APK identifies itself as package `com.ea.gp.fifamobile`, version `14.0.02`, version code `30192`. This prototype is not yet compatible with that app's network protocol. It currently serves independent demo data only.

Use only software and data you are authorized to use. Never submit EA passwords, session tokens, or personal account information to this project.
