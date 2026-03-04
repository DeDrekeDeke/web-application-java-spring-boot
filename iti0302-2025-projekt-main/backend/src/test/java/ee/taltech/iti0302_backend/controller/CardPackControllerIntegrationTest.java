package ee.taltech.iti0302_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import ee.taltech.iti0302_backend.payload.request.SignupRequest;
import ee.taltech.iti0302_backend.payload.request.LoginRequest;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("CardPackController Integration Tests")
@Transactional
class CardPackControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    private String token;

    @BeforeEach
    void setUp() throws Exception {
        userRepository.deleteAll();

        SignupRequest signup = new SignupRequest();
        signup.setUsername("testuser2");
        signup.setEmail("test@example.com");
        signup.setPassword("password123");

        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signup)));

        LoginRequest login = new LoginRequest();
        login.setUsername("testuser2");
        login.setPassword("password123");

        String response = mockMvc.perform(post("/auth/signin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        token = objectMapper.readTree(response).get("token").asText();
    }

    @Test
    @DisplayName("POST /packs/packs/open should open card pack")
    void testOpenCardPack() throws Exception {
        mockMvc.perform(post("/packs/packs/open?type=Taltech")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("Taltech"))
                .andExpect(jsonPath("$.outcome").isArray());
    }

    @Test
    @DisplayName("POST /packs/packs/open should fail without authentication")
    void testOpenCardPackNoAuth() throws Exception {
        mockMvc.perform(post("/packs/packs/open?type=Taltech"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /packs/packs/open should fail with invalid card type")
    void testOpenCardPackInvalidType() throws Exception {
        mockMvc.perform(post("/packs/packs/open?type=InvalidType")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }
}