/**
 * PBrain Gemini AI Backend Proxy — Cloudflare Worker
 *
 * Security controls:
 * 1. Strict CORS origin allowlist (GitHub Pages + Google AI Studio Preview URLs)
 * 2. Verifies Firebase Authentication ID Token (RS256 JWK via Web Crypto API, kid rotation refresh, 8192-char cap)
 * 3. Rejects unsupported Gemini models and legacy client systemInstruction with HTTP 400
 * 4. Maps client `roleId` enum strictly server-side
 * 5. Enforces UTF-8 payload byte limit (413), message schema limits, boolean grounding check, and fetch timeouts
 * 6. Enforces atomic per-UID & per-IP rate limiting via Cloudflare Durable Object (fail-closed if unbound)
 * 7. Keeps GEMINI_API_KEY strictly in Cloudflare Worker Secrets (`env.GEMINI_API_KEY`)
 */

const DEFAULT_ALLOWED_ORIGINS = [
  "https://manya04272007-lgtm.github.io",
  "https://ais-dev-teczvdtemrwxwnwicbh6cp-991744555034.asia-east1.run.app",
  "https://ais-pre-teczvdtemrwxwnwicbh6cp-991744555034.asia-east1.run.app"
];

const ALLOWED_MODELS = new Set([
  "gemini-2.5-flash",
  "gemini-2.5-pro",
  "gemini-2.0-flash"
]);

const ROLE_PROMPTS = {
  dsa_mentor: "You are PBrain's DSA Mentor. Explain algorithms clearly with time/space complexity, step-by-step trace, and clean Java/Python/C++ examples.",
  code_reviewer: "You are PBrain's Code Reviewer. Diagnose bugs, edge cases, off-by-one errors, security flaws, and propose clean refactored code.",
  interview_coach: "You are PBrain's Campus Interview Coach. Structure answers concisely for technical interviews, trade-offs, and follow-up questions.",
  cs_tutor: "You are PBrain's Computer Science Tutor covering C, C++, Java, Python, Web, R, Data Science, ML, AI, Cyber Security, and Linux."
};

const FIREBASE_JWK_URL =
  "https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com";

const MAX_BODY_BYTES = 32 * 1024;
const MAX_MESSAGES = 12;
const MAX_MESSAGE_CHARS = 4000;
const DEFAULT_RATE_LIMIT_PER_MIN = 15;
const DEFAULT_IP_LIMIT_PER_MIN = 30;
const JWK_REFRESH_COOLDOWN_MS = 15 * 1000;
const JWK_TIMEOUT_MS = 5000;
const GEMINI_TIMEOUT_MS = 35000;

let cachedJwks = { keys: null, expiresAt: 0, lastForceRefreshAt: 0 };

function parseAllowedOrigins(env) {
  if (!env || !env.ALLOWED_ORIGINS) return DEFAULT_ALLOWED_ORIGINS;
  return String(env.ALLOWED_ORIGINS)
    .split(",")
    .map(s => s.trim())
    .filter(Boolean);
}

function buildCorsHeaders(origin, allowedOrigins) {
  const headers = {
    "Vary": "Origin",
    "Access-Control-Allow-Methods": "POST, OPTIONS",
    "Access-Control-Allow-Headers": "Content-Type, Authorization",
    "Access-Control-Max-Age": "86400",
    "X-Content-Type-Options": "nosniff",
    "Cache-Control": "no-store"
  };
  if (origin && allowedOrigins.includes(origin)) {
    headers["Access-Control-Allow-Origin"] = origin;
  }
  return headers;
}

function jsonResponse(payload, status, extraHeaders) {
  return new Response(JSON.stringify(payload), {
    status,
    headers: {
      "Content-Type": "application/json; charset=utf-8",
      ...extraHeaders
    }
  });
}

function base64UrlToUint8Array(b64u) {
  if (!/^[A-Za-z0-9_-]+$/.test(b64u)) {
    throw new Error("Invalid base64url segment");
  }
  const b64 = b64u.replace(/-/g, "+").replace(/_/g, "/") +
    "=".repeat((4 - (b64u.length % 4)) % 4);
  const bin = atob(b64);
  const out = new Uint8Array(bin.length);
  for (let i = 0; i < bin.length; i++) out[i] = bin.charCodeAt(i);
  return out;
}

function decodeJwtPart(b64u) {
  const bytes = base64UrlToUint8Array(b64u);
  return JSON.parse(new TextDecoder().decode(bytes));
}

