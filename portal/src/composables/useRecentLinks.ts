import { ref, watch } from 'vue'
import type { ShortUrl } from '@/types/shortUrl'

const STORAGE_KEY = 'recent-short-urls'
const MAX_ITEMS = 10

function load(): ShortUrl[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    return raw ? (JSON.parse(raw) as ShortUrl[]) : []
  } catch {
    return []
  }
}

// Module-level state so every component shares the same list.
const links = ref<ShortUrl[]>(load())

watch(
  links,
  (value) => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(value))
    } catch {
      // Storage unavailable (private mode etc.): the list just won't persist.
    }
  },
  { deep: true },
)

/** Links this browser has shortened, newest first. Kept in localStorage only. */
export function useRecentLinks() {
  function upsert(link: ShortUrl) {
    links.value = [link, ...links.value.filter((l) => l.code !== link.code)].slice(0, MAX_ITEMS)
  }

  function replace(link: ShortUrl) {
    links.value = links.value.map((l) => (l.code === link.code ? link : l))
  }

  function remove(code: string) {
    links.value = links.value.filter((l) => l.code !== code)
  }

  function clear() {
    links.value = []
  }

  return { links, upsert, replace, remove, clear }
}
