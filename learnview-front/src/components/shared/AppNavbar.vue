<template>
  <nav class="navbar navbar-expand-md border-bottom bg-body-tertiary sticky-top">
    <div class="container">
      <router-link class="navbar-brand d-flex align-items-center gap-2 fw-semibold" to="/">
        <svg width="28" height="28" viewBox="0 0 32 32" aria-hidden="true">
          <rect width="32" height="32" rx="8" fill="var(--lv-accent)" />
          <path d="M9 9v14h10" stroke="#0d1a14" stroke-width="3" fill="none" stroke-linecap="round" stroke-linejoin="round" />
          <circle cx="22" cy="12" r="3" fill="#0d1a14" />
        </svg>
        LearnView
      </router-link>
      <button class="navbar-toggler" type="button" :aria-expanded="open" aria-label="Toggle navigation" @click="open = !open">
        <span class="navbar-toggler-icon"></span>
      </button>
      <div class="collapse navbar-collapse" :class="{ show: open }">
        <ul class="navbar-nav ms-auto gap-md-1">
          <li class="nav-item" v-for="route in routes" :key="route.name">
            <router-link class="nav-link px-3 rounded" exact-active-class="active"
                         :to="route.path || '/'" @click="open = false">
              {{ route.titulo }}
            </router-link>
          </li>
        </ul>
      </div>
    </div>
  </nav>
</template>

<script>
export default {
  props: {
    routes: { type: Array, required: true }
  },
  data() {
    return { open: false };
  }
};
</script>

<style scoped>
.nav-link.active {
  color: var(--lv-accent);
  background: rgba(var(--lv-accent-rgb), 0.12);
}
</style>
