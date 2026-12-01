-- Proposed Cloudflare D1 schema. Apply through a reviewed migration.
PRAGMA foreign_keys = ON;
CREATE TABLE IF NOT EXISTS connect_accounts (
 id TEXT PRIMARY KEY,
 auth_subject TEXT NOT NULL UNIQUE,
 display_name TEXT NOT NULL,
 role TEXT NOT NULL CHECK(role IN ('customer','provider')),
 created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS connect_providers (
 account_id TEXT PRIMARY KEY REFERENCES connect_accounts(id),
 trade TEXT NOT NULL,
 service_region TEXT NOT NULL,
 verification_status TEXT NOT NULL DEFAULT 'pending' CHECK(verification_status IN ('pending','verified','rejected')),
 accepting_requests INTEGER NOT NULL DEFAULT 0 CHECK(accepting_requests IN (0,1))
);
CREATE TABLE IF NOT EXISTS connect_requests (
 id TEXT PRIMARY KEY,
 customer_id TEXT NOT NULL REFERENCES connect_accounts(id),
 trade TEXT NOT NULL,
 description TEXT NOT NULL,
 service_region TEXT NOT NULL,
 urgency TEXT NOT NULL DEFAULT 'normal' CHECK(urgency IN ('normal','urgent')),
 status TEXT NOT NULL DEFAULT 'open' CHECK(status IN ('open','assigned','completed','cancelled')),
 provider_id TEXT REFERENCES connect_providers(account_id),
 created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS connect_request_discovery ON connect_requests(status,trade,service_region);
CREATE TABLE IF NOT EXISTS connect_offers (
 id TEXT PRIMARY KEY,
 request_id TEXT NOT NULL REFERENCES connect_requests(id),
 provider_id TEXT NOT NULL REFERENCES connect_providers(account_id),
 amount_minor INTEGER CHECK(amount_minor >= 0),
 currency TEXT CHECK(length(currency)=3),
 message TEXT NOT NULL,
 status TEXT NOT NULL DEFAULT 'pending' CHECK(status IN ('pending','accepted','declined','withdrawn')),
 created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
 UNIQUE(request_id,provider_id)
);
-- API must enforce ownership, verified-provider access, transactional assignment,
-- rate limits, privacy and consent. Do not expose exact customer addresses publicly.
