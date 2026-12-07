package ro.unibuc.impactxp.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ro.unibuc.impactxp.dto.AuthResponse;
import ro.unibuc.impactxp.dto.LoginRequest;
import ro.unibuc.impactxp.dto.RegisterRequest;
import ro.unibuc.impactxp.dto.UserDto;
import ro.unibuc.impactxp.security.AuthUser;
import ro.unibuc.impactxp.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UserDto me(@AuthenticationPrincipal AuthUser auth) {
        return authService.getCurrentUser(auth.id());
    }
}
