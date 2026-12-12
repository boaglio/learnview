<template>
  <div class="row justify-content-center">
    <div class="col-lg-9">
      <section class="text-center mb-5">
        <h1 class="display-6 fw-bold mb-3">More about <span class="text-accent">learning</span> than getting certified</h1>
        <p class="lead text-body-secondary">
          LearnView is an open-source question bank: every option comes with an explanation,
          so a wrong answer still teaches you something.
        </p>
      </section>

      <div class="row g-4 mb-5">
        <div class="col-md-4" v-for="step in steps" :key="step.title">
          <div class="card h-100">
            <div class="card-body p-4">
              <div class="step-number mb-3">{{ step.n }}</div>
              <h2 class="h5">{{ step.title }}</h2>
              <p class="text-body-secondary mb-0">{{ step.text }}</p>
            </div>
          </div>
        </div>
      </div>

      <h2 class="section-title text-center mb-3">Powered by</h2>
      <div class="d-flex flex-wrap justify-content-center gap-4">
        <figure class="tech card text-center p-3 mb-0" v-for="t in tech" :key="t.name">
          <img :src="t.logo" :alt="t.name" height="64" class="mx-auto mb-2" />
          <figcaption class="small">{{ t.name }}</figcaption>
        </figure>
      </div>
    </div>
  </div>
</template>

<script>
import vueLogo from '@/assets/logo-vue.png';
import springLogo from '@/assets/logo-spring-boot.png';
import mongoLogo from '@/assets/logo-mongodb.png';

export default {
  data() {
    return {
      steps: [
        { n: 1, title: 'Pick an exam', text: 'Choose one of the exams on the home page and start a test.' },
        { n: 2, title: 'Answer', text: 'Questions come in random order, so every test is a bit different.' },
        { n: 3, title: 'Learn', text: 'Review each question with the explanation of every option.' }
      ],
      tech: [
        { name: 'Vue', logo: vueLogo },
        { name: 'Spring Boot', logo: springLogo },
        { name: 'MongoDB', logo: mongoLogo }
      ]
    };
  }
};
</script>

<style scoped>
.step-number {
  width: 2.25rem;
  height: 2.25rem;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  color: #0d1a14;
  background: var(--lv-accent);
}

.tech {
  width: 140px;
}

.tech img {
  object-fit: contain;
}
</style>
