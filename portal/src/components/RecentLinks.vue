<script setup lang="ts">
import type { ShortUrl } from '@/types/shortUrl'

defineProps<{
  links: ShortUrl[]
  copiedUrl: string | null
  refreshing: boolean
}>()

defineEmits<{
  copy: [shortUrl: string]
  remove: [code: string]
  refresh: []
  clear: []
}>()

function formatDate(iso: string): string {
  const date = new Date(iso)
  return Number.isNaN(date.getTime()) ? '' : date.toLocaleString()
}
</script>

<template>
  <section class="card">
    <div class="header">
      <h2>Recent links</h2>
      <div v-if="links.length" class="actions">
        <button type="button" class="btn btn-ghost btn-sm" :disabled="refreshing" @click="$emit('refresh')">
          {{ refreshing ? 'Refreshing…' : 'Refresh clicks' }}
        </button>
        <button type="button" class="btn btn-ghost btn-sm" @click="$emit('clear')">Clear</button>
      </div>
    </div>

    <p v-if="!links.length" class="muted empty">Links you shorten in this browser will show up here.</p>

    <ul v-else class="list">
      <li v-for="link in links" :key="link.code" class="item">
        <div class="info">
          <a :href="link.shortUrl" target="_blank" rel="noopener" class="short">{{ link.shortUrl }}</a>
          <span class="long muted" :title="link.longUrl">{{ link.longUrl }}</span>
          <span class="meta muted">
            {{ link.clickCount }} click{{ link.clickCount === 1 ? '' : 's' }} · {{ formatDate(link.createdAt) }}
          </span>
        </div>
        <div class="item-actions">
          <button type="button" class="btn btn-ghost btn-sm" @click="$emit('copy', link.shortUrl)">
            {{ copiedUrl === link.shortUrl ? 'Copied!' : 'Copy' }}
          </button>
          <button
            type="button"
            class="btn btn-ghost btn-sm"
            :aria-label="`Remove ${link.shortUrl} from list`"
            @click="$emit('remove', link.code)"
          >
            ✕
          </button>
        </div>
      </li>
    </ul>
  </section>
</template>

<style scoped>
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 0.5rem;
  flex-wrap: wrap;
}
h2 {
  font-size: 1.05rem;
  margin: 0;
}
.actions,
.item-actions {
  display: flex;
  gap: 0.4rem;
}
.empty {
  margin: 0.75rem 0 0;
}
.list {
  list-style: none;
  margin: 0.75rem 0 0;
  padding: 0;
}
.item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 0.75rem;
  padding-block: 0.75rem;
  border-top: 1px solid var(--border);
}
.info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}
.short {
  font-weight: 600;
  word-break: break-all;
}
.long {
  font-size: 0.875rem;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.meta {
  font-size: 0.8rem;
}
@media (max-width: 640px) {
  .item {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
