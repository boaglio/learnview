<template>
  <div>
    <section class="hero rounded-4 p-4 p-lg-5 mb-5 border">
      <div class="row align-items-center g-4">
        <div class="col-lg-8">
          <h1 class="display-5 fw-bold mb-3">Learn by <span class="text-accent">testing yourself</span></h1>
          <p class="lead text-body-secondary mb-4">
            Pick an exam, answer the questions and read why each option is right or wrong.
            LearnView is more about learning than getting certified.
          </p>
          <div class="d-flex flex-wrap gap-2">
            <a href="#exams" class="btn btn-accent btn-lg px-4">Choose an exam</a>
            <router-link :to="{ name: 'new_question' }" class="btn btn-outline-light btn-lg px-4">Submit a question</router-link>
          </div>
        </div>
        <div class="col-lg-4">
          <div class="row g-2 text-center">
            <div class="col-4" v-for="stat in stats" :key="stat.label">
              <div class="stat rounded-3 py-3 px-1">
                <div class="fs-3 fw-bold lh-1 mb-1">{{ stat.value }}</div>
                <div class="small text-body-secondary">{{ stat.label }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <div v-if="error" class="alert alert-danger d-flex align-items-center" role="alert">
      <strong class="me-2">Cannot reach the API.</strong> {{ error }} &mdash; is it running on {{ $API_URL }}?
    </div>

    <section id="exams" class="mb-5">
      <div class="d-flex flex-wrap align-items-baseline justify-content-between gap-1 mb-3">
        <h2 class="h4 mb-0">Start a new test</h2>
        <span class="small text-body-secondary">Answering as <strong>{{ user }}</strong> (you can change it on the next page)</span>
      </div>

      <div v-if="loadingExams" class="text-center py-5">
        <div class="spinner-border text-secondary" role="status"><span class="visually-hidden">Loading...</span></div>
      </div>
      <p v-else-if="!exams.length && !error" class="text-body-secondary">No exams loaded yet.</p>

      <div v-else class="row row-cols-2 row-cols-lg-3 row-cols-xl-4 g-3 g-md-4">
        <div class="col" v-for="exam in exams" :key="exam.name">
          <div class="card h-100 hover-lift">
            <div class="card-body d-flex flex-column align-items-center text-center p-3 p-md-4">
              <img v-if="examImage(exam.name)" :src="examImage(exam.name)" :alt="exam.name + ' badge'" class="badge-img mb-3" />
              <div v-else class="badge-img badge-fallback mb-3">{{ initials(exam.name) }}</div>
              <h3 class="h5 card-title mb-1">{{ examTitle(exam.name) }}</h3>
              <span class="badge rounded-pill text-bg-secondary mb-2">{{ exam.category }}</span>
              <p class="small text-body-secondary mb-4">
                {{ counts[exam.name] == null ? '...' : plural(counts[exam.name], 'question') }}
              </p>
              <router-link :to="{ name: 'new_test', params: { exam: exam.name }, }"
                           class="btn btn-accent w-100 mt-auto">Take test</router-link>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section>
      <h2 class="h4 mb-3">Your tests</h2>
      <div class="card">
        <div v-if="!tests.length" class="card-body text-center text-body-secondary py-5">
          No tests yet. Pick an exam above to take your first one.
        </div>
        <div v-else class="table-responsive">
          <table class="table table-hover align-middle mb-0">
            <thead>
              <tr class="small text-uppercase text-body-secondary">
                <th class="ps-4">Exam</th>
                <th class="d-none d-md-table-cell">User</th>
                <th class="d-none d-sm-table-cell">Date</th>
                <th style="min-width: 140px">Score</th>
                <th>Status</th>
                <th class="pe-4"></th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="test in tests" :key="test.id">
                <td class="ps-4 fw-semibold">{{ examTitle(test.exam) }}</td>
                <td class="d-none d-md-table-cell">{{ test.username }}</td>
                <td class="d-none d-sm-table-cell text-body-secondary small text-nowrap">{{ formatDate(test.when) }}</td>
                <td>
                  <span v-if="!test.completed" class="small text-body-secondary text-nowrap">{{ test.position }} of {{ test.total }} answered</span>
                  <div v-else class="d-flex align-items-center gap-2">
                    <div class="progress flex-grow-1" style="height: 8px" role="progressbar"
                         :aria-valuenow="percent(test)" aria-valuemin="0" aria-valuemax="100">
                      <div class="progress-bar" :class="scoreClass(test)" :style="{ width: percent(test) + '%' }"></div>
                    </div>
                    <span class="small text-nowrap">{{ test.correct ?? 0 }}/{{ test.total }}</span>
                  </div>
                </td>
                <td>
                  <span v-if="test.completed" class="badge rounded-pill text-bg-success">Completed</span>
                  <span v-else class="badge rounded-pill text-bg-warning text-nowrap">In progress</span>
                </td>
                <td class="pe-4 text-end">
                  <router-link v-if="test.completed" :to="{ name: 'old_test', params: { id: test.id } }"
                               class="btn btn-sm btn-outline-light">Review</router-link>
                  <router-link v-else :to="{ name: 'run_test', params: { id: test.id } }"
                               class="btn btn-sm btn-outline-accent">Continue</router-link>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </section>
  </div>
</template>

<script>
import ExamService from '../domain/exam/ExamService';
import TestService from '../domain/test/TestService';
import examImage from '../domain/exam/examImage';
import examTitle from '../domain/exam/examTitle';
import { getUserName } from '../domain/test/userName';

export default {

  data() {
    return {
      user: getUserName(),
      error: "",
      loadingExams: true,
      exams: [],
      counts: {},
      tests: []
    };
  },

  computed: {
    totalQuestions() {
      return Object.values(this.counts).reduce((sum, n) => sum + n, 0);
    },

    stats() {
      return [
        { label: this.exams.length === 1 ? 'exam' : 'exams', value: this.exams.length },
        { label: this.totalQuestions === 1 ? 'question' : 'questions', value: this.totalQuestions },
        { label: this.tests.length === 1 ? 'test taken' : 'tests taken', value: this.tests.length }
      ];
    }
  },

  methods: {
    examImage,

    plural(n, word) {
      return n + ' ' + word + (n === 1 ? '' : 's');
    },

    examTitle,

    initials(name) {
      return this.examTitle(name).split(/\s+/).map(w => w[0]).join('').slice(0, 3).toUpperCase();
    },

    formatDate(when) {
      return when ? new Date(when).toLocaleString(undefined, { dateStyle: 'medium', timeStyle: 'short' }) : '';
    },

    percent(test) {
      return test.total ? Math.round(100 * (test.correct ?? 0) / test.total) : 0;
    },

    scoreClass(test) {
      const p = this.percent(test);
      return p >= 70 ? 'bg-success' : p >= 40 ? 'bg-warning' : 'bg-danger';
    }
  },

  created() {
    const examService = new ExamService(this.$API_URL);
    const testService = new TestService(this.$API_URL);

    examService.list()
      .then(exams => {
        this.exams = exams;
        exams.forEach(exam => examService.countQuestions(exam.name)
          .then(n => { this.counts = { ...this.counts, [exam.name]: n }; }));
      })
      .catch(err => { this.error = err.message; })
      .finally(() => { this.loadingExams = false; });

    testService.list()
      .then(tests => { this.tests = tests; })
      .catch(err => { this.error = err.message; });
  }

};
</script>

<style scoped>
.hero {
  background:
    radial-gradient(circle at 85% 20%, rgba(var(--lv-accent-rgb), 0.18), transparent 45%),
    var(--bs-tertiary-bg);
}

.stat {
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid var(--bs-border-color);
}

.badge-img {
  width: clamp(72px, 22vw, 112px);
  height: clamp(72px, 22vw, 112px);
  object-fit: contain;
}

.badge-fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  border: 6px solid var(--lv-accent);
  font-size: 1.75rem;
  font-weight: 700;
}
</style>