async function fetchWithTimeout(url, options, timeoutMs) {
  const signal = typeof AbortSignal !== "undefined" && AbortSignal.timeout
    ? AbortSignal.timeout(timeoutMs)
    : undefined;
  return fetch(url, { ...(options || {}), signal });
}

async function getFirebasePublicKeys(forceRefresh = false) {
  const now = Date.now();
  if (!forceRefresh && cachedJwks.keys && now < cachedJwks.expiresAt) {
    return cachedJwks.keys;
  }
  if (forceRefresh && cachedJwks.keys && (now - cachedJwks.lastForceRefreshAt) < JWK_REFRESH_COOLDOWN_MS) {
    return cachedJwks.keys;
  }

  const res = await fetchWithTimeout(FIREBASE_JWK_URL, { method: "GET" }, JWK_TIMEOUT_MS);
  if (!res.ok) {
    throw new Error("JWK fetch failed");
  }
  const cc = res.headers.get("cache-control") || "";
  const maxAgeMatch = cc.match(/max-age=(\d+)/i);
  const ttlMs = maxAgeMatch ? Math.max(60, Number(maxAgeMatch[1])) * 1000 : 3600 * 1000;
  const data = await res.json();
  if (!data || !Array.isArray(data.keys)) {
    throw new Error("Invalid JWK payload");
  }
  cachedJwks = {
    keys: data.keys,
    expiresAt: now + ttlMs,
    lastForceRefreshAt: forceRefresh ? now : cachedJwks.lastForceRefreshAt
  };
  return data.keys;
}

async function verifyFirebaseIdToken(token, projectId) {
  if (!token || typeof token !== "string") {
    throw new Error("Missing token");
  }
  if (token.length > 8192) {
    throw new Error("Token exceeds maximum length");
  }
  const parts = token.split(".");
  if (parts.length !== 3) {
    throw new Error("Malformed token");
  }
  const [headerB64, payloadB64, sigB64] = parts;
  const header = decodeJwtPart(headerB64);
  const payload = decodeJwtPart(payloadB64);

  if (!header || header.alg !== "RS256" || typeof header.kid !== "string" || !header.kid) {
    throw new Error("Invalid token header");
  }

  const nowSec = Math.floor(Date.now() / 1000);
  const expectedIssuer = `https://securetoken.google.com/${projectId}`;

  if (!payload || payload.aud !== projectId) throw new Error("Audience mismatch");
  if (payload.iss !== expectedIssuer) throw new Error("Issuer mismatch");
  if (!payload.sub || typeof payload.sub !== "string" || payload.sub.length > 128) {
    throw new Error("Invalid subject");
  }
  if (!Number.isFinite(payload.exp) || payload.exp <= nowSec) {
    throw new Error("Token expired");
  }
  if (!Number.isFinite(payload.iat) || payload.iat < 0 || payload.iat > nowSec + 300) {
    throw new Error("Invalid issued-at claim");
  }
  if (!Number.isFinite(payload.auth_time) || payload.auth_time < 0 || payload.auth_time > nowSec + 300) {
    throw new Error("Invalid auth_time claim");
  }

  let jwks = await getFirebasePublicKeys(false);
  let jwk = jwks.find(k => k.kid === header.kid);
  if (!jwk) {
    jwks = await getFirebasePublicKeys(true);
    jwk = jwks.find(k => k.kid === header.kid);
  }
  if (!jwk) {
    throw new Error("Signing key unavailable");
  }

  const cryptoKey = await crypto.subtle.importKey(
    "jwk",
    jwk,
    { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" },
    false,
    ["verify"]
  );

  const signedBytes = new TextEncoder().encode(`${headerB64}.${payloadB64}`);
  const signatureBytes = base64UrlToUint8Array(sigB64);
  const verified = await crypto.subtle.verify(
    "RSASSA-PKCS1-v1_5",
    cryptoKey,
    signatureBytes,
    signedBytes
  );
  if (!verified) {
    throw new Error("Signature verification failed");
  }

  return {
    uid: payload.sub,
    email: typeof payload.email === "string" ? payload.email : "",
    emailVerified: payload.email_verified === true
  };
}

export class RateLimiterDO {
  constructor(state) {
    this.state = state;
  }

  async fetch(request) {
    let body;
    try {
      body = await request.json();
    } catch (_) {
      return new Response(JSON.stringify({ allowed: false, error: "Bad rate limit request" }), { status: 400 });
    }
    const limit = Math.max(1, Math.min(200, Number(body.limit) || DEFAULT_RATE_LIMIT_PER_MIN));
    const windowMs = 60 * 1000;
    const currentWindow = Math.floor(Date.now() / windowMs);

    const result = await this.state.storage.transaction(async txn => {
      const storedWindow = await txn.get("win");
      const storedCount = await txn.get("cnt");
      let count = storedWindow === currentWindow && Number.isFinite(storedCount) ? storedCount : 0;
      if (count >= limit) {
        return { allowed: false, remaining: 0, resetWindow: currentWindow + 1 };
      }
      count += 1;
      await txn.put({ win: currentWindow, cnt: count });
      return { allowed: true, remaining: Math.max(0, limit - count), resetWindow: currentWindow + 1 };
    });

    return new Response(JSON.stringify(result), {
      status: 200,
      headers: { "Content-Type": "application/json" }
    });
  }
}

async function consumeDurableQuota(env, bucketKey, limit) {
  const id = env.RATE_LIMITER.idFromName(bucketKey);
  const stub = env.RATE_LIMITER.get(id);
  const res = await stub.fetch("https://rate-limiter/check", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ limit })
  });
  if (!res.ok) {
    throw new Error("Rate limiter check failed");
  }
  return res.json();
}

