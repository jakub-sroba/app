package com.app.server.question;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizTestRepository extends JpaRepository<QuizTest, Long> {

    List<QuizTest> findAllByOrderByIdAsc();
}
