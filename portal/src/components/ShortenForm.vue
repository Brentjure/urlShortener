<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { LONG_URL_MAX_LENGTH } from '@/types/shortUrl'

const props = defineProps<{
  loading: boolean
  /** Field error returned by the server for longUrl, if any. */
  serverError?: string
}>()

const emit = defineEmits<{
  submit: [longUrl: string]
}>()

const longUrl = ref('')
const touched = ref(false)

/** Mirrors the backend rules: required, max 2048 chars, http/https only. */
const clientError = computed<string | null>(() => {
  const value = longUrl.value.trim()
  if (!value) return 'Enter a URL to shorten'
  if (value.length > LONG_URL_MAX_LENGTH) return `URL must be at most ${LONG_URL_MAX_LENGTH} characters`
  try {
    const url = new URL(value)
    if (url.protocol !== 'http:' && url.protocol !== 'https:') return 'URL must start with http:// or https://'
  } catch {
    return 'Enter a valid URL, e.g. https://example.com/page'
  }
  return null
})

const shownError = computed(() => (touched.value ? clientError.value : null) ?? props.serverError ?? null)

// A new server error should be visible even if the user hasn't edited yet.
watch(
  () => props.serverError,
  () => (touched.value = false),
)

function onSubmit() {
  touched.value = true
  if (clientError.value) return
  emit('submit', longUrl.value.trim())
}

function reset() {
  longUrl.value = ''
  touched.value = false
}

defineExpose({ reset })
</script>

<template>
  <form class="card form" novalidate @submit.prevent="onSubmit">
    <label for="long-url" class="label">Paste a long URL</label>
    <div class="row">
      <input
        id="long-url"
        v-model="longUrl"
        type="url"
        inputmode="url"
        autocomplete="off"
        placeholder="https://example.com/a/very/long/link"
        :maxlength="LONG_URL_MAX_LENGTH"
        :aria-invalid="!!shownError"
        aria-describedby="long-url-error"
        :disabled="loading"
        @input="touched = true"
      />
      <button type="submit" class="btn btn-primary" :disabled="loading">
        {{ loading ? 'Shortening…' : 'Shorten' }}
      </button>
    </div>
    <p v-if="shownError" id="long-url-error" class="field-error">{{ shownError }}</p>
  </form>
</template>

<style scoped>
.label {
  display: block;
  font-weight: 600;
  margin-bottom: 0.5rem;
}
.row {
  display: flex;
  gap: 0.6rem;
}
input {
  flex: 1;
  min-width: 0;
  font: inherit;
  color: var(--text);
  background: var(--bg);
  border: 1px solid var(--border);
  border-radius: 8px;
  padding: 0.6rem 0.8rem;
}
input:focus {
  outline: 2px solid var(--primary);
  outline-offset: -1px;
}
input[aria-invalid='true'] {
  border-color: var(--danger);
}
.field-error {
  color: var(--danger);
  font-size: 0.9rem;
  margin: 0.5rem 0 0;
}
@media (max-width: 640px) {
  .row {
    flex-direction: column;
  }
}
</style>
