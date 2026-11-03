package CampusConnect.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;

import CampusConnect.config.ApiAuthenticationInterceptor;
import CampusConnect.dto.LoginRequest;
import CampusConnect.dto.LoginResponse;
import CampusConnect.dto.SignupRequest;
import CampusConnect.dto.UserResponse;
import CampusConnect.service.UserService;
import CampusConnect.service.AuthSessionService;

@RestController
@RequestMapping("/api/users")
@Validated
public class UserController {

    private final UserService userService;
    private final AuthSessionService authSessionService;

    public UserController(UserService userService, AuthSessionService authSessionService) {
        this.userService = userService;
        this.authSessionService = authSessionService;
    }

    @PostMapping("/signup")
    public UserResponse signup(@Valid @RequestBody SignupRequest request) {
        return userService.registerUser(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return userService.loginUser(request);
    }

    @GetMapping("/me")
    public UserResponse currentUser(HttpServletRequest request) {
        int userId = (int) request.getAttribute(ApiAuthenticationInterceptor.USER_ID_ATTRIBUTE);
        return userService.getUser(userId);
    }

    @PostMapping("/logout")
    public void logout(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        authSessionService.revoke(authorization.substring("Bearer ".length()).trim());
    }
}