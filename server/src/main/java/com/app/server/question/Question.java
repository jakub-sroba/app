package com.app.server.question;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.ArrayList;
import java.util.List;

/**
 * Quiz question mapped to the {@code questions} table.
 */
@Entity
@Table(name = "questions")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "test_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private QuizTest test;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String prompt;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Statement> statements = new ArrayList<>();

    public Question() {
    }

    public Question(QuizTest test, String prompt) {
        this.test = test;
        this.prompt = prompt;
    }

    public Long getId() {
        return id;
    }

    public QuizTest getTest() {
        return test;
    }

    public void setTest(QuizTest test) {
        this.test = test;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public List<Statement> getStatements() {
        return statements;
    }

    public void addStatement(String text, boolean isTrue) {
        Statement statement = new Statement(this, text, isTrue);
        this.statements.add(statement);
    }
}
