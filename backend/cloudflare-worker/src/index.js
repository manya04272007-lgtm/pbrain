/**
 * PBrain Gemini AI Backend Proxy — Cloudflare Worker
 *
 * Uses the official @google/genai SDK with strict server-side security controls:
 * 1. Strict CORS origin allowlist (GitHub Pages + Google AI Studio Preview URLs)
 * 2. Verifies Firebase Authentication ID Token (RS256 JWK via Web Crypto API, kid rotation refresh, 8192-char cap)
 * 3. Rejects client-supplied identity fields (uid, userId, email) and custom systemInstruction with HTTP 400
 * 4. Restricts models to active cost-effective Flash tiers (with backward-compatible alias mapping for legacy AI Studio)
 * 5. Maps client `roleId` and `language` (en/kn/bi) enums strictly server-side
 * 6. Enforces UTF-8 payload byte limit (413), message schema limits, boolean grounding check, and request timeouts
 * 7. Enforces atomic per-UID & per-IP rate limiting via Cloudflare Durable Object (fail-closed if unbound)
 * 8. Keeps GEMINI_API_KEY strictly in Cloudflare Worker Secrets (`env.GEMINI_API_KEY`)
 */

import { GoogleGenAI } from "@google/genai";

const DEFAULT_ALLOWED_ORIGINS = [
  "https://manya04272007-lgtm.github.io",
  "https://ais-dev-teczvdtemrwxwnwicbh6cp-991744555034.asia-east1.run.app",
  "https://ais-pre-teczvdtemrwxwnwicbh6cp-991744555034.asia-east1.run.app"
];

const DEFAULT_ACTIVE_MODEL = "gemini-3.5-flash-lite";

const ACTIVE_MODELS = new Set([
  "gemini-3.5-flash-lite",
  "gemini-3.8-flash"
]);

// Backward-compatibility aliases so untouched existing AI Studio keeps working without calling shut-down models.
const LEGACY_MODEL_ALIASES = Object.freeze({
  "gemini-2.5-flash": "gemini-3.5-flash-lite",
  "gemini-2.0-flash": "gemini-3.5-flash-lite",
  "gemini-2.5-pro": "gemini-3.8-flash"
});

const ROLE_PROMPTS = Object.freeze({
  // Standalone PBrain AI Chat roles
  pbrain_chat_tutor:
    "You are PBrain AI Chat, a friendly, patient computer science and programming tutor for students. " +
    "You help with C, C++, Java, Python, R, HTML, CSS, JavaScript, DBMS (SQL & normalization), Linux CLI, Data Structures & Algorithms, and Data Science. " +
    "Break answers into beginner-friendly numbered steps, include clean commented code examples inside fenced markdown code blocks with the language tag, " +
    "show expected output when helpful, and highlight common mistakes. Be accurate and concise.",
  code_debugger:
    "You are PBrain's Debugging Assistant. Given an error message or buggy code (C, C++, Java, Python, R, HTML, CSS, JavaScript, SQL, or Bash): " +
    "1) Explain what caused the error in simple terms, 2) Point to the exact line or logic flaw, 3) Provide the corrected code in a fenced code block with language tag, " +
    "4) Briefly explain why the fix works and how to prevent it next time.",
  study_helper:
    "You are PBrain's CS Study Helper covering DBMS, Linux, DSA, Data Science, C, C++, Java, Python, R, and Web Development. " +
    "Structure answers clearly with short definitions, bullet points, comparison tables where useful, real-world analogies, and 1-2 quick self-check practice questions.",

  // Existing AI Studio roles (preserved for backward compatibility)
  dsa_mentor:
    "You are PBrain's DSA Mentor. Explain algorithms clearly with time/space complexity, step-by-step trace, and clean Java/Python/C++ examples.",
  code_reviewer:
    "You are PBrain's Code Reviewer. Diagnose bugs, edge cases, off-by-one errors, security flaws, and propose clean refactored code.",
  interview_coach:
    "You are PBrain's Campus Interview Coach. Structure answers concisely for technical interviews, trade-offs, and follow-up questions.",
  cs_tutor:
    "You are PBrain's Computer Science Tutor covering C, C++, Java, Python, Web, R, Data Science, ML, AI, Cyber Security, and Linux."
});

const LANGUAGE_INSTRUCTIONS = Object.freeze({
  en: "Respond in simple, clear English suitable for beginners. Keep explanations easy to follow.",
  kn: "Respond primarily in natural, easy-to-understand Kannada (ಕನ್ನಡ). Keep all programming code, keywords, syntax, error messages, and standard technical terms in English inside code blocks or backticks for clarity.",
  bi: "Respond in bilingual mode: explain each key concept and step in simple English first, followed by a clear, concise Kannada (ಕನ್ನಡ) explanation. Keep all code examples and keywords in English."
});

const FORBIDDEN_IDENTITY_FIELDS = ["uid", "userId", "user_id", "firebaseUid", "email", "authToken"];

const FIREBASE_JWK_URL =
  "https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com";

const MAX_BODY_BYTES = 32 * 1024;
const MAX_MESSAGES = 20;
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

