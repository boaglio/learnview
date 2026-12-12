<template>
  <div class="row justify-content-center">
    <div class="col-lg-9 col-xl-8">

      <div class="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
        <router-link :to="{ name: 'home' }" class="small text-body-secondary text-decoration-none">&larr; Leave (progress is saved)</router-link>
        <span v-if="test" class="small text-body-secondary">{{ title }} &middot; {{ test.username }}</span>
      </div>

      <div v-if="error" class="alert alert-danger d-flex flex-wrap align-items-center justify-content-between gap-2" role="alert">
        <span>{{ error }}</span>
        <button v-if="question" type="button" class="btn btn-sm btn-outline-light" @click="error = ''">Dismiss</button>
        <button v-else type="button" class="btn btn-sm btn-outline-light" @click="load(position)">Try again</button>
      </div>

      <div v-if="!question && !error" class="text-center py-5">
        <div class="spinner-border text-secondary" role="status"><span class="visually-hidden">Loading...</span></div>
      </div>

      <template v-if="question && test">
        <!-- progress -->
        <div class="mb-3">
          <div class="d-flex justify-content-between small mb-1">
            <span>Question <strong>{{ position }}</strong> of {{ test.total }}</span>
            <span class="text-body-secondary">{{ answered }} answered</span>
          </div>
          <div class="progress" role="progressbar" :aria-valuenow="answered" aria-valuemin="0" :aria-valuemax="test.total" style="height: 6px">
            <div class="progress-bar bg-accent" :style="{ width: (100 * answered / test.total) + '%' }"></div>
          </div>
          <nav class="d-flex flex-wrap gap-1 mt-2" aria-label="Questions">
            <button v-for="n in test.total" :key="n" type="button" class="step"
                    :class="{ current: n === position, done: n <= test.position }"
                    :disabled="n > test.position + 1 || busy" :aria-current="n === position ? 'step' : null"
                    :title="n <= test.position ? 'Answered' : n === test.position + 1 ? 'Next to answer' : 'Not reached yet'"
                    @click="load(n)">{{ n }}</button>
          </nav>
        </div>

        <div class="card">
          <div class="card-body p-4">
            <p class="question-text fs-5 mb-3">{{ question.text }}</p>
            <pre v-if="question.code" class="code-block mb-4"><code>{{ question.code }}</code></pre>

            <p class="section-title mb-2">{{ multiple ? 'Select all that apply' : 'Select one answer' }}</p>
            <div class="d-grid gap-2" :role="multiple ? 'group' : 'radiogroup'">
              <label v-for="(opt, i) in question.options" :key="opt.option" class="choice"
                     :class="{ checked: selected.includes(opt.option) }">
                <input :type="multiple ? 'checkbox' : 'radio'" class="form-check-input mt-0" name="choice"
                       :checked="selected.includes(opt.option)" @change="toggle(opt.option)" />
                <span class="letter">{{ letter(i) }}</span>
                <span class="choice-text">{{ opt.option }}</span>
              </label>
            </div>
          </div>

          <div class="card-footer d-flex flex-wrap align-items-center gap-2 p-3">
            <button type="button" class="btn btn-outline-light" :disabled="position === 1 || busy" @click="load(position - 1)">
              &larr; Previous
            </button>
            <span class="small text-body-secondary d-none d-md-inline ms-2">Keys: 1&ndash;{{ question.options.length }} pick, &larr; &rarr; move</span>
            <button type="button" class="btn ms-auto" :class="isLast ? 'btn-accent' : 'btn-outline-accent'"
                    :disabled="!selected.length || busy" @click="submit">
              <span v-if="saving" class="spinner-border spinner-border-sm me-2" role="status"></span>
              {{ isLast ? 'Finish test' : 'Next' }} <span v-if="!isLast">&rarr;</span>
            </button>
          </div>
        </div>
        <p v-if="isLast" class="small text-body-secondary text-center mt-3 mb-0">
          Finishing grades the test; answers cannot be changed after that.
        </p>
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
      test: null,
      question: null,
      position: Number(this.$route.query.q) || null,
      choose: 1,
      selected: [],
      loading: false,
      saving: false,
      error: ''
    };
  },

  computed: {
    title() {
      return examTitle(this.test && this.test.exam);
    },
    multiple() {
      return this.choose > 1;
    },
    isLast() {
      return this.test && this.position === this.test.total;
    },
    answered() {
      return this.test ? this.test.position : 0;
    },
    busy() {
      return this.loading || this.saving;
    }
  },

  created() {
    this.service = new TestService(this.$API_URL);
    this.load(this.position);
  },

  mounted() {
    window.addEventListener('keydown', this.onKey);
  },

  unmounted() {
    window.removeEventListener('keydown', this.onKey);
  },

  methods: {
    letter(i) {
      return String.fromCharCode(65 + i);
    },

    // show a question from the API: { test, question, position, choose }, or a completed test
    show(run) {
      if (run.test && run.test.completed) {
        this.$router.replace({ name: 'old_test', params: { id: this.id } });
        return;
      }
      this.test = run.test;
      this.question = run.question;
      this.position = run.position;
      this.choose = run.choose || 1;
      this.selected = run.question.options.filter(o => o.selected).map(o => o.option);
      this.error = '';
      if (Number(this.$route.query.q) !== run.position)
        this.$router.replace({ query: { q: run.position } });
      window.scrollTo({ top: 0 });
    },

    load(position) {
      this.loading = true;
      this.service.question(this.id, position)
        .then(this.show)
        .catch(err => { this.error = err.message; })
        .finally(() => { this.loading = false; });
    },

    toggle(option) {
      if (!this.multiple)
        this.selected = [option];
      else if (this.selected.includes(option))
        this.selected = this.selected.filter(o => o !== option);
      else
        this.selected = [...this.selected, option];
    },

    submit() {
      if (!this.selected.length || this.busy)
        return;
      this.saving = true;
      const options = this.question.options.map(o => ({ option: o.option, selected: this.selected.includes(o.option) }));
      this.service.answer(this.id, this.question.id, this.position, options)
        .then(this.show)
        .catch(err => { this.error = err.message; })
        .finally(() => { this.saving = false; });
    },

    onKey(e) {
      if (!this.question || this.busy || e.ctrlKey || e.metaKey || e.altKey || e.target.matches('input[type=text], textarea'))
        return;
      const n = Number(e.key);
      if (n >= 1 && n <= this.question.options.length) {
        this.toggle(this.question.options[n - 1].option);
      } else if (e.key === 'ArrowLeft' && this.position > 1) {
        this.load(this.position - 1);
      } else if (e.key === 'ArrowRight' && !this.isLast && this.selected.length) {
        this.submit();
      }
    }
  }
};
</script>

