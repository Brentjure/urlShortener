/** Mirrors CreateShortUrlRequest on the backend. */
export interface CreateShortUrlRequest {
  longUrl: string
}

/** Mirrors ShortUrlResponse on the backend. */
export interface ShortUrl {
  code: string
  shortUrl: string
  longUrl: string
  clickCount: number
  createdAt: string
}

export const LONG_URL_MAX_LENGTH = 2048
