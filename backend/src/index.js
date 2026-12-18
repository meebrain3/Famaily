const json = (data, status = 200, headers = {}) =>
  new Response(JSON.stringify(data), {
    status,
    headers: { "content-type": "application/json; charset=utf-8", ...headers }
  });

const makeId = () => crypto.randomUUID();

class HttpError extends Error {
  constructor(status, message) { super(message); this.status = status; }
}

function cors(request, env) {
  const origin = request.headers.get("Origin") || "";
  const configured = env.APP_ORIGIN || "*";
  return {
    "access-control-allow-origin": configured === "*" ? "*" : (origin === configured ? origin : configured),
    "access-control-allow-methods": "GET,POST,PATCH,DELETE,OPTIONS",
    "access-control-allow-headers": "Content-Type,Authorization",
    "access-control-max-age": "86400",
    "vary": "Origin"
  };
}

async function authenticatedUser(request, env) {
  const token = (request.headers.get("Authorization") || "").replace(/^Bearer\s+/i, "");
  if (!token || !env.JWT_SECRET) throw new HttpError(401, "يلزم تسجيل الدخول");
  try {
    const [header, payload, sig] = token.split(".");
    if (!header || !payload || !sig) throw new Error("bad token");
    const key = await crypto.subtle.importKey(
      "raw", new TextEncoder().encode(env.JWT_SECRET),
      { name: "HMAC", hash: "SHA-256" }, false, ["verify"]
    );
    const signature = Uint8Array.from(atob(sig.replace(/-/g, "+").replace(/_/g, "/")), c => c.charCodeAt(0));
    const valid = await crypto.subtle.verify("HMAC", key, signature, new TextEncoder().encode(header + "." + payload));
    const claims = JSON.parse(atob(payload.replace(/-/g, "+").replace(/_/g, "/")));
    if (!valid || !claims.sub || !claims.exp || claims.exp * 1000 <= Date.now()) throw new Error("invalid token");
    return { id: String(claims.sub) };
  } catch {
    throw new HttpError(401, "رمز الدخول غير صالح أو منتهي");
  }
}

async function readJson(request) {
  try { return await request.json(); }
  catch { throw new HttpError(400, "صيغة JSON غير صحيحة"); }
}