async function checkRateLimits(uid, ip, env) {
  const uidLimit = Number(env.RATE_LIMIT_PER_MIN) || DEFAULT_RATE_LIMIT_PER_MIN;
  const ipLimit = Number(env.IP_RATE_LIMIT_PER_MIN) || DEFAULT_IP_LIMIT_PER_MIN;

  const uidCheck = await consumeDurableQuota(env, `uid:${uid}`, uidLimit);
  if (!uidCheck.allowed) return uidCheck;

  if (ip && ip !== "unknown") {
    const ipCheck = await consumeDurableQuota(env, `ip:${ip}`, ipLimit);
    if (!ipCheck.allowed) return ipCheck;
  }
  return uidCheck;
}

function validateAndBuildGeminiBody(rawBody) {
  if (!rawBody || typeof rawBody !== "object" || Array.isArray(rawBody)) {
    throw new Error("Invalid JSON request body");
  }

  if (rawBody.systemInstruction !== undefined) {
    throw new Error("Custom systemInstruction is disabled; pass roleId instead");
  }

  if (rawBody.grounding !== undefined && typeof rawBody.grounding !== "boolean") {
    throw new Error("grounding must be a boolean");
  }

  const requestedModel = rawBody.model == null ? "gemini-2.5-flash" : String(rawBody.model).trim();
  if (!ALLOWED_MODELS.has(requestedModel)) {
    throw new Error("Unsupported Gemini model requested");
  }

  const requestedRoleId = rawBody.roleId == null ? "dsa_mentor" : String(rawBody.roleId).trim();
  const serverSystemPrompt = ROLE_PROMPTS[requestedRoleId];
  if (!serverSystemPrompt) {
    throw new Error("Unsupported mentor roleId requested");
  }

  const rawMessages = Array.isArray(rawBody.messages) ? rawBody.messages : null;
  if (!rawMessages || rawMessages.length === 0) {
    throw new Error("At least one chat message is required");
  }
  if (rawMessages.length > MAX_MESSAGES) {
    throw new Error(`Conversation exceeds ${MAX_MESSAGES} message limit`);
  }

  const contents = rawMessages.map(m => {
    if (!m || typeof m !== "object") {
      throw new Error("Malformed message item");
    }
    const role = m.role === "model" ? "model" : (m.role === "user" ? "user" : null);
    if (!role) {
      throw new Error("Message role must be user or model");
    }
    const text = typeof m.text === "string" ? m.text.trim() : "";
    if (!text) throw new Error("Empty message text is not allowed");
    if (text.length > MAX_MESSAGE_CHARS) {
      throw new Error(`Message exceeds ${MAX_MESSAGE_CHARS} character limit`);
    }
    return { role, parts: [{ text }] };
  });

  const geminiBody = {
    contents,
    system_instruction: { parts: [{ text: serverSystemPrompt }] },
    generationConfig: {
      temperature: 0.4,
      maxOutputTokens: 2048
    }
  };
  if (rawBody.grounding === true) {
    geminiBody.tools = [{ google_search: {} }];
  }

  return { model: requestedModel, geminiBody };
}

