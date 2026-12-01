<script setup lang="ts">
import { ref, useTemplateRef } from 'vue'
import ShortenForm from '@/components/ShortenForm.vue'
import ShortUrlResult from '@/components/ShortUrlResult.vue'
import RecentLinks from '@/components/RecentLinks.vue'
import { shortUrlService } from '@/services/shortUrlService'
import { ApiError } from '@/services/api'
import { useRecentLinks } from '@/composables/useRecentLinks'
import { useClipboard } from '@/composables/useClipboard'
import type { ShortUrl } from '@/types/shortUrl'

const form = useTemplateRef<InstanceType<typeof ShortenForm>>('form')
const { links, upsert, replace, remove, clear } = useRecentLinks()
const { copied, copy } = useClipboard()

const loading = ref(false)
const error = ref<string | null>(null)
const fieldError = ref<string | undefined>()
const result = ref<ShortUrl | null>(null)
const reused = ref(false)
const refreshing = ref(false)

async function shorten(longUrl: string) {
  loading.value = true
  error.value = null
  fieldError.value = undefined
  try {
    const link = await shortUrlService.create({ longUrl })
    reused.value = links.value.some((l) => l.code === link.code)
    result.value = link
    upsert(link)
    form.value?.reset()
  } catch (e) {
    result.value = null
    if (e instanceof ApiError && e.fields?.longUrl) {
      fieldError.value = e.fields.longUrl
    } else {
      error.value = e instanceof Error ? e.message : 'Something went wrong'
    }
  } finally {
    loading.value = false
  }
}

/** Re-fetches each saved link so click counts reflect visits through the redirect. */
async function refreshClicks() {
  refreshing.value = true
  error.value = null
  const results = await Promise.allSettled(links.value.map((l) => shortUrlService.get(l.code)))
  results.forEach((r, i) => {
    const code = links.value[i]?.code
    if (r.status === 'fulfilled') {
      replace(r.value)
    } else if (code && r.reason instanceof ApiError && r.reason.status === 404) {
      remove(code) // gone on the server, e.g. in-memory DB was restarted
    }
  })
  if (results.some((r) => r.status === 'rejected' && !(r.reason instanceof ApiError && r.reason.status === 404))) {
    error.value = 'Could not refresh some links. Is the API running?'
  }
  refreshing.value = false
}
</script>

<template>
  <div class="stack">
    <section class="intro">
      <h1>Shorten a long link</h1>
      <p class="muted">
        Paste a URL and get a short link. Anyone who opens the short link is redirected to the original page.
      </p>
    </section>

    <ShortenForm ref="form" :loading="loading" :server-error="fieldError" @submit="shorten" />

    <p v-if="error" class="alert alert-error" role="alert">{{ error }}</p>

    <ShortUrlResult
      v-if="result"
      :link="result"
      :reused="reused"
      :copied="copied === result.shortUrl"
      @copy="copy"
    />

    <RecentLinks
      :links="links"
      :copied-url="copied"
      :refreshing="refreshing"
      @copy="copy"
      @remove="remove"
      @refresh="refreshClicks"
      @clear="clear"
    />
  </div>
</template>

<style scoped>
.stack {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}
.intro h1 {
  margin: 0 0 0.25rem;
  font-size: 1.75rem;
}
.intro p {
  margin: 0;
}
</style>
