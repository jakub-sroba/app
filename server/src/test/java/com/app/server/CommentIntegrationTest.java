package com.app.server;

import com.app.server.question.CommentRepository;
import com.app.server.question.Question;
import com.app.server.question.QuestionRepository;
import com.app.server.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CommentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        commentRepository.deleteAll();
        questionRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void createAndListCommentsForQuestionWorks() throws Exception {
        Question question = new Question("Test question?");
        question.addStatement("Statement 1", true);
        Question savedQuestion = questionRepository.save(question);

        mockMvc.perform(get("/api/questions/{id}/comments", savedQuestion.getId()))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"commenter\",\"password\":\"pass1234\"}"))
                .andExpect(status().isCreated());

        MvcResult loginResult = mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"commenter\",\"password\":\"pass1234\"}"))
                .andExpect(status().isOk())
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(post("/api/questions/{id}/comments", savedQuestion.getId())
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Super otazka\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.author").value("commenter"))
                .andExpect(jsonPath("$.content").value("Super otazka"));

        mockMvc.perform(get("/api/questions/{id}/comments", savedQuestion.getId())
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].author").value("commenter"))
                .andExpect(jsonPath("$[0].content").value("Super otazka"));
    }
}
