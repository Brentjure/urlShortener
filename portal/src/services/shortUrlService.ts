import { get, post } from './api'
import type { CreateShortUrlRequest, ShortUrl } from '@/types/shortUrl'

export const shortUrlService = {
  create: (req: CreateShortUrlRequest) => post<ShortUrl>('/api/short-urls', req),
  get: (code: string) => get<ShortUrl>(`/api/short-urls/${encodeURIComponent(code)}`),
}
