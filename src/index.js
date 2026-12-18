const json = (data, status = 200, headers = {}) =>
  new Response(JSON.stringify(data), {
    status,
    headers: { "content-type": "application/json; charset=utf-8", ...headers }
  });

const id = () => crypto.randomUUID();

function corsHeaders(request, env) {
  const origin = request.headers.get("Origin") || "";
  const configured = env.APP_ORIGIN || "*";
  const allowOrigin = configured === "*" ? "*" : (origin === configured ? origin : configured);
  return {
    "access-control-allow-origin": allowOrigin,
    "access-control-allow-methods": "GET,POST,PATCH,DELETE,OPTIONS",
    "access-control-allow-headers": "Content-Type,Authorization",
    "access-control-max-age": "86400",
    "vary": "Origin"
  };
}

async function verifyJwt(request, env) {
  const header = request.headers.get("Authorization") || "";
  const token = header.startsWith("Bearer ") ? header.slice(7) : "";
  if (!token || !env.JWT_SECRET) return null;
  try {
    const [h, p, s] = token.split(".");
    if (!h || !p || !s) return null;
    const enc = new TextEncoder();
    const key = await crypto.subtle.importKey(
      "raw", enc.encode(env.JWT_SECRET), { name: "HMAC", hash: "SHA-256" }, false, ["verify"]
    );
    const signature = Uint8Array.from(atob(s.replace(/-/g, "+").replace(/_/g, "/")), c => c.charCodeAt(0));
    const valid = await crypto.subtle.verify("HMAC", key, signature, enc.encode(h + "." + p));
    if (!valid) return null;
    const payload = JSON.parse(atob(p.replace(/-/g, "+").replace(/_/g, "/")));
    if (!payload.sub || !payload.exp || payload.exp * 1000 < Date.now()) return null;
    return { id: String(payload.sub) };
  } catch {
    return null;
  }
}

async function requireUser(request, env) {
  const user = await verifyJwt(request, env);
  if (!user) throw new HttpError(401, "يلزم تسجيل الدخول");
  return user;
}

class HttpError extends Error {
  constructor(status, message) { super(message); this.status = status; }
}

async function bodyJson(request) {
  try { return await request.json(); }
  catch { throw new HttpError(400, "صيغة JSON غير صحيحة"); }
}

