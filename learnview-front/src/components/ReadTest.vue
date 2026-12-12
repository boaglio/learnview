<template>
  <div class="row justify-content-center">
    <div class="col-lg-9 col-xl-8">
      <router-link :to="{ name: 'home' }" class="small text-body-secondary text-decoration-none">&larr; Your tests</router-link>

      <div v-if="error" class="alert alert-danger mt-3" role="alert">
        {{ error }}
        <router-link v-if="notCompleted" :to="{ name: 'run_test', params: { id } }" class="alert-link ms-1">Continue the test</router-link>
      </div>

      <div v-else-if="!summary" class="text-center py-5">
        <div class="spinner-border text-secondary" role="status"><span class="visually-hidden">Loading...</span></div>
      </div>

      <template v-else>
        <!-- score -->
        <div class="card mt-3 mb-4">
          <div class="card-body p-4 d-flex flex-column flex-sm-row align-items-center gap-4">
            <div class="score-ring" :class="scoreClass" :style="{ '--p': percent }">
              <span class="fs-3 fw-bold">{{ percent }}%</span>
            </div>
            <div class="text-center text-sm-start flex-grow-1">
              <h1 class="h3 mb-1">{{ title }}</h1>
              <p class="text-body-secondary mb-2">
                {{ summary.username }} &middot; {{ formatDate(summary.when) }}
              </p>
              <p class="mb-0 fs-5"><strong>{{ summary.correct }}</strong> of {{ summary.total }} correct &mdash; {{ verdict }}</p>
            </div>
            <div class="d-grid gap-2">
              <router-link :to="{ name: 'new_test', params: { exam: summary.exam } }" class="btn btn-accent">Try again</router-link>
            </div>
          </div>
        </div>

        <div class="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
          <h2 class="h5 mb-0">Review</h2>
          <div class="form-check form-switch mb-0">
            <input id="wrongOnly" v-model="wrongOnly" class="form-check-input" type="checkbox" :disabled="!wrongCount" />
            <label class="form-check-label small" for="wrongOnly">Only wrong answers ({{ wrongCount }})</label>
          </div>
        </div>

        <div v-if="loadingItems" class="text-center py-4">
          <div class="spinner-border spinner-border-sm text-secondary" role="status"></div>
          <span class="small text-body-secondary ms-2">Loading answers&hellip;</span>
        </div>

        <article v-for="item in shown" :key="item.position" class="card mb-3">
          <div class="card-header d-flex align-items-center justify-content-between">
            <span class="small text-body-secondary">Question {{ item.position }}<span v-if="item.question.subcategory"> &middot; {{ item.question.subcategory }}</span></span>
            <span v-if="item.correct" class="badge text-bg-success">Correct</span>
            <span v-else-if="item.answered" class="badge text-bg-danger">Wrong</span>
            <span v-else class="badge text-bg-secondary">Not answered</span>
          </div>
          <div class="card-body p-4">
            <p class="question-text mb-3">{{ item.question.text }}</p>
            <pre v-if="item.question.code" class="code-block mb-3"><code>{{ item.question.code }}</code></pre>

            <ul class="list-unstyled d-grid gap-2 mb-3">
              <li v-for="(opt, i) in item.question.options" :key="opt.option" class="option" :class="optionClass(item, opt)">
                <div class="d-flex align-items-start gap-2">
                  <span class="letter">{{ String.fromCharCode(65 + i) }}</span>
                  <div class="flex-grow-1">
                    <div class="d-flex flex-wrap align-items-center gap-2">
                      <span class="option-text">{{ opt.option }}</span>
                      <span v-if="opt.correct" class="badge rounded-pill text-bg-success">right answer</span>
                      <span v-if="item.picked.includes(opt.option)" class="badge rounded-pill"
                            :class="opt.correct ? 'text-bg-light' : 'text-bg-danger'">your choice</span>
                    </div>
                    <div v-if="opt.answer" class="small text-body-secondary mt-1">{{ opt.answer }}</div>
                  </div>
                </div>
              </li>
            </ul>

            <div v-if="item.question.explanation" class="explanation">
              <p class="section-title mb-1">Explanation</p>
              <p class="mb-0">{{ item.question.explanation }}</p>
            </div>
            <p v-if="item.question.source && item.question.source.link" class="small mt-3 mb-0">
              Source:
              <a :href="item.question.source.link" target="_blank" rel="noopener">{{ item.question.source.description || item.question.source.link }}</a>
            </p>
          </div>
        </article>
      </template>
    </div>
  </div>
