import { ref } from 'vue'

/** Copies text and exposes which value was copied last, for a short "Copied!" state. */
export function useClipboard(resetAfterMs = 2000) {
  const copied = ref<string | null>(null)
  let timer: ReturnType<typeof setTimeout> | undefined

  async function copy(text: string): Promise<boolean> {
    try {
      await navigator.clipboard.writeText(text)
    } catch {
      return false
    }
    copied.value = text
    clearTimeout(timer)
    timer = setTimeout(() => (copied.value = null), resetAfterMs)
    return true
  }

  return { copied, copy }
}
