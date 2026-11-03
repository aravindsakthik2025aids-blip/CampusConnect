package CampusConnect.service;

import java.util.Locale;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import CampusConnect.dto.LoginRequest;
import CampusConnect.dto.LoginResponse;
import CampusConnect.dto.SignupRequest;
import CampusConnect.dto.UserResponse;
import CampusConnect.entity.User;
import CampusConnect.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final AuthSessionService authSessionService;
    private final PasswordEncoder passwordEncoder;
    private final String organizerSignupCode;

    public UserService(
            UserRepository userRepository,
            AuthSessionService authSessionService,
            PasswordEncoder passwordEncoder,
            @Value("${campusconnect.organizer.signup-code:}") String organizerSignupCode) {
        this.userRepository = userRepository;
        this.authSessionService = authSessionService;
        this.passwordEncoder = passwordEncoder;
        this.organizerSignupCode = organizerSignupCode;
    }

    @Transactional
    public UserResponse registerUser(SignupRequest request) {
        String email = normalizeEmail(request.getEmail());
        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }

        User.Role role;
        try {
            role = request.getRole() == null || request.getRole().isBlank()
                    ? User.Role.STUDENT
                    : User.Role.valueOf(request.getRole().trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role must be STUDENT or ORGANIZER");
        }
        if (role == User.Role.ORGANIZER && !isValidOrganizerCode(request.getOrganizerCode())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "A valid organizer invitation code is required");
        }

        User user = new User(
                request.getName().trim(),
                email,
                passwordEncoder.encode(request.getPassword()),
                role);
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public LoginResponse loginUser(LoginRequest request) {
        String email = normalizeEmail(request.getEmail());
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        String storedPassword = user.getPassword();
        boolean validPassword = isBcryptHash(storedPassword)
                ? passwordEncoder.matches(request.getPassword(), storedPassword)
                : storedPassword.equals(request.getPassword());
        if (!validPassword) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        if (!isBcryptHash(storedPassword)) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            userRepository.save(user);
        }

        AuthSessionService.IssuedSession session = authSessionService.create(user);
        return new LoginResponse(session.token(), "Bearer", session.expiresAt(), UserResponse.from(user));
    }

    public UserResponse getUser(int userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return UserResponse.from(user);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private boolean isBcryptHash(String value) {
        return value.startsWith("$2a$") || value.startsWith("$2b$") || value.startsWith("$2y$");
    }

    private boolean isValidOrganizerCode(String suppliedCode) {
        if (organizerSignupCode.isBlank() || suppliedCode == null) {
            return false;
        }
        return MessageDigest.isEqual(
                organizerSignupCode.getBytes(StandardCharsets.UTF_8),
                suppliedCode.getBytes(StandardCharsets.UTF_8));
    }
}
