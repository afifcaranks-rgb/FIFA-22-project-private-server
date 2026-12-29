import http from "node:http";

const PORT = Number(process.env.PORT || 8080);

const demoPlayers = [
  { id: "demo-001", name: "Alex Morgan", position: "ST", overall: 84, club: "Demo City" },
  { id: "demo-002", name: "Jordan Lee", position: "CM", overall: 81, club: "Demo United" },
  { id: "demo-003", name: "Sam Rivera", position: "CB", overall: 79, club: "Demo Athletic" }
];

function sendJson(res, statusCode, payload) {
  res.writeHead(statusCode, {
    "Content-Type": "application/json; charset=utf-8",
    "Cache-Control": "no-store",
    "Access-Control-Allow-Origin": "*"
  });
  res.end(JSON.stringify(payload, null, 2));
}

const server = http.createServer((req, res) => {
  if (req.method === "OPTIONS") {
    res.writeHead(204, {
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Methods": "GET, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type"
    });
    return res.end();
  }

  const url = new URL(req.url || "/", `http://${req.headers.host || "localhost"}`);

  if (req.method !== "GET") {
    return sendJson(res, 405, { ok: false, error: "method_not_allowed" });
  }

  if (url.pathname === "/api/health") {
    return sendJson(res, 200, {
      ok: true,
      service: "fifa-private-server-lab",
      status: "online",
      version: "0.1.0"
    });
  }

  if (url.pathname === "/api/v1/config") {
    return sendJson(res, 200, {
      ok: true,
      environment: "development",
      gameMode: "offline-demo",
      features: {
        demoPlayers: true,
        accounts: false,
        matchmaking: false,
        officialEaServices: false
      }
    });
  }

  if (url.pathname === "/api/v1/players") {
    return sendJson(res, 200, {
      ok: true,
      count: demoPlayers.length,
      players: demoPlayers
    });
  }

  return sendJson(res, 404, { ok: false, error: "route_not_found" });
});

server.listen(PORT, "0.0.0.0", () => {
  console.log(`FIFA Private Server Lab listening on port ${PORT}`);
});
