package com.learnview.load;

import java.io.File;
import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.learnview.domain.Question;
import com.learnview.repo.QuestionRepository;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
public class DataLoadRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoadRunner.class);

    private final QuestionRepository questionRepository;
    private final ObjectMapper       objectMapper;
    private final String             loadPath;

    public DataLoadRunner(QuestionRepository questionRepository, ObjectMapper objectMapper,
            @Value("${load.path}") String loadPath) {
        this.questionRepository = questionRepository;
        this.objectMapper = objectMapper;
        this.loadPath = loadPath;
    }

    @Override
    public void run(ApplicationArguments args) {

        try {

            long start = System.nanoTime();
            log.info("====  Database Check ==== ");
            try {
                log.info("=  Stored Questions: [{}]  =", questionRepository.count());
            } catch (Exception e) {
                log.error("================================================");
                log.error("====  Database Check Error: {}", e.getMessage());
                log.error("====  Is your MongoDB up ??? ====");
                System.exit(1);
            }

            log.info("==== DataLoadRunner started [{}] ====", loadPath);

            List<File> exams = listFiles(new File(loadPath)).filter(File::isDirectory).toList();
            exams.forEach(e -> log.info("exam found: {}", e.getName()));

            for (File examDir : exams) {
                List<File> questions = listFiles(examDir).filter(File::isFile).toList();
                log.info("[{}] questions: {}", examDir.getName(), questions.size());
                int count = 1;
                for (File q : questions) {
                    log.info("[{}] - saving {}/{}", examDir.getName(), count++, questions.size());
                    saveQuestion(q, FileUtil.convertFile2String(q.getPath()));
                }
            }

            Duration elapsed = Duration.ofNanos(System.nanoTime() - start);
            log.info("==== DataLoadRunner ended: [{} minutes {} seconds] ====", elapsed.toMinutes(),
                    elapsed.toSecondsPart());

        } catch (Exception e) {
            log.error("==== DataLoadRunner error: {}", e.getMessage(), e);
        }
    }

    private static Stream<File> listFiles(File dir) {
        File[] files = dir.listFiles();
        if (files == null)
            throw new IllegalStateException("cannot read directory [" + dir + "]");
        return Stream.of(files).sorted();
    }

    private void saveQuestion(File file, String strQuestion) {
        try {
            // all correct answers should be selected
            Question q = objectMapper.readValue(strQuestion, Question.class).withCorrectSelected();
            questionRepository.save(q);
        } catch (JacksonException e) {
            log.warn("parse error in [{}]: {}", file, e.getMessage());
        }
    }

}
