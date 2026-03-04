package ee.taltech.iti0302_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;

import ee.taltech.iti0302_backend.model.RecoveryToken;
import ee.taltech.iti0302_backend.payload.request.LoginRequest;
import ee.taltech.iti0302_backend.payload.request.ResetPasswordRequest;
import ee.taltech.iti0302_backend.payload.request.SignupRequest;
import ee.taltech.iti0302_backend.repository.RecoveryTokenRepository;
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
@DisplayName("AuthController Integration Tests")
@Transactional
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RecoveryTokenRepository recoveryTokenRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("POST /auth/signup should register new user successfully")
    void testSignupSuccess() throws Exception {
        SignupRequest request = new SignupRequest();
        request.setUsername("newuser");
        request.setEmail("newuser@example.com");
        request.setPassword("password123");

        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("User registered successfully!"));
    }

    @Test
    @DisplayName("POST /auth/signup should fail with duplicate username")
    void testSignupDuplicateUsername() throws Exception {
        SignupRequest request1 = new SignupRequest();
        request1.setUsername("testuser");
        request1.setEmail("test1@example.com");
        request1.setPassword("password123");

        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request1)))
                .andExpect(status().isCreated());

        SignupRequest request2 = new SignupRequest();
        request2.setUsername("testuser");
        request2.setEmail("test2@example.com");
        request2.setPassword("password123");

        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request2)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("POST /auth/signin should return JWT token on success")
    void testSigninSuccess() throws Exception {
        SignupRequest signup = new SignupRequest();
        signup.setUsername("testuser");
        signup.setEmail("test@example.com");
        signup.setPassword("password123");

        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signup)))
                .andExpect(status().isCreated());

        LoginRequest login = new LoginRequest();
        login.setUsername("testuser");
        login.setPassword("password123");

        mockMvc.perform(post("/auth/signin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.username").value("testuser"));
    }

    @Test
    @DisplayName("POST /auth/signin should fail with wrong password")
    void testSigninWrongPassword() throws Exception {
        SignupRequest signup = new SignupRequest();
        signup.setUsername("testuser");
        signup.setEmail("test@example.com");
        signup.setPassword("password123");

        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signup)))
                .andExpect(status().isCreated());

        LoginRequest login = new LoginRequest();
        login.setUsername("testuser");
        login.setPassword("wrongpassword");

        mockMvc.perform(post("/auth/signin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /auth/session should return session info for authenticated user")
    void testGetSessionInfo() throws Exception {
        SignupRequest signup = new SignupRequest();
        signup.setUsername("testuser");
        signup.setEmail("test@example.com");
        signup.setPassword("password123");

        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signup)))
                .andExpect(status().isCreated());

        LoginRequest login = new LoginRequest();
        login.setUsername("testuser");
        login.setPassword("password123");

        String response = mockMvc.perform(post("/auth/signin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String token = objectMapper.readTree(response).get("token").asText();

        mockMvc.perform(get("/auth/session")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.balance").exists());
    }

    @Test
    @DisplayName("GET /recoverytokens should raise error on nonexistent user")
    void testGetRecoveryTokenNoUser() throws Exception {
        mockMvc.perform(get("/auth/recoverytokens?username=nonexistent"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /recoveries should update password")
    void testRecoverPassword() throws Exception {

        SignupRequest signup = new SignupRequest();
        signup.setUsername("testuser");
        signup.setEmail("test@example.com");
        signup.setPassword("password123");

        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signup)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/auth/recoverytokens?username=testuser")).andExpect(status().isOk());

        RecoveryToken token = recoveryTokenRepository.findAll().getFirst();

        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken(token.getToken());
        request.setNewPassword("newpassword");

        mockMvc.perform(post("/auth/recoveries")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        LoginRequest login = new LoginRequest();
        login.setUsername("testuser");
        login.setPassword("newpassword");


        mockMvc.perform(post("/auth/signin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk());
    }
}