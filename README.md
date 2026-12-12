# Intro

Learn View is more about learning than getting certified

# How to use it


The only requirement is [Docker](https://docs.docker.com/get-docker/) (with Compose v2, included in Docker Desktop).

Start the app and open it in your browser:

| System          | Start                    |
|-----------------|--------------------------|
| Linux / macOS   | `./start.sh`             |
| Windows         | double-click `start.bat` |

The script runs Docker Compose in its terminal window, showing the logs, and opens http://localhost:8080 in your browser once the app answers. The first start builds the images and takes a few minutes. Press Ctrl+C in that window to stop everything.

Or do it by hand:

```
$ git clone https://github.com/boaglio/learnview/
$ cd learnview
$ docker compose up --build
```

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
3. Answering the last question grades the test. The review shows your choice, the right answer, why each option is right or wrong, and a link to the source.

## shots

![home](doc/learnview1.png "Home")


# How to help

You don't need to code to help, you can provide new questions for our exams (or even a new one).

So far we have these exams:

- Java Basics (JavaBasics) - 10 questions on variables, operators, strings, arrays, switch and methods
- Java 11 exam (1Z0-819)
- MockTest (internal usage for unit test)

All questions are in the `learnview-api/load/<exam>/` folders, one JSON file per question.

You can edit a JSON file yourself or use "Submit New Question" option. 


# How to code this project

## Architecture

* Database - MongoDB
* API - Spring Boot 4.2 on Java 25 (Maven), using Java records for the domain and DTOs
* Front end - Vue 3 + Vue Router 5, built with Vite, served by nginx

## How it works

When the API is up, the first job is to load all questions from the `learnview-api/load` folder into the database.

And then you are free to navigate and take your test.  

API Doc is here: http://localhost:9000/swagger-ui/index.html (OpenAPI JSON at http://localhost:9000/api-docs)

## Running outside Docker

Start only the database with `docker compose up -d db` (MongoDB on localhost:27017), then:

API (needs JDK 25; the Maven wrapper downloads Maven):

```
$ cd learnview-api
$ ./mvnw verify            # build + unit tests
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

Please take a look at available issues, there are some job that need to be done. 


