package com.fruitshop.auth.controller;

import com.fruitshop.auth.dto.LoginRequest;
import com.fruitshop.auth.dto.LoginResponse;
import com.fruitshop.auth.dto.RegisterRequest;
import com.fruitshop.auth.service.AuthService;
import com.fruitshop.common.api.ApiResponse;
import com.fruitshop.common.util.SecurityUtil;
import com.fruitshop.user.entity.AppUser;
import com.fruitshop.user.repository.AppUserRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final AppUserRepository userRepository;

    public AuthController(AuthService authService,
                          AppUserRepository userRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
    }

    /**
     * 注册：POST /api/auth/register
     */
    @PostMapping("/register")
    public ApiResponse<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ApiResponse.success(null);
    }

    /**
     * 登录：POST /api/auth/login
     */
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse resp = authService.login(request);
        return ApiResponse.success(resp);
    }

    /**
     * 获取当前登录用户信息：GET /api/auth/me
     */
    @GetMapping("/me")
    public ApiResponse<LoginResponse> me() {
        Long userId = SecurityUtil.getCurrentUserId();
        if (userId == null) {
            return ApiResponse.error("未登录");
        }

        AppUser user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ApiResponse.error("用户不存在");
        }

        LoginResponse resp = new LoginResponse(
                null, // 这里不再返回 token
                user.getId(),
                user.getUsername(),
                user.getRole()
        );
        return ApiResponse.success(resp);
    }
}