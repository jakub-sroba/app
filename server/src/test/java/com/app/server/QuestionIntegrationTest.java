package com.app.server;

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
class QuestionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        questionRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void getQuestionsRequiresAuthenticationAndReturnsExpectedFormat() throws Exception {
        Question q = new Question("Označte správne tvrdenia o operačnom systéme (OS):");
        q.addStatement("Shell je bežnou súčasťou jadra OS.", false);
        q.addStatement("OS je softvér.", true);
        questionRepository.save(q);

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

        mockMvc.perform(get("/api/questions").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").isNumber())
                .andExpect(jsonPath("$[0].prompt").value("Označte správne tvrdenia o operačnom systéme (OS):"))
                .andExpect(jsonPath("$[0].statements[0].id").isNumber())
                .andExpect(jsonPath("$[0].statements[0].text").value("Shell je bežnou súčasťou jadra OS."))
                .andExpect(jsonPath("$[0].statements[0].isTrue").value(false))
                .andExpect(jsonPath("$[0].statements[1].text").value("OS je softvér."))
                .andExpect(jsonPath("$[0].statements[1].isTrue").value(true));
    }
}
