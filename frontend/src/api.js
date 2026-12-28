export async function api(path, method = 'GET', body) {
  const res = await fetch(`/api/audits${path}`, {
    method,
    headers: body && { 'Content-Type': 'application/json' },
    body: body && JSON.stringify(body),
  });
  const data = await res.json().catch(() => null);
  if (!res.ok || !data) {
    const error = new Error(data?.message || 'Could not reach the server. Check that the backend is running.');
    error.fieldErrors = data?.fieldErrors || {};
    throw error;
  }
  return data;
}
