package ee.taltech.iti0302_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import ee.taltech.iti0302_backend.payload.request.CreateBetRequest;
import ee.taltech.iti0302_backend.payload.request.CreateTopicRequest;
import ee.taltech.iti0302_backend.payload.request.SignupRequest;
import ee.taltech.iti0302_backend.payload.request.LoginRequest;
import ee.taltech.iti0302_backend.repository.BetRepository;
import ee.taltech.iti0302_backend.repository.TopicRepository;
import ee.taltech.iti0302_backend.repository.UserRepository;
import jakarta.transaction.Transactional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("BetController Integration Tests")
@Transactional
class BetControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TopicRepository topicRepository;

    @Autowired
    private BetRepository betRepository;

    private String token;
    private String topicId;

    @BeforeEach
    void setUp() throws Exception {
        betRepository.deleteAll();
        topicRepository.deleteAll();
        userRepository.deleteAll();

        SignupRequest signup = new SignupRequest();
        signup.setUsername("testuser");
        signup.setEmail("test@example.com");
        signup.setPassword("password123");

        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signup)));

        LoginRequest login = new LoginRequest();
        login.setUsername("testuser");
        login.setPassword("password123");

        String response = mockMvc.perform(post("/auth/signin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        token = objectMapper.readTree(response).get("token").asText();

        CreateTopicRequest topicRequest = new CreateTopicRequest();
        topicRequest.setDescription("Test topic");
        topicRequest.setBetDeadline(Instant.now().plusSeconds(3600));

        String topicResponse = mockMvc.perform(post("/topics")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(topicRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        topicId = objectMapper.readTree(topicResponse).get("id").asText();
    }

    @Test
    @DisplayName("POST /bets should create new bet")
    void testMakeBet() throws Exception {
        CreateBetRequest request = new CreateBetRequest();
        request.setTopicId(java.util.UUID.fromString(topicId));
        request.setAmount(100);
        request.setOutcome(true);

        mockMvc.perform(post("/bets")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(100))
                .andExpect(jsonPath("$.outcome").value(true));
    }

    @Test
    @DisplayName("POST /bets should fail without authentication")
    void testMakeBetNoAuth() throws Exception {
        CreateBetRequest request = new CreateBetRequest();
        request.setTopicId(java.util.UUID.fromString(topicId));
        request.setAmount(100);
        request.setOutcome(true);

        mockMvc.perform(post("/bets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}