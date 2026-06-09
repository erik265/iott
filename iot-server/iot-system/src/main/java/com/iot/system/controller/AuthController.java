package com.iot.system.controller;

import com.iot.common.dto.LoginRequest;
import com.iot.common.utils.R;
import com.iot.system.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    @PostMapping("/login")
    public R<?> login(@Valid @RequestBody LoginRequest req) { return R.ok(authService.login(req)); }
}
