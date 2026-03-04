package ee.taltech.iti0302_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;

import ee.taltech.iti0302_backend.model.Topic;
import ee.taltech.iti0302_backend.payload.request.CreateTopicRequest;
import ee.taltech.iti0302_backend.payload.request.SignupRequest;
import ee.taltech.iti0302_backend.payload.request.LoginRequest;
import ee.taltech.iti0302_backend.payload.request.TopicOutcomeRequest;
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
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("TopicController Integration Tests")
@Transactional
class TopicControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TopicRepository topicRepository;

    private String token;

    @BeforeEach
    void setUp() throws Exception {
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
    }

    @Test
    @DisplayName("POST /topics should create new topic")
    void testCreateTopic() throws Exception {
        CreateTopicRequest request = new CreateTopicRequest();
        request.setDescription("New topic");
        request.setBetDeadline(Instant.now().plusSeconds(3600));

        mockMvc.perform(post("/topics")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.description").value("New topic"));
    }

    @Test
    @DisplayName("POST /topics should fail without authentication")
    void testCreateTopicNoAuth() throws Exception {
        CreateTopicRequest request = new CreateTopicRequest();
        request.setDescription("New topic");
        request.setBetDeadline(Instant.now().plusSeconds(3600));

        mockMvc.perform(post("/topics")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /topics should return topics list")
    void testGetTopics() throws Exception {
        CreateTopicRequest request = new CreateTopicRequest();
        request.setDescription("New topic");
        request.setBetDeadline(Instant.now().plusSeconds(3600));

        mockMvc.perform(post("/topics")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.description").value("New topic"));

        mockMvc.perform(get("/topics?participating=true&ended=true&created=true&descending=true&sort=PARTICIPANTS&page=0&pageSize=10")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        mockMvc.perform(get("/topics?sort=TOTAL_BET&page=0&pageSize=10")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        mockMvc.perform(get("/topics?sort=COEFFICIENT&page=0&pageSize=10")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        mockMvc.perform(get("/topics?sort=CREATED&page=0&pageSize=10")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        mockMvc.perform(get("/topics?sort=DEADLINE&page=0&pageSize=10")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    @DisplayName("PUT /topics/{id} should set topic outcome")
    void testSetTopicOutcome() throws Exception {
        CreateTopicRequest createRequest = new CreateTopicRequest();
        createRequest.setDescription("Test topic");
        createRequest.setBetDeadline(Instant.now().plusSeconds(100)); // future

        String createResponse = mockMvc.perform(post("/topics")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String topicId = objectMapper.readTree(createResponse).get("id").asText();

        Topic topic = topicRepository.findById(UUID.fromString(topicId)).orElseThrow();
        topic.setBetDeadline(Instant.now().minusSeconds(10));
        topicRepository.saveAndFlush(topic);

        TopicOutcomeRequest outcomeRequest = new TopicOutcomeRequest();
        outcomeRequest.setOutcome(true);

        mockMvc.perform(put("/topics/" + topicId + "/")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(outcomeRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.outcome").value(true));
        }
}