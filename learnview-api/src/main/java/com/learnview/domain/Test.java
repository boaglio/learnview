package com.learnview.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.learnview.dto.Answer;

/**
 * A test someone is taking or has taken. A class rather than a record: Mongo
 * generates its id on save and its state changes as answers come in.
 */
@Document("tests")
@JsonInclude(Include.NON_NULL)
public class Test {

    @Id
    private String        id;
    private String        username;
    private String        exam;
    private Instant when;
    private List<Answer>  answers;
    private Integer       correct;
    private int           total;
    /** The furthest position answered so far (0 = none). */
    private int           position;
    private List<Integer> order;
    private boolean       completed;

    public Test() {
    }

    public Test(String username) {
        this.username = username;
        this.when = Instant.now();
        this.position = 0;
        this.answers = new ArrayList<>();
    }

    /** Copy with only the summary fields, for listing tests. */
    public Test summary() {
        Test s = new Test();
        s.id = id;
        s.username = username;
        s.when = when;
        s.exam = exam;
        s.correct = correct;
        s.total = total;
        s.position = position;
        s.completed = completed;
        return s;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getExam() {
        return exam;
    }

    public void setExam(String exam) {
        this.exam = exam;
    }

    public Instant getWhen() {
        return when;
    }

    public void setWhen(Instant when) {
        this.when = when;
    }

    public List<Answer> getAnswers() {
        return answers;
    }

    public void setAnswers(List<Answer> answers) {
        this.answers = answers;
    }

    public Integer getCorrect() {
        return correct;
    }

    public void setCorrect(Integer correct) {
        this.correct = correct;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public List<Integer> getOrder() {
        return order;
    }

    public void setOrder(List<Integer> order) {
        this.order = order;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    @Override
    public String toString() {
        return "Test[id=" + id + ", username=" + username + ", exam=" + exam + ", when=" + when + ", correct="
                + correct + ", total=" + total + ", position=" + position + ", completed=" + completed + "]";
    }

}
