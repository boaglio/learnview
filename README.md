# Intro

Learn View is more about learning than getting certified

# How to use it


Fire up app: 

```
$ git clone https://github.com/boaglio/learnview/
$ cd learnview
$ docker compose build
$ docker compose up
```

Start testing your skills at http://localhost:8080

The only requirement is Docker (with Compose v2). It starts three containers on the host network:

| Service | Container             | Port  |
|---------|-----------------------|-------|
| db      | mongodb-learnview     | 27017 |
| api     | springboot-learnview  | 9000  |
| front   | vue-learnview (nginx) | 8080  |

Stop everything with `docker compose down`. Database files are kept in `./mongodb-data`.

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

Start only the database with `docker compose up -d db`, then:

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


