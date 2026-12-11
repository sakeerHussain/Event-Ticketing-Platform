/**
 * GET /api/health
 *
 * @param {{ signal?: AbortSignal }} [options]
 * @returns {Promise<{ status: string }>} e.g. { "status": "ok" }
 * @throws {Error} if the API can't be reached or answers with an error
 */
export async function getHealth({ signal } = {}) {
  const response = await fetch('/api/health', { signal })
  if (!response.ok) {
    throw new Error(`Health check failed with status ${response.status}`)
  }
  return response.json()
}
