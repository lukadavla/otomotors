const API_BASE = (process.env.REACT_APP_API_BASE || '').replace(/\/$/, '');

async function parseJsonResponse(res) {
  const text = await res.text();
  if (!text) return null;
  try {
    return JSON.parse(text);
  } catch {
    return text;
  }
}

export async function fetchPartsPage(page = 0, size = 20) {
  const q = new URLSearchParams({ page: String(page), size: String(size) });
  const res = await fetch(`${API_BASE}/api/parts?${q}`);
  if (!res.ok) throw new Error(`Parts list failed (${res.status})`);
  return parseJsonResponse(res);
}

export async function fetchPartById(id) {
  const res = await fetch(`${API_BASE}/api/parts/${encodeURIComponent(id)}`);
  if (res.status === 404) return null;
  if (!res.ok) throw new Error(`Get by id failed (${res.status})`);
  return parseJsonResponse(res);
}

/** Backend serializes SearchHit with @JsonUnwrapped CarPart + score */
export async function semanticSearch(query, topK = 10) {
  const res = await fetch(`${API_BASE}/api/search`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ query, topK }),
  });
  if (!res.ok) throw new Error(`Search failed (${res.status})`);
  return parseJsonResponse(res);
}