async function handle(request, env) {
  const url = new URL(request.url);
  const path = url.pathname.replace(/\/$/, "") || "/";
  const method = request.method;

  if (method === "GET" && path === "/api/health") {
    return json({ ok: true, service: "famaily-api", timestamp: new Date().toISOString() });
  }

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
    const where = ["l.status = 'active'"];
    const values = [];
    if (q) { where.push("(l.title LIKE ? OR l.description LIKE ?)"); values.push(`%${q}%`, `%${q}%`); }
    if (category) { where.push("l.category_id = ?"); values.push(category); }
    if (city) { where.push("l.city = ?"); values.push(city); }
    const sql = `SELECT l.id, l.title, l.description, l.condition, l.city, l.area, l.created_at,
      l.owner_id, u.display_name AS owner_name, l.category_id, c.name_ar AS category_name,
      (SELECT li.public_url FROM listing_images li WHERE li.listing_id = l.id ORDER BY li.sort_order LIMIT 1) AS image_url
      FROM listings l JOIN users u ON u.id = l.owner_id
      LEFT JOIN categories c ON c.id = l.category_id
      WHERE ${where.join(" AND ")}
      ORDER BY l.created_at DESC LIMIT ? OFFSET ?`;
    values.push(limit, (page - 1) * limit);
    const { results } = await env.DB.prepare(sql).bind(...values).all();
    return json({ data: results || [], page, limit });
  }

  if (method === "GET" && path.startsWith("/api/listings/")) {
    const listingId = path.split("/").pop();
    const item = await env.DB.prepare(`
      SELECT l.*, u.display_name AS owner_name, c.name_ar AS category_name
      FROM listings l JOIN users u ON u.id = l.owner_id
      LEFT JOIN categories c ON c.id = l.category_id WHERE l.id = ?
    `).bind(listingId).first();
    if (!item) throw new HttpError(404, "العرض غير موجود");
    const { results: images } = await env.DB.prepare(
      "SELECT id, public_url, sort_order FROM listing_images WHERE listing_id = ? ORDER BY sort_order"
    ).bind(listingId).all();
    return json({ data: { ...item, images: images || [] } });
  }

  if (method === "POST" && path === "/api/listings") {
    const user = await requireUser(request, env);
    const data = await bodyJson(request);
    const title = String(data.title || "").trim().slice(0, 120);
    if (title.length < 3) throw new HttpError(400, "اكتب عنوانًا لا يقل عن 3 أحرف");
    const listingId = id();
    await env.DB.prepare(`
      INSERT INTO listings (id, owner_id, category_id, title, description, condition, city, area)
      VALUES (?, ?, ?, ?, ?, ?, ?, ?)
    `).bind(
      listingId, user.id, data.category_id || null, title,
      String(data.description || "").slice(0, 3000),
      ["new","like_new","good","fair"].includes(data.condition) ? data.condition : "good",
      data.city ? String(data.city).slice(0, 80) : null,
      data.area ? String(data.area).slice(0, 80) : null
    ).run();
    return json({ data: { id: listingId }, message: "تم نشر العرض" }, 201);
  }

  if (method === "POST" && path === "/api/exchange-requests") {
    const user = await requireUser(request, env);
    const data = await bodyJson(request);
    const listing = await env.DB.prepare(
      "SELECT id, owner_id, status FROM listings WHERE id = ?"
    ).bind(data.listing_id).first();
    if (!listing || listing.status !== "active") throw new HttpError(404, "العرض غير متاح");
    if (listing.owner_id === user.id) throw new HttpError(400, "لا يمكنك طلب التبادل مع عرضك");
    const requestId = id();
    try {
      await env.DB.prepare(`
        INSERT INTO exchange_requests (id, listing_id, requester_id, owner_id, offered_listing_id, note)
        VALUES (?, ?, ?, ?, ?, ?)
      `).bind(requestId, listing.id, user.id, listing.owner_id, data.offered_listing_id || null,
        String(data.note || "").slice(0, 1000)).run();
    } catch {
      throw new HttpError(409, "سبق أن أرسلت طلب تبادل لهذا العرض");
    }
    return json({ data: { id: requestId }, message: "تم إرسال طلب التبادل" }, 201);
  }

  if (method === "GET" && path === "/api/exchange-requests") {
    const user = await requireUser(request, env);
    const { results } = await env.DB.prepare(`
      SELECT er.*, l.title AS listing_title, u.display_name AS requester_name
      FROM exchange_requests er JOIN listings l ON l.id = er.listing_id
      JOIN users u ON u.id = er.requester_id
      WHERE er.owner_id = ? OR er.requester_id = ?
      ORDER BY er.created_at DESC LIMIT 100
    `).bind(user.id, user.id).all();
    return json({ data: results || [] });
  }

  if (method === "POST" && path === "/api/messages") {
    const user = await requireUser(request, env);
    const data = await bodyJson(request);
    const conversationId = String(data.conversation_id || "");
    const member = await env.DB.prepare(
      "SELECT 1 FROM conversation_members WHERE conversation_id = ? AND user_id = ?"
    ).bind(conversationId, user.id).first();
    if (!member) throw new HttpError(403, "ليس لديك صلاحية لهذه المحادثة");
    const message = String(data.body || "").trim().slice(0, 4000);
    if (!message) throw new HttpError(400, "اكتب نص الرسالة");
    const messageId = id();
    await env.DB.prepare(
      "INSERT INTO messages (id, conversation_id, sender_id, body) VALUES (?, ?, ?, ?)"
    ).bind(messageId, conversationId, user.id, message).run();
    return json({ data: { id: messageId }, message: "تم إرسال الرسالة" }, 201);
  }

  if (method === "GET" && path.startsWith("/api/conversations/") && path.endsWith("/messages")) {
    const user = await requireUser(request, env);
    const conversationId = path.split("/")[3];
    const member = await env.DB.prepare(
      "SELECT 1 FROM conversation_members WHERE conversation_id = ? AND user_id = ?"
    ).bind(conversationId, user.id).first();
    if (!member) throw new HttpError(403, "ليس لديك صلاحية لهذه المحادثة");
    const { results } = await env.DB.prepare(`
      SELECT m.id, m.sender_id, m.body, m.created_at, u.display_name AS sender_name
      FROM messages m JOIN users u ON u.id = m.sender_id
      WHERE m.conversation_id = ? ORDER BY m.created_at ASC LIMIT 200
    `).bind(conversationId).all();
    return json({ data: results || [] });
  }

  if (method === "POST" && path === "/api/uploads") {
    const user = await requireUser(request, env);
    if (!env.MEDIA) throw new HttpError(503, "تخزين الصور غير مهيأ");
    const form = await request.formData();
    const file = form.get("file");
    if (!(file instanceof File)) throw new HttpError(400, "أرسل ملفًا في الحقل file");
    const maxBytes = Number(env.MAX_UPLOAD_BYTES || 8388608);
    if (file.size > maxBytes) throw new HttpError(413, "حجم الصورة أكبر من المسموح");
    const types = { "image/jpeg": "jpg", "image/png": "png", "image/webp": "webp" };
    const ext = types[file.type];
    if (!ext) throw new HttpError(415, "نوع الصورة غير مدعوم");
    const key = `users/${user.id}/${id()}.${ext}`;
    await env.MEDIA.put(key, file.stream(), {
      httpMetadata: { contentType: file.type },
      customMetadata: { ownerId: user.id }
    });
    const base = (env.R2_PUBLIC_BASE_URL || "").replace(/\/$/, "");
    return json({ data: { key, url: base ? `${base}/${key}` : null } }, 201);
  }

  throw new HttpError(404, "المسار غير موجود");
}

export default {
  async fetch(request, env) {
    const cors = corsHeaders(request, env);
    if (request.method === "OPTIONS") return new Response(null, { status: 204, headers: cors });
    try {
      const response = await handle(request, env);
      const headers = new Headers(response.headers);
      for (const [key, value] of Object.entries(cors)) headers.set(key, value);
      return new Response(response.body, { status: response.status, headers });
    } catch (error) {
      const status = error instanceof HttpError ? error.status : 500;
      if (status === 500) console.error("Unhandled API error", error);
      return json({ error: status === 500 ? "حدث خطأ داخلي" : error.message }, status, cors);
    }
  }
};
