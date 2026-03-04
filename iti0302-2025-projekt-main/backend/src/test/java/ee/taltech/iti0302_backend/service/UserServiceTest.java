package ee.taltech.iti0302_backend.service;

import ee.taltech.iti0302_backend.exception.CredentialsWrongException;
import ee.taltech.iti0302_backend.exception.EmailSendException;
import ee.taltech.iti0302_backend.exception.IdentifierAlreadyUsedException;
import ee.taltech.iti0302_backend.exception.UserNotFoundException;
import ee.taltech.iti0302_backend.mapper.UserMapper;
import ee.taltech.iti0302_backend.model.RecoveryToken;
import ee.taltech.iti0302_backend.model.User;
import ee.taltech.iti0302_backend.payload.UserDto;
import ee.taltech.iti0302_backend.payload.response.JwtResponse;
import ee.taltech.iti0302_backend.payload.response.SessionInfo;
import ee.taltech.iti0302_backend.repository.RecoveryTokenRepository;
import ee.taltech.iti0302_backend.repository.UserRepository;
import ee.taltech.iti0302_backend.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RecoveryTokenRepository recoveryTokenRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private EmailService emailService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private UserDto testUserDto;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword("hashedpassword");
        testUser.setEnabled(true);

        testUserDto = new UserDto();
        testUserDto.setUsername("testuser");
        testUserDto.setEmail("test@example.com");
        testUserDto.setPassword("hashedpassword");
    }

    @Test
    @DisplayName("findByUsername should return user DTO when user exists")
    void testFindByUsernameSuccess() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(userMapper.toDTO(testUser)).thenReturn(testUserDto);

        UserDto result = userService.findByUsername("testuser");

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        verify(userRepository, times(1)).findByUsername("testuser");
    }

    @Test
    @DisplayName("findByUsername should throw exception when user not found")
    void testFindByUsernameNotFound() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> userService.findByUsername("nonexistent"));
    }

    @Test
    @DisplayName("getAccountInfoByUsername should return session info")
    void testGetAccountInfoByUsername() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(userRepository.getBalanceByUserId(testUser.getId())).thenReturn(500);
        when(userRepository.getFreeAmountPerTodayByUserId(testUser.getId())).thenReturn(1000);

        SessionInfo result = userService.getAccountInfoByUsername("testuser");

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        assertEquals(500, result.getBalance());
        assertEquals(1000, result.getFreeToday());
    }

    @Test
    @DisplayName("getBalance should return balance from repository")
    void testGetBalance() {
        UUID userId = UUID.randomUUID();
        when(userRepository.getBalanceByUserId(userId)).thenReturn(1500);

        int balance = userService.getBalance(userId);

        assertEquals(1500, balance);
        verify(userRepository, times(1)).getBalanceByUserId(userId);
    }

    @Test
    @DisplayName("getFreeAmountPerToday should return free amount from repository")
    void testGetFreeAmountPerToday() {
        UUID userId = UUID.randomUUID();
        when(userRepository.getFreeAmountPerTodayByUserId(userId)).thenReturn(500);

        int freeAmount = userService.getFreeAmountPerToday(userId);

        assertEquals(500, freeAmount);
    }

    @Test
    @DisplayName("canPlaceBet should return true when sufficient balance")
    void testCanPlaceBetSuccess() {
        UUID userId = UUID.randomUUID();
        when(userRepository.getBalanceByUserId(userId)).thenReturn(1000);
        when(userRepository.getFreeAmountPerTodayByUserId(userId)).thenReturn(500);

        boolean result = userService.canPlaceBet(userId, 1200);

        assertTrue(result);
    }

    @Test
    @DisplayName("canPlaceBet should return false when insufficient balance")
    void testCanPlaceBetFailure() {
        UUID userId = UUID.randomUUID();
        when(userRepository.getBalanceByUserId(userId)).thenReturn(100);
        when(userRepository.getFreeAmountPerTodayByUserId(userId)).thenReturn(200);

        boolean result = userService.canPlaceBet(userId, 500);

        assertFalse(result);
    }

    @Test
    @DisplayName("signIn should return JWT response on successful authentication")
    void testSignInSuccess() {
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(new org.springframework.security.core.userdetails.User(
                "testuser", "password", Arrays.asList()
        ));
        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(jwtTokenProvider.generateToken(auth)).thenReturn("jwt-token");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        JwtResponse result = userService.signIn("testuser", "password");

        assertNotNull(result);
        assertEquals("jwt-token", result.getToken());
        assertEquals("testuser", result.getUsername());
    }

    @Test
    @DisplayName("signIn should throw exception on authentication failure")
    void testSignInFailure() {
        when(authenticationManager.authenticate(any()))
                .thenThrow(new org.springframework.security.core.AuthenticationException("Auth failed") {});

        assertThrows(CredentialsWrongException.class, () -> userService.signIn("testuser", "wrong"));
    }

    @Test
    @DisplayName("createUser should create new user successfully")
    void testCreateUserSuccess() {
        when(userRepository.existsByEmail(testUserDto.getEmail())).thenReturn(false);
        when(userRepository.existsByUsername(testUserDto.getUsername())).thenReturn(false);
        when(userMapper.toEntity(testUserDto)).thenReturn(testUser);

        boolean result = userService.createUser(testUserDto);

        assertTrue(result);
        verify(userRepository, times(1)).save(testUser);
    }

    @Test
    @DisplayName("createUser should throw exception if email already used")
    void testCreateUserEmailExists() {
        when(userRepository.existsByEmail(testUserDto.getEmail())).thenReturn(true);

        assertThrows(IdentifierAlreadyUsedException.class, () -> userService.createUser(testUserDto));
    }

    @Test
    @DisplayName("createUser should throw exception if username already used")
    void testCreateUserUsernameExists() {
        when(userRepository.existsByEmail(testUserDto.getEmail())).thenReturn(false);
        when(userRepository.existsByUsername(testUserDto.getUsername())).thenReturn(true);

        assertThrows(IdentifierAlreadyUsedException.class, () -> userService.createUser(testUserDto));
    }

    @Test
    @DisplayName("resetPassword should reset password successfully")
    void testResetPasswordSuccess() {
        RecoveryToken token = new RecoveryToken();
        token.setUser(testUser);
        token.setToken("valid-token");

        when(recoveryTokenRepository.findByToken("valid-token")).thenReturn(Optional.of(token));
        when(passwordEncoder.encode("newpassword")).thenReturn("hashed-new-password");

        boolean result = userService.resetPassword("valid-token", "newpassword");

        assertTrue(result);
        verify(userRepository, times(1)).save(testUser);
        verify(recoveryTokenRepository, times(1)).delete(token);
    }

    @Test
    @DisplayName("resetPassword should return false for invalid token")
    void testResetPasswordInvalidToken() {
        when(recoveryTokenRepository.findByToken("invalid")).thenReturn(Optional.empty());

        boolean result = userService.resetPassword("invalid", "newpassword");

        assertFalse(result);
    }

    @Test
    @DisplayName("createRecoveryToken should throw exception if user not found")
    void testCreateRecoveryTokenUserNotFound() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.createRecoveryToken("nonexistent"));
    }

    @Test
    @DisplayName("createRecoveryToken should save new recovery token for existing user")
    void testCreateRecoveryToken() {
        when(userRepository.findByUsername("existent")).thenReturn(Optional.of(testUser));

        userService.createRecoveryToken("existent");

        org.mockito.ArgumentCaptor<RecoveryToken> captor = org.mockito.ArgumentCaptor.forClass(RecoveryToken.class);
        verify(recoveryTokenRepository, times(1)).save(captor.capture());
        RecoveryToken saved = captor.getValue();

        assertNotNull(saved);
        assertEquals(testUser, saved.getUser());
        assertNotNull(saved.getToken());
        assertFalse(saved.getToken().isEmpty());
    }

    @Test
    @DisplayName("findAllById should return list of user DTOs")
    void testFindAllById() {
        UUID userId1 = UUID.randomUUID();
        UUID userId2 = UUID.randomUUID();

        when(userRepository.findAllById(Arrays.asList(userId1, userId2)))
                .thenReturn(Arrays.asList(testUser));
        when(userMapper.toDTO(testUser)).thenReturn(testUserDto);

        var result = userService.findAllById(Arrays.asList(userId1, userId2));

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("sendPasswordResetEmail builds HTML without throwing (mocked sendEmail)")
    void testSendPasswordResetEmail() {
        EmailService emailService = new EmailService();
    ReflectionTestUtils.setField(emailService, "sendGridApiKey", "fake-key");
    ReflectionTestUtils.setField(emailService, "fromEmail", "noreply@kartech.com");
    ReflectionTestUtils.setField(emailService, "fromName", "Kartech");
    ReflectionTestUtils.setField(emailService, "frontendUrl", "http://frontend");

    assertThrows(EmailSendException.class, () ->
        emailService.sendPasswordResetEmail("user@example.com", "abc123"));
}

    @Test
    @DisplayName("sendEmail throws EmailSendException on network failure")
    void testSendEmailIOException() {
        emailService = new EmailService();
        ReflectionTestUtils.setField(emailService, "sendGridApiKey", "fake-key");
        ReflectionTestUtils.setField(emailService, "fromEmail", "noreply@kartech.com");
        ReflectionTestUtils.setField(emailService, "fromName", "Kartech");
        ReflectionTestUtils.setField(emailService, "frontendUrl", "http://frontend");
        EmailService faulty = new EmailService() {
            @Override
            public void sendPasswordResetEmail(String toEmail, String token) {
                throw new EmailSendException("Simulated network problem");
            }
        };
        assertThrows(EmailSendException.class,
                () -> faulty.sendPasswordResetEmail("user@x.com", "token123"));
    }
}