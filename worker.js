const MODEL_DEFAULT = "gpt-6.3-astra";
const ALLOWED_ORIGIN = "https://a7mads3eed-0.github.io";
function cors(origin, env) {
  const allowed = (env.ALLOWED_ORIGINS || ALLOWED_ORIGIN).split(",").map(x => x.trim());
  return { "Access-Control-Allow-Origin": allowed.includes(origin) ? origin : "null", "Access-Control-Allow-Methods": "POST, OPTIONS", "Access-Control-Allow-Headers": "Content-Type", "Vary": "Origin" };
}
function reply(data, status, headers) { return new Response(JSON.stringify(data), { status, headers: { ...headers, "Content-Type": "application/json; charset=utf-8" } }); }
function extractText(data) {
  if (data.output_text) return data.output_text;
  for (const item of data.output || []) for (const c of item.content || []) if (c.type === "output_text") return c.text;
  return "";
}
const INSTRUCTIONS = `You are AMEER STUDIO, a senior software and game project generator. Return ONLY valid JSON with this schema: {"project_name":"...","summary":"...","files":[{"path":"relative/path","content":"complete file content"}],"build_steps":["..."],"notes":["..."]}. Generate complete, coherent source files, not snippets. Keep paths relative and never include secrets. Explain limitations honestly. For non-Minecraft projects include a useful entry file. For web games use Three.js CDN for 3D and include working controls. Prefer Arabic RTL UI unless requested otherwise. Minecraft Java: generate an actual buildable mod source project for the requested loader/version; include Gradle configuration, metadata, correct package paths, and complete files. Do not invent API versions; note uncertainty. Bedrock: generate a real add-on structure with valid manifest UUIDs and correct pack/module types; do not output Java code.`;
export default {
 async fetch(request, env) {
  const origin = request.headers.get("Origin") || "";
  const headers = cors(origin, env);
  if (request.method === "OPTIONS") return new Response(null, { status: 204, headers });
  if (headers["Access-Control-Allow-Origin"] === "null") return reply({ error: "Origin not allowed." }, 403, headers);
  const url = new URL(request.url);
  if (request.method !== "POST" || url.pathname !== "/api/generate") return reply({ error: "Not found." }, 404, headers);
  if (!env.OPENAI_API_KEY) return reply({ error: "Worker is missing OPENAI_API_KEY secret." }, 503, headers);
  let body; try { body = await request.json(); } catch { return reply({ error: "Invalid JSON." }, 400, headers); }
  const prompt = typeof body.prompt === "string" ? body.prompt.trim() : "";
  if (!prompt) return reply({ error: "اكتب وصف المشروع." }, 400, headers);
  if (prompt.length > 12000) return reply({ error: "الوصف طويل جداً." }, 413, headers);
  const mode = String(body.mode || "web");
  const userInput = "Project type: " + mode + "\nVersion: " + String(body.version || "") + "\nLoader/engine: " + String(body.loader || "") + "\nRequest:\n" + prompt;
  try {
   const upstream = await fetch("https://api.openai.com/v1/responses", { method: "POST", headers: { "Authorization": "Bearer " + env.OPENAI_API_KEY, "Content-Type": "application/json" }, body: JSON.stringify({ model: env.OPENAI_MODEL || MODEL_DEFAULT, instructions: INSTRUCTIONS, input: userInput, max_output_tokens: 12000, store: false }) });
   const data = await upstream.json();
   if (!upstream.ok) return reply({ error: data.error?.message || "OpenAI request failed." }, 502, headers);
   const text = extractText(data);
   if (!text) return reply({ error: "لم يرجع النموذج محتوى." }, 502, headers);
   let project; try { project = JSON.parse(text); } catch { return reply({ error: "استجابة النموذج ليست JSON صالحاً.", raw: text }, 502, headers); }
   return reply({ ok: true, project }, 200, headers);
  } catch (e) { return reply({ error: e.message || "Upstream request failed." }, 502, headers); }
 }
};