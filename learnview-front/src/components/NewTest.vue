<template>
  <div class="row justify-content-center">
    <div class="col-lg-7 col-xl-6">
      <router-link :to="{ name: 'home' }" class="small text-body-secondary text-decoration-none">&larr; All exams</router-link>
      <div class="card mt-3">
        <div class="card-body p-4 p-lg-5">
          <div class="text-center">
            <img v-if="image" :src="image" :alt="exam + ' badge'" class="mb-3" width="112" height="112" />
            <h1 class="h3 mb-1">{{ title }}</h1>
            <p class="text-body-secondary mb-4">
              <span v-if="count === null">&nbsp;</span>
              <span v-else>{{ count }} question{{ count === 1 ? '' : 's' }} &middot; random order</span>
            </p>
          </div>

          <ul class="small text-body-secondary mb-4">
            <li>Questions come one at a time; some have more than one right option.</li>
            <li>You can go back to a question you answered and change it.</li>
            <li>The test is graded when you answer the last question. You must answer each question to move on.</li>
          </ul>

          <form @submit.prevent="start">
            <label for="username" class="form-label">Your name</label>
            <input id="username" v-model="user" class="form-control form-control-lg mb-3" maxlength="60"
                   autocomplete="nickname" placeholder="Anonymous User" />
            <div v-if="error" class="alert alert-danger py-2" role="alert">{{ error }}</div>
            <button type="submit" class="btn btn-accent btn-lg w-100" :disabled="starting || count === 0">
              <span v-if="starting" class="spinner-border spinner-border-sm me-2" role="status"></span>
              Start test
            </button>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import ExamService from '../domain/exam/ExamService';
import TestService from '../domain/test/TestService';
import examImage from '../domain/exam/examImage';
import examTitle from '../domain/exam/examTitle';
import { getUserName, setUserName, DEFAULT_USER } from '../domain/test/userName';

export default {
  data() {
    const saved = getUserName();
    return {
      exam: this.$route.params.exam,
      user: saved === DEFAULT_USER ? '' : saved,
      count: null,
      starting: false,
      error: ''
    };
  },
  computed: {
    title() {
      return examTitle(this.exam);
    },
    image() {
      return examImage(this.exam);
    }
  },
  created() {
    new ExamService(this.$API_URL).countQuestions(this.exam)
      .then(n => { this.count = n; if (n === 0) this.error = 'This exam has no questions yet.'; })
      .catch(() => { this.error = 'Cannot reach the API. Is it running on ' + this.$API_URL + '?'; });
  },
  methods: {
    start() {
      this.starting = true;
      this.error = '';
      const username = setUserName(this.user);
      new TestService(this.$API_URL).start(username, this.exam)
        .then(run => this.$router.push({ name: 'run_test', params: { id: run.test.id }, query: { q: run.position } }))
        .catch(err => { this.error = err.message; this.starting = false; });
    }
  }
};
</script>
