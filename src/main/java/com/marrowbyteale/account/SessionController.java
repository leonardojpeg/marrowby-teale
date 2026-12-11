package com.marrowbyteale.account;

import com.marrowbyteale.account.dto.LoginRequest;
import com.marrowbyteale.account.dto.SessionResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    private final LoginService loginService;

    public SessionController(LoginService loginService) {
        this.loginService = loginService;
    }

    /** {@code POST /api/sessions}: public; 201 with a Bearer token. No Location, since a session has no URL here. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SessionResponse login(@Valid @RequestBody LoginRequest request) {
        return loginService.login(request);
    }
}
