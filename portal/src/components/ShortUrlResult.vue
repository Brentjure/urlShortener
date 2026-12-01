<script setup lang="ts">
import type { ShortUrl } from '@/types/shortUrl'

defineProps<{
  link: ShortUrl
  copied: boolean
  /** True when the backend returned an existing link instead of creating a new one. */
  reused: boolean
}>()

defineEmits<{
  copy: [shortUrl: string]
}>()
</script>

<template>
  <section class="card result" aria-live="polite">
    <p class="heading">
      {{ reused ? 'This URL was already shortened. Here is its link:' : 'Your short link is ready' }}
    </p>
    <div class="row">
      <a :href="link.shortUrl" target="_blank" rel="noopener" class="short">{{ link.shortUrl }}</a>
      <button type="button" class="btn btn-ghost btn-sm" @click="$emit('copy', link.shortUrl)">
        {{ copied ? 'Copied!' : 'Copy' }}
      </button>
    </div>
    <p class="long muted" :title="link.longUrl">→ {{ link.longUrl }}</p>
  </section>
</template>

<style scoped>
.result {
  border-color: var(--success);
  background: var(--success-bg);
}
.heading {
  margin: 0 0 0.5rem;
  font-weight: 600;
  color: var(--success);
}
.row {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  flex-wrap: wrap;
}
.short {
  font-size: 1.2rem;
  font-weight: 700;
  word-break: break-all;
}
.long {
  margin: 0.5rem 0 0;
  font-size: 0.9rem;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
