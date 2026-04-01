package com.fruitshop.auth.service;

import com.fruitshop.auth.dto.LoginRequest;
import com.fruitshop.auth.dto.LoginResponse;
import com.fruitshop.auth.dto.RegisterRequest;
import com.fruitshop.auth.jwt.JwtTokenProvider;
import com.fruitshop.common.exception.BusinessException;
import com.fruitshop.user.entity.AppUser;
import com.fruitshop.user.repository.AppUserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AppUserRepository userRepository;
    private final JwtTokenProvider tokenProvider;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(AppUserRepository userRepository,
                       JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.tokenProvider = tokenProvider;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    /**
     * 注册：默认角色 ROLE_USER
     */
    public void register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("用户名已存在");
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());

        AppUser user = new AppUser();
        user.setUsername(request.getUsername());
        user.setPasswordHash(encodedPassword);
        user.setRole("ROLE_USER");
        user.setStatus(true); // 启用

        userRepository.save(user);
    }

    /**
     * 登录：校验用户名密码，生成 token
     */
    public LoginResponse login(LoginRequest request) {
        AppUser user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException("用户名或密码错误"));

        if (Boolean.FALSE.equals(user.getStatus())) {
            throw new BusinessException("账号已禁用");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException("用户名或密码错误");
        }

        String token = tokenProvider.generateToken(
                user.getId(),
                user.getUsername(),
                user.getRole()
        );

        return new LoginResponse(token, user.getId(), user.getUsername(), user.getRole());
    }
}