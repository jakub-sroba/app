package com.app.server.question;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Read-only endpoint returning questions and statements for frontend test evaluation.
 */
@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionRepository questionRepository;

    public QuestionController(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    @GetMapping
    public List<QuestionDto> getAllQuestions(@RequestParam(required = false) Long testId) {
        List<Question> questions = testId != null
                ? questionRepository.findByTestIdOrderByIdAsc(testId)
                : questionRepository.findAllByOrderByIdAsc();

        return questions.stream()
                .map(QuestionDto::from)
                .toList();
    }

    public record StatementDto(
            Long id,
            String text,
            @JsonProperty("isTrue") boolean isTrue
    ) {
        static StatementDto from(Statement statement) {
            return new StatementDto(
                    statement.getId(),
                    statement.getStatementText(),
                    statement.isTrue()
            );
        }
    }

    public record QuestionDto(
            Long id,
            Long testId,
            String prompt,
            List<StatementDto> statements
    ) {
        static QuestionDto from(Question question) {
            return new QuestionDto(
                    question.getId(),
                    question.getTest() != null ? question.getTest().getId() : null,
                    question.getPrompt(),
                    question.getStatements().stream()
                            .map(StatementDto::from)
                            .toList()
            );
        }
    }
}
