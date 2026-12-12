<template>
  <div class="row justify-content-center">
    <div class="col-lg-8">
      <router-link :to="{ name: 'home' }" class="small text-body-secondary text-decoration-none">&larr; Your tests</router-link>
      <div class="card mt-3">
        <div class="card-body p-4 p-lg-5 text-center">
          <img v-if="image" :src="image" :alt="exam + ' badge'" class="mb-4" width="120" height="120" />
          <h1 class="h3 mb-2">{{ title }}</h1>
          <p class="text-body-secondary mb-4">Test taken by <strong>{{ user }}</strong> &middot; <code>{{ id }}</code></p>
          <div class="alert alert-info text-start mb-0">
            Reviewing a test in the browser is not available yet. The API already returns each answer
            (<code>POST /api/test/results</code>), see the
            <a :href="$API_URL + '/swagger-ui/index.html'" target="_blank" rel="noopener">API docs</a>.
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import examImage from '../domain/exam/examImage';

export default {
  data() {
    return {
      id: this.$route.params.id,
      exam: this.$route.query.exam || '',
      user: this.$route.query.user || 'Anonymous User'
    };
  },
  computed: {
    title() {
      return this.exam.replace(/([a-z])([A-Z])/g, '$1 $2') || 'Test';
    },
    image() {
      return examImage(this.exam);
    }
  }
};
</script>
