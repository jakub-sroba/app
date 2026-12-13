package com.app.server.question;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Read-only endpoint returning all questions and statements for frontend test evaluation.
 */
@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionRepository questionRepository;

    public QuestionController(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    @GetMapping
    public List<QuestionDto> getAllQuestions() {
        return questionRepository.findAllByOrderByIdAsc().stream()
                .map(question -> new QuestionDto(
                        question.getId(),
                        question.getPrompt(),
                        question.getStatements().stream()
                                .map(statement -> new StatementDto(
                                        statement.getId(),
                                        statement.getStatementText(),
                                        statement.isTrue()
                                ))
                                .toList()
                ))
                .toList();
    }

    public record StatementDto(
            Long id,
            String text,
            @JsonProperty("isTrue") boolean isTrue
    ) {
    }

    public record QuestionDto(
            Long id,
            String prompt,
            List<StatementDto> statements
    ) {
    }
}
