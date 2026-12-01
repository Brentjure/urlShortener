<script setup lang="ts">
import { RouterView } from 'vue-router'
</script>

<template>
  <header class="app-header">
    <div class="container">
      <span class="brand">🔗 Shortly</span>
    </div>
  </header>
  <main class="container">
    <RouterView />
  </main>
</template>

<style scoped>
.app-header {
  border-bottom: 1px solid var(--border);
  background: var(--surface);
}
.app-header .container {
  padding-block: 0.9rem;
}
.brand {
  font-weight: 700;
  font-size: 1.1rem;
}
main {
  padding-block: 2rem 4rem;
}
</style>