</template>

<script>
import TestService from '../domain/test/TestService';
import examTitle from '../domain/exam/examTitle';

export default {
  data() {
    return {
      id: this.$route.params.id,
      summary: null,
      items: [],
      loadingItems: true,
      wrongOnly: false,
      error: '',
      notCompleted: false
    };
  },

  computed: {
    title() {
      return examTitle(this.summary && this.summary.exam);
    },
    percent() {
      return this.summary && this.summary.total ? Math.round(100 * this.summary.correct / this.summary.total) : 0;
    },
    scoreClass() {
      return this.percent >= 70 ? 'good' : this.percent >= 40 ? 'fair' : 'poor';
    },
    verdict() {
      return this.percent === 100 ? 'perfect!' : this.percent >= 70 ? 'well done.' : this.percent >= 40 ? 'getting there.' : 'review the explanations below.';
    },
    wrongCount() {
      return this.items.filter(i => !i.correct).length;
    },
    shown() {
      return this.wrongOnly ? this.items.filter(i => !i.correct) : this.items;
    }
  },

  created() {
    const service = new TestService(this.$API_URL);
    const toItem = r => ({
      position: r.position,
      question: r.question,
      answered: !!r.answer,
      correct: !!(r.answer && r.answer.correct),
      picked: r.answer && r.answer.options ? r.answer.options.filter(o => o.selected).map(o => o.option) : []
    });

    service.result(this.id, 1)
      .then(first => {
        this.summary = first;
        const rest = [];
        for (let p = 2; p <= first.total; p++)
          rest.push(service.result(this.id, p));
        return Promise.all(rest).then(others => {
          this.items = [first, ...others].map(toItem);
        });
      })
      .catch(err => {
        this.notCompleted = /not completed/.test(err.message);
        this.error = this.notCompleted ? 'This test is not finished yet.' : err.message;
      })
      .finally(() => { this.loadingItems = false; });
  },

  methods: {
    formatDate(when) {
      return when ? new Date(when).toLocaleString(undefined, { dateStyle: 'medium', timeStyle: 'short' }) : '';
    },
    optionClass(item, opt) {
      if (opt.correct)
        return 'right';
      return item.picked.includes(opt.option) ? 'wrong' : '';
    }
  }
};
</script>

<style scoped>
.question-text {
  white-space: pre-line;
}

.score-ring {
  --p: 0;
  --c: var(--bs-danger);
  flex: 0 0 auto;
  width: 120px;
  height: 120px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background:
    radial-gradient(closest-side, var(--bs-tertiary-bg) 79%, transparent 80% 100%),
    conic-gradient(var(--c) calc(var(--p) * 1%), rgba(255, 255, 255, 0.08) 0);
}

.score-ring.good { --c: var(--lv-accent); }
.score-ring.fair { --c: var(--bs-warning); }

.option {
  padding: 0.65rem 0.9rem;
  border: 1px solid var(--bs-border-color);
  border-radius: 0.5rem;
}

.option.right {
  border-color: rgba(var(--bs-success-rgb), 0.7);
  background: rgba(var(--bs-success-rgb), 0.08);
}

.option.wrong {
  border-color: rgba(var(--bs-danger-rgb), 0.7);
  background: rgba(var(--bs-danger-rgb), 0.08);
}

.option-text {
  white-space: pre-wrap;
}

.letter {
  flex: 0 0 auto;
  width: 1.6rem;
  height: 1.6rem;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.06);
  font-weight: 600;
  font-size: 0.8rem;
}

.explanation {
  border-left: 3px solid var(--lv-accent);
  padding: 0.5rem 0 0.5rem 1rem;
  background: rgba(var(--lv-accent-rgb), 0.05);
}
</style>
