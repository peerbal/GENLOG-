// Configure a trusted OIDC provider that issues RS256 JWT access tokens.
function decode(s) {
 if (!/^[A-Za-z0-9_-]+$/.test(s)) throw Error("Invalid encoding");
 return Uint8Array.from(atob(s.replace(/-/g,"+").replace(/_/g,"/").padEnd(Math.ceil(s.length/4)*4,"=")),c=>c.charCodeAt(0));
}
export async function authenticate(request,env) {
 const issuer=env.AUTH_ISSUER, audience=env.AUTH_AUDIENCE, jwks=env.AUTH_JWKS_URL;
 if(!issuer || !audience || !jwks || !jwks.startsWith("https://")) throw Error("Auth configuration missing");
 const token=(request.headers.get("Authorization")||"").match(/^Bearer ([A-Za-z0-9_.-]+)$/)?.[1];
 if(!token || token.length>16000) throw Error("Unauthorized");
 const parts=token.split(".");
 if(parts.length!==3) throw Error("Unauthorized");
 const parse=s=>JSON.parse(new TextDecoder().decode(decode(s)));
 const header=parse(parts[0]), claims=parse(parts[1]);
 if(header.alg!=="RS256" || typeof header.kid!=="string" || header.crit!==undefined) throw Error("Unauthorized");
 const now=Math.floor(Date.now()/1000);
 if(claims.iss!==issuer || !(Array.isArray(claims.aud)?claims.aud.includes(audience):claims.aud===audience) || typeof claims.sub!=="string" || !claims.sub || !Number.isFinite(claims.exp) || claims.exp<=now || (claims.nbf!==undefined && (!Number.isFinite(claims.nbf)||claims.nbf>now))) throw Error("Unauthorized");
 const response=await fetch(jwks,{redirect:"error"});
 if(!response.ok) throw Error("Identity provider unavailable");
 const data=await response.json();
 const matches=(data.keys||[]).filter(k=>k.kid===header.kid && k.kty==="RSA" && (!k.use||k.use==="sig") && (!k.alg||k.alg==="RS256"));
 if(matches.length!==1) throw Error("Unauthorized");
 const key=await crypto.subtle.importKey("jwk",matches[0],{name:"RSASSA-PKCS1-v1_5",hash:"SHA-256"},false,["verify"]);
 if(!await crypto.subtle.verify("RSASSA-PKCS1-v1_5",key,decode(parts[2]),new TextEncoder().encode(parts[0]+"."+parts[1]))) throw Error("Unauthorized");
 return {subject:claims.sub};
}
export async function requireWorkspace(db,workspaceId,subject,roles) {
 const member=await db.prepare("SELECT role FROM workspace_members WHERE workspace_id=? AND auth_subject=?").bind(workspaceId,subject).first();
 if(!member || !roles.includes(member.role)) throw Error("Forbidden");
 return member.role;
}
// Not wired into routes yet. Configure access-token-specific audience and provider policy,
// add JWKS caching/rate limits and test invalid tokens before production.