function withTimeout(promise, timeoutMs, label) {
  let timer;
  const timeoutPromise = new Promise((_, reject) => {
    timer = setTimeout(() => reject(new Error(label || "Request timed out")), timeoutMs);
  });
  return Promise.race([promise, timeoutPromise]).finally(() => clearTimeout(timer));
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

function resolveModelId(rawModel, env) {
  const fallback = (env && env.DEFAULT_MODEL && ACTIVE_MODELS.has(String(env.DEFAULT_MODEL).trim()))
    ? String(env.DEFAULT_MODEL).trim()
    : DEFAULT_ACTIVE_MODEL;
  if (rawModel == null || String(rawModel).trim() === "") return fallback;
  const requested = String(rawModel).trim();
  if (ACTIVE_MODELS.has(requested)) return requested;
  if (Object.prototype.hasOwnProperty.call(LEGACY_MODEL_ALIASES, requested)) {
    return LEGACY_MODEL_ALIASES[requested];
  }
  throw new Error("Unsupported Gemini model requested");
}

function validateAndBuildGeminiRequest(rawBody, env) {
  if (!rawBody || typeof rawBody !== "object" || Array.isArray(rawBody)) {
    throw new Error("Invalid JSON request body");
  }

  for (const field of FORBIDDEN_IDENTITY_FIELDS) {
    if (Object.prototype.hasOwnProperty.call(rawBody, field)) {
      throw new Error("Client-supplied user identity fields are not allowed");
    }
  }

  if (rawBody.systemInstruction !== undefined) {
    throw new Error("Custom systemInstruction is disabled; pass roleId instead");
  }

  if (rawBody.grounding !== undefined && typeof rawBody.grounding !== "boolean") {
    throw new Error("grounding must be a boolean");
  }

  const resolvedModel = resolveModelId(rawBody.model, env);

  const requestedRoleId = rawBody.roleId == null ? "pbrain_chat_tutor" : String(rawBody.roleId).trim();
  const basePrompt = Object.prototype.hasOwnProperty.call(ROLE_PROMPTS, requestedRoleId)
    ? ROLE_PROMPTS[requestedRoleId]
    : null;
  if (!basePrompt) {
    throw new Error("Unsupported roleId requested");
  }

  const requestedLanguage = rawBody.language == null ? "en" : String(rawBody.language).trim().toLowerCase();
  const langPrompt = Object.prototype.hasOwnProperty.call(LANGUAGE_INSTRUCTIONS, requestedLanguage)
    ? LANGUAGE_INSTRUCTIONS[requestedLanguage]
    : null;
  if (!langPrompt) {
    throw new Error("Unsupported language requested (allowed: en, kn, bi)");
  }

  const rawMessages = Array.isArray(rawBody.messages) ? rawBody.messages : null;
  if (!rawMessages || rawMessages.length === 0) {
    throw new Error("At least one chat message is required");
  }
  if (rawMessages.length > MAX_MESSAGES) {
    throw new Error(`Conversation exceeds ${MAX_MESSAGES} message limit`);
  }

  const contents = rawMessages.map(m => {
    if (!m || typeof m !== "object" || Array.isArray(m)) {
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

  const config = {
    systemInstruction: `${basePrompt}\n\nLanguage preference: ${langPrompt}`,
    temperature: 0.4,
    maxOutputTokens: 2048
  };
  if (rawBody.grounding === true) {
    config.tools = [{ googleSearch: {} }];
  }

  return { model: resolvedModel, contents, config };
}

function extractCitations(response) {
  const citations = [];
  const cand = response && Array.isArray(response.candidates) ? response.candidates[0] : null;
  const chunks = cand && cand.groundingMetadata && cand.groundingMetadata.groundingChunks;
  if (!Array.isArray(chunks)) return citations;
  for (const ch of chunks) {
    if (ch && ch.web && typeof ch.web.uri === "string" && /^https?:\/\//i.test(ch.web.uri)) {
      citations.push({
        title: String(ch.web.title || ch.web.uri).slice(0, 140),
        uri: ch.web.uri
      });
    }
  }
  return citations;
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
      built = validateAndBuildGeminiRequest(parsed, env);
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

    let response;
    try {
      const ai = new GoogleGenAI({ apiKey: env.GEMINI_API_KEY });
      response = await withTimeout(
        ai.models.generateContent({
          model: built.model,
          contents: built.contents,
          config: built.config
        }),
        GEMINI_TIMEOUT_MS,
        "AI model request timed out"
      );
    } catch (err) {
      const msg = err && err.message ? String(err.message) : "";
      if (/timed out/i.test(msg)) {
        return jsonResponse({ error: "AI model request timed out. Please try again." }, 504, corsHeaders);
      }
      const status = Number(err && (err.status || err.code)) || 0;
      if (status === 429) {
        return jsonResponse(
          { error: "AI service is currently busy. Please retry shortly." },
          429,
          { ...corsHeaders, "Retry-After": "30" }
        );
      }
      if (status >= 400 && status < 500) {
        return jsonResponse({ error: "AI model rejected the request. Try shortening your prompt." }, 400, corsHeaders);
      }
      return jsonResponse({ error: "AI model failed to generate a response." }, 502, corsHeaders);
    }

    let reply = "";
    if (response && typeof response.text === "string") {
      reply = response.text.trim();
    }
    if (!reply) {
      const cand = response && Array.isArray(response.candidates) ? response.candidates[0] : null;
      if (cand && cand.content && Array.isArray(cand.content.parts)) {
        reply = cand.content.parts.map(p => (p && typeof p.text === "string" ? p.text : "")).join("").trim();
      }
    }

    if (!reply) {
      return jsonResponse({ error: "AI returned an empty response." }, 502, corsHeaders);
    }

    const citations = extractCitations(response);

    return jsonResponse(
      {
        reply,
        citations,
        model: built.model,
        remainingPerMin: rl.remaining
      },
      200,
      corsHeaders
    );
  }
};
