package com.app.server.question;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    @EntityGraph(attributePaths = "statements")
    List<Question> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = "statements")
    List<Question> findByTestIdOrderByIdAsc(Long testId);
}
