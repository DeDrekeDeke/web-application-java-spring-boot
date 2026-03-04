package ee.taltech.iti0302_backend.service;
import ee.taltech.iti0302_backend.exception.CredentialsWrongException;
import ee.taltech.iti0302_backend.exception.EmailSendException;

import java.util.Random;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import ee.taltech.iti0302_backend.exception.IdentifierAlreadyUsedException;
import ee.taltech.iti0302_backend.exception.UserNotFoundException;
import ee.taltech.iti0302_backend.mapper.UserMapper;
import ee.taltech.iti0302_backend.model.RecoveryToken;
import ee.taltech.iti0302_backend.model.User;
import ee.taltech.iti0302_backend.payload.UserDto;
import ee.taltech.iti0302_backend.payload.response.SessionInfo;
import ee.taltech.iti0302_backend.payload.response.JwtResponse;
import ee.taltech.iti0302_backend.payload.response.MessageResponse;
import ee.taltech.iti0302_backend.repository.RecoveryTokenRepository;
import ee.taltech.iti0302_backend.repository.UserRepository;
import ee.taltech.iti0302_backend.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final RecoveryTokenRepository recoveryTokenRepository;
    private final UserMapper userMapper;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;



    public UserDto findByUsername(String username) {
        User user = userRepository.findByUsername(username).orElseThrow();
        return userMapper.toDTO(user);
    }

    public SessionInfo getAccountInfoByUsername(String username) {
        User user = userRepository.findByUsername(username).orElseThrow();
        int balance = getBalance(user.getId());
        int freeAmount = getFreeAmountPerToday(user.getId());

        return new SessionInfo(user.getId(), user.getUsername(), user.getEmail(), balance, freeAmount);
    }

    public int getBalance(UUID userId) {
        return userRepository.getBalanceByUserId(userId);
    }

    public int getFreeAmountPerToday(UUID userId) {
        return userRepository.getFreeAmountPerTodayByUserId(userId);
    }

    public boolean canPlaceBet(UUID userId, int betAmount) {
        return getBalance(userId) + getFreeAmountPerToday(userId) >= betAmount;
    }

    public JwtResponse signIn(String username, String password) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );
        } catch (AuthenticationException ex) {
            throw new CredentialsWrongException("Username or password invalid.");
        }

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jwt = jwtTokenProvider.generateToken(authentication);

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        List<String> roles = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        User user = userRepository.findByUsername(username).orElseThrow();

        return new JwtResponse(
                jwt,
                user.getId(),
                userDetails.getUsername(),
                user.getEmail(),
                roles
        );
    }


    public boolean createUser(UserDto userDTO) {
        if(userRepository.existsByEmail(userDTO.getEmail())) {
            throw new IdentifierAlreadyUsedException("Email already used.");
        }
        if(userRepository.existsByUsername(userDTO.getUsername())) {
            throw new IdentifierAlreadyUsedException("Username already used.");
        }
        User user = userMapper.toEntity(userDTO);
        userRepository.save(user);
        return true;
    }

    private static class RandomString {
        private static final String ALPHA_NUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789abcdefghijklmnopqrstuvxyz";
        private static final Random RANDOM = new Random();

        static String getAlphaNumericString(int n) {
            StringBuilder sb = new StringBuilder(n);
            for (int i = 0; i < n; i++) {
                int index = RANDOM.nextInt(ALPHA_NUMERIC.length());
                sb.append(ALPHA_NUMERIC.charAt(index));
            }
            return sb.toString();
        }
    }

    public void saveRecoveryToken(String username) throws EmailSendException {
        String random = RandomString.getAlphaNumericString(16);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        RecoveryToken recoveryToken = new RecoveryToken();
        recoveryToken.setUser(user);
        recoveryToken.setToken(random);
        recoveryTokenRepository.save(recoveryToken);
        try {
            emailService.sendPasswordResetEmail(user.getEmail(), random);
        } catch (Exception e) {
            throw new EmailSendException("Failed to send recovery email", e);
        }
    }

    public boolean resetPassword(String token, String newPassword) {
        Optional<RecoveryToken> recoveryOpt = recoveryTokenRepository.findByToken(token);

        if (recoveryOpt.isEmpty()) {
            return false;
        }

        RecoveryToken recoveryToken = recoveryOpt.get();
        User user = recoveryToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // Optionally delete token after use
        recoveryTokenRepository.delete(recoveryToken);

        return true;
    }

    public MessageResponse createRecoveryToken(String username) {
        Optional<User> user = userRepository.findByUsername(username);
        if (user.isEmpty()) {
            throw new UserNotFoundException("User does not exist");
        }
        saveRecoveryToken(username);
        return new MessageResponse("Recovery token created successfully!");
    }

    public List<UserDto> findAllById(Collection<UUID> ids) {
        return userRepository.findAllById(ids).stream().map(userMapper::toDTO).toList();
    }
}