export default {
  async fetch(request, env) {
    const origin = request.headers.get("Origin") || "";
    const allowedOrigins = parseAllowedOrigins(env);
    const corsHeaders = buildCorsHeaders(origin, allowedOrigins);

    if (origin && !allowedOrigins.includes(origin)) {
      return jsonResponse({ error: "Origin not allowed" }, 403, corsHeaders);
    }

    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: corsHeaders });
    }

    if (request.method !== "POST") {
      return jsonResponse({ error: "Method not allowed" }, 405, corsHeaders);
    }

    if (!env.GEMINI_API_KEY || !env.FIREBASE_PROJECT_ID || !env.RATE_LIMITER) {
      return jsonResponse(
        { error: "AI proxy service configuration incomplete." },
        503,
        corsHeaders
      );
    }

    const authHeader = request.headers.get("Authorization") || "";
    const bearerMatch = authHeader.match(/^Bearer\s+(.+)$/i);
    if (!bearerMatch) {
      return jsonResponse({ error: "Authentication required." }, 401, corsHeaders);
    }

    let user;
    try {
      user = await verifyFirebaseIdToken(bearerMatch[1].trim(), env.FIREBASE_PROJECT_ID);
    } catch (_) {
      return jsonResponse({ error: "Invalid or expired session token. Please sign in again." }, 401, corsHeaders);
    }

    const declaredLen = Number(request.headers.get("Content-Length") || 0);
    if (Number.isFinite(declaredLen) && declaredLen > MAX_BODY_BYTES) {
      return jsonResponse({ error: "Request payload too large" }, 413, corsHeaders);
    }

    const rawText = await request.text();
    const actualBytes = new TextEncoder().encode(rawText).byteLength;
    if (actualBytes > MAX_BODY_BYTES) {
      return jsonResponse({ error: "Request payload too large" }, 413, corsHeaders);
    }

    let parsed;
    try {
      parsed = JSON.parse(rawText);
    } catch (_) {
      return jsonResponse({ error: "Malformed JSON body" }, 400, corsHeaders);
    }

    let built;
    try {
      built = validateAndBuildGeminiBody(parsed);
    } catch (err) {
      return jsonResponse({ error: err.message }, 400, corsHeaders);
    }

    const clientIp = request.headers.get("CF-Connecting-IP") || "unknown";
    let rl;
    try {
      rl = await checkRateLimits(user.uid, clientIp, env);
    } catch (_) {
      return jsonResponse({ error: "Rate limiter temporarily unavailable." }, 503, corsHeaders);
    }
    if (!rl.allowed) {
      return jsonResponse(
        { error: "Rate limit exceeded. Please wait one minute before sending more AI prompts." },
        429,
        { ...corsHeaders, "Retry-After": "60" }
      );
    }

    const upstreamUrl = `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(built.model)}:generateContent`;
    let upstreamRes;
    try {
      upstreamRes = await fetchWithTimeout(upstreamUrl, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          "x-goog-api-key": env.GEMINI_API_KEY
        },
        body: JSON.stringify(built.geminiBody)
      }, GEMINI_TIMEOUT_MS);
    } catch (_) {
      return jsonResponse({ error: "AI model request timed out or upstream unreachable." }, 504, corsHeaders);
    }

    const data = await upstreamRes.json().catch(() => ({}));
    if (!upstreamRes.ok) {
      const safeStatus = upstreamRes.status === 429 ? 429 : (upstreamRes.status >= 400 && upstreamRes.status < 500 ? 400 : 502);
      const safeMsg = safeStatus === 429
        ? "AI service is currently busy. Please retry shortly."
        : "AI model failed to generate a response.";
      return jsonResponse({ error: safeMsg }, safeStatus, corsHeaders);
    }

    const cand = data && data.candidates && data.candidates[0];
    const reply = cand && cand.content && Array.isArray(cand.content.parts)
      ? cand.content.parts.map(p => p.text || "").join("").trim()
      : "";

    if (!reply) {
      return jsonResponse({ error: "AI returned an empty response." }, 502, corsHeaders);
    }

    const citations = [];
    const chunks = cand && cand.groundingMetadata && cand.groundingMetadata.groundingChunks;
    if (Array.isArray(chunks)) {
      for (const ch of chunks) {
        if (ch && ch.web && typeof ch.web.uri === "string" && /^https?:\/\//i.test(ch.web.uri)) {
          citations.push({ title: String(ch.web.title || ch.web.uri).slice(0, 140), uri: ch.web.uri });
        }
      }
    }

    return jsonResponse(
      { reply, citations, remainingPerMin: rl.remaining },
      200,
      corsHeaders
    );
  }
};