<style scoped>
.question-text {
  white-space: pre-line;
}

.choice {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.75rem 1rem;
  border: 1px solid var(--bs-border-color);
  border-radius: 0.5rem;
  cursor: pointer;
  transition: border-color 0.15s ease, background-color 0.15s ease;
}

.choice:hover {
  border-color: rgba(var(--lv-accent-rgb), 0.5);
}

.choice.checked {
  border-color: var(--lv-accent);
  background: rgba(var(--lv-accent-rgb), 0.1);
}

.letter {
  flex: 0 0 auto;
  width: 1.75rem;
  height: 1.75rem;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.06);
  font-weight: 600;
  font-size: 0.85rem;
}

.choice.checked .letter {
  background: var(--lv-accent);
  color: #0d1a14;
}

.choice-text {
  white-space: pre-wrap;
}

.step {
  min-width: 2rem;
  height: 2rem;
  padding: 0 0.4rem;
  border-radius: 0.4rem;
  border: 1px solid var(--bs-border-color);
  background: transparent;
  color: var(--bs-body-color);
  font-size: 0.8rem;
}

.step.done {
  border-color: rgba(var(--lv-accent-rgb), 0.6);
  color: var(--lv-accent);
}

.step.current {
  background: var(--lv-accent);
  border-color: var(--lv-accent);
  color: #0d1a14;
  font-weight: 700;
}

.step:disabled {
  opacity: 0.35;
}
</style>
