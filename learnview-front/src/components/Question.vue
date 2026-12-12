<template>
  <div class="row justify-content-center">
    <div class="col-xl-10">

      <div class="d-flex flex-wrap align-items-end justify-content-between gap-3 mb-4">
        <div>
          <h1 class="h2 mb-1">Submit a question</h1>
          <p class="text-body-secondary mb-0">Fill in the form, or start from a sample. Unused options can stay empty.</p>
        </div>
        <div class="d-flex gap-2" v-if="!resJSON">
          <button type="button" @click="fillSample1()" class="btn btn-sm btn-outline-info">Fill with sample 1</button>
          <button type="button" @click="fillSample2()" class="btn btn-sm btn-outline-info">Fill with sample 2</button>
        </div>
      </div>

      <div v-if="error" class="alert alert-danger">{{ error }}</div>

      <VForm v-if="!resJSON" @submit="exportJSON" @invalid-submit="showFirstError" :validation-schema="schema" v-slot="{ errors }">

        <div class="card mb-4">
          <div class="card-body p-4">
            <div class="section-title mb-3">Classification</div>
            <div class="row g-3">
              <div class="col-md-4">
                <label for="exam" class="form-label">Exam</label>
                <Field id="exam" name="exam" v-model="question.exam" type="text" list="exam-list" class="form-control"
                       :class="{ 'is-invalid': errors.exam }" placeholder="e.g. JavaBasics" />
                <datalist id="exam-list"><option v-for="e in exams" :key="e" :value="e" /></datalist>
                <div class="invalid-feedback">{{ errors.exam }}</div>
              </div>
              <div class="col-md-4">
                <label for="category" class="form-label">Category</label>
                <Field id="category" name="category" v-model="question.category" type="text" class="form-control"
                       :class="{ 'is-invalid': errors.category }" placeholder="e.g. Java" />
                <div class="invalid-feedback">{{ errors.category }}</div>
              </div>
              <div class="col-md-4">
                <label for="subcategory" class="form-label">Subcategory</label>
                <Field id="subcategory" name="subcategory" v-model="question.subcategory" type="text" class="form-control"
                       :class="{ 'is-invalid': errors.subcategory }" placeholder="e.g. operators" />
                <div class="invalid-feedback">{{ errors.subcategory }}</div>
              </div>
              <div class="col-12">
                <label for="tags" class="form-label">Tags</label>
                <Field id="tags" name="tags" v-model="question.tags" type="text" class="form-control"
                       :class="{ 'is-invalid': errors.tags }" placeholder="separated by spaces, commas or semicolons" />
                <div class="invalid-feedback">{{ errors.tags }}</div>
              </div>
            </div>
          </div>
        </div>

        <div class="card mb-4">
          <div class="card-body p-4">
            <div class="section-title mb-3">Question</div>
            <div class="mb-3">
              <label for="text" class="form-label">Text</label>
              <Field id="text" name="text" v-model="question.text" as="textarea" rows="3" class="form-control"
                     :class="{ 'is-invalid': errors.text }" />
              <div class="invalid-feedback">{{ errors.text }}</div>
            </div>
            <div>
              <label for="code" class="form-label">Code <span class="text-body-secondary small">(optional)</span></label>
              <textarea id="code" v-model="question.code" rows="10" class="form-control code" spellcheck="false"></textarea>
            </div>
          </div>
        </div>

        <div class="card mb-4">
          <div class="card-body p-4">
            <div class="section-title mb-3">Options</div>
            <div class="vstack gap-3">
              <div v-for="n in 5" :key="n" class="option rounded-3 p-3"
                   :class="{ correct: question['option' + n + 'correct'] === 'true' }">
                <div class="d-flex align-items-center justify-content-between mb-2">
                  <span class="fw-semibold">Option {{ n }}</span>
                  <div class="form-check form-switch mb-0">
                    <input class="form-check-input" type="checkbox" role="switch" :id="'correct' + n"
                           :checked="question['option' + n + 'correct'] === 'true'"
                           @change="question['option' + n + 'correct'] = $event.target.checked ? 'true' : 'false'" />
                    <label class="form-check-label small" :for="'correct' + n">Correct answer</label>
                  </div>
                </div>
                <input type="text" v-model="question['option' + n + 'text']" class="form-control mb-2"
                       :aria-label="'Option ' + n + ' text'" placeholder="Option text" />
                <input type="text" v-model="question['option' + n + 'answer']" class="form-control form-control-sm"
                       :aria-label="'Option ' + n + ' explanation'" placeholder="Why this option is right or wrong (optional)" />
              </div>
            </div>
          </div>
        </div>

        <div class="card mb-4">
          <div class="card-body p-4">
            <div class="section-title mb-3">Explanation &amp; source</div>
            <div class="mb-3">
              <label for="explanation" class="form-label">Explanation</label>
              <textarea id="explanation" v-model="question.explanation" rows="6" class="form-control"></textarea>
            </div>
            <div class="row g-3">
              <div class="col-md-6">
                <label for="sourceDescription" class="form-label">Source description</label>
                <input id="sourceDescription" type="text" v-model="question.sourceDescription" class="form-control" />
              </div>
              <div class="col-md-6">
                <label for="sourceLink" class="form-label">Source link</label>
                <input id="sourceLink" type="url" v-model="question.sourceLink" class="form-control" placeholder="https://" />
              </div>
            </div>
          </div>
        </div>

        <div class="d-flex flex-wrap align-items-center gap-2 justify-content-end">
          <span v-if="Object.keys(errors).length" class="text-danger small me-auto">
            Please fix {{ Object.keys(errors).length }} field{{ Object.keys(errors).length === 1 ? '' : 's' }} above.
          </span>
          <router-link :to="{ name: 'home' }" class="btn btn-outline-light">Cancel</router-link>
          <button type="submit" class="btn btn-accent px-4" :disabled="saving">
            <span v-if="saving" class="spinner-border spinner-border-sm me-2" aria-hidden="true"></span>Submit question
          </button>
        </div>
      </VForm>

      <div v-else class="card">
        <div class="card-body p-4">
          <div class="alert alert-success">
            Question <strong>{{ resJSON.id }}</strong> was saved. To add it to the project for everyone,
            save this JSON as <code>learnview-api/load/{{ resJSON.exam }}/&lt;number&gt;.json</code> and open a pull request.
          </div>
          <div class="d-flex justify-content-end mb-2">
            <button type="button" class="btn btn-sm btn-outline-light" @click="copyJSON">{{ copied ? 'Copied!' : 'Copy JSON' }}</button>
          </div>
          <pre class="json rounded-3 p-3 mb-4">{{ prettyJSON }}</pre>
          <div class="d-flex gap-2 justify-content-end">
            <button type="button" class="btn btn-outline-light" @click="reset">Submit another</button>
            <router-link :to="{ name: 'home' }" class="btn btn-accent">Back to home</router-link>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>
