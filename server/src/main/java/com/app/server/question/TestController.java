package com.app.server.question;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Read-only endpoints for listing tests and fetching questions belonging to a test.
 */
@RestController
@RequestMapping("/api/tests")
public class TestController {

    private final QuizTestRepository quizTestRepository;
    private final QuestionRepository questionRepository;

    public TestController(QuizTestRepository quizTestRepository, QuestionRepository questionRepository) {
        this.quizTestRepository = quizTestRepository;
        this.questionRepository = questionRepository;
    }

    @GetMapping
    public List<TestSummaryDto> getAllTests() {
        return quizTestRepository.findAllByOrderByIdAsc().stream()
                .map(TestSummaryDto::from)
                .toList();
    }

    @GetMapping("/{testId}")
    public TestDetailDto getTest(@PathVariable Long testId) {
        QuizTest test = quizTestRepository.findById(testId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found"));

        List<QuestionController.QuestionDto> questions = questionRepository.findByTestIdOrderByIdAsc(testId).stream()
                .map(QuestionController.QuestionDto::from)
                .toList();

        return new TestDetailDto(test.getId(), test.getName(), questions);
    }

    public record TestSummaryDto(Long id, String name) {
        static TestSummaryDto from(QuizTest test) {
            return new TestSummaryDto(test.getId(), test.getName());
        }
    }

    public record TestDetailDto(Long id, String name, List<QuestionController.QuestionDto> questions) {
    }
}
