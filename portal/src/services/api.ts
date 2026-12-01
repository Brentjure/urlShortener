export interface ApiErrorBody {
  code: string
  message: string
  fields?: Record<string, string>
}

interface Envelope<T> {
  data: T | null
  error: ApiErrorBody | null
}

export class ApiError extends Error {
  constructor(
    message: string,
    public readonly status: number,
    public readonly code?: string,
    public readonly fields?: Record<string, string>,
  ) {
    super(message)
    this.name = 'ApiError'
  }
}

const BASE = import.meta.env.VITE_API_BASE_URL ?? ''

type QueryParams = Record<string, string | number | boolean | null | undefined>

function buildUrl(path: string, params?: QueryParams): string {
  const query = new URLSearchParams()
  for (const [key, value] of Object.entries(params ?? {})) {
    if (value !== null && value !== undefined && String(value).trim() !== '') {
      query.set(key, String(value))
    }
  }
  const qs = query.toString()
  return `${BASE}${path}${qs ? `?${qs}` : ''}`
}

async function request<T>(url: string, init: RequestInit): Promise<T> {
  let res: Response
  try {
    res = await fetch(url, { ...init, signal: AbortSignal.timeout(15_000) })
  } catch {
    throw new ApiError('Could not reach the server. Is the API running?', 0)
  }
  const body = (await res.json().catch(() => null)) as Envelope<T> | null
  if (!res.ok || body?.error) {
    const err = body?.error
    throw new ApiError(err?.message ?? `Request failed (${res.status})`, res.status, err?.code, err?.fields)
  }
  return body?.data as T
}

const jsonHeaders = { 'Content-Type': 'application/json', Accept: 'application/json' }

export const get = <T>(path: string, params?: QueryParams) =>
  request<T>(buildUrl(path, params), { method: 'GET', headers: jsonHeaders })

export const post = <T>(path: string, body: unknown) =>
  request<T>(buildUrl(path), { method: 'POST', headers: jsonHeaders, body: JSON.stringify(body) })

export const patch = <T>(path: string, body: unknown) =>
  request<T>(buildUrl(path), { method: 'PATCH', headers: jsonHeaders, body: JSON.stringify(body) })

export const del = <T>(path: string) => request<T>(buildUrl(path), { method: 'DELETE', headers: jsonHeaders })