<script>

import { Form, Field } from 'vee-validate';
import * as Yup from 'yup';

import questionService from '../domain/question/QuestionService.js';
import ExamService from '../domain/exam/ExamService.js';

function emptyQuestion() {
  const q = { category: '', subcategory: '', exam: '', tags: '', text: '', code: '', explanation: '',
              sourceDescription: '', sourceLink: '' };
  for (let n = 1; n <= 5; n++) {
    q['option' + n + 'text'] = '';
    q['option' + n + 'answer'] = '';
    q['option' + n + 'correct'] = 'false';
  }
  return q;
}

export default {

  components: {
    VForm: Form,
    Field,
  },

  setup() {
    const schema = Yup.object().shape({
      category: Yup.string().required('Category is required'),
      subcategory: Yup.string().required('Subcategory is required'),
      exam: Yup.string().required('Exam is required'),
      tags: Yup.string().required('Tags are required').min(3, 'Tags must be at least 3 characters'),
      text: Yup.string().required('Text is required')
    });
    return { schema };
  },

  data() {
    return {
      resJSON: null,
      error: '',
      saving: false,
      copied: false,
      exams: [],
      question: emptyQuestion()
    };
  },

  computed: {
    prettyJSON() {
      return JSON.stringify(this.resJSON, null, 4);
    }
  },

  methods: {

    exportJSON() {
      this.error = '';
      this.saving = true;
      this.service
        .exportJSON(this.question)
        .then(question => { this.resJSON = question; })
        .catch(err => { this.error = err.message; })
        .finally(() => { this.saving = false; });
    },

    showFirstError() {
      this.$nextTick(() => {
        const field = this.$el.querySelector('.is-invalid');
        if (field) {
          field.scrollIntoView({ behavior: 'smooth', block: 'center' });
          field.focus({ preventScroll: true });
        }
      });
    },

    copyJSON() {
      navigator.clipboard.writeText(this.prettyJSON).then(() => {
        this.copied = true;
        setTimeout(() => { this.copied = false; }, 2000);
      });
    },

    reset() {
      this.resJSON = null;
      this.question = emptyQuestion();
    },

    fillSample1() {
      this.question = emptyQuestion();
      console.log("Fill Sample 1...");
      this.question.category="Java";
      this.question.subcategory="initialization";
      this.question.exam="1Z0-819";
      this.question.tags="hard";
      this.question.text="Consider the classes shown below. Which is the correct sequence of the digits that will be printed when B is run?";
      this.question.code="class A{ \n\
   public A() { } \n\
   public A(int i) {   System.out.println(i );    } \n\
} \n\
class B{ \n\
   static A s1 = new A(1); \n\
   A a = new A(2); \n\
   public static void main(String[] args){\n\
      var b = new B(); \n\
      var a = new A(3); \n\
   } \n\
   static A s2 = new A(4); \n\
} ";
      this.question.option1text="1 ,2 ,3 4.";
      this.question.option1correct = "false";
      this.question.option2text="1 ,4, 2 ,3";
      this.question.option2correct = "true";
      this.question.option3text="3, 1, 2, 4";
      this.question.option3correct = "false";
      this.question.option4text="2, 1, 4, 3";
      this.question.option4correct = "false";
      this.question.option5text="2, 3, 1, 4";
      this.question.option5correct = "false";
      this.question.explanation=" 1. All static constants, variables, and blocks. Among themselves the order is the order in which they appear in the code. \
       This step is actually a part of \"class initialization\" rather than \"instance initialization\". Class initialization happens only if the class is being \
       used for the first time while being instantiated. For example, if you have invoked a static method of a class or accessed a static field of that class earlier\
        in the code, you have already used the class and the JVM would have performed initialization of this class at that time.\n\
         Thus, there wouldn't be any need to initialize the class if you instantiate an object of this class now. \n\
       Further, if the class has a superclass, then the JVM performs this step for the superclass first (if the superclass hasn't been initialized already)\
        and only after the superclass is initialized and static blocks are executed, does the JVM proceed with this class.\n\
         This process is followed recursively up to the java.lang.Object class.\n\
        2. All non static constants, variables, and blocks. Among themselves the order is the order in which they appear in the code. \n\
        3. Constructor. \n\
        Just like the class initialization, instance initialization also happens for the superclass first. That is, if the class has a superclass, \
        then the JVM takes steps 2 and 3 given above for the superclass first and only after the superclass's instance members are initialized, does the JVM \
        proceed with this class. This process is also followed recursively up to the java.lang.Object class."
      this.question.sourceLink="https://enthuware.com";
      this.question.sourceDescription="trial EXAM 1Z0-819";

    },

    fillSample2() {
      this.question = emptyQuestion();
      console.log("Fill Sample 2...");
      this.question.category="Java";
      this.question.subcategory="enum";
      this.question.exam="1Z0-819";
      this.question.tags="enum easy";
      this.question.text="Which of the following lines will cause the compilation to fail??";
      this.question.code="public enum EnumA{ A, AA, AAA};  //1 \n\
public class TestClass //2 \n\
{ \n\
   public enum EnumB{ B, BB, BBB }; //3 \n\
   public static enum EnumC{ C, CC, CCC }; //4 \n\
   public TestClass() \n\
   { \n\
       enum EnumD{ D, DD, DDD } //5  \n\
   } \n\
\n\
   public void methodX() \n\
   { \n\
      public enum EnumE{ E, EE, EEE } //6 \n\
   } \n\
\n\
   public static void main(String[] args) //7 \n\
   { \n\
       enum EnumF{ F, FF, FFF}; //8 \n\
   } \n\
}"
      this.question.option1text="1, 2, or both depending on the file name.";
      this.question.option1answer="Since both EnumA and TestClass are public, they must be defined in a file with a name of EnumA.java and TestClass.java respectively.";
      this.question.option1correct = "true";
      this.question.option2text="3";
      this.question.option2answer="A public (or non-public) enum can be defined inside any class.";
      this.question.option2correct = "false";
      this.question.option3text="";
      this.question.option3answer="";
      this.question.option3correct = "false";
      this.question.option4text="";
      this.question.option4answer="";
      this.question.option4correct = "false";
      this.question.option5text="";
      this.question.option5answer="";
      this.question.option5correct = "false";
      this.question.sourceLink="https://enthuware.com";
      this.question.sourceDescription="trial EXAM 1Z0-819";
    }

  },

  created() {
    this.service = new questionService(this.$API_URL);
    new ExamService(this.$API_URL).list()
      .then(exams => { this.exams = [...new Set(exams.map(e => e.name))]; })
      .catch(() => {});
  }

};
</script>
<style scoped>
.option {
  border: 1px solid var(--bs-border-color);
  background: rgba(255, 255, 255, 0.02);
  transition: border-color 0.15s ease, background 0.15s ease;
}

.option.correct {
  border-color: rgba(var(--lv-accent-rgb), 0.7);
  background: rgba(var(--lv-accent-rgb), 0.08);
}

.json {
  background: var(--bs-body-bg);
  border: 1px solid var(--bs-border-color);
  max-height: 480px;
  overflow: auto;
  white-space: pre-wrap;
}
</style>
