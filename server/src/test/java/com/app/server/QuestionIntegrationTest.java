package com.app.server;

import com.app.server.question.CommentRepository;
import com.app.server.question.Question;
import com.app.server.question.QuizTest;
import com.app.server.question.QuizTestRepository;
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
class QuestionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private QuizTestRepository quizTestRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        commentRepository.deleteAll();
        quizTestRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void getTestsAndQuestionsRequiresAuthenticationAndReturnsExpectedFormat() throws Exception {
        QuizTest test1 = new QuizTest("Operačné systémy");
        Question q1 = test1.addQuestion("Označte správne tvrdenia o operačnom systéme (OS):");
        q1.addStatement("Shell je bežnou súčasťou jadra OS.", false);
        q1.addStatement("OS je softvér.", true);
        QuizTest savedTest1 = quizTestRepository.save(test1);

        QuizTest test2 = new QuizTest("Databázy");
        Question q2 = test2.addQuestion("Čo je primárny kľúč?");
        q2.addStatement("Jednoznačný identifikátor riadka.", true);
        QuizTest savedTest2 = quizTestRepository.save(test2);

        mockMvc.perform(get("/api/tests"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/questions"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"tester\",\"password\":\"pass1234\"}"))
                .andExpect(status().isCreated());

        MvcResult loginResult = mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"tester\",\"password\":\"pass1234\"}"))
                .andExpect(status().isOk())
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(get("/api/tests").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(savedTest1.getId()))
                .andExpect(jsonPath("$[0].name").value("Operačné systémy"))
                .andExpect(jsonPath("$[1].id").value(savedTest2.getId()))
                .andExpect(jsonPath("$[1].name").value("Databázy"));

        mockMvc.perform(get("/api/tests/{testId}", savedTest1.getId()).session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedTest1.getId()))
                .andExpect(jsonPath("$.name").value("Operačné systémy"))
                .andExpect(jsonPath("$.questions.length()").value(1))
                .andExpect(jsonPath("$.questions[0].prompt").value("Označte správne tvrdenia o operačnom systéme (OS):"))
                .andExpect(jsonPath("$.questions[0].statements[0].text").value("Shell je bežnou súčasťou jadra OS."))
                .andExpect(jsonPath("$.questions[0].statements[0].isTrue").value(false))
                .andExpect(jsonPath("$.questions[0].statements[1].text").value("OS je softvér."))
                .andExpect(jsonPath("$.questions[0].statements[1].isTrue").value(true));

        mockMvc.perform(get("/api/questions").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
