package CampusConnect.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import CampusConnect.config.ApiAuthenticationInterceptor;
import CampusConnect.dto.RegistrationRequest;
import CampusConnect.dto.RegistrationResponse;
import CampusConnect.service.RegistrationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/registrations")
public class RegistrationController {
    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping
    public List<RegistrationResponse> getMyRegistrations(HttpServletRequest request) {
        return registrationService.getForStudent(authenticatedUserId(request));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RegistrationResponse register(
            @Valid @RequestBody RegistrationRequest registration,
            HttpServletRequest request) {
        return registrationService.register(registration, authenticatedUserId(request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable int id, HttpServletRequest request) {
        registrationService.cancel(id, authenticatedUserId(request));
    }

    private int authenticatedUserId(HttpServletRequest request) {
        return (int) request.getAttribute(ApiAuthenticationInterceptor.USER_ID_ATTRIBUTE);
    }
}
