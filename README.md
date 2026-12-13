# Intro

Learn View is more about learning than getting certified

# How to use it


The only requirement is [Docker](https://docs.docker.com/get-docker/) (with Compose v2, included in Docker Desktop).

Get the code:

```
$ git clone https://github.com/boaglio/learnview/
$ cd learnview
```

Then start the app and open it in your browser with one of the start scripts:

| System          | Start                    |
|-----------------|--------------------------|
| Linux / macOS   | `./start.sh`             |
| Windows         | double-click `start.bat` |

### What the start scripts do

1. Check that Docker is installed and running (and, on Linux / macOS, that the `docker compose` command is there). If not, they say what is missing and stop.
2. Run `docker compose up --build` in the foreground, so the window shows the logs of all three containers. The first start builds the images and takes a few minutes; later starts only rebuild what changed.
3. In the background, poll the API health check (http://localhost:9000/actuator/health) and the web app (http://localhost:8080) every 2 seconds. When both answer, they print `LearnView is running at http://localhost:8080` and open it in your default browser:
   - `start.sh` uses `xdg-open` on Linux, `open` on macOS, and the Windows browser when run inside WSL;
   - `start.bat` uses `start`, waiting in a second, minimized window, and gives up after 20 minutes (for example, when the build failed).
4. Press **Ctrl+C** in the window to stop everything. Your questions and tests are kept in `./mongodb-data`, so the next start picks up where you left off.

Run the script again any time: it is also how you update to the latest code after a `git pull`.

### Without the scripts

```
$ docker compose up --build
```

and open http://localhost:8080 when the API logs say it has started.

It runs three containers:

| Service | Container             | Port  |
|---------|-----------------------|-------|
| db      | mongodb-learnview     | 27017 |
| api     | springboot-learnview  | 9000  |
| front   | vue-learnview (nginx) | 8080  |

Stop everything with Ctrl+C (or `docker compose down` from another terminal). Database files are kept in `./mongodb-data`.

## Taking a test

1. On the home page, pick an exam and click **Take test**, then enter your name (the app is stand-alone: no accounts, the name is remembered in your browser).
2. Answer one question at a time (keys `1`-`5` pick an option, arrows move). Questions with more than one right option use checkboxes. You can go back and change an answer, or leave and **Continue** later from the home page.
3. Answering the last question grades the test. The review shows your choice, the right answer, why each option is right or wrong, and a link to the source. Tick **Only wrong answers** to review just the misses.

Past tests are listed on the home page; open one to see its review again.

## Screenshots

Home: pick an exam

![Home](doc/home.png "Home")

Start a test

![Start a test](doc/new-test.png "Start a test")

Answer one question at a time

![Question](doc/question.png "Question")

Review your answers

![Review](doc/review.png "Review")


# How to help

You don't need to code to help, you can provide new questions for our exams (or even a new one).

So far we have these exams:

| Exam                  | Folder       | Questions | Topics                                                   |
|-----------------------|--------------|-----------|----------------------------------------------------------|
| Java Basics           | `JavaBasics` | 10        | variables, operators, strings, arrays, switch, methods   |
| Java 11 (1Z0-819)     | `1Z0-819`    | 1         | needs more questions!                                    |
| MockTest              | `MockTest`   | 3         | internal, used by the unit tests                         |

All questions are in the `learnview-api/load/<exam>/` folders, one JSON file per question (`001.json`, `002.json`, ...). A new folder becomes a new exam.

There are two ways to add a question:

- **Write the JSON file** yourself, copying an existing one, and open a pull request.
- **Use "Submit a Question"** in the app. It saves the question in your local database and shows its JSON; save that JSON as `learnview-api/load/<exam>/<number>.json` and open a pull request so everyone gets it.

A question looks like this:

```json
{
    "id": "JavaBasics-001",
    "category": "Java",
    "subcategory": "variables",
    "exam": "JavaBasics",
    "tags": ["variables", "easy"],
    "text": "What is the result of compiling and running this code?",
    "code": "public class Main { ... }",
    "options": [
        { "option": "It prints 0",       "answer": "Why this is wrong.", "correct": false },
        { "option": "Compilation fails", "answer": "Why this is right.", "correct": true }
    ],
    "explanation": "The full explanation shown in the review.",
    "source": { "description": "JLS 16 - Definite Assignment", "link": "https://docs.oracle.com/javase/specs/jls/se25/html/jls-16.html" }
}
```

`code` is optional. Mark more than one option `correct` for a multiple-answer question. Please give every option an `answer` and add a `source` that backs the right answer.


# How to code this project

## Architecture

* Database - MongoDB
* API - Spring Boot 4.2 on Java 25 (Maven), using Java records for the domain and DTOs
* Front end - Vue 3 + Vue Router 5, built with Vite, served by nginx

## How it works

When the API is up, the first job is to load all questions from the `learnview-api/load` folder into the database.

And then you are free to navigate and take your test.  

API Doc is here: http://localhost:9000/swagger-ui/index.html (OpenAPI JSON at http://localhost:9000/api-docs)

Main endpoints (all under `/api`):

| Method | Path                    | What it does                                       |
|--------|-------------------------|----------------------------------------------------|
| GET    | `/exams`                | list the exams                                     |
| GET    | `/questions/exam/{exam}`| all questions of an exam                           |
| POST   | `/question/new`         | save a submitted question                          |
| GET    | `/tests`                | past and running tests                             |
| POST   | `/test`                 | start a test                                       |
| POST   | `/test/next-question`   | answer the current question and get the next one   |
| POST   | `/test/question`        | revisit or resume a question with its earlier answer |
| POST   | `/test/results`         | results of a completed test                        |

## Running outside Docker

Start only the database with `docker compose up -d db` (MongoDB on localhost:27017), then:

API (needs JDK 25; the Maven wrapper downloads Maven):

```
$ cd learnview-api
$ ./mvnw verify            # build + unit tests (no database needed)
$ ./mvnw spring-boot:run   # http://localhost:9000
```

Front end (needs Node.js 20.19+ or 22.12+):

```
$ cd learnview-front
$ npm ci
$ npm run dev     # http://localhost:8080 with hot reload
$ npm run lint
$ npm run build   # production build in dist/
```

Keep the front end on port 8080: the API only accepts browser requests (CORS) from `http://localhost:8080`.

## Suggested tools

* Database - MongoDB Compass or `mongosh`
* API - IntelliJ IDEA, Eclipse / Spring Tools or VS Code with the Java extensions
* Front end - VS Code with the Vue (Official) extension

## Before coding

Please take a look at the [open issues](https://github.com/boaglio/learnview/issues): there is work waiting to be done.


