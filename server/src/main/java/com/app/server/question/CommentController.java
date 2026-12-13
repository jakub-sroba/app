package com.app.server.question;

import com.app.server.user.User;
import com.app.server.user.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

/**
 * Endpoints for reading and posting comments on a specific question.
 */
@RestController
@RequestMapping("/api/questions/{questionId}/comments")
public class CommentController {

    private final CommentRepository commentRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;

    public CommentController(
            CommentRepository commentRepository,
            QuestionRepository questionRepository,
            UserRepository userRepository
    ) {
        this.commentRepository = commentRepository;
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<CommentDto> getComments(@PathVariable Long questionId) {
        if (!questionRepository.existsById(questionId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found");
        }

        return commentRepository.findByQuestionIdOrderByCreatedAtDescIdDesc(questionId).stream()
                .map(CommentDto::from)
                .toList();
    }

    @PostMapping
    public ResponseEntity<CommentDto> createComment(
            @PathVariable Long questionId,
            @Valid @RequestBody CreateCommentRequest request,
            Authentication authentication
    ) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found"));

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        Comment saved = commentRepository.save(new Comment(question, user, request.content().trim()));
        return ResponseEntity.status(HttpStatus.CREATED).body(CommentDto.from(saved));
    }

    public record CreateCommentRequest(@NotBlank String content) {
    }

    public record CommentDto(Long id, String author, String content, Instant createdAt) {
        static CommentDto from(Comment comment) {
            return new CommentDto(
                    comment.getId(),
                    comment.getUser().getUsername(),
                    comment.getContent(),
                    comment.getCreatedAt()
            );
        }
    }
}
