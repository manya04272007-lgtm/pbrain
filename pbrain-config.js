/**
 * PBrain Web Companion — Public Client Configuration (Safe for Static Hosting)
 *
 * SECURITY RULE: Never place GEMINI_API_KEY, passwords, or private secrets here.
 * Only public Firebase Web App config and your deployed HTTPS Cloudflare Worker URL belong in this file.
 *
 * When apiKey / projectId remain empty, PBrain runs cleanly in Local Workspace Session mode
 * until your Firebase Web App credentials and Worker URL are configured.
 */

window.PBRAIN_FIREBASE_CONFIG = window.PBRAIN_FIREBASE_CONFIG || {
  apiKey: "",
  authDomain: "",
  projectId: "",
  storageBucket: "",
  messagingSenderId: "",
  appId: ""
};

// Deployed Cloudflare Worker URL (e.g. "https://pbrain-ai-proxy.<your-subdomain>.workers.dev")
// Shared by both AI Studio (#page-ai-studio) and standalone AI Chat (#page-ai-chat).
window.PBRAIN_AI_ENDPOINT = window.PBRAIN_AI_ENDPOINT || "";

// Optional exact HTTPS origins allowlisted for AI proxy requests (empty by default).
// Never include wildcard origins or arbitrary user-controlled hosts.
window.PBRAIN_ALLOWED_AI_ORIGINS = window.PBRAIN_ALLOWED_AI_ORIGINS || [];

// Optional HTTPS server-side compiler proxy URL (never store provider API keys in the browser).
window.PBRAIN_COMPILER_PROXY_URL = window.PBRAIN_COMPILER_PROXY_URL || "";

