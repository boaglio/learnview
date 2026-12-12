<template>
  <app-navbar :routes="menuRoutes" />
  <main class="container py-4 py-lg-5">
    <router-view />
  </main>
  <footer class="border-top py-3 mt-auto">
    <div class="container d-flex flex-wrap justify-content-between small text-body-secondary">
      <span>LearnView &middot; more about learning than getting certified</span>
      <a href="https://github.com/boaglio/learnview" target="_blank" rel="noopener">GitHub</a>
    </div>
  </footer>
</template>

<script>
import { routes } from './routes';
import AppNavbar from './components/shared/AppNavbar.vue';

export default {
  name: 'App',
  components: { AppNavbar },
  data() {
    return {
      menuRoutes: routes.filter(route => route.menu)
    };
  }
};
</script>