async function route(request, env) {
  const url = new URL(request.url);
  const path = url.pathname.replace(/\/$/, "") || "/";
  const method = request.method;

  if (method === "GET" && path === "/api/health")
    return json({ ok: true, service: "famaily-api", time: new Date().toISOString() });

  if (method === "GET" && path === "/api/categories") {
    const { results } = await env.DB.prepare(
      "SELECT id, name_ar, name_en FROM categories ORDER BY sort_order"
    ).all();
    return json({ data: results || [] });
  }

  if (method === "GET" && path === "/api/listings") {
    const q = (url.searchParams.get("q") || "").trim().slice(0, 100);
    const category = url.searchParams.get("category");
    const city = url.searchParams.get("city");
    const page = Math.max(1, Number(url.searchParams.get("page") || 1));
    const limit = Math.min(40, Math.max(1, Number(url.searchParams.get("limit") || 20)));
    const filters = ["l.status = 'active'"];
    const params = [];
    if (q) { filters.push("(l.title LIKE ? OR l.description LIKE ?)"); params.push(`%${q}%`, `%${q}%`); }
    if (category) { filters.push("l.category_id = ?"); params.push(category); }
    if (city) { filters.push("l.city = ?"); params.push(city); }
    const sql = `SELECT l.id, l.title, l.description, l.condition, l.city, l.area, l.created_at,
      l.owner_id, u.display_name AS owner_name, l.category_id, c.name_ar AS category_name,
      (SELECT li.public_url FROM listing_images li WHERE li.listing_id=l.id ORDER BY li.sort_order LIMIT 1) AS image_url
      FROM listings l JOIN users u ON u.id=l.owner_id
      LEFT JOIN categories c ON c.id=l.category_id
      WHERE ${filters.join(" AND ")} ORDER BY l.created_at DESC LIMIT ? OFFSET ?`;
    params.push(limit, (page - 1) * limit);
    const { results } = await env.DB.prepare(sql).bind(...params).all();
    return json({ data: results || [], page, limit });
  }

  if (method === "GET" && /^\/api\/listings\/[^/]+$/.test(path)) {
    const listingId = path.split("/").pop();
    const item = await env.DB.prepare(`SELECT l.*, u.display_name AS owner_name, c.name_ar AS category_name
      FROM listings l JOIN users u ON u.id=l.owner_id LEFT JOIN categories c ON c.id=l.category_id
      WHERE l.id=?`).bind(listingId).first();
    if (!item) throw new HttpError(404, "العرض غير موجود");
    const { results: images } = await env.DB.prepare(
      "SELECT id, public_url, sort_order FROM listing_images WHERE listing_id=? ORDER BY sort_order"
    ).bind(listingId).all();
    return json({ data: { ...item, images: images || [] } });
  }

  if (method === "POST" && path === "/api/listings") {
    const user = await authenticatedUser(request, env);
    const data = await readJson(request);
    const title = String(data.title || "").trim().slice(0, 120);
    if (title.length < 3) throw new HttpError(400, "العنوان يجب ألا يقل عن 3 أحرف");
    const listingId = makeId();
    await env.DB.prepare(`INSERT INTO listings
      (id,owner_id,category_id,title,description,condition,city,area)
      VALUES (?,?,?,?,?,?,?,?)`).bind(
      listingId, user.id, data.category_id || null, title,
      String(data.description || "").slice(0, 3000),
      ["new","like_new","good","fair"].includes(data.condition) ? data.condition : "good",
      data.city ? String(data.city).slice(0, 80) : null,
      data.area ? String(data.area).slice(0, 80) : null
    ).run();
    return json({ data: { id: listingId }, message: "تم نشر العرض" }, 201);
  }

  if (method === "POST" && path === "/api/exchange-requests") {
    const user = await authenticatedUser(request, env);
    const data = await readJson(request);
    const listing = await env.DB.prepare(
      "SELECT id,owner_id,status FROM listings WHERE id=?"
    ).bind(data.listing_id).first();
    if (!listing || listing.status !== "active") throw new HttpError(404, "العرض غير متاح");
    if (listing.owner_id === user.id) throw new HttpError(400, "لا يمكنك طلب التبادل مع عرضك");
    const requestId = makeId();
    try {
      await env.DB.prepare(`INSERT INTO exchange_requests
        (id,listing_id,requester_id,owner_id,offered_listing_id,note) VALUES (?,?,?,?,?,?)`)
        .bind(requestId, listing.id, user.id, listing.owner_id, data.offered_listing_id || null,
          String(data.note || "").slice(0, 1000)).run();
    } catch {
      throw new HttpError(409, "سبق إرسال طلب تبادل لهذا العرض");
    }
    return json({ data: { id: requestId }, message: "تم إرسال طلب التبادل" }, 201);
  }

  if (method === "GET" && path === "/api/exchange-requests") {
    const user = await authenticatedUser(request, env);
    const { results } = await env.DB.prepare(`SELECT er.*, l.title AS listing_title,
      u.display_name AS requester_name FROM exchange_requests er
      JOIN listings l ON l.id=er.listing_id JOIN users u ON u.id=er.requester_id
      WHERE er.owner_id=? OR er.requester_id=? ORDER BY er.created_at DESC LIMIT 100`)
      .bind(user.id, user.id).all();
    return json({ data: results || [] });
  }

  if (method === "POST" && path === "/api/messages") {
    const user = await authenticatedUser(request, env);
    const data = await readJson(request);
    const conversationId = String(data.conversation_id || "");
    const member = await env.DB.prepare(
      "SELECT 1 FROM conversation_members WHERE conversation_id=? AND user_id=?"
    ).bind(conversationId, user.id).first();
    if (!member) throw new HttpError(403, "ليس لديك صلاحية لهذه المحادثة");
    const body = String(data.body || "").trim().slice(0, 4000);
    if (!body) throw new HttpError(400, "اكتب نص الرسالة");
    const messageId = makeId();
    await env.DB.prepare(
      "INSERT INTO messages (id,conversation_id,sender_id,body) VALUES (?,?,?,?)"
    ).bind(messageId, conversationId, user.id, body).run();
    return json({ data: { id: messageId }, message: "تم إرسال الرسالة" }, 201);
  }

  if (method === "GET" && /^\/api\/conversations\/[^/]+\/messages$/.test(path)) {
    const user = await authenticatedUser(request, env);
    const conversationId = path.split("/")[3];
    const member = await env.DB.prepare(
      "SELECT 1 FROM conversation_members WHERE conversation_id=? AND user_id=?"
    ).bind(conversationId, user.id).first();
    if (!member) throw new HttpError(403, "ليس لديك صلاحية لهذه المحادثة");
    const { results } = await env.DB.prepare(`SELECT m.id,m.sender_id,m.body,m.created_at,
      u.display_name AS sender_name FROM messages m JOIN users u ON u.id=m.sender_id
      WHERE m.conversation_id=? ORDER BY m.created_at ASC LIMIT 200`).bind(conversationId).all();
    return json({ data: results || [] });
  }

  if (method === "POST" && path === "/api/uploads") {
    const user = await authenticatedUser(request, env);
    if (!env.MEDIA) throw new HttpError(503, "تخزين الصور غير مهيأ");
    const form = await request.formData();
    const file = form.get("file");
    if (!(file instanceof File)) throw new HttpError(400, "أرسل الصورة في الحقل file");
    if (file.size > Number(env.MAX_UPLOAD_BYTES || 8388608)) throw new HttpError(413, "حجم الصورة أكبر من المسموح");
    const extensions = { "image/jpeg":"jpg", "image/png":"png", "image/webp":"webp" };
    const ext = extensions[file.type];
    if (!ext) throw new HttpError(415, "نوع الصورة غير مدعوم");
    const key = `users/${user.id}/${makeId()}.${ext}`;
    await env.MEDIA.put(key, file.stream(), {
      httpMetadata: { contentType: file.type }, customMetadata: { ownerId: user.id }
    });
    const base = (env.R2_PUBLIC_BASE_URL || "").replace(/\/$/, "");
    return json({ data: { key, url: base ? `${base}/${key}` : null } }, 201);
  }

  throw new HttpError(404, "المسار غير موجود");
}

export default {
  async fetch(request, env) {
    const headers = cors(request, env);
    if (request.method === "OPTIONS") return new Response(null, { status: 204, headers });
    try {
      const response = await route(request, env);
      const out = new Headers(response.headers);
      for (const [k,v] of Object.entries(headers)) out.set(k,v);
      return new Response(response.body, { status: response.status, headers: out });
    } catch (error) {
      const status = error instanceof HttpError ? error.status : 500;
      if (status === 500) console.error("Famaily API error", error);
      return json({ error: status === 500 ? "حدث خطأ داخلي" : error.message }, status, headers);
    }
  }
};
