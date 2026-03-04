package ee.taltech.iti0302_backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import ee.taltech.iti0302_backend.payload.UserDto;
import ee.taltech.iti0302_backend.payload.request.LoginRequest;
import ee.taltech.iti0302_backend.payload.request.SignupRequest;
import ee.taltech.iti0302_backend.payload.request.ResetPasswordRequest;
import ee.taltech.iti0302_backend.payload.response.JwtResponse;
import ee.taltech.iti0302_backend.payload.response.MessageResponse;
import ee.taltech.iti0302_backend.payload.response.SessionInfo;
import ee.taltech.iti0302_backend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;




@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name= "Auth", description = "User management APIs")
public class AuthController {

    private final PasswordEncoder passwordEncoder;
    private final UserService userService;

    @PostMapping("/signin")
    @Operation(summary = "Generate JWT token")
    @ApiResponse(responseCode = "200", description = "JWT token generated.")
    public ResponseEntity<JwtResponse> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        return ResponseEntity.ok(userService.signIn(loginRequest.getUsername(), loginRequest.getPassword()));
    }

    @PostMapping("/signup")
    @Operation(summary = "Create new account", description = "Creates new account based on the provided details.")
    @ApiResponse(responseCode = "201", description = "User created successfully")
    public ResponseEntity<MessageResponse> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        UserDto userDTO = new UserDto();
        userDTO.setUsername(signUpRequest.getUsername());
        userDTO.setEmail(signUpRequest.getEmail());
        userDTO.setPassword(passwordEncoder.encode(signUpRequest.getPassword()));
        userService.createUser(userDTO);
        return new ResponseEntity<>(new MessageResponse("User registered successfully!"), HttpStatus.CREATED);
    }


    @GetMapping("/session")
    @Operation(summary = "Get session details")
    @ApiResponse(responseCode = "200", description = "Responded with session info.")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<SessionInfo> getSessionInfo() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SessionInfo sessionInfo = userService.getAccountInfoByUsername(authentication.getName());
        return ResponseEntity.ok(sessionInfo);
    }

    @GetMapping("/recoverytokens")
    @Operation(summary = "Get recovery token")
    @ApiResponse(responseCode = "200", description = "Returned a recovery token")
    public ResponseEntity<MessageResponse> createRecoveryToken(@RequestParam(name="username") String username) {
        return ResponseEntity.ok(userService.createRecoveryToken(username));
    }

    @PostMapping("/recoveries")
    @Operation(summary = "Reset password")
    @ApiResponse(responseCode = "200", description = "Password reset successfully")
    public ResponseEntity<MessageResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        if(userService.resetPassword(request.getToken(), request.getNewPassword())) {
            return ResponseEntity.ok(new MessageResponse("Password updated successfully."));
        }
        return ResponseEntity.badRequest().body(new MessageResponse("Invalid or expired token."));
    }
